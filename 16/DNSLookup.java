import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class DNSLookup {
    private static final int OPTION_FORWARD_DNS = 1;
    private static final int OPTION_REVERSE_DNS = 2;
    private static final int OPTION_EXIT = 3;

    public static void main(String[] args) {
        try (Scanner consoleInput = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== DNS Resolution Utility ===");
                System.out.println("1. Hostname / Domain to IP Address (Forward Lookup)");
                System.out.println("2. IP Address to Hostname / Domain (Reverse Lookup)");
                System.out.println("3. Terminate Program");
                System.out.print("Select an option (1-3): ");

                if (!consoleInput.hasNextInt()) {
                    System.out.println("[!] Invalid input format. Please enter a valid menu number.");
                    consoleInput.nextLine(); // Clear invalid buffer
                    continue;
                }

                int selectedOption = consoleInput.nextInt();
                consoleInput.nextLine(); // Consume newline leftover

                if (selectedOption == OPTION_EXIT) {
                    System.out.println("Shutting down DNS Lookup Utility. Goodbye!");
                    break;
                }

                try {
                    switch (selectedOption) {
                        case OPTION_FORWARD_DNS:
                            System.out.print("Enter domain name (e.g., google.com): ");
                            String targetDomain = consoleInput.nextLine().trim();

                            InetAddress forwardAddress = InetAddress.getByName(targetDomain);
                            System.out.println("[+] Resolved IP Address: " + forwardAddress.getHostAddress());
                            break;

                        case OPTION_REVERSE_DNS:
                            System.out.print("Enter IPv4 Address (e.g., 8.8.8.8): ");
                            String targetIp = consoleInput.nextLine().trim();

                            InetAddress reverseAddress = InetAddress.getByName(targetIp);
                            System.out.println("[+] Resolved Host Name: " + reverseAddress.getHostName());
                            break;

                        default:
                            System.out.println("[!] Invalid choice! Please select 1, 2, or 3.");
                            break;
                    }
                } catch (UnknownHostException e) {
                    System.err.println("[-] Resolution Failure: Unable to resolve specified target address. Check connectivity or spelling.");
                }
            }
        }
    }
} 
