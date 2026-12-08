import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.Scanner;

public class SenderSelectiveR {
    private static final String RECEIVER_HOST = "localhost";
    private static final int RECEIVER_PORT = 3333;
    private static final int TIMEOUT_MS = 2000;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        try (Scanner inputScanner = new Scanner(System.in)) {
            System.out.print("Enter number of bits for sequence number (r): ");
            int sequenceBits = inputScanner.nextInt();

            // Selective Repeat window size is 2^(r - 1)
            int slidingWindowSize = (int) Math.pow(2, sequenceBits - 1);
            System.out.println("Calculated Selective Repeat Window Size: " + slidingWindowSize);

            System.out.print("Enter total number of frames to send: ");
            int totalFramesCount = inputScanner.nextInt();

            try (DatagramSocket udpSocket = new DatagramSocket()) {
                udpSocket.setSoTimeout(TIMEOUT_MS);
                InetAddress targetIpAddress = InetAddress.getByName(RECEIVER_HOST);

                int windowBaseIndex = 0;
                int nextFrameIndex = 0;
                boolean[] frameAckedStatus = new boolean[totalFramesCount];

                while (windowBaseIndex < totalFramesCount) {
                    // Transmit frames within active window capacity
                    while (nextFrameIndex < windowBaseIndex + slidingWindowSize && nextFrameIndex < totalFramesCount) {
                        String payloadMessage = "Frame:" + nextFrameIndex;
                        byte[] buffer = payloadMessage.getBytes();
                        
                        DatagramPacket outboundPacket = new DatagramPacket(
                            buffer, buffer.length, targetIpAddress, RECEIVER_PORT
                        );
                        udpSocket.send(outboundPacket);
                        System.out.println("[->] Transmitted Frame " + nextFrameIndex);
                        nextFrameIndex++;
                    }

                    try {
                        byte[] receiveBuffer = new byte[BUFFER_SIZE];
                        DatagramPacket inboundAckPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                        udpSocket.receive(inboundAckPacket);

                        String ackMessage = new String(inboundAckPacket.getData(), 0, inboundAckPacket.getLength()).trim();
                        System.out.println("[<-] Received: " + ackMessage);

                        if (ackMessage.startsWith("ACK:")) {
                            int acknowledgedFrameNo = Integer.parseInt(ackMessage.substring(4));
                            if (acknowledgedFrameNo >= windowBaseIndex && acknowledgedFrameNo < totalFramesCount) {
                                frameAckedStatus[acknowledgedFrameNo] = true;
                            }
                            // Slide the window forward for consecutive ACKs
                            while (windowBaseIndex < totalFramesCount && frameAckedStatus[windowBaseIndex]) {
                                windowBaseIndex++;
                            }
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("[!] Timeout elapsed! Retransmitting ONLY unacknowledged frames...");
                        for (int frameIdx = windowBaseIndex; frameIdx < nextFrameIndex; frameIdx++) {
                            if (!frameAckedStatus[frameIdx]) {
                                String resendPayload = "Frame:" + frameIdx;
                                byte[] resendBuffer = resendPayload.getBytes();
                                DatagramPacket resendPacket = new DatagramPacket(
                                    resendBuffer, resendBuffer.length, targetIpAddress, RECEIVER_PORT
                                );
                                udpSocket.send(resendPacket);
                                System.out.println("[->] Selectively Resent Frame " + frameIdx);
                            }
                        }
                    }
                }

                System.out.println("\n[+] All " + totalFramesCount + " frames successfully delivered and acknowledged!");
            }
        } catch (IOException e) {
            System.err.println("Sender Execution Error: " + e.getMessage());
        }
    }
}