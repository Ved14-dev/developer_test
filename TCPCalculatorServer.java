import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPCalculatorServer {
    private static final int LISTEN_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("Calculator Server waiting for client...");

        try (ServerSocket serverSocket = new ServerSocket(LISTEN_PORT);
             Socket activeSocket = serverSocket.accept();
             BufferedReader requestReader = new BufferedReader(new InputStreamReader(activeSocket.getInputStream()));
             PrintWriter responseWriter = new PrintWriter(activeSocket.getOutputStream(), true)) {

            System.out.println("Client connected.");

            // Parse client parameters
            double operand1 = Double.parseDouble(requestReader.readLine());
            char operator = requestReader.readLine().charAt(0);
            double operand2 = Double.parseDouble(requestReader.readLine());

            double computationResult = 0;

            // Execute corresponding arithmetic operation
            switch (operator) {
                case '+':
                    computationResult = operand1 + operand2;
                    break;
                case '-':
                    computationResult = operand1 - operand2;
                    break;
                case '*':
                    computationResult = operand1 * operand2;
                    break;
                case '/':
                    computationResult = (operand2 != 0) ? (operand1 / operand2) : Double.NaN;
                    break;
                default:
                    System.err.println("Unsupported operator received: " + operator);
                    break;
            }

            // Return calculated result
            responseWriter.println(computationResult);
            System.out.println("Calculation done. Result sent: " + computationResult);

        } catch (IOException e) {
            System.err.println("Server Error: Processing error - " + e.getMessage());
        }
    }
}