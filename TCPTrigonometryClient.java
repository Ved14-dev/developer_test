import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TCPTrigonometryClient {
    private static final String HOST_ADDRESS = "localhost";
    private static final int PORT_NUMBER = 5000;

    public static void main(String[] args) {
        try (Scanner userInput = new Scanner(System.in)) {
            System.out.print("Enter trig function (sin, cos, tan): ");
            String trigOperation = userInput.nextLine().trim();

            System.out.print("Enter angle in degrees: ");
            double angleDegree = userInput.nextDouble();

            try (Socket networkSocket = new Socket(HOST_ADDRESS, PORT_NUMBER);
                 PrintWriter streamWriter = new PrintWriter(networkSocket.getOutputStream(), true);
                 BufferedReader streamReader = new BufferedReader(new InputStreamReader(networkSocket.getInputStream()))) {

                // Send function name and angle parameter to server
                streamWriter.println(trigOperation);
                streamWriter.println(angleDegree);

                // Read evaluated result
                String serverResponse = streamReader.readLine();
                System.out.println("Result from server: " + serverResponse);

            } catch (IOException e) {
                System.err.println("Client Error: Communication failed - " + e.getMessage());
            }
        }
    }
}