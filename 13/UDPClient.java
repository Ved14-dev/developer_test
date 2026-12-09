import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPClient {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in);
             DatagramSocket socket = new DatagramSocket()) {

            InetAddress ip = InetAddress.getByName("localhost");
            System.out.print("Enter filename to send (e.g., script.py, song.mp3): ");
            String file = sc.nextLine().trim();

            byte[] header = file.getBytes();
            socket.send(new DatagramPacket(header, header.length, ip, 5000));

            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buf = new byte[4096];
                for (int len; (len = fis.read(buf)) != -1; ) {
                    socket.send(new DatagramPacket(buf, len, ip, 5000));
                    Thread.sleep(1);
                }
                socket.send(new DatagramPacket(new byte[0], 0, ip, 5000));
                System.out.println("File sent successfully!");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[!] Packet delay interrupted: " + e.getMessage());
            } catch (IOException e) {
                System.err.println("[!] File read error: " + e.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Client Error: Network socket failure - " + e.getMessage());
        }
    }
}
