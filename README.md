# Cryptography and Network Security Labs

This repository contains a set of practical cryptography exercises and lab implementations in Python and C++. The work covers RSA key generation and benchmarking, AES encryption modes, password-based key derivation, Diffie-Hellman concepts, and a brute-force exercise on a weak cryptographic design.

## Project Structure

- [RSA.py](RSA.py) — A small RSA implementation with key generation, encryption/decryption, multiple-key generation, benchmarking, and SVG plot output.
- [tests/test_rsa_lab.py](tests/test_rsa_lab.py) — Basic regression tests for RSA round-trip encryption and multiple-key generation.
- [aes_encryption_lab/](aes_encryption_lab/) — AES-CBC, AES-GCM, file encryption, PBKDF2, and member-storage labs.
- [key generation algorithm.py](key%20generation%20algorithm.py) — A simple RSA-style prime generation exercise.
- [EulerTotient2.py](EulerTotient2.py) — Prime generation and Euler totient calculations.
- [XORencryption_lab.cpp](XORencryption_lab.cpp) — A minimal single-byte XOR cipher example.
- [cryptographic failure brute force .py](cryptographic%20failure%20brute%20force%20.py) — A brute-force challenge based on a repeating-key XOR cipher.
- [Diffie Hellman Algorithm .cpp](Diffie%20Hellman%20Algorithm%20.cpp) — A simple Diffie-Hellman implementation.

## Setup

Create and activate a virtual environment, then install the required packages:

```bash
python3 -m venv venv
source venv/bin/activate
pip install pycryptodome python-dotenv pytest matplotlib
```

## Running the RSA Lab

Run the RSA demonstration script:

```bash
python3 RSA.py
```

This generates RSA keys, performs a sample encryption/decryption round-trip, creates several key pairs, benchmarks key generation and operations, and saves a chart to [rsa_benchmark.svg](rsa_benchmark.svg).

Run the RSA tests:

```bash
pytest -q tests/test_rsa_lab.py
```

## AES Encryption Lab

The AES labs are organized under [aes_encryption_lab/](aes_encryption_lab/):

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

- [XORencryption_lab.cpp](XORencryption_lab.cpp) demonstrates a simple XOR cipher.
- [cryptographic failure brute force .py](cryptographic%20failure%20brute%20force%20.py) solves a repetitive-key XOR challenge.
- [Diffie Hellman Algorithm .cpp](Diffie%20Hellman%20Algorithm%20.cpp) illustrates a basic Diffie-Hellman key exchange.

