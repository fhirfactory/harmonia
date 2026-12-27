// Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
package net.fhirfactory.harmonia.paradeigma.mesh.conductor;

import net.fhirfactory.harmonia.paradeigma.mesh.common.Inputs;
import net.fhirfactory.harmonia.paradeigma.mesh.common.Validation;
import java.io.IOException;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import static net.fhirfactory.harmonia.paradeigma.mesh.common.Inputs.*;

/**
 * Host-only, offline CLI. Recreate expected files from trusted inputs at check
 * time so editing the manifest alongside a generated file cannot hide drift.
 * No Docker client, credential read, process launch or production dependency.
 */
public final class Conductor {
    private Conductor() {}

    public static void main(String[] args) {
        try {
            if (args.length < 2 || !Set.of("validate","render","check").contains(args[0]) ||
                args.length != (args[0].equals("validate") ? 2 : 3)) {
                throw new IllegalArgumentException("offline only: validate INPUT or render/check INPUT OUTPUT");
            }
            Inputs input = Inputs.load(Path.of(args[1]));
            var owners = Validation.validate(input);
            if (args.length==3) {
                var expected = render(input,owners);
                Path output = Path.of(args[2]);
                if (args[0].equals("render")) {
                    // Exclusive destination. A partial write has no valid completion manifest.
                    Files.createDirectory(output);
                    for (var file : expected.entrySet()) {
                        Files.write(output.resolve(file.getKey()),file.getValue(),StandardOpenOption.CREATE_NEW);
                    }
                }
                check(output,expected);
            }
            System.out.println("PASS offline " + args[0]);
        } catch (IllegalArgumentException e) {
            System.err.println("Rejected: " + e.getMessage());
            System.exit(1);
        } catch (IOException | RuntimeException e) {
            // Parser and OS exceptions can include document fragments or sensitive paths.
            System.err.println(e.getClass()==IOException.class ? e.getMessage() : "Invalid input or incomplete output");
            System.exit(1);
        }
    }

    /** Reject missing, extra, substituted and changed files without updating the run. */
    private static void check(Path dir, Map<String,byte[]> expected) throws IOException {
        if (!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS)) throw new IOException("output directory");
        try (var files = Files.list(dir)) {
            if (files.count()!=expected.size()) throw new IOException("inventory drift");
        }
        for (var entry : expected.entrySet()) {
            Path path = dir.resolve(entry.getKey());
            if (!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS) ||
                Files.size(path)!=entry.getValue().length || !Arrays.equals(Files.readAllBytes(path),entry.getValue()))
                throw new IOException("generated file drift");
        }
    }

    private static String digest(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Derive the two independent attachments and each owner's permitted resource paths. */
    private static Map<String,byte[]> render(Inputs input, SortedMap<String,Owner> owners) throws IOException {
        var d = input.deployment();
        Map<String,Object> services = new TreeMap<>();
        Map<String,byte[]> files = new LinkedHashMap<>();
        var bridges = owners.values().stream().filter(o -> o.kind()==Kind.BRIDGE).toList();
        for (Owner owner : owners.values()) {
            String id = owner.key().toLowerCase(Locale.ROOT);
            String config = id+".json";
            List<Object> mounts = new ArrayList<>();
            mounts.add(mount("./"+config,"/settings/owner.json"));
            mounts.add(mount("../trust/"+owner.trust(),"/trust/authority"));
            Map<String,Object> endpoints = new TreeMap<>();
            for (Domain domain : Domain.values()) {
                Binding b = owner.bindings().get(domain);
                mounts.add(mount("../credentials/"+b.credential(),"/credentials/"+domain));
                Map<String,Object> endpoint = new TreeMap<>();
                endpoint.put("role",owner.role()+".Mesh.Node-"+domain.label);
                endpoint.put("cluster","Paradeigma.MeshTest.Mesh.Cluster-"+domain.label);
                endpoint.put("bind",owner.mesh());
                endpoint.put("credential","/credentials/"+domain);
                if (owner.kind()==Kind.PYTHON) {
                    endpoint.put("gateways",owner.gateways().stream().map(owners::get)
                        .map(g -> "wss://"+g.mesh()+":"+g.bindings().get(domain).wssPort()).toList());
                } else {
                    endpoint.put("routers",bridges.stream()
                        .map(g -> g.mesh()+":"+g.bindings().get(domain).routerPort()).toList());
                }
                if (owner.kind()==Kind.BRIDGE) {
                    endpoint.put("repeater",Map.of("id",owner.key()+".R."+domain,"host",b.host(),"port",b.routerPort()));
                    endpoint.put("gateway",Map.of("id",owner.key()+".G."+domain,"host",b.host(),"port",b.wssPort()));
                }
                endpoints.put(domain.name(),endpoint);
            }
            files.put(config,Inputs.encode(Map.of("owner",owner.key(),"role",owner.role(),"kind",owner.kind(),
                "management",Map.of("bind",owner.management(),"port",owner.managementPort()),
                "domains",endpoints,"peers",new TreeSet<>(owner.peers()),"trust","/trust/authority",
                "capacity",d.capacity(),"leaseSeconds",d.leaseSeconds(),"assessmentSeconds",d.assessmentSeconds())));
            services.put(id,Map.of("image",owner.image(),"restart","no","read_only",true,
                "cpus",d.cpuLimit(),"mem_limit",d.memoryMiB()+"m","volumes",mounts,
                "networks",Map.of("mesh",attachment(id+"-mesh",owner.mesh()),
                    "management",attachment(id+"-control",owner.management()))));
        }
        files.put("compose.json",Inputs.encode(Map.of("name",d.project(),"services",services,
            "networks",Map.of("mesh",network("172.28.0."),"management",network("172.29.0.")))));
        Map<String,String> hashes = new TreeMap<>();
        files.forEach((key,value) -> hashes.put(key,digest(value)));
        var w = input.workload();
        var s = input.scenario();
        // Freeze semantic content independently of presentation order. Gateway preference is ordered.
        hashes.put("edges",digest(Inputs.encode(w.edges().stream().sorted(Comparator.comparing(Edge::subject)).toList())));
        hashes.put("workload",digest(Inputs.encode(new Workload(w.schemaVersion(),w.id(),w.revision(),w.generator(),
            w.seeds(),w.minBytes(),w.maxBytes(),w.intervalMs(),w.outstanding(),w.deadlineMs(),List.of()))));
        hashes.put("scenario",digest(Inputs.encode(new Scenario(s.schemaVersion(),s.id(),s.revision(),
            s.deploymentId(),s.deploymentRevision(),s.workloadId(),s.workloadRevision(),s.faultSeed(),
            s.warmupSeconds(),s.activeSeconds(),s.recoverySeconds(),s.sampleMs(),
            s.faults().stream().sorted(Comparator.comparingInt(Fault::startSeconds)).toList()))));
        files.put("manifest.json",Inputs.encode(Map.of("offlineOnly",true,"deployment",d.id(),"revision",d.revision(),
            "frameBudgetBytes",d.frameBudgetBytes(),"trustRefs",new TreeSet<>(d.trustRefs()),
            "sha256",hashes,"publishedPorts",List.of(),"routes",List.of("172.28.0.0/24","172.29.0.0/24"),
            "dns","embedded network-scoped aliases")));
        return files;
    }

    private static Object mount(String source,String target) {
        return Map.of("type","bind","source",source,"target",target,"read_only",true,
            "bind",Map.of("create_host_path",false));
    }

    private static Object attachment(String alias,String ip) {
        return Map.of("ipv4_address",ip,"aliases",List.of(alias));
    }

    private static Object network(String prefix) {
        return Map.of("internal",true,"driver","bridge","ipam",Map.of("config",
            List.of(Map.of("subnet",prefix+"0/24","gateway",prefix+"1"))));
    }
}
