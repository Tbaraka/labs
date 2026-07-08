import random
import time
from math import gcd
from pathlib import Path

from Crypto.Util.number import getPrime
import matplotlib.pyplot as plt


class RSA:
    def __init__(self, bits: int = 1024):
        if bits < 8:
            raise ValueError("bits must be at least 8")
        self.bits = bits
        self.p = None
        self.q = None
        self.n = None
        self.phi = None
        self.e = None
        self.d = None
        self.public_key = None
        self.private_key = None


    def random_prime(self) -> int:
        return getPrime(self.bits)

    def generate_keys(self) -> None:
        self.p = self.random_prime()
        self.q = self.random_prime()
        while self.q == self.p:
            self.q = self.random_prime()

        self.n = self.p * self.q
        self.phi = (self.p - 1) * (self.q - 1)

        common_choices = [65537, 257, 17, 5, 3]
        self.e = None
        for candidate in common_choices:
            if 1 < candidate < self.phi and gcd(candidate, self.phi) == 1:
                self.e = candidate
                break

        if self.e is None:
            self.e = random.randint(2, self.phi - 1)
            while gcd(self.e, self.phi) != 1:
                self.e = random.randint(2, self.phi - 1)

        self.d = pow(self.e, -1, self.phi)
        self.public_key = (self.e, self.n)
        self.private_key = (self.d, self.n)

    def generate_multiple_key_pairs(self, pair_count: int = 3) -> list[dict]:
        pairs = []
        for _ in range(pair_count):
            kp = RSA(bits=self.bits)
            kp.generate_keys()
            pairs.append({
                "p": kp.p,
                "q": kp.q,
                "n": kp.n,
                "phi": kp.phi,
                "public_key": kp.public_key,
                "private_key": kp.private_key,
            })
        return pairs

    def encrypt(self, message: int) -> int:
        if not (0 <= message < self.n):
            raise ValueError(f"Message must be in range 0 <= M < n ({self.n}).")
        return pow(message, self.e, self.n)

    def decrypt(self, ciphertext: int) -> int:
        return pow(ciphertext, self.d, self.n)

    def benchmark(self, key_sizes: tuple[int, ...] = (1024, 2048, 3072)) -> list[dict]:
        results = []
        for bits in key_sizes:
            rsa = RSA(bits=bits)
            t0 = time.perf_counter()
            rsa.generate_keys()
            kg = time.perf_counter() - t0

            m = 123 if 123 < rsa.n else 7
            t0 = time.perf_counter()
            c = rsa.encrypt(m)
            enc = time.perf_counter() - t0

            t0 = time.perf_counter()
            rsa.decrypt(c)
            dec = time.perf_counter() - t0

            results.append({"bits": bits, "key_generation_time": kg, "encryption_time": enc, "decryption_time": dec})
        return results

    def save_benchmark_plot(self, results: list[dict], output_path: str = "rsa_benchmark.svg") -> str:
        # Extract data from results
        bits = [r['bits'] for r in results]
        key_gen_times = [r['key_generation_time'] for r in results]
        enc_times = [r['encryption_time'] for r in results]
        dec_times = [r['decryption_time'] for r in results]
        
        # Create figure with subplots
        fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5))
        
        # Plot 1: Key Generation vs Encryption vs Decryption Times
        ax1.plot(bits, key_gen_times, marker='o', label='Key Generation', linewidth=2, markersize=8)
        ax1.plot(bits, enc_times, marker='s', label='Encryption', linewidth=2, markersize=8)
        ax1.plot(bits, dec_times, marker='^', label='Decryption', linewidth=2, markersize=8)
        ax1.set_xlabel('RSA Key Size (bits)', fontsize=12, fontweight='bold')
        ax1.set_ylabel('Time (seconds)', fontsize=12, fontweight='bold')
        ax1.set_title('RSA Operation Timing Benchmark', fontsize=13, fontweight='bold')
        ax1.legend(fontsize=10, loc='best')
        ax1.grid(True, alpha=0.3)
        ax1.set_yscale('log')
        
        # Plot 2: Key Generation Time (separate scale)
        colors = ['#1f77b4', '#ff7f0e', '#2ca02c']
        bars = ax2.bar(range(len(bits)), key_gen_times, color=colors, alpha=0.7)
        ax2.set_xlabel('RSA Key Size (bits)', fontsize=12, fontweight='bold')
        ax2.set_ylabel('Time (seconds)', fontsize=12, fontweight='bold')
        ax2.set_title('Key Generation Time by Key Size', fontsize=13, fontweight='bold')
        ax2.set_xticks(range(len(bits)))
        ax2.set_xticklabels([str(b) for b in bits])
        ax2.grid(True, alpha=0.3, axis='y')
        
        # Add value labels on bars
        for bar in bars:
            height = bar.get_height()
            ax2.text(bar.get_x() + bar.get_width()/2., height,
                    f'{height:.2f}s',
                    ha='center', va='bottom', fontsize=10, fontweight='bold')
        
        plt.tight_layout()
        
        # Save as SVG
        out = Path(output_path)
        plt.savefig(out, format='svg', dpi=100)
        plt.close()
        
        return str(out)


def main() -> None:
    rsa = RSA(bits=1024)
    rsa.generate_keys()

    message = 123
    ciphertext = rsa.encrypt(message)
    recovered = rsa.decrypt(ciphertext)

    pairs = rsa.generate_multiple_key_pairs(pair_count=3)
    benchmark_results = rsa.benchmark()
    plot_path = rsa.save_benchmark_plot(benchmark_results, output_path="rsa_benchmark.svg")

    sample_output = []
    sample_output.append(f"p = {rsa.p}")
    sample_output.append(f"q = {rsa.q}")
    sample_output.append(f"n = {rsa.n}")
    sample_output.append(f"e = {rsa.e}")
    sample_output.append(f"d = {rsa.d}")
    sample_output.append(f"message = {message}")
    sample_output.append(f"ciphertext = {ciphertext}")
    sample_output.append(f"decrypted = {recovered}")
    sample_output.append(f"multiple key pairs generated = {len(pairs)}")
    sample_output.append(f"benchmark plot saved to {plot_path}")
    sample_output_text = "\n".join(sample_output)
    print(sample_output_text)

    # report generation removed per request


if __name__ == "__main__":
    main()
