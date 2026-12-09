import java.io.*;
import java.net.*;

public class UDPServer {
    public static void main(String[] args) {
        try (DatagramSocket server = new DatagramSocket(5000)) {
            byte[] buf = new byte[4096];
            System.out.println("UDP Server waiting on port 5000...");

            DatagramPacket pkt = new DatagramPacket(buf, buf.length);
            server.receive(pkt);

            String file = new String(pkt.getData(), 0, pkt.getLength()).trim();
            System.out.println("Receiving file: " + file);

            try (FileOutputStream fos = new FileOutputStream("received_" + file)) {
                while (true) {
                    server.receive(pkt = new DatagramPacket(buf, buf.length));
                    if (pkt.getLength() == 0) break;
                    fos.write(pkt.getData(), 0, pkt.getLength());
                }
                System.out.println("File completely received!");
            }
        } catch (IOException e) {
            System.err.println("Server Error: Datagram receive failure - " + e.getMessage());
        }
    }
}
