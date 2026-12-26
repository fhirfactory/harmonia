import org.jgroups.*;
import org.jgroups.protocols.*;
import org.jgroups.protocols.pbcast.*;
import org.jgroups.stack.Protocol;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/** Single driver JVM, distinct JSSE contexts and JChannels. Only test coordination
 * uses shared memory. Application bytes travel across the actual loopback transports. */
final class Lab {
    static final String HOST = "127.0.0.1";
    static final String WORKER = "urn:plant:worker";
    static final String BRIDGE = "urn:plant:bridge";
    static int base;
    static final List<JChannel> channels = new ArrayList<>();
    static final BlockingQueue<String> deliveries = new LinkedBlockingQueue<>();
    static final AtomicReference<Address> route = new AtomicReference<>();
    static final Bridge[] bridges = new Bridge[3];
    static JChannel peer, sender;
    static Identity tunnelReceiver;

    /** Avoid synchronising tests on fixed sleep intervals. */
    static void await(java.util.function.BooleanSupplier ready) throws Exception {
        long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(9);
        while (!ready.getAsBoolean()) {
            if (System.nanoTime() > limit) throw new AssertionError("condition deadline");
            Thread.sleep(50);
        }
    }

    /** Small stacks use reliable unicast, membership and failure detection. */
    static JChannel open(String name, boolean direct, Receiver receiver) throws Exception {
        TP transport;
        Protocol discovery;
        if (direct) {
            transport = new TCP().tls(new Identity(name, WORKER).tls());
            transport.setBindPort(base + (name.equals("a") ? 3 : 4)).setPortRange(0);
            discovery = new TCPPING().setInitialHosts(List.of(new InetSocketAddress(HOST, base+3),
                                                              new InetSocketAddress(HOST, base+4)));
            discovery.setValue("port_range", 0);
        } else {
            String hosts = HOST+"["+base+"],"+HOST+"["+(base+1)+"],"+HOST+"["+(base+2)+"]";
            var identity = new Identity(name, BRIDGE);
            if (name.equals("a")) tunnelReceiver = identity;
            transport = new TUNNEL().<TUNNEL>setPortRange(0).useNio(false).tls(identity.tls())
                .setReconnectInterval(400).setGossipRouterHosts(hosts);
            discovery = new PING();
            // Repeat discovery during join while independent router registrations converge.
            discovery.setValue("num_discovery_runs", 3);
        }
        transport.setBindAddress(InetAddress.getByName(HOST));
        var channel = new JChannel(transport, discovery, new MERGE3(), new FD_ALL3(),
            new NAKACK2().useMcastXmit(false), new UNICAST3(), new STABLE(), new GMS().setJoinTimeout(1200));
        transport.getDiagnosticsHandler().setEnabled(false);
        channels.add(channel);
        channel.name(name).setReceiver(receiver).connect(direct ? "direct" : "mesh");
        return channel;
    }

    static byte[] data(Message m) {
        return Arrays.copyOfRange(m.getArray(), m.getOffset(), m.getOffset()+m.getLength());
    }

    static String digest(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    /** Record exactly the identity-bearing surfaces available to a normal receiver.
     * TLS callbacks are logged separately and never joined by timing or by display name. */
    static void observe(String path, Message message) {
        var headers = message.getHeaders().values().stream()
            .map(h -> h.getClass().getName()).sorted().toList();
        System.out.println("OBSERVE " + path + " member=" + message.getSrc().getClass().getName()
            + " headers=" + headers);
    }

    /** The expected fixture leaf is an independent test oracle. Comparing it with
     * the observed TLS peers does not itself create a member-to-leaf association. */
    static void inspectOrigin(Message message, String expectedLeaf) {
        var headers = message.getHeaders().values().stream()
            .map(h -> h.getClass().getSimpleName()).collect(java.util.stream.Collectors.toSet());
        if (!headers.equals(Set.of("TpHeader", "UnicastHeader3"))
                || message.getSrc().getClass() != org.jgroups.util.UUID.class)
            throw new AssertionError("receiver surface changed, inspect manually");
        var peers = new TreeSet<>(tunnelReceiver.verifiedPeers);
        System.out.println("ORIGIN expected=" + expectedLeaf + " observedTLS=" + peers);
        if (peers.isEmpty() || peers.stream().anyMatch(s -> !s.endsWith("/"+BRIDGE)))
            throw new AssertionError("unexpected receiver TLS evidence");
    }

    /** Java destination. Observe routing separately from proof of identity.
     * Markers are test controls, never a proposed discovery wire format. */
    static final class Destination implements Receiver {
        /** Record view changes. Withdraw a departed route even without a clean close. */
        public void viewAccepted(View v) {
            route.updateAndGet(r -> r != null && !v.containsMember(r) ? null : r);
            System.out.println("VIEW " + v);
        }

        /** Check test association and report if a native source carries no certificate. */
        public void receive(Message m) {
            try {
                byte[] bytes = data(m);
                if (bytes[0] == '#') {
                    String label = new String(bytes, StandardCharsets.UTF_8);
                    if (label.equals("#0")) observe("tunnel", m);
                    deliveries.add(label);
                    return;
                }
                if (bytes[0] == '-') {
                    route.updateAndGet(r -> m.getSrc().equals(r) ? null : r);
                    System.out.println("WITHDRAW " + m.getSrc());
                    return;
                }
                Parcel p = Parcel.read(bytes, true);
                if (p.kind().equals("ENDPOINT_ANNOUNCEMENT") && p.source().equals("urn:worker:z")) {
                    observe("native-announcement", m);
                    inspectOrigin(m, "z");
                    boolean seen = tunnelReceiver.verifiedPeers.contains("CN=z/"+WORKER);
                    deliveries.add(seen ? "requires review" : "unbound");
                    return;
                }
                if (p.kind().equals("ENDPOINT_ANNOUNCEMENT")) {
                    observe("bridge-advertisement", m);
                    inspectOrigin(m, m.getSrc().toString());
                    // Observe forwards in a test-only route table. Never promote to trusted admission.
                    if (!p.source().equals(Bridge.ENDPOINT) || !p.topic().equals(Bridge.TOPIC))
                        throw new AssertionError("unexpected announcement");
                    route.set(m.getSrc());
                    System.out.println("ADVERT " + m.getSrc() + " " + p.source());
                } else if (!m.getSrc().equals(route.get()) || !p.source().equals(Bridge.ENDPOINT)) {
                    throw new AssertionError("unassociated");
                }
                byte[] reply = p.reply();
                System.out.println("WIRE " + digest(bytes) + " " + digest(reply));
                peer.send(new BytesMessage(m.getSrc(), reply));
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        }
    }

    /** Sample a direct TCP pair before starting the tunnel group. */
    static void direct() throws Exception {
        var a = open("a", true, new Receiver() {
            /** Capture the real data-plane result. */
            public void receive(Message m) { observe("direct", m); deliveries.add(new String(data(m), StandardCharsets.UTF_8)); }
        });
        var z = open("z", true, new Receiver(){});
        await(() -> a.getView().size() == 2);
        z.send(new BytesMessage(a.getAddress(), "#direct".getBytes(StandardCharsets.UTF_8)));
        if (!"#direct".equals(deliveries.poll(4,TimeUnit.SECONDS))) throw new AssertionError("TCP");
    }

    /** Print only command responses with @ so the Python driver can collect asynchronous evidence. */
    static String command(String line) throws Exception {
        String[] part = line.split(" ");
        int n = part.length == 1 ? 0 : Integer.parseInt(part[1]);
        switch (part[0]) {
            case "direct" -> direct();
            case "mesh" -> {
                peer = open("a", false, new Destination());
                sender = open("z", false, new Receiver(){});
                await(() -> peer.getView().size() == 2);
                System.out.println("MEMBER " + sender.getAddress().getClass().getName()
                    + " certificate=" + (sender.getAddress() instanceof java.security.cert.Certificate));
            }
            case "announce" -> {
                byte[] announcement = java.nio.file.Files.readAllBytes(Identity.DIR.resolve("native.cbor"));
                sender.send(new BytesMessage(peer.getAddress(), announcement));
                return String.valueOf(deliveries.poll(3, TimeUnit.SECONDS));
            }
            case "leave" -> {
                sender.close();
                await(() -> peer.getView().size() == 1);
            }
            case "join" -> {
                sender = open("z", false, new Receiver(){});
                await(() -> peer.getView().size() == 2);
            }
            case "links" -> {
                for (var ch : List.of(peer,sender)) {
                    TUNNEL t = ch.getProtocolStack().findProtocol(TUNNEL.class);
                    await(() -> t.getStubManager().connectedStubs() == n);
                }
                return "links=" + n + " view=" + peer.getView().size();
            }
            case "send" -> {
                long start = System.nanoTime();
                sender.send(new BytesMessage(peer.getAddress(), ("#"+n).getBytes(StandardCharsets.UTF_8))
                    .setFlag(Message.Flag.DONT_BUNDLE));
                return "send_us=" + (System.nanoTime()-start)/1000;
            }
            case "poll" -> { return String.valueOf(deliveries.poll(n, TimeUnit.MILLISECONDS)); }
            case "bridges" -> {
                for (int i=0; i<3; i++) bridges[i] = new Bridge(i);
                await(() -> peer.getView().size() == 5);
            }
            case "up" -> bridges[n].start();
            case "down" -> bridges[n].stop();
            case "withdrawn" -> await(() -> route.get() == null);
            case "binding" -> Bridge.checkPolicy();
            default -> throw new IllegalArgumentException(line);
        }
        return "ok";
    }

    /** Failure is terminal. Close listeners before channels on every path. */
    public static void main(String[] args) throws Exception {
        base = Integer.parseInt(args[0]);
        try (var input = new Scanner(System.in)) {
            System.out.println("@ready");
            while (input.hasNextLine()) {
                String line = input.nextLine();
                if (line.equals("stop")) break;
                System.out.println("@" + command(line));
            }
        } finally {
            for (Bridge bridge : bridges) if (bridge != null) bridge.stop();
            for (var channel : channels.reversed()) channel.close();
        }
    }
}
