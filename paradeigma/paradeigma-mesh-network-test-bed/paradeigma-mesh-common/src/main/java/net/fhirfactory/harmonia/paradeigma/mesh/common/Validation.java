// Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
package net.fhirfactory.harmonia.paradeigma.mesh.common;

import java.util.*;
import static net.fhirfactory.harmonia.paradeigma.mesh.common.Inputs.*;

/** Fail closed on invalid offline relationships. Diagnostics contain field names only. */
public final class Validation {
    private Validation() {}

    private static void require(boolean ok, String field) {
        if (!ok) throw new IllegalArgumentException(field);
    }

    private static boolean token(String s) {
        return s != null && s.matches("[a-z][a-z0-9-]{0,39}");
    }

    /** Preserve stable owner keys while normalising population order for all consumers. */
    public static SortedMap<String, Owner> validate(Inputs input) {
        Deployment d = input.deployment();
        Workload w = input.workload();
        Scenario s = input.scenario();
        require(d.schemaVersion()==1 && w.schemaVersion()==1 && s.schemaVersion()==1, "schemaVersion");
        require(token(d.id()) && token(w.id()) && token(s.id()) && token(d.project()), "id/project");
        require(d.revision()>0 && w.revision()>0 && s.revision()>0 &&
            s.deploymentId().equals(d.id()) && s.deploymentRevision()==d.revision() &&
            s.workloadId().equals(w.id()) && s.workloadRevision()==w.revision(), "scenario revisions");
        require(d.capacity()>0 && d.memoryMiB()>0 && d.cpuLimit()>0 &&
            d.frameBudgetBytes()>0 && d.frameBudgetBytes()<=d.memoryMiB()*1048576L &&
            d.assessmentSeconds()>0 && d.leaseSeconds()>d.assessmentSeconds(), "deployment limits");

        SortedMap<String,Owner> owners = new TreeMap<>();
        Set<String> sockets = new HashSet<>(), addresses = new HashSet<>(), roles = new HashSet<>();
        require(!d.trustRefs().isEmpty() && d.trustRefs().stream().allMatch(Validation::token), "trust reference");
        Set<String> bridges = new TreeSet<>(), participants = new TreeSet<>();
        for (Owner o : d.owners()) {
            require(o!=null && o.key().matches("[A-Z][A-Z0-9]{0,15}") &&
                !o.key().equals("C") && owners.put(o.key(),o)==null, "owner key");
            require(o.role().matches("Paradeigma\\.MeshTest\\.[A-Za-z0-9.-]+") && roles.add(o.role()), "owner Role");
            require(o.image().matches("[a-z0-9][a-z0-9./-]*@sha256:[0-9a-f]{64}"), "image digest");
            require(token(o.trust()) && d.trustRefs().contains(o.trust()), "trust reference");
            require(o.bindings().keySet().equals(EnumSet.allOf(Domain.class)), "missing domain");
            boolean bridge = o.kind()==Kind.BRIDGE;
            (bridge ? bridges : participants).add(o.key());
            for (var entry : o.bindings().entrySet()) {
                Binding b = entry.getValue();
                require(b!=null && (o.key()+"-"+entry.getKey()).equals(b.credential()), "credential ownership");
                if (bridge) {
                    socket(sockets,b.host(),b.routerPort());
                    socket(sockets,b.host(),b.wssPort());
                } else {
                    require(b.host().isEmpty() && b.routerPort()==0 && b.wssPort()==0, "participant listener");
                }
            }
        }
        require(bridges.size()>=3 && participants.size()>=2, "population");
        for (Owner o : owners.values()) {
            address(addresses,o.mesh(),"172.28.0.");
            address(addresses,o.management(),"172.29.0.");
            socket(sockets,o.management(),o.managementPort());
            require(o.kind()!=Kind.BRIDGE || o.bindings().values().stream()
                .allMatch(b -> b.host().equals(o.mesh())), "Mesh listener address");
            require(o.kind()!=Kind.BRIDGE || o.peers().isEmpty(), "Bridge peers");
            require(participants.containsAll(o.peers()) && !o.peers().contains(o.key()) &&
                o.peers().size()==new HashSet<>(o.peers()).size(), "peer ownership");
            require(o.kind()==Kind.PYTHON ? o.gateways().size()==bridges.size() &&
                bridges.equals(new HashSet<>(o.gateways())) : o.gateways().isEmpty(), "gateway preferences");
        }
        workload(w,d,owners,participants);
        scenario(s,bridges);
        return owners;
    }

    private static void socket(Set<String> used, String host, int port) {
        require(port>0 && port<=65535 && used.add(host+":"+port), "listener port or collision");
    }

    /** Both /24 networks reserve the network, gateway and broadcast addresses. */
    private static void address(Set<String> used, String value, String subnet) {
        require(value.startsWith(subnet) && value.substring(subnet.length()).matches("[1-9][0-9]{0,2}") &&
            Integer.parseInt(value.substring(subnet.length()))>=2 &&
            Integer.parseInt(value.substring(subnet.length()))<=254 && used.add(value), "network address");
    }

    /** Authorization here is only a declared peer constraint. Live admission belongs to Themis. */
    private static void workload(Workload w, Deployment d, Map<String,Owner> owners, Set<String> peers) {
        require(w.generator().equals("round-v1") && peers.equals(w.seeds().keySet()) &&
            !w.seeds().containsValue(null), "generator or seeds");
        require(w.minBytes()>=0 && w.minBytes()<=w.maxBytes() && w.maxBytes()<=d.frameBudgetBytes(), "byte range");
        require(w.outstanding()>0 && w.outstanding()<=d.capacity() &&
            (long)w.outstanding()*w.maxBytes()<=d.memoryMiB()*1048576L, "outstanding capacity");
        require(w.intervalMs()>0, "interval");
        require(w.deadlineMs()>0, "deadline");
        require(!w.edges().isEmpty(), "workload empty");
        Set<String> subjects = new HashSet<>(), routes = new HashSet<>();
        Map<String,String> interactions = new HashMap<>();
        long weight = 0;
        for (Edge e : w.edges()) {
            require(e!=null && peers.contains(e.source()) && peers.contains(e.destination()), "nonparticipant");
            require(owners.get(e.source()).peers().contains(e.destination()) &&
                owners.get(e.destination()).peers().contains(e.source()), "peer authorization");
            require(e.subject().matches("Interaction\\.[0-9]+\\."+e.function()) && subjects.add(e.subject()) &&
                routes.add(e.source()+":"+e.destination()+":"+e.domain()+":"+e.function()), "interaction");
            // The three functions of a numbered interaction must reach the same logical pair.
            String id = e.subject().substring(0,e.subject().lastIndexOf('.'));
            String pair = e.source()+":"+e.destination()+":"+e.domain();
            require(pair.equals(interactions.computeIfAbsent(id, ignored -> pair)), "interaction ownership");
            weight += e.weight();
            require(e.weight()>0 && weight<=Integer.MAX_VALUE, "weight");
        }
    }

    /** Sort half-open windows. Restoration at the exact next start is not an overlap. */
    private static void scenario(Scenario s, Set<String> bridges) {
        require(s.warmupSeconds()>0 && s.activeSeconds()>0 && s.recoverySeconds()>0 &&
            s.sampleMs()>0 && s.sampleMs()<=1000L*s.activeSeconds(), "scenario windows");
        long end = 0;
        require(!s.faults().contains(null), "fault");
        for (Fault f : s.faults().stream().sorted(Comparator.comparingInt(Fault::startSeconds)).toList()) {
            require(f.startSeconds()>=0 && f.durationSeconds()>0, "fault duration");
            require(f.startSeconds()>=end, "fault overlap");
            end = (long)f.startSeconds()+f.durationSeconds();
            require(end<=s.activeSeconds(), "fault outside window");
            require(switch (f.category()) {
                case ROUTER -> bridges.contains(f.target()) &&
                    Arrays.stream(Domain.values()).anyMatch(d -> d.name().equals(f.domain()));
                case BRIDGE -> bridges.contains(f.target()) && f.domain().isEmpty();
                case DISCONNECT -> f.target().equals("mesh") && f.domain().isEmpty() && s.faults().size()==1;
            }, "fault target or isolation");
        }
    }
}
