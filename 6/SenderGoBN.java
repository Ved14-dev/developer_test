import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SenderGoBN {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 3333;
    private static final int TIMEOUT_MS = 2000;

    public static void main(String[] args) {
        try (Scanner consoleScanner = new Scanner(System.in)) {
            System.out.print("Enter sequence bits count (r): ");
            int sequenceBits = consoleScanner.nextInt();

            int availableSeqNumbers = (int) Math.pow(2, sequenceBits);
            int frameWindowCapacity = availableSeqNumbers - 1;

            System.out.println("Calculated Sliding Window Capacity: " + frameWindowCapacity);
            System.out.println("Valid Sequence Ranges: [0 to " + (availableSeqNumbers - 1) + "]");

            System.out.print("Enter total frames count to transmit: ");
            int totalFrameCount = consoleScanner.nextInt();

            try (Socket communicationSocket = new Socket(SERVER_HOST, SERVER_PORT)) {
                communicationSocket.setSoTimeout(TIMEOUT_MS);
                
                DataOutputStream dataOutStream = new DataOutputStream(communicationSocket.getOutputStream());
                DataInputStream dataInStream = new DataInputStream(communicationSocket.getInputStream());

                int windowBaseIndex = 0;
                int nextFrameIndex = 0;

                while (windowBaseIndex < totalFrameCount) {
                    // Send frames within sliding window capacity
                    while (nextFrameIndex < windowBaseIndex + frameWindowCapacity && nextFrameIndex < totalFrameCount) {
                        int currentSeqNo = nextFrameIndex % availableSeqNumbers;
                        String payloadMessage = "Frame:" + nextFrameIndex + ":" + currentSeqNo;
                        
                        dataOutStream.writeUTF(payloadMessage);
                        System.out.println("[->] Transmitted Frame " + nextFrameIndex + " (SeqNo: " + currentSeqNo + ")");
                        nextFrameIndex++;
                    }

                    try {
                        String incomingAck = dataInStream.readUTF();
                        System.out.println("[<-] Received Signal: " + incomingAck);

                        if (incomingAck.startsWith("ACK:")) {
                            String[] tokenizedAck = incomingAck.split(":");
                            int confirmedAckNum = Integer.parseInt(tokenizedAck[1]);

                            if (confirmedAckNum >= windowBaseIndex) {
                                windowBaseIndex = confirmedAckNum + 1;
                            }
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("[!] Retransmission Triggered: Timeout starting from Frame " 
                            + windowBaseIndex + " (SeqNo: " + (windowBaseIndex % availableSeqNumbers) + ")");
                        nextFrameIndex = windowBaseIndex; // Reset transmission pointer back to window base
                    }
                }

                System.out.println("\n[+] All " + totalFrameCount + " frames successfully transmitted and acknowledged.");
            }
        } catch (IOException e) {
            System.err.println("Sender Execution Error: " + e.getMessage());
        }
    }
}