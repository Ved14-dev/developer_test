import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPTrigonometryServer {
    private static final int LISTEN_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("Trig Server waiting for client...");

        try (ServerSocket serverSocket = new ServerSocket(LISTEN_PORT);
             Socket clientConnection = serverSocket.accept();
             BufferedReader streamReader = new BufferedReader(new InputStreamReader(clientConnection.getInputStream()));
             PrintWriter streamWriter = new PrintWriter(clientConnection.getOutputStream(), true)) {

            System.out.println("Client connected.");

            // Read function and angle input from client
            String operation = streamReader.readLine();
            double degreeAngle = Double.parseDouble(streamReader.readLine());

            // Convert degrees to radians for Java Math library
            double radianAngle = Math.toRadians(degreeAngle);
            double calculatedValue = 0.0;

            if (operation != null) {
                switch (operation.toLowerCase()) {
                    case "sin":
                        calculatedValue = Math.sin(radianAngle);
                        break;
                    case "cos":
                        calculatedValue = Math.cos(radianAngle);
                        break;
                    case "tan":
                        calculatedValue = Math.tan(radianAngle);
                        break;
                    default:
                        System.err.println("Unknown function requested: " + operation);
                        calculatedValue = Double.NaN;
                        break;
                }
            }

            // Transmit calculated response
            streamWriter.println(calculatedValue);
            System.out.println("Calculated " + operation + "(" + degreeAngle + "°) = " + calculatedValue);

        } catch (IOException e) {
            System.err.println("Server Error: Processing failure - " + e.getMessage());
        }
    }
}