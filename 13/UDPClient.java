import java.io.FileInputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class UDPClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;
    private static final int BUFFER_SIZE = 4096;
    private static final int PACKET_DELAY_MS = 1;

    public static void main(String[] args) {
        try (Scanner consoleInput = new Scanner(System.in);
             DatagramSocket clientSocket = new DatagramSocket()) {

            InetAddress serverIpAddress = InetAddress.getByName(SERVER_HOST);

            System.out.print("Enter filename to send (e.g., script.py, song.mp3): ");
            String targetFileName = consoleInput.nextLine().trim();

            // 1. Send Filename Header Datagram
            byte[] headerBytes = targetFileName.getBytes();
            DatagramPacket headerPacket = new DatagramPacket(
                headerBytes, headerBytes.length, serverIpAddress, SERVER_PORT
            );
            clientSocket.send(headerPacket);

            // 2. Stream File Binary Content in Chunks
            try (FileInputStream fileReaderStream = new FileInputStream(targetFileName)) {
                byte[] chunkBuffer = new byte[BUFFER_SIZE];
                int readBytes;

                while ((readBytes = fileReaderStream.read(chunkBuffer)) != -1) {
                    DatagramPacket dataPacket = new DatagramPacket(
                        chunkBuffer, readBytes, serverIpAddress, SERVER_PORT
                    );
                    clientSocket.send(dataPacket);
                    
                    // Brief delay to prevent socket buffer overflow
                    Thread.sleep(PACKET_DELAY_MS);
                }

                // 3. Send Zero-Length Sentinel Datagram to Indicate EOF
                DatagramPacket eofPacket = new DatagramPacket(
                    new byte[0], 0, serverIpAddress, SERVER_PORT
                );
                clientSocket.send(eofPacket);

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