import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class TCPGroupServer {
    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 10;
    
    // Concurrent-safe reference array for client output streams
    private static final PrintWriter[] activeClientWriters = new PrintWriter[MAX_CLIENTS];
    private static int clientIDCounter = 1;

    public static void main(String[] args) {
        System.out.println("=== Multithreaded TCP Group Chat Server Active ===");
        System.out.println("Listening for clients on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            // THREAD 1: Manual Server ACK Dispatcher
            Thread manualAckThread = new Thread(() -> {
                Scanner serverConsoleScanner = new Scanner(System.in);
                while (serverConsoleScanner.hasNextInt()) {
                    int targetClientID = serverConsoleScanner.nextInt();

                    if (targetClientID >= 1 && targetClientID < activeClientWriters.length 
                            && activeClientWriters[targetClientID] != null) {
                        
                        activeClientWriters[targetClientID].println("SERVER_ACK");
                        System.out.println(">>> Server manually ACK'd Client " + targetClientID);
                    } else {
                        System.out.println("[!] Invalid Client ID " + targetClientID + " or client not connected.");
                    }
                }
            });
            manualAckThread.setDaemon(true);
            manualAckThread.start();

            // MAIN THREAD: Accept incoming connections and assign worker threads
            while (true) {
                Socket incomingSocket = serverSocket.accept();
                int assignedClientID = clientIDCounter++;

                BufferedReader clientReader = new BufferedReader(
                    new InputStreamReader(incomingSocket.getInputStream())
                );
                PrintWriter clientWriter = new PrintWriter(incomingSocket.getOutputStream(), true);

                if (assignedClientID < MAX_CLIENTS) {
                    activeClientWriters[assignedClientID] = clientWriter;
                }

                clientWriter.println("Welcome! You are assigned as Client " + assignedClientID);
                System.out.println("--- Client " + assignedClientID + " joined the chat! ---");

                // THREAD 2+: Per-Client Worker Thread for receiving and broadcasting
                Thread clientWorkerThread = new Thread(() -> {
                    try {
                        String incomingPayload;
                        while ((incomingPayload = clientReader.readLine()) != null) {
                            String broadcastFormatted = "Client " + assignedClientID + ": " + incomingPayload;
                            System.out.println("Broadcasting: " + broadcastFormatted);

                            // Broadcast payload to all peers EXCEPT the originator
                            for (int idx = 1; idx < activeClientWriters.length; idx++) {
                                if (activeClientWriters[idx] != null && idx != assignedClientID) {
                                    activeClientWriters[idx].println(broadcastFormatted);
                                }
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("--- Client " + assignedClientID + " disconnected ---");
                    } finally {
                        if (assignedClientID < MAX_CLIENTS) {
                            activeClientWriters[assignedClientID] = null;
                        }
                    }
                });
                clientWorkerThread.start();
            }

        } catch (IOException e) {
            System.err.println("Server Error: Server socket operation failed - " + e.getMessage());
        }
    }
}