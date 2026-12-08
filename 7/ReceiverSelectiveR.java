import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;

public class ReceiverSelectiveR {
    private static final int LISTEN_PORT = 3333;
    private static final int BUFFER_CAPACITY = 1000;
    private static final int PACKET_BUFFER_SIZE = 1024;
    private static final int DROP_PROBABILITY_PERCENT = 30; // 30% simulated loss rate

    public static void main(String[] args) {
        try (DatagramSocket udpServerSocket = new DatagramSocket(LISTEN_PORT)) {
            int currentBaseWindow = 0;
            boolean[] bufferedFrames = new boolean[BUFFER_CAPACITY];
            Random lossSimulator = new Random();

            System.out.println("=== Selective Repeat UDP Receiver Active (Port " + LISTEN_PORT + ") ===");

            while (true) {
                byte[] receiveBuffer = new byte[PACKET_BUFFER_SIZE];
                DatagramPacket incomingPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                udpServerSocket.receive(incomingPacket);

                String rawPayload = new String(incomingPacket.getData(), 0, incomingPacket.getLength());
                InetAddress senderIp = incomingPacket.getAddress();
                int senderPort = incomingPacket.getPort();

                String[] payloadTokens = rawPayload.split(":");
                if (payloadTokens.length == 2 && payloadTokens[0].equals("Frame")) {
                    int receivedSeqNo = Integer.parseInt(payloadTokens[1].trim());
                    System.out.println("\n[<-] Packet Arrived: Frame " + receivedSeqNo);

                    // Simulate 30% Random Packet Drop
                    if (lossSimulator.nextInt(100) < DROP_PROBABILITY_PERCENT) {
                        System.out.println("[!] Simulated Packet Loss for Frame " + receivedSeqNo);
                        continue;
                    }

                    // Prepare individual ACK
                    String responseAckPayload = "ACK:" + receivedSeqNo;
                    byte[] ackData = responseAckPayload.getBytes();
                    DatagramPacket ackPacket = new DatagramPacket(ackData, ackData.length, senderIp, senderPort);
                    udpServerSocket.send(ackPacket);

                    if (receivedSeqNo >= currentBaseWindow) {
                        bufferedFrames[receivedSeqNo] = true;
                        System.out.println("[+] Accepted & Buffered Frame " + receivedSeqNo + ". Dispatched " + responseAckPayload);
                        
                        // Deliver in-order frames to upper layer
                        while (bufferedFrames[currentBaseWindow]) {
                            System.out.println("  --> Delivering Frame " + currentBaseWindow + " to Application Layer.");
                            currentBaseWindow++;
                        }
                    } else {
                        System.out.println("[-] Retransmitted Duplicate/Old Frame " + receivedSeqNo + ". Resent " + responseAckPayload);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Receiver Execution Error: " + e.getMessage());
        }
    }
}