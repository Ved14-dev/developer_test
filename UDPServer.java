import java.io.FileOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class UDPServer {
    private static final int LISTEN_PORT = 5000;
    private static final int BUFFER_SIZE = 4096;

    public static void main(String[] args) {
        try (DatagramSocket serverSocket = new DatagramSocket(LISTEN_PORT)) {
            byte[] receiveBuffer = new byte[BUFFER_SIZE];
            System.out.println("UDP Server waiting on port " + LISTEN_PORT + "...");

            // 1. Receive Filename Header Datagram
            DatagramPacket headerPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            serverSocket.receive(headerPacket);

            String incomingFileName = new String(headerPacket.getData(), 0, headerPacket.getLength()).trim();
            String savedFileName = "received_" + incomingFileName;
            System.out.println("Receiving file: " + incomingFileName);

            // 2. Receive File Data Chunks Until Zero-Length Sentinel Arrives
            try (FileOutputStream fileWriterStream = new FileOutputStream(savedFileName)) {
                while (true) {
                    DatagramPacket dataPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                    serverSocket.receive(dataPacket);

                    // Zero-length payload marks end-of-file
                    if (dataPacket.getLength() == 0) {
                        break;
                    }

                    fileWriterStream.write(dataPacket.getData(), 0, dataPacket.getLength());
                }

                System.out.println("File completely received!");
            }

        } catch (IOException e) {
            System.err.println("Server Error: Datagram receive failure - " + e.getMessage());
        }
    }
}