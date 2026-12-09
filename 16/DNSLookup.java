import java.net.*;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.print("\n=== DNS Resolution Utility ===\n"
                        + "1. Hostname / Domain to IP Address (Forward Lookup)\n"
                        + "2. IP Address to Hostname / Domain (Reverse Lookup)\n"
                        + "3. Terminate Program\n"
                        + "Select an option (1-3): ");

                if (!sc.hasNextInt()) {
                    System.out.println("[!] Invalid input format. Please enter a valid menu number.");
                    sc.nextLine();
                    continue;
                }

                int choice = sc.nextInt();
                sc.nextLine();

                if (choice == 3) {
                    System.out.println("Shutting down DNS Lookup Utility. Goodbye!");
                    break;
                }

                try {
                    if (choice == 1) {
                        System.out.print("Enter domain name (e.g., google.com): ");
                        System.out.println("[+] Resolved IP Address: " + InetAddress.getByName(sc.nextLine().trim()).getHostAddress());
                    } else if (choice == 2) {
                        System.out.print("Enter IPv4 Address (e.g., 8.8.8.8): ");
                        System.out.println("[+] Resolved Host Name: " + InetAddress.getByName(sc.nextLine().trim()).getHostName());
                    } else {
                        System.out.println("[!] Invalid choice! Please select 1, 2, or 3.");
                    }
                } catch (UnknownHostException e) {
                    System.err.println("[-] Resolution Failure: Unable to resolve specified target address. Check connectivity or spelling.");
                }
            }
        }
    }
}
