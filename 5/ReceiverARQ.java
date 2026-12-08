import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ReceiverARQ {
    private static final int PORT = 3333;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("=== Stop-and-Wait ARQ Receiver (Listening on Port " + PORT + ") ===");
            
            try (Socket socket = serverSocket.accept();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                 Scanner inputScanner = new Scanner(System.in)) {

                System.out.println("Peer connected from: " + socket.getRemoteSocketAddress());
                int expectedSequence = 0;

                while (true) {
                    String incomingPacket = reader.readLine();
                    if (incomingPacket == null) {
                        System.out.println("Sender disconnected.");
                        break;
                    }

                    String[] payload = incomingPacket.split(":");
                    if (payload.length == 2 && payload[0].equals("Frame")) {
                        int receivedSequence = Integer.parseInt(payload[1].trim());
                        System.out.println("\n[<-] Packet Arrived: Frame " + receivedSequence);

                        System.out.print("Action [1 = Accept & ACK, 0 = Drop Data]: ");
                        int userAction = inputScanner.nextInt();

                        if (userAction == 0) {
                            System.out.println("[!] Dropping Frame " + receivedSequence + " manually to simulate loss.");
                            continue;
                        }

                        if (userAction == 1) {
                            if (receivedSequence == expectedSequence) {
                                System.out.println("[+] Frame " + receivedSequence + " accepted.");
                                expectedSequence = 1 - expectedSequence;
                            } else {
                                System.out.println("[-] Duplicate Frame " + receivedSequence + " ignored.");
                            }

                            String ackPacket = "ACK:" + expectedSequence;
                            writer.println(ackPacket);
                            System.out.println("[->] Dispatched: " + ackPacket);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Receiver Error: " + e.getMessage());
        }
    }
}