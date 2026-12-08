import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class UDPGroupClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;
    private static final int BUFFER_CAPACITY = 1024;

    public static void main(String[] args) {
        try {
            // Port 0 binds socket to an available ephemeral OS port
            DatagramSocket clientSocket = new DatagramSocket(0);
            InetAddress serverIpAddress = InetAddress.getByName(SERVER_HOST);

            Scanner consoleInput = new Scanner(System.in);
            System.out.print("Enter your Name (e.g., Client1): ");
            String clientName = consoleInput.nextLine().trim();

            System.out.println("Welcome to the UDP Group Chat, " + clientName + "! Start typing...\n");

            // THREAD 1: Background Listener Thread for Incoming Broadcast Datagrams
            Thread inboundListenerThread = new Thread(() -> {
                try {
                    byte[] receiveBuffer = new byte[BUFFER_CAPACITY];
                    while (!clientSocket.isClosed()) {
                        DatagramPacket inboundPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                        clientSocket.receive(inboundPacket);

                        String incomingMessage = new String(
                            inboundPacket.getData(), 0, inboundPacket.getLength()
                        );
                        System.out.println(incomingMessage);
                    }
                } catch (IOException e) {
                    if (!clientSocket.isClosed()) {
                        System.err.println("[-] Socket receive error: " + e.getMessage());
                    }
                }
            });
            inboundListenerThread.setDaemon(true);
            inboundListenerThread.start();

            // THREAD 2: Main Thread handling keyboard input and instant datagram dispatch
            while (consoleInput.hasNextLine()) {
                String typedPayload = consoleInput.nextLine();
                String formattedMessage = clientName + ": " + typedPayload;

                byte[] outboundData = formattedMessage.getBytes();
                DatagramPacket outboundPacket = new DatagramPacket(
                    outboundData, outboundData.length, serverIpAddress, SERVER_PORT
                );

                clientSocket.send(outboundPacket);
            }

        } catch (IOException e) {
            System.err.println("Client Error: UDP socket initialization failed - " + e.getMessage());
        }
    }
}