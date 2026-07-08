# RSA Laboratory Report

## 1. Objective
The goal of this lab is to implement RSA key generation, encryption, decryption, and benchmark the time cost for different key sizes.

## 2. Code
```python
import random
import time
from math import gcd
from pathlib import Path

from Crypto.Util.number import getPrime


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

    @staticmethod
    def _pow_mod(a: int, d: int, n: int) -> bool:
        result = 1
        base = a % n
        while d > 0:
            if d & 1:
                result = (result * base) % n
            base = (base * base) % n
            d >>= 1
        return result

    @staticmethod
    def is_prime(num: int) -> bool:
        if num < 2:
            return False
        small_primes = (2, 3, 5, 7, 11, 13, 17)
        for prime in small_primes:
            if num % prime == 0:
                return num == prime
        d = num - 1
        s = 0
        while d % 2 == 0:
            s += 1
            d //= 2
        for a in (2, 3, 5, 7, 11, 13, 17):
            if a >= num:
                break
            x = RSA._pow_mod(a, d, num)
            if x == 1 or x == num - 1:
                continue
            for _ in range(s - 1):
                x = RSA._pow_mod(x, 2, num)
                if x == num - 1:
                    break
            else:
                return False
        return True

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
            key_pair = RSA(bits=self.bits)
            key_pair.generate_keys()
            pairs.append(
                {
                    "p": key_pair.p,
                    "q": key_pair.q,
                    "n": key_pair.n,
                    "phi": key_pair.phi,
                    "public_key": key_pair.public_key,
                    "private_key": key_pair.private_key,
                }
            )
        return pairs

    def encrypt(self, message: int) -> int:
        if not (0 <= message < self.n):
            raise ValueError(f"Message must be in range 0 <= M < n ({self.n}).")
        return pow(message, self.e, self.n)

    def decrypt(self, ciphertext: int) -> int:
        return pow(ciphertext, self.d, self.n)

    def benchmark(self, key_sizes: tuple[int, ...] = (1024, 2048, 3072, 4096, 5120)) -> list[dict]:
        results = []
        for bits in key_sizes:
            rsa = RSA(bits=bits)
            start = time.perf_counter()
            rsa.generate_keys()
            key_generation_time = time.perf_counter() - start

            message = 12345 if 12345 < rsa.n else 7
            start = time.perf_counter()
            ciphertext = rsa.encrypt(message)
            encryption_time = time.perf_counter() - start

            start = time.perf_counter()
            rsa.decrypt(ciphertext)
            decryption_time = time.perf_counter() - start

            results.append(
                {
                    "bits": bits,
                    "key_generation_time": key_generation_time,
                    "encryption_time": encryption_time,
                    "decryption_time": decryption_time,
                }
            )
        return results

    def save_benchmark_plot(self, results: list[dict], output_path: str = "rsa_benchmark.svg") -> str:
        width = 1000
        height = 600
        margin_left = 90
        margin_right = 40
        margin_top = 50
        margin_bottom = 90

        max_time = max(
            max(item["key_generation_time"], item["encryption_time"], item["decryption_time"]) for item in results
        )
        if max_time <= 0:
            max_time = 1.0

        def scale_x(index: int) -> float:
            return margin_left + (index / (len(results) - 1)) * (width - margin_left - margin_right) if len(results) > 1 else width / 2

        def scale_y(value: float) -> float:
            return height - margin_bottom - (value / max_time) * (height - margin_top - margin_bottom)

        lines = [
            f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}">',
            '<rect width="100%" height="100%" fill="white"/>',
            f'<text x="{width / 2}" y="28" text-anchor="middle" font-size="20" font-family="Arial">RSA timing benchmark</text>',
            f'<line x1="{margin_left}" y1="{height - margin_bottom}" x2="{width - margin_right}" y2="{height - margin_bottom}" stroke="black"/>',
            f'<line x1="{margin_left}" y1="{margin_top}" x2="{margin_left}" y2="{height - margin_bottom}" stroke="black"/>',
        ]

        series = {
            "key_generation_time": ("blue", "Key generation"),
            "encryption_time": ("green", "Encryption"),
            "decryption_time": ("red", "Decryption"),
        }

        for metric, (color, label) in series.items():
            points = []
            for idx, item in enumerate(results):
                x = scale_x(idx)
                y = scale_y(item[metric])
                points.append(f"{x:.2f},{y:.2f}")
            lines.append(f'<polyline fill="none" stroke="{color}" stroke-width="2" points="{" ".join(points)}"/>')
            lines.append(f'<text x="{width - 160}" y="{margin_top + 20 + list(series).index(metric) * 18}" font-size="12" fill="{color}">{label}</text>')

        for idx, item in enumerate(results):
            x = scale_x(idx)
            lines.append(f'<text x="{x:.2f}" y="{height - 55}" text-anchor="middle" font-size="11">{item["bits"]}</text>')

        output_path = Path(output_path)
        output_path.write_text("\n".join(lines) + "\n</svg>\n", encoding="utf-8")
        return str(output_path)

    def write_lab_report(self, results: list[dict], output_path: str, sample_output: str) -> str:
        report = []
        report.append("# RSA Laboratory Report")
        report.append("")
        report.append("## 1. Objective")
        report.append("The goal of this lab is to implement RSA key generation, encryption, decryption, and benchmark the time cost for different key sizes.")
        report.append("")
        report.append("## 2. Code")
        report.append("```python")
        report.append(Path(__file__).read_text(encoding="utf-8"))
        report.append("```")
        report.append("")
        report.append("## 3. Sample Output")
        report.append("```text")
        report.append(sample_output)
        report.append("```")
        report.append("")
        report.append("## 4. Explanation")
        report.append("- RSA uses two large primes p and q to compute n and phi(n).")
        report.append("- The public exponent e is chosen so that gcd(e, phi(n)) = 1.")
        report.append("- The private exponent d is calculated as the modular inverse of e modulo phi(n).")
        report.append("- Encryption uses C = M^e mod n, while decryption uses M = C^d mod n.")
        report.append("- The benchmark shows that larger key sizes take longer for key generation, encryption, and decryption.")
        report.append("")
        report.append("## 5. Benchmark Summary")
        for item in results:
            report.append(
                f"- {item['bits']} bits: key generation {item['key_generation_time']:.6f}s, encryption {item['encryption_time']:.6f}s, decryption {item['decryption_time']:.6f}s"
            )
        report.append("")
        output_path = Path(output_path)
        output_path.write_text("\n".join(report), encoding="utf-8")
        return str(output_path)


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

    report_path = rsa.write_lab_report(benchmark_results, output_path="RSA_lab_report.md", sample_output=sample_output_text)
    print(f"report saved to {report_path}")


if __name__ == "__main__":
    main()

```