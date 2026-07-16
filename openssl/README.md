# Generating a Self-Signed X.509 Certificate

Tool used: [OpenSSL Online Terminal](https://openssl.tplant.com.au/)

## Organization details used

| Field | Value |
|---|---|
| Organization Name | Ubuntu.co.ke |
| Country (C) | KE |
| State/Province (ST) | Nairobi County |
| Locality (L) | Nairobi |
| Organizational Unit (OU) | IT Department |
| Common Name (CN) | ubuntu.co.ke |
| Email Address | admin@ubuntu.co.ke |

## Task 1 — Private key

```
openssl genrsa -out ubuntu.co.ke.key 2048
```

![Task 1](screenshots/task1-keygen.png)

Generates a 2048-bit RSA key pair. **Not committed to this repo** — see note below.

## Task 2 — Certificate Signing Request

```
openssl req -new -key ubuntu.co.ke.key -out ubuntu.co.ke.csr
```

![Task 2](screenshots/task2-csr.png)

Answered the interactive prompts with the org details above, left challenge password
and optional company name blank.

## Task 3 — Extensions file (`v3.ext`)

> **Fix applied:** the handout's version of this file has `subjectAltName=@alt_names[alt_names]`
> on one line, which is not valid OpenSSL config syntax and makes Task 4 fail with a
> generic `x509: Use -help for summary.` error. The `@alt_names` reference and the
> `[alt_names]` section header need to be on separate lines:

```
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage=digitalSignature,keyEncipherment
extendedKeyUsage=serverAuth
subjectAltName=@alt_names

[alt_names]
DNS.1=ubuntu.co.ke
DNS.2=www.ubuntu.co.ke
```

![Task 3](screenshots/task3-v3ext-config.png)

> Also note: on the OpenSSL Online Terminal, multi-line commands with trailing `\`
> continuations don't always parse correctly — run commands as a single line there.

## Task 4 — Self-signed certificate

```
openssl x509 -req -in ubuntu.co.ke.csr -signkey ubuntu.co.ke.key -out ubuntu.co.ke.crt -days 365 -sha256 -extfile v3.ext
```

![Task 4](screenshots/task4-cert-generation.png)

Output:
```
Certificate request self-signature ok
subject=C = KE, ST = Nairobi County, L = Nairobi, O = Ubuntu.co.ke, OU = IT Department, CN = ubuntu.co.ke, emailAddress = admin@ubuntu.co.ke
```

## Task 5 — Viewing the certificate

```
openssl x509 -in ubuntu.co.ke.crt -text -noout
```

![Task 5](screenshots/task5-view-certificate.png)

| Field | Value |
|---|---|
| Certificate Version | 3 (0x2) |
| Signature Algorithm | sha256WithRSAEncryption |
| Issuer | C=KE, ST=Nairobi County, L=Nairobi, O=Ubuntu.co.ke, OU=IT Department, CN=ubuntu.co.ke |
| Subject | identical to Issuer (this is what makes it self-signed) |
| Validity | 365 days from issue |
| Public Key Size | 2048 bit RSA |
| SANs | DNS:ubuntu.co.ke, DNS:www.ubuntu.co.ke |

## Task 6 — Verification

```
openssl verify -CAfile ubuntu.co.ke.crt ubuntu.co.ke.crt
```

![Task 6](screenshots/task6-verify.png)

**Caveat worth noting:** this only proves the certificate's signature is internally
consistent with its own key. It does **not** mean a browser or OS would trust it — no
real CA vouched for `ubuntu.co.ke`. Trust and self-consistency are different things.

## Reflection questions

1. **Purpose of a private key** — the secret half of the RSA key pair; used to sign the
   CSR and to decrypt/sign traffic tied to the matching public key. Never leaves the
   server, never goes in a public repo.
2. **What a CSR contains** — the public key plus identity fields (C, ST, L, O, OU, CN,
   email), signed with the private key to prove the requester holds it. No private key
   inside it.
3. **Self-signed vs CA-signed** — self-signed: Issuer = Subject, the entity vouches for
   itself. CA-signed: a trusted third party verifies identity and signs with its own key.
   Browsers trust CA-signed certs by default; self-signed ones warn.
4. **Why SANs matter** — modern TLS validation checks SAN against the hostname being
   connected to, not CN. Every valid hostname needs its own SAN entry.
5. **Why CN alone isn't enough** — deprecated for hostname matching since Chrome 58
   (2017) and other major browsers followed; SAN is now required regardless of CN.
6. **Purpose of SHA-256** — produces the digest that gets signed, ensuring integrity;
   any change to the cert content invalidates the signature.
7. **Issuer vs Subject in a self-signed cert** — Subject is who the cert identifies;
   Issuer is who signed it. Identical here because there's no separate CA.
8. **If the private key were lost or compromised** — anyone holding it could impersonate
   the server until the cert is revoked/reissued. Self-signed certs have no CRL/OCSP
   infrastructure, so a new cert would need to be manually redistributed.

## Files in this directory

- `v3.ext` — corrected extensions config
- `ubuntu.co.ke.csr` — certificate signing request
- `ubuntu.co.ke.crt` — resulting self-signed certificate
- `ubuntu.co.ke.key` — **intentionally not committed** (see `.gitignore`)
- `screenshots/` — terminal evidence for each task