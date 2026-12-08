import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;

public class UDPGroupServer {
    private static final int LISTEN_PORT = 5000;
    private static final int BUFFER_CAPACITY = 1024;

    // Dynamic list holding unique remote client endpoint addresses (IP + Port)
    private static final List<SocketAddress> registeredClients = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== UDP Connectionless Group Chat Server Active ===");
        System.out.println("Listening for incoming datagrams on port " + LISTEN_PORT + "...");

        try (DatagramSocket serverSocket = new DatagramSocket(LISTEN_PORT)) {
            byte[] receiveBuffer = new byte[BUFFER_CAPACITY];

            while (true) {
                // 1. Receive incoming datagram packet from any remote client
                DatagramPacket inboundPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                serverSocket.receive(inboundPacket);

                String payloadMessage = new String(
                    inboundPacket.getData(), 0, inboundPacket.getLength()
                );
                SocketAddress originatorAddress = inboundPacket.getSocketAddress();

                // 2. Register dynamic client address if encountered for the first time
                if (!registeredClients.contains(originatorAddress)) {
                    registeredClients.add(originatorAddress);
                    System.out.println("--- New Client Endpoint Registered: " + originatorAddress + " ---");
                }

                System.out.println("Received: " + payloadMessage);

                // 3. BROADCAST: Forward payload to all registered peers EXCEPT the originator
                byte[] broadcastBytes = payloadMessage.getBytes();

                for (SocketAddress clientEndpoint : registeredClients) {
                    if (!clientEndpoint.equals(originatorAddress)) {
                        DatagramPacket broadcastPacket = new DatagramPacket(
                            broadcastBytes, broadcastBytes.length, clientEndpoint
                        );
                        serverSocket.send(broadcastPacket);
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Server Error: Datagram server failure - " + e.getMessage());
        }
    }
}