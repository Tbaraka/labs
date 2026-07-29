import java.io.*;
import java.math.BigInteger;
import java.net.*;

/**
 * Bob:
 *  1. Opens a ServerSocket and waits for Alice to send the public key (n, e). (acts as SERVER)
 *  2. Prompts the user for a plaintext message.
 *  3. Encrypts the message with the public key using BigInteger.modPow.
 *  4. Connects to Alice's server socket and sends the ciphertext. (acts as CLIENT)
 *
 * Run Bob.java BEFORE Alice.java so its server socket is ready to accept the public key.
 */
public class Bob {

    // Port Bob listens on to RECEIVE the public key from Alice
    private static final int BOB_PORT =6000;
    // Port Alice listens on to RECEIVE the ciphertext from Bob
    private static final int ALICE_PORT = 6001;

    public static void main(String[] args) throws Exception {

        BigInteger n, e;

        // ---- Step 1: Wait for Alice to connect and send the public key ----
        try (ServerSocket serverSocket = new ServerSocket(BOB_PORT)) {
            System.out.println("[Bob] Waiting for Alice's public key on port " + BOB_PORT + "...");
            try (Socket aliceSocket = serverSocket.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(aliceSocket.getInputStream()))) {
                n = new BigInteger(in.readLine());
                e = new BigInteger(in.readLine());
            }
        }

        System.out.println("[Bob] Received public key from Alice:");
        System.out.println("[Bob] n = " + n);
        System.out.println("[Bob] e = " + e);

        // ---- Step 2: Ask the user for the plaintext message ----
        BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("[Bob] Enter the message to send to Alice: ");
        String message = userInput.readLine();

        // ---- Step 3: Encrypt: C = M^e mod n ----
        BigInteger m = new BigInteger(message.getBytes());
        BigInteger c = m.modPow(e, n);

        System.out.println("[Bob] Plaintext as BigInteger M = " + m);
        System.out.println("[Bob] Ciphertext C = " + c);

        // ---- Step 4: Connect to Alice and send the ciphertext ----
        System.out.println("[Bob] Connecting to Alice at localhost:" + ALICE_PORT + " to send ciphertext...");
        try (Socket socket = new Socket("localhost", ALICE_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(c.toString());
            System.out.println("[Bob] Ciphertext sent to Alice.");
        }
    }
}