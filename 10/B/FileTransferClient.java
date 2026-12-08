import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.Set;

public class FileTransferClient {
    private static final String HOST = "localhost";
    private static final int PORT = 5000;
    private static final int BUFFER_CAPACITY = 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        ".txt", ".pdf", ".docx", ".doc", ".md", ".py", ".cpp",
        ".java", ".c", ".js", ".html", ".css", ".json", ".xml"
    );

    private static boolean isAllowedFileType(String path) {
        String lowerPath = path.toLowerCase();
        return ALLOWED_EXTENSIONS.stream().anyMatch(lowerPath::endsWith);
    }

    public static void main(String[] args) {
        try (Scanner consoleInput = new Scanner(System.in)) {
            System.out.print("Enter filename : ");
            String targetFileName = consoleInput.nextLine().trim();

            if (!isAllowedFileType(targetFileName)) {
                System.out.println("Error: Only text files are allowed.");
                return;
            }

            try (Socket communicationSocket = new Socket(HOST, PORT);
                 PrintWriter headerWriter = new PrintWriter(communicationSocket.getOutputStream(), true);
                 FileInputStream fileReaderStream = new FileInputStream(targetFileName);
                 OutputStream networkOutputStream = communicationSocket.getOutputStream()) {

                // Transmit target filename header
                headerWriter.println(targetFileName);

                // Stream raw file content bytes
                byte[] chunkBuffer = new byte[BUFFER_CAPACITY];
                int bytesRead;
                while ((bytesRead = fileReaderStream.read(chunkBuffer)) != -1) {
                    networkOutputStream.write(chunkBuffer, 0, bytesRead);
                }

                System.out.println("File sent successfully.");
            }
        } catch (IOException e) {
            System.err.println("Client Error: File transmission failed - " + e.getMessage());
        }
    }
}