# Cryptography and Network Security Labs

A set of small, self-contained cryptography exercises in Python and C++, covering RSA key generation and benchmarking, AES encryption modes, password-based key derivation, Diffie-Hellman, insecure deserialization, and a couple of classic cipher-breaking challenges.

> Note: some filenames below contain spaces and are wrapped in backticks / URL-encoded in links so the commands are copy-pasteable. A cleanup pass to remove the trailing spaces in filenames like `Diffie Hellman Algorithm .cpp` is planned.

## Project Structure

### RSA
- [`RSA.py`](RSA.py) — RSA implementation with key generation, encryption/decryption, multiple-key generation, benchmarking across key sizes, and SVG plot output.
- [`RSA_lab_report.md`](RSA_lab_report.md) — Write-up of the RSA lab: objective, code, and benchmarking results.
- [`Key Generation Algorithm .pdf`](<Key Generation Algorithm .pdf>) — Supporting notes on the key generation algorithm.
- [`key generation algorithm.py`](<key generation algorithm.py>) — Standalone prime-picking exercise (trial-division primality test, pick two distinct primes in a range) — a simplified precursor to the RSA lab.
- [`EulerTotient2.py`](EulerTotient2.py) — Prime generation and Euler totient calculations.
- [`tests/test_rsa_lab.py`](tests/test_rsa_lab.py) — Regression tests for RSA round-trip encryption and multiple-key generation.

### AES
- [`aes_encryption_lab/`](aes_encryption_lab/) — AES-CBC, AES-GCM, file encryption, PBKDF2, and encrypted member-record storage labs (see below).
- [`EncryptionKeys.py`](EncryptionKeys.py) — Minimal script confirming `pycryptodome` is installed; not a lab on its own, kept as a setup sanity check.

### Diffie-Hellman
- [`Diffie Hellman Algorithm .cpp`](<Diffie Hellman Algorithm .cpp>) — Diffie-Hellman key exchange implementation.

### Classic ciphers / cipher-breaking
- [`XORencryption_lab.cpp`](XORencryption_lab.cpp) — Minimal single-byte XOR cipher.
- [`cryptographic failure brute force .py`](<cryptographic failure brute force .py>) — Brute-forces a repeating-key XOR cipher by recovering an unknown key character, demonstrating why short/predictable keys fail.

### Insecure deserialization
- [`flag.py`](flag.py) — Demonstrates a Python `pickle` deserialization exploit: a crafted object's `__reduce__` executes arbitrary code (`eval`) on unpickling. Illustrates why `pickle.loads` should never be run on untrusted input, independent of the encryption topics above.

## Setup

Create and activate a virtual environment, then install the required packages:

```bash
python3 -m venv venv
source venv/bin/activate
pip install pycryptodome python-dotenv pytest matplotlib
```

`venv/` is git-ignored and should never be committed — see [Repo hygiene](#repo-hygiene) below.

## Running the RSA Lab

```bash
python3 RSA.py
```

This generates RSA keys, performs a sample encryption/decryption round-trip, creates several key pairs, benchmarks key generation and operations across key sizes, and saves a chart to `rsa_benchmark.svg`.

Run the RSA tests:

```bash
pytest -q tests/test_rsa_lab.py
```

## AES Encryption Lab

The AES labs are organized under [`aes_encryption_lab/`](aes_encryption_lab/):

- Lab 3.1: AES-CBC with PKCS7 padding
- Lab 3.2: AES-GCM authenticated encryption
- Lab 3.3: File encryption/decryption with AES-GCM
- Lab 3.4: PBKDF2-based key derivation
- Lab 3.5: Encrypted member record storage

Run the AES test suite:

```bash
cd aes_encryption_lab
pytest
```

For Lab 3.5, set a passphrase before running the module directly:

```bash
export MEMBER_PASSPHRASE="your-test-passphrase"
python -m src.lab3_5_member_storage
```

## Other Exercises

- **XOR cipher** — [`XORencryption_lab.cpp`](XORencryption_lab.cpp) demonstrates single-byte XOR encryption.
- **XOR brute force** — [`cryptographic failure brute force .py`](<cryptographic failure brute force .py>) recovers a weak repeating-key XOR key by brute-forcing the unknown character.
- **Diffie-Hellman** — [`Diffie Hellman Algorithm .cpp`](<Diffie Hellman Algorithm .cpp>) illustrates a basic key exchange.
- **Insecure deserialization** — [`flag.py`](flag.py) shows how `pickle` can be abused for code execution.

## Repo hygiene

A few housekeeping items worth knowing if you're browsing or cloning this repo:

- There is currently no root-level `.gitignore` (only `aes_encryption_lab/` has one). As a result, a `venv/` directory and two compiled binaries (`dh`, `program`, built from the C++ files) have ended up committed at the repo root, along with a `.dSYM` debug-symbols folder. These are build artifacts, not source — they'll be removed and root `.gitignore` rules added to prevent recurrence.
- Filenames containing trailing spaces (e.g. `Diffie Hellman Algorithm .cpp`) will be cleaned up in a follow-up commit.
