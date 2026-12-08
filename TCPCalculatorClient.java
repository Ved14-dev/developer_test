import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TCPCalculatorClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (Scanner consoleInput = new Scanner(System.in)) {
            // Collect calculation operands and operator
            System.out.print("Enter first number: ");
            double firstNumber = consoleInput.nextDouble();

            System.out.print("Enter operator (+, -, *, /): ");
            char operationSymbol = consoleInput.next().charAt(0);

            System.out.print("Enter second number: ");
            double secondNumber = consoleInput.nextDouble();

            try (Socket clientSocket = new Socket(SERVER_HOST, SERVER_PORT);
                 PrintWriter requestWriter = new PrintWriter(clientSocket.getOutputStream(), true);
                 BufferedReader responseReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {

                // Dispatch parameters sequentially to server
                requestWriter.println(firstNumber);
                requestWriter.println(operationSymbol);
                requestWriter.println(secondNumber);

                // Receive calculated result
                String calculatedResult = responseReader.readLine();
                System.out.println("Result from server: " + calculatedResult);

            } catch (IOException e) {
                System.err.println("Client Error: Unable to complete remote calculation - " + e.getMessage());
            }
        }
    }
}