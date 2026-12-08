import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class WiresharkAnalyzer {
    // Protocol Number Constants
    private static final int PROTOCOL_TCP = 6;
    private static final int PROTOCOL_UDP = 17;

    public static void main(String[] args) {
        try (Scanner consoleInput = new Scanner(System.in)) {
            StringBuilder rawHexBuilder = new StringBuilder();

            System.out.println("=== Raw Wireshark Hex Dump Analyzer ===");
            System.out.println("Paste your Wireshark hex bytes below.");
            System.out.println("Type 'END' on a separate line and press Enter to process:\n");

            // 1. Read multiline input until 'END' keyword is encountered
            while (consoleInput.hasNextLine()) {
                String inputLine = consoleInput.nextLine().trim();

                if (inputLine.equalsIgnoreCase("END")) {
                    break;
                }

                // Extract valid 2-character hex tokens (bytes)
                String[] lineTokens = inputLine.split("\\s+");
                for (String token : lineTokens) {
                    if (token.length() == 2 && token.matches("[0-9a-fA-F]{2}")) {
                        rawHexBuilder.append(token);
                    }
                }
            }

            String cleanHexString = rawHexBuilder.toString();
            if (cleanHexString.isEmpty()) {
                System.out.println("[!] Error: No hex data provided.");
                return;
            }

            // 2. Convert Hex String into an integer array representing raw byte buffer
            int totalBytes = cleanHexString.length() / 2;
            int[] frameBuffer = new int[totalBytes];

            for (int idx = 0; idx < totalBytes; idx++) {
                String byteHex = cleanHexString.substring(idx * 2, (idx * 2) + 2);
                frameBuffer[idx] = Integer.parseInt(byteHex, 16);
            }

            System.out.println("\n================ PACKET HEADER ANALYSIS ================");

            // 3. LAYER 2 — ETHERNET II HEADER (Bytes 0 - 13)
            if (frameBuffer.length >= 14) {
                System.out.println("\n1. ETHERNET II LAYER (Data Link Layer):");
                System.out.printf("   Destination MAC : %02X:%02X:%02X:%02X:%02X:%02X\n",
                    frameBuffer[0], frameBuffer[1], frameBuffer[2],
                    frameBuffer[3], frameBuffer[4], frameBuffer[5]);

                System.out.printf("   Source MAC      : %02X:%02X:%02X:%02X:%02X:%02X\n",
                    frameBuffer[6], frameBuffer[7], frameBuffer[8],
                    frameBuffer[9], frameBuffer[10], frameBuffer[11]);

                int etherType = (frameBuffer[12] << 8) | frameBuffer[13];
                System.out.printf("   EtherType       : 0x%04X %s\n", 
                    etherType, (etherType == 0x0800 ? "(IPv4)" : "(Other)"));
            } else {
                System.out.println("[!] Buffer size insufficient for complete Ethernet Header.");
                return;
            }

            // 4. LAYER 3 — INTERNET PROTOCOL VERSION 4 (IPv4) HEADER (Bytes 14 - 33)
            if (frameBuffer.length >= 34) {
                System.out.println("\n2. IPv4 LAYER (Network Layer):");
                
                // IP Header Length (IHL) in lowest 4 bits of byte 14
                int headerLengthInWords = frameBuffer[14] & 0x0F;
                int ipHeaderBytes = headerLengthInWords * 4;

                System.out.printf("   Source IP       : %d.%d.%d.%d\n",
                    frameBuffer[26], frameBuffer[27], frameBuffer[28], frameBuffer[29]);

                System.out.printf("   Destination IP  : %d.%d.%d.%d\n",
                    frameBuffer[30], frameBuffer[31], frameBuffer[32], frameBuffer[33]);

                int protocolNumber = frameBuffer[23];
                String protocolName = (protocolNumber == PROTOCOL_TCP) ? " (TCP)" :
                                      (protocolNumber == PROTOCOL_UDP) ? " (UDP)" : " (Other)";
                System.out.println("   Protocol Number : " + protocolNumber + protocolName);

                // 5. LAYER 4 — TRANSPORT LAYER (TCP / UDP)
                // Base transport offset assumes standard 20-byte IP header starting at byte 14 -> byte 34
                int transportOffset = 14 + ipHeaderBytes;

                if (frameBuffer.length >= transportOffset + 4) {
                    int sourcePort = (frameBuffer[transportOffset] << 8) | frameBuffer[transportOffset + 1];
                    int destinationPort = (frameBuffer[transportOffset + 2] << 8) | frameBuffer[transportOffset + 3];

                    if (protocolNumber == PROTOCOL_TCP) {
                        System.out.println("\n3. TCP LAYER (Transport Layer):");
                        System.out.println("   Source Port      : " + sourcePort);
                        System.out.println("   Destination Port : " + destinationPort);
                    } else if (protocolNumber == PROTOCOL_UDP) {
                        System.out.println("\n3. UDP LAYER (Transport Layer):");
                        System.out.println("   Source Port      : " + sourcePort);
                        System.out.println("   Destination Port : " + destinationPort);
                    }
                } else {
                    System.out.println("\n[!] Truncated Transport Layer payload buffer.");
                }
            } else {
                System.out.println("\n[!] Buffer size insufficient for complete IPv4 Header.");
            }

            System.out.println("\n========================================================");
        }
    }
}