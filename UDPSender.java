import java.io.*;
import java.net.*;

public class UDPSender {
    private static final int PORT = 8080;
    private static final int CHUNK_SIZE = 1024; // 1KB Payload Chunk
    private static final int TIMEOUT_MS = 2000;  // 2 Second Timeout

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java UDPSender <Receiver_IP> <File_Path>");
            return;
        }

        String receiverIp = args[0];
        String filePath = args[1];

        try (DatagramSocket socket = new DatagramSocket();
             FileInputStream fis = new FileInputStream(filePath)) {

            socket.setSoTimeout(TIMEOUT_MS);
            InetAddress address = InetAddress.getByName(receiverIp);

            File file = new File(filePath);
            System.out.println("[SENDER] Transmitting '" + file.getName() + "' (" + file.length() + " bytes) to " + receiverIp + ":" + PORT);

            byte[] buffer = new byte[CHUNK_SIZE];
            int seqNum = 0;
            int bytesRead;

            while ((bytesRead = fis.read(buffer)) != -1) {
                byte[] packetData = new byte[4 + bytesRead];
                
                packetData[0] = (byte) (seqNum >> 24);
                packetData[1] = (byte) (seqNum >> 16);
                packetData[2] = (byte) (seqNum >> 8);
                packetData[3] = (byte) seqNum;

                System.arraycopy(buffer, 0, packetData, 4, bytesRead);

                DatagramPacket sendPacket = new DatagramPacket(packetData, packetData.length, address, PORT);
                boolean ackReceived = false;

                while (!ackReceived) {
                    try {
                        socket.send(sendPacket);
                        System.out.println("[SENDER] Sent Packet Seq: " + seqNum + " (" + bytesRead + " payload bytes)");

                        byte[] ackBuffer = new byte[4];
                        DatagramPacket ackPacket = new DatagramPacket(ackBuffer, ackBuffer.length);
                        socket.receive(ackPacket);

                        int ackSeq = ((ackBuffer[0] & 0xFF) << 24) |
                                     ((ackBuffer[1] & 0xFF) << 16) |
                                     ((ackBuffer[2] & 0xFF) << 8)  |
                                      (ackBuffer[3] & 0xFF);

                        if (ackSeq == seqNum) {
                            System.out.println("[SENDER] Verified ACK: " + ackSeq);
                            ackReceived = true;
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("[SENDER] TIMEOUT! Resending Packet Seq: " + seqNum + "...");
                    }
                }
                seqNum++;
            }

            byte[] eofData = new byte[]{(byte) -1, (byte) -1, (byte) -1, (byte) -1};
            DatagramPacket eofPacket = new DatagramPacket(eofData, eofData.length, address, PORT);
            socket.send(eofPacket);

            System.out.println("\n--- File Transfer Completed Successfully ---");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}