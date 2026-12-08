import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TCPGroupClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;
    
    // Flag to regulate flow control until server sends SERVER_ACK
    private static volatile boolean awaitingAck = false;

    public static void main(String[] args) {
        try {
            Socket clientSocket = new Socket(SERVER_HOST, SERVER_PORT);
            
            // THREAD 1: Background listener for incoming broadcast messages & ACKs
            Thread inboundListenerThread = new Thread(() -> {
                try (BufferedReader responseReader = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream()))) {
                    
                    String inboundMessage;
                    while ((inboundMessage = responseReader.readLine()) != null) {
                        if ("SERVER_ACK".equals(inboundMessage)) {
                            awaitingAck = false; // Reset lock to allow next message
                            System.out.println("[+] ACK received from Server. Ready to send message:");
                        } else {
                            // Display broadcast message from other clients or server welcome
                            System.out.println(inboundMessage);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("[-] Disconnected from Group Chat Server.");
                }
            });
            inboundListenerThread.setDaemon(true);
            inboundListenerThread.start();

            // THREAD 2: Main thread handling console input and dispatching messages
            PrintWriter messageWriter = new PrintWriter(clientSocket.getOutputStream(), true);
            Scanner consoleInput = new Scanner(System.in);

            while (consoleInput.hasNextLine()) {
                String outboundMsg = consoleInput.nextLine();

                if (awaitingAck) {
                    System.out.println("[!] Waiting for Server ACK before sending next message...");
                } else {
                    messageWriter.println(outboundMsg);
                    awaitingAck = true;
                    System.out.println("[!] Sent. Waiting for Server ACK...");
                }
            }

        } catch (IOException e) {
            System.err.println("Client Error: Unable to connect to server - " + e.getMessage());
        }
    }
}