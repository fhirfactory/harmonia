import java.nio.file.*;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import javax.net.ssl.*;
import org.jgroups.util.TLS;
import org.jgroups.util.TLSClientAuth;

/** AD-03/05 fixture. Delegate chain checking to JSSE before applying role policy.
 * The trust callback sees a TLS peer, with no JGroups member or Endpoint Topic. */
final class Identity implements X509TrustManager {
    static final Path DIR = Path.of(System.getenv("WORK"));
    final String local;
    final Set<String> verifiedPeers = java.util.concurrent.ConcurrentHashMap.newKeySet();
    final Set<String> accepted;
    final X509TrustManager trust;
    final SSLContext context;

    Identity(String name, String... roles) throws Exception {
        local = name;
        accepted = Set.of(roles);
        char[] password = Files.readString(DIR.resolve("pass")).toCharArray();
        var keys = KeyStore.getInstance(DIR.resolve(name + ".p12").toFile(), password);
        ((X509Certificate) keys.getCertificate(name)).checkValidity();
        var km = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        km.init(keys, password);
        var roots = KeyStore.getInstance("PKCS12");
        roots.load(null, null);
        try (var in = Files.newInputStream(DIR.resolve("ca.pem"))) {
            roots.setCertificateEntry("issuer", CertificateFactory.getInstance("X.509").generateCertificate(in));
        }
        var tm = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tm.init(roots);
        trust = (X509TrustManager) tm.getTrustManagers()[0];
        context = SSLContext.getInstance("TLS");
        context.init(km.getKeyManagers(), new TrustManager[]{this}, null);
    }

    /** Reject missing and ambiguous URI identities. IP SAN is separate. */
    static String role(X509Certificate cert) throws CertificateException {
        var names = cert.getSubjectAlternativeNames();
        if (names == null) throw new CertificateException("no SAN");
        var uris = names.stream().filter(n -> n.get(0).equals(6)).toList();
        if (uris.size() != 1) throw new CertificateException("expected one URI");
        return (String) uris.getFirst().get(1);
    }

    private void validate(X509Certificate cert, String direction) throws CertificateException {
        String uri = role(cert);
        if (!accepted.contains(uri)) throw new CertificateException("role denied");
        verifiedPeers.add(cert.getSubjectX500Principal().getName() + "/" + uri);
        System.out.println("TLS " + local + " verified " + direction + " " + uri);
    }

    /** Apply local trust and URI policy to inbound clients. */
    public void checkClientTrusted(X509Certificate[] chain, String type) throws CertificateException {
        trust.checkClientTrusted(chain, type);
        validate(chain[0], "client");
    }

    /** Apply local trust and URI policy to outbound servers. */
    public void checkServerTrusted(X509Certificate[] chain, String type) throws CertificateException {
        trust.checkServerTrusted(chain, type);
        validate(chain[0], "server");
    }

    /** Advertise only the generated trust anchor. */
    public X509Certificate[] getAcceptedIssuers() { return trust.getAcceptedIssuers(); }

    TLS tls() {
        return new TLS().enabled(true).setClientAuth(TLSClientAuth.NEED).setSSLContext(context);
    }
}
