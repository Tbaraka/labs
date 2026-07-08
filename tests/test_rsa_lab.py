import os
import sys

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from RSA import RSA


def test_rsa_round_trip_and_multiple_keys():
    rsa = RSA(bits=8)
    rsa.generate_keys()
    message = 123
    ciphertext = rsa.encrypt(message)
    assert rsa.decrypt(ciphertext) == message

    pair_count = 3
    pairs = rsa.generate_multiple_key_pairs(pair_count=pair_count)
    assert len(pairs) == pair_count
    for pair in pairs:
        assert pair["public_key"][1] == pair["private_key"][1]
