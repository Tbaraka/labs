import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.security.SecureRandom;

/**
 * Alice:
 *  1. Generates a 1024-bit RSA key pair (two 512-bit primes p, q).
 *  2. Sends the public key (n, e) to Bob over a TCP socket (acts as CLIENT).
 *  3. Opens a ServerSocket to wait for the ciphertext from Bob (acts as SERVER).
 *  4. Decrypts the ciphertext with the private key d and prints the plaintext.
 *
 * Run order for the demo:
 *   1) Start Bob.java first      (it opens its server socket and waits for the public key)usig java Bob 
 *   2) Start Alice.java second   (it generates keys, sends them to Bob, then waits for the ciphertext)using java Alice 
 *   3) In Bob's console, type the message to encrypt and press Enter
 */
public class Alice {

    // Port Bob listens on to RECEIVE the public key from Alice
    private static final int BOB_PORT = 6000;
    // Port Alice listens on to RECEIVE the ciphertext from Bob
    private static final int ALICE_PORT = 6001;

    private static final int BIT_LENGTH = 512;      // p and q are 512 bits each -> n is ~1024 bits
    private static final double CERTAINTY = 1 - 1.0 / Math.pow(2, 50); // prime certainty 1 - 1/2^50

    public static void main(String[] args) throws Exception {

        SecureRandom random = new SecureRandom();

        // ---- Step 1: Generate p and q using SecureRandom, with the required prime certainty ----
        System.out.println("[Alice] Generating primes p and q");
        BigInteger p = generatePrime(BIT_LENGTH, CERTAINTY, random);
        BigInteger q = generatePrime(BIT_LENGTH, CERTAINTY, random);

        // ---- Step 2: Compute n and phi(n) = (p-1)(q-1) ----
        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

        // ---- Step 3: Choose public exponent e, then compute private exponent d ----
        BigInteger e = BigInteger.valueOf(65537); // standard choice (Fermat prime F4)
        while (!phi.gcd(e).equals(BigInteger.ONE)) {
            e = e.add(BigInteger.TWO); // extremely unlikely to trigger with these primes, kept as a safety net
        }
        BigInteger d = e.modInverse(phi);

        System.out.println("[Alice] Key generation complete.");
        System.out.println("[Alice] p = " + p);
        System.out.println("[Alice] q = " + q);
        System.out.println("[Alice] n = " + n);
        System.out.println("[Alice] e (public)  = " + e);
        System.out.println("[Alice] d (private) = " + d);

        // ---- Step 4: Start listening for the ciphertext FIRST, in a background thread,
        //              so the server socket is ready before Bob tries to connect back. ----
        final BigInteger[] receivedCiphertext = new BigInteger[1];
        Thread listener = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(ALICE_PORT)) {
                System.out.println("[Alice] Waiting for Bob to send ciphertext on port " + ALICE_PORT + "...");
                try (Socket bobSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(bobSocket.getInputStream()))) {
                    String cLine = in.readLine();
                    receivedCiphertext[0] = new BigInteger(cLine);
                    System.out.println("[Alice] Received ciphertext C = " + receivedCiphertext[0]);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
        listener.start();

        // ---- Step 5: Connect to Bob as a CLIENT and send the public key (n, e) ----
        System.out.println("[Alice] Connecting to Bob at localhost:" + BOB_PORT + " to send public key...");
        try (Socket socket = new Socket("localhost", BOB_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(n.toString());
            out.println(e.toString());
            System.out.println("[Alice] Public key sent to Bob.");
        }

        // ---- Step 6: Wait for the listener thread to receive the ciphertext, then decrypt ----
        listener.join();

        BigInteger c = receivedCiphertext[0];
        BigInteger m = c.modPow(d, n); // M = C^d mod n

        byte[] messageBytes = m.toByteArray();
        String plaintext = new String(messageBytes);

        System.out.println("[Alice] Decrypted plaintext M = " + m);
        System.out.println("[Alice] Decrypted message (text): " + plaintext);
    }

    private static BigInteger generatePrime(int bitLength, double certainty, SecureRandom random) {
        // BigInteger has no constructor that takes a raw certainty probability directly,
        // so we convert the desired certainty into the "certainty" parameter used by
        // BigInteger(int bitLength, int certainty, Random rnd), which guarantees the
        // probability the number is NOT prime is at most 2^-certainty.
        int certaintyBits = 50; // matches "1 - 1/2^50" from the assignment
        return new BigInteger(bitLength, certaintyBits, random);
    }
}