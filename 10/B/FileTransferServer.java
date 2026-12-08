import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;

public class FileTransferServer {
    private static final int LISTEN_PORT = 5000;
    private static final int BUFFER_CAPACITY = 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        ".txt", ".pdf", ".docx", ".doc", ".md", ".py", ".cpp",
        ".java", ".c", ".js", ".html", ".css", ".json", ".xml"
    );

    private static boolean isAllowedFileType(String filename) {
        if (filename == null) return false;
        String lowerName = filename.toLowerCase();
        return ALLOWED_EXTENSIONS.stream().anyMatch(lowerName::endsWith);
    }

    public static void main(String[] args) {
        System.out.println("Server waiting for client...");

        try (ServerSocket listeningServerSocket = new ServerSocket(LISTEN_PORT);
             Socket clientSocket = listeningServerSocket.accept();
             BufferedReader headerReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {

            System.out.println("Client connected.");

            String incomingFileName = headerReader.readLine();

            if (!isAllowedFileType(incomingFileName)) {
                System.out.println("Error: Invalid file type. Only text files are allowed.");
                return;
            }

            System.out.println("Receiving file: " + incomingFileName);

            try (InputStream networkInputStream = clientSocket.getInputStream();
                 FileOutputStream fileWriterStream = new FileOutputStream("received_" + incomingFileName)) {

                byte[] chunkBuffer = new byte[BUFFER_CAPACITY];
                int bytesRead;
                boolean payloadReceived = false;

                while ((bytesRead = networkInputStream.read(chunkBuffer)) != -1) {
                    fileWriterStream.write(chunkBuffer, 0, bytesRead);
                    payloadReceived = true;
                }

                if (!payloadReceived) {
                    System.out.println("No data received. The file is empty.");
                } else {
                    System.out.println("File received successfully.");
                }
            }
        } catch (IOException e) {
            System.err.println("Server Error: Unable to complete file receive operation - " + e.getMessage());
        }
    }
}