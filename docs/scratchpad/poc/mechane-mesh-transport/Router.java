import org.jgroups.Address;
import org.jgroups.stack.GossipRouter;
import java.util.concurrent.atomic.LongAdder;

/** One loopback GossipRouter process. Count traffic without changing selection or forwarding. */
final class Router extends GossipRouter {
    final LongAdder frames = new LongAdder();

    Router(int index, int port) throws Exception {
        super("127.0.0.1", port);
        useNio(false).jmx(false).emitSuspectEvents(false)
            .tls(new Identity("b" + index, "urn:plant:worker", "urn:plant:bridge").tls());
        init();
        diag.setEnabled(false);
    }

    /** Count blocking TCP forwarding calls, including JGroups control messages. */
    @Override protected void route(String group, Address dest, byte[] data, int offset, int length) {
        frames.increment();
        super.route(group, dest, data, offset, length);
    }

    /** Standard input belongs to the test driver. EOF or stop releases this router. */
    public static void main(String[] args) throws Exception {
        var router = new Router(Integer.parseInt(args[0]), Integer.parseInt(args[1]));
        router.start();
        try (var input = new java.util.Scanner(System.in)) {
            System.out.println("@ready");
            while (input.hasNextLine() && !input.nextLine().equals("stop"))
                System.out.println("@" + router.numRegisteredClients() + " " + router.frames.sum());
        } finally {
            router.stop();
        }
    }
}
