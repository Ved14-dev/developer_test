import java.io.*;
import java.net.*;

public class UDPReceiver {
    private static final int PORT = 8080;
    private static final int CHUNK_SIZE = 1024;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java UDPReceiver <Output_File_Path>");
            return;
        }

        String outputPath = args[0];

        try (DatagramSocket socket = new DatagramSocket(PORT);
             FileOutputStream fos = new FileOutputStream(outputPath)) {

            System.out.println("[RECEIVER] Active on UDP Port " + PORT + ". Waiting for incoming stream...");

            byte[] receiveBuffer = new byte[4 + CHUNK_SIZE];
            int expectedSeq = 0;

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);

                int length = receivePacket.getLength();
                if (length < 4) continue;

                int seqNum = ((receiveBuffer[0] & 0xFF) << 24) |
                             ((receiveBuffer[1] & 0xFF) << 16) |
                             ((receiveBuffer[2] & 0xFF) << 8)  |
                              (receiveBuffer[3] & 0xFF);

                if (seqNum == -1) {
                    System.out.println("[RECEIVER] EOF signal received.");
                    break;
                }

                int payloadSize = length - 4;

                if (seqNum == expectedSeq) {
                    fos.write(receiveBuffer, 4, payloadSize);
                    System.out.println("[RECEIVER] Received Packet Seq: " + seqNum + " (" + payloadSize + " bytes)");

                    byte[] ackData = new byte[4];
                    ackData[0] = (byte) (seqNum >> 24);
                    ackData[1] = (byte) (seqNum >> 16);
                    ackData[2] = (byte) (seqNum >> 8);
                    ackData[3] = (byte) seqNum;

                    DatagramPacket ackPacket = new DatagramPacket(
                        ackData, ackData.length, receivePacket.getAddress(), receivePacket.getPort()
                    );
                    socket.send(ackPacket);
                    System.out.println("[RECEIVER] Sent ACK: " + seqNum);

                    expectedSeq++;
                } else {
                    System.out.println("[RECEIVER] Out-of-order Seq: " + seqNum + " (Expected " + expectedSeq + "). Resending ACK...");
                    int lastAck = expectedSeq - 1;
                    if (lastAck >= 0) {
                        byte[] ackData = new byte[4];
                        ackData[0] = (byte) (lastAck >> 24);
                        ackData[1] = (byte) (lastAck >> 16);
                        ackData[2] = (byte) (lastAck >> 8);
                        ackData[3] = (byte) lastAck;

                        DatagramPacket ackPacket = new DatagramPacket(
                            ackData, ackData.length, receivePacket.getAddress(), receivePacket.getPort()
                        );
                        socket.send(ackPacket);
                    }
                }
            }

            System.out.println("\n--- File Saved Successfully to '" + outputPath + "' ---");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}