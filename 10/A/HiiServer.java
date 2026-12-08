import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class HiiServer {
    private static final int LISTEN_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("=== TCP Communication Server Active ===");
        System.out.println("Listening for incoming connections on port " + LISTEN_PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(LISTEN_PORT);
             Socket activeSocket = serverSocket.accept();
             BufferedReader reader = new BufferedReader(new InputStreamReader(activeSocket.getInputStream()));
             PrintWriter writer = new PrintWriter(activeSocket.getOutputStream(), true);
             Scanner consoleInput = new Scanner(System.in)) {

            System.out.println("[+] Client connected from: " + activeSocket.getRemoteSocketAddress());

            String incomingMessage = reader.readLine();
            System.out.println("[<-] Received from Client: " + incomingMessage);

            System.out.print("Enter reply for Client: ");
            String replyMessage = consoleInput.nextLine();
            writer.println(replyMessage);

            System.out.println("[+] Reply dispatched. Closing session.");

        } catch (IOException e) {
            System.err.println("Server Error: Communication failure - " + e.getMessage());
        }
    }
}