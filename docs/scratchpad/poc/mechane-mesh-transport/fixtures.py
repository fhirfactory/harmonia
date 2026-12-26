"""Generate fresh PKCS12 and PEM credentials only in the run directory."""
from datetime import datetime, timedelta, timezone
from pathlib import Path
import ipaddress
import os
from cryptography import x509
from cryptography.hazmat.primitives import hashes, serialization as ser
from cryptography.hazmat.primitives.asymmetric import ec
from cryptography.hazmat.primitives.serialization import pkcs12

root = Path(os.environ["WORK"])
password = os.urandom(16).hex().encode()
(root / "pass").write_bytes(password)
now = datetime.now(timezone.utc)


def issue(name, role=None, issuer=None, expired=False):
    """Fixture URI names are illustrative. Only the CA can sign other leaves."""
    key = ec.generate_private_key(ec.SECP256R1())
    subject = x509.Name([x509.NameAttribute(x509.NameOID.COMMON_NAME, name)])
    parent, signer = issuer if issuer else (None, key)
    builder = (x509.CertificateBuilder().subject_name(subject)
               .issuer_name(parent.subject if parent else subject)
               .serial_number(x509.random_serial_number()).public_key(key.public_key())
               .not_valid_before(now - timedelta(days=2))
               .not_valid_after(now + timedelta(days=-1 if expired else 2))
               .add_extension(x509.BasicConstraints(ca=not issuer, path_length=None), True))
    if role:
        names = [x509.UniformResourceIdentifier("urn:plant:" + role),
                 x509.IPAddress(ipaddress.ip_address("127.0.0.1"))]
        builder = builder.add_extension(x509.SubjectAlternativeName(names), False)
    cert = builder.sign(signer, hashes.SHA256())
    (root / (name + ".pem")).write_bytes(cert.public_bytes(ser.Encoding.PEM))
    if issuer:
        (root / (name + ".key")).write_bytes(key.private_bytes(
            ser.Encoding.PEM, ser.PrivateFormat.PKCS8, ser.NoEncryption()))
        (root / (name + ".p12")).write_bytes(pkcs12.serialize_key_and_certificates(
            name.encode(), key, cert, [parent], ser.BestAvailableEncryption(password)))
    return cert, key


ca = issue("ca")
other = issue("other")
for role, names in {"bridge": ["b0", "b1", "b2"], "worker": ["a", "z"],
                    "python": ["py", "replica"], "other": ["wrong"]}.items():
    keys = [issue(name, role, ca)[1].public_key().public_numbers().x for name in names]
    assert len(set(keys)) == len(keys)
issue("expired", "python", ca, True)
issue("outside", "python", other)
print("PASS independent keys and shared roles")
