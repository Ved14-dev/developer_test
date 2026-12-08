import java.io.*;
import java.net.*;
import java.util.Random;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server started. Waiting for Client...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected!\n");

        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        Random random = new Random();

        int expectedSeq = 0;

        while (true) {
            try {
                String frameName = in.readUTF();
                int seq = in.readInt();
                String payload = in.readUTF();

                Thread.sleep(600);

                if (random.nextInt(100) < 30) {
                    System.out.println("[SERVER] " + frameName + " (Seq " + seq + ") LOST in network!");
                    continue;
                }

                System.out.println("[SERVER] Received " + frameName + " (Seq " + seq + ") | Payload: \"" + payload + "\"");

                if (seq == expectedSeq) {
                    System.out.println("[SERVER] Accepted " + frameName + ". Sending ACK " + seq);
                    out.writeUTF("ACK");
                    out.writeInt(seq);
                    out.flush();

                    expectedSeq = 1 - expectedSeq;
                } else {
                    System.out.println("[SERVER] Duplicate Frame detected! Resending ACK " + seq);
                    out.writeUTF("ACK");
                    out.writeInt(seq);
                    out.flush();
                }
            } catch (EOFException e) {
                System.out.println("\nClient finished transmission.");
                break;
            }
        }

        socket.close();
        serverSocket.close();
    }
}