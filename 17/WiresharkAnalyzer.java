import java.util.*;

public class WiresharkAnalyzer {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            List<Integer> bytes = new ArrayList<>();
            System.out.print("=== Raw Wireshark Hex Dump Analyzer ===\n"
                    + "Paste your Wireshark hex bytes below.\n"
                    + "Type 'END' on a separate line and press Enter to process:\n\n");

            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.equalsIgnoreCase("END")) break;
                for (String tok : line.split("\\s+")) {
                    if (tok.matches("[0-9a-fA-F]{2}")) bytes.add(Integer.parseInt(tok, 16));
                }
            }

            if (bytes.isEmpty()) {
                System.out.println("[!] Error: No hex data provided.");
                return;
            }

            int[] b = bytes.stream().mapToInt(Integer::intValue).toArray();
            System.out.println("\n================ PACKET HEADER ANALYSIS ================");

            if (b.length < 14) {
                System.out.println("[!] Buffer size insufficient for complete Ethernet Header.");
                return;
            }

            int etherType = (b[12] << 8) | b[13];
            System.out.printf("\n1. ETHERNET II LAYER (Data Link Layer):\n"
                    + "   Destination MAC : %02X:%02X:%02X:%02X:%02X:%02X\n"
                    + "   Source MAC      : %02X:%02X:%02X:%02X:%02X:%02X\n"
                    + "   EtherType       : 0x%04X %s\n",
                    b[0], b[1], b[2], b[3], b[4], b[5],
                    b[6], b[7], b[8], b[9], b[10], b[11],
                    etherType, etherType == 0x0800 ? "(IPv4)" : "(Other)");

            if (b.length >= 34) {
                int proto = b[23], offset = 14 + (b[14] & 0x0F) * 4;
                System.out.printf("\n2. IPv4 LAYER (Network Layer):\n"
                        + "   Source IP       : %d.%d.%d.%d\n"
                        + "   Destination IP  : %d.%d.%d.%d\n"
                        + "   Protocol Number : %d%s\n",
                        b[26], b[27], b[28], b[29], b[30], b[31], b[32], b[33],
                        proto, proto == 6 ? " (TCP)" : proto == 17 ? " (UDP)" : " (Other)");

                if (b.length >= offset + 4) {
                    if (proto == 6 || proto == 17) {
                        System.out.printf("\n3. %s LAYER (Transport Layer):\n   Source Port      : %d\n   Destination Port : %d\n",
                                proto == 6 ? "TCP" : "UDP", (b[offset] << 8) | b[offset + 1], (b[offset + 2] << 8) | b[offset + 3]);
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
