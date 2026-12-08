import java.io.*;
import java.net.*;
import java.util.Random;

public class ReceiverGoBN {
    private static final int LISTEN_PORT = 3333;
    private static final int DROP_PROBABILITY_PERCENT = 30; // 30% simulated packet loss

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(LISTEN_PORT)) {
            System.out.println("=== Go-Back-N Receiver Active (Listening on Port " + LISTEN_PORT + ") ===");
            
            try (Socket connectionSocket = serverSocket.accept();
                 DataInputStream dataInStream = new DataInputStream(connectionSocket.getInputStream());
                 DataOutputStream dataOutStream = new DataOutputStream(connectionSocket.getOutputStream())) {

                System.out.println("Sender peer connected successfully from: " + connectionSocket.getRemoteSocketAddress());

                int expectedFrameIndex = 0;
                Random randomGenerator = new Random();

                while (true) {
                    try {
                        String incomingPayload = dataInStream.readUTF();
                        String[] frameComponents = incomingPayload.split(":");

                        if (frameComponents.length == 3 && frameComponents[0].equals("Frame")) {
                            int absoluteFrameNo = Integer.parseInt(frameComponents[1].trim());
                            int sequenceNo = Integer.parseInt(frameComponents[2].trim());

                            System.out.println("\n[<-] Arrived: Frame " + absoluteFrameNo + " (SeqNo: " + sequenceNo + ")");

                            // Simulate 30% Packet Loss
                            if (randomGenerator.nextInt(100) < DROP_PROBABILITY_PERCENT) {
                                System.out.println("[!] Simulated Packet Loss for Frame " + absoluteFrameNo + " (SeqNo: " + sequenceNo + ")");
                                continue;
                            }

                            // In-Order Frame Verification
                            if (absoluteFrameNo == expectedFrameIndex) {
                                String responseAck = "ACK:" + expectedFrameIndex + ":" + sequenceNo;
                                dataOutStream.writeUTF(responseAck);
                                System.out.println("[->] Dispatched " + responseAck);
                                expectedFrameIndex++;
                            } else {
                                System.out.println("[-] Out-of-Order Frame Received! Discarding payload.");
                                if (expectedFrameIndex > 0) {
                                    int lastAcknowledgedFrame = expectedFrameIndex - 1;
                                    String cumulativeAck = "ACK:" + lastAcknowledgedFrame + ":CUMULATIVE";
                                    dataOutStream.writeUTF(cumulativeAck);
                                    System.out.println("[->] Resent Cumulative " + cumulativeAck);
                                }
                            }
                        }
                    } catch (EOFException e) {
                        System.out.println("\n[+] Sender terminated stream. Closing receiver session.");
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Receiver Execution Error: " + e.getMessage());
        }
    }
}