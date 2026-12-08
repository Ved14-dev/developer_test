import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class HiiClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (Socket clientSocket = new Socket(SERVER_HOST, SERVER_PORT);
             BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true);
             Scanner consoleInput = new Scanner(System.in)) {

            System.out.println("[+] Successfully established connection to the Server.");

            System.out.print("Enter message for Server: ");
            String outgoingMessage = consoleInput.nextLine();
            writer.println(outgoingMessage);

            String responseMessage = reader.readLine();
            System.out.println("[<-] Server Response: " + responseMessage);

        } catch (IOException e) {
            System.err.println("Client Error: Unable to communicate with server - " + e.getMessage());
        }
    }
}