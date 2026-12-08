import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SenderARQ {
    private static final String HOST = "localhost";
    private static final int PORT = 3333;
    private static final int TIMEOUT_MS = 20000; // 20-second timeout

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner inputScanner = new Scanner(System.in)) {

            socket.setSoTimeout(TIMEOUT_MS);
            System.out.println("=== Stop-and-Wait ARQ Sender (Active) ===");

            int frameSequence = 0;

            while (true) {
                System.out.print("\nPress Enter to transmit Frame " + frameSequence + ": ");
                inputScanner.nextLine();

                boolean isAcked = false;

                while (!isAcked) {
                    String framePacket = "Frame:" + frameSequence;
                    writer.println(framePacket);
                    System.out.println("[->] Sent: " + framePacket);

                    try {
                        String response = reader.readLine();
                        if (response == null) {
                            System.out.println("[!] Connection terminated by Receiver.");
                            return;
                        }

                        System.out.println("[<-] Received: " + response);
                        int nextExpectedFrame = 1 - frameSequence;

                        if (response.equals("ACK:" + nextExpectedFrame)) {
                            System.out.println("[+] Transmission successful. Advancing sequence.");
                            frameSequence = nextExpectedFrame;
                            isAcked = true;
                        } else {
                            System.out.println("[-] Unexpected ACK version. Retrying...");
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("[!] Timeout elapsed. Retransmitting Frame " + frameSequence + "...");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Sender Error: " + e.getMessage());
        }
    }
}