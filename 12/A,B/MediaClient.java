import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.Set;

public class MediaClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;
    private static final int BUFFER_SIZE = 8192;

    private static final Set<String> AUDIO_FORMATS = Set.of(".mp3", ".wav", ".aac");
    private static final Set<String> VIDEO_FORMATS = Set.of(".mp4", ".mkv", ".avi");

    private static boolean isValidFormat(String name, Set<String> allowedFormats) {
        String lowerName = name.toLowerCase();
        return allowedFormats.stream().anyMatch(lowerName::endsWith);
    }

    public static void main(String[] args) {
        try (Scanner consoleInput = new Scanner(System.in)) {
            System.out.println("Select media category:");
            System.out.println("1. Audio");
            System.out.println("2. Video");
            System.out.print("Enter your choice (1 or 2): ");

            if (!consoleInput.hasNextInt()) {
                System.out.println("[!] Error: Invalid selection choice! Please enter 1 or 2.");
                return;
            }

            int categorySelection = consoleInput.nextInt();
            consoleInput.nextLine(); // Clear newline buffer

            String targetMediaFile = "";

            if (categorySelection == 1) {
                System.out.print("Enter audio filename (e.g., song.mp3): ");
                targetMediaFile = consoleInput.nextLine().trim();

                if (!isValidFormat(targetMediaFile, AUDIO_FORMATS)) {
                    System.out.println("[!] Error: Invalid audio format! Must be .mp3, .wav, or .aac");
                    return;
                }
            } else if (categorySelection == 2) {
                System.out.print("Enter video filename (e.g., movie.mp4): ");
                targetMediaFile = consoleInput.nextLine().trim();

                if (!isValidFormat(targetMediaFile, VIDEO_FORMATS)) {
                    System.out.println("[!] Error: Invalid video format! Must be .mp4, .mkv, or .avi");
                    return;
                }
            } else {
                System.out.println("[!] Error: Invalid selection choice! Please enter 1 or 2.");
                return;
            }

            try (Socket clientSocket = new Socket(SERVER_HOST, SERVER_PORT);
                 PrintWriter textWriter = new PrintWriter(clientSocket.getOutputStream(), true);
                 FileInputStream fileReaderStream = new FileInputStream(targetMediaFile);
                 OutputStream networkOutputStream = clientSocket.getOutputStream()) {

                System.out.println("Connected to Server! Sending file details...");

                // Transmit media filename header
                textWriter.println(targetMediaFile);

                // Stream binary media content
                byte[] dataBuffer = new byte[BUFFER_SIZE];
                int readBytes;
                while ((readBytes = fileReaderStream.read(dataBuffer)) != -1) {
                    networkOutputStream.write(dataBuffer, 0, readBytes);
                }

                System.out.println("Media file '" + targetMediaFile + "' sent successfully!");

            } catch (IOException e) {
                System.err.println("Client Error: Transmission failure - " + e.getMessage());
            }
        }
    }
}