import io.undertow.*;
import io.undertow.websockets.core.*;
import org.jgroups.*;
import org.xnio.*;
import java.nio.ByteBuffer;
import java.security.cert.X509Certificate;
import java.util.concurrent.atomic.AtomicReference;

/** One permitted Python endpoint per listener. This fixture has no distributed
 * claim arbitration. Bridge instances each reuse their router's plant key. */
final class Bridge implements Receiver {
    static final String ENDPOINT = permittedEndpoint();

    /** Load the fixture permission independently of the WebSocket announcement. */
    private static String permittedEndpoint() {
        try {
            return java.nio.file.Files.readString(Identity.DIR.resolve("permitted"));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("no endpoint policy", e);
        }
    }
    static final String TOPIC = "urn:concept:mesh:role:python";
    final int index;
    final JChannel channel;
    final AtomicReference<WebSocketChannel> owner = new AtomicReference<>();
    Undertow server;

    Bridge(int index) throws Exception {
        this.index = index;
        channel = Lab.open("b"+index, false, this);
    }

    /** The handshake supplies the authenticated role. Only the test deployment's
     * declared plant, concept, endpoint role and instance combination is permitted. */
    static boolean allowed(String role, String topic, String source, boolean vacant) {
        return vacant && "urn:plant:python".equals(role) && TOPIC.equals(topic) && ENDPOINT.equals(source);
    }

    /** Require the socket association as well as the expected origin. */
    static boolean origin(boolean sameConnection, String source) {
        return sameConnection && ENDPOINT.equals(source);
    }

    /** Validate conflicting inputs locally without relying on HTTP header identity. */
    static void checkPolicy() {
        if (!origin(true, ENDPOINT) || origin(false, ENDPOINT) || origin(true, "urn:other")
            || !allowed("urn:plant:python", TOPIC, ENDPOINT, true)
            || allowed("urn:plant:other", TOPIC, ENDPOINT, true)
            || allowed("urn:plant:python", "urn:other", ENDPOINT, true)
            || allowed("urn:plant:python", TOPIC, "urn:other", true)
            || allowed("urn:plant:python", TOPIC, ENDPOINT, false))
            throw new AssertionError("policy");
    }

    /** Undertow terminates TLS locally, without an Elytron security domain. */
    void start() throws Exception {
        var identity = new Identity("b"+index, "urn:plant:python");
        server = Undertow.builder().setIoThreads(1).setWorkerThreads(3)
            .addHttpsListener(Lab.base+5+index, Lab.HOST, identity.context)
            .setSocketOption(Options.SSL_CLIENT_AUTH_MODE, SslClientAuthMode.REQUIRED)
            .setHandler(exchange -> {
                var session = exchange.getConnection().getSslSession();
                String role = Identity.role((X509Certificate) session.getPeerCertificates()[0]);
                Handlers.websocket((request, socket) -> attach(socket,role)).handleRequest(exchange);
            }).build();
        server.start();
    }

    /** Only the same live socket may send after announcing. Close on invalid input. */
    void attach(WebSocketChannel socket, String role) {
        socket.addCloseTask(this::withdraw);
        socket.getReceiveSetter().set(new AbstractReceiveListener() {
            /** Cap buffering for this fixture. */
            protected long getMaxBinaryBufferSize() { return 65536; }

            /** Copy exactly one reassembled binary message before releasing pooled buffers. */
            protected void onFullBinaryMessage(WebSocketChannel ws, BufferedBinaryMessage msg) {
                try (var pooled = msg.getData()) {
                    ByteBuffer buf = WebSockets.mergeBuffers(pooled.getResource());
                    byte[] bytes = new byte[buf.remaining()];
                    buf.get(bytes);
                    Parcel p = Parcel.read(bytes, false);
                    boolean admitted = switch (p.kind()) {
                        case "ENDPOINT_ANNOUNCEMENT" -> allowed(role,p.topic(),p.source(),owner.get()==null)
                            && owner.compareAndSet(null, ws);
                        case "MESSAGE" -> origin(owner.get()==ws,p.source());
                        default -> false;
                    };
                    if (!admitted || !"urn:java".equals(p.target())) throw new IllegalArgumentException();
                    channel.send(new BytesMessage(Lab.peer.getAddress(), bytes));
                } catch (Exception invalid) {
                    System.out.println("REJECT invalid envelope or association");
                    IoUtils.safeClose(ws);
                }
            }
        });
        socket.resumeReceives();
    }

    /** A stale close must not withdraw another local session. */
    void withdraw(WebSocketChannel ws) {
        if (owner.compareAndSet(ws,null)) {
            try {
                channel.send(new BytesMessage(Lab.peer.getAddress(),new byte[]{'-'}));
            } catch (Exception e) {
                System.out.println("withdraw unavailable");
            }
        }
    }

    /** Return opaque peer responses over the current WebSocket. */
    public void receive(Message m) {
        var socket = owner.get();
        if (socket != null && m.getSrc().equals(Lab.peer.getAddress()))
            WebSockets.sendBinary(ByteBuffer.wrap(Lab.data(m)),socket,null);
    }

    void stop() {
        if (server == null) return;
        var socket = owner.get();
        if (socket != null) IoUtils.safeClose(socket);
        server.stop();
        server = null;
    }
}
