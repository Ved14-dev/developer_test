import java.io.*;
import java.net.Socket;
import java.util.*;

public class MediaClient {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Select media category:\n1. Audio\n2. Video\nEnter your choice (1 or 2): ");
            if (!sc.hasNextInt()) {
                System.out.println("[!] Error: Invalid selection choice! Please enter 1 or 2.");
                return;
            }

            int choice = sc.nextInt();
            sc.nextLine();
            if (choice != 1 && choice != 2) {
                System.out.println("[!] Error: Invalid selection choice! Please enter 1 or 2.");
                return;
            }

            boolean isAudio = choice == 1;
            System.out.print(isAudio ? "Enter audio filename (e.g., song.mp3): " : "Enter video filename (e.g., movie.mp4): ");
            String file = sc.nextLine().trim();

            Set<String> valid = isAudio ? Set.of(".mp3", ".wav", ".aac") : Set.of(".mp4", ".mkv", ".avi");
            if (valid.stream().noneMatch(file.toLowerCase()::endsWith)) {
                System.out.println(isAudio
                        ? "[!] Error: Invalid audio format! Must be .mp3, .wav, or .aac"
                        : "[!] Error: Invalid video format! Must be .mp4, .mkv, or .avi");
                return;
            }

            try (Socket socket = new Socket("localhost", 5000);
                 OutputStream out = socket.getOutputStream();
                 PrintWriter writer = new PrintWriter(out, true);
                 FileInputStream fis = new FileInputStream(file)) {

                System.out.println("Connected to Server! Sending file details...");
                writer.println(file);

                byte[] buf = new byte[8192];
                for (int len; (len = fis.read(buf)) != -1; ) out.write(buf, 0, len);

                System.out.println("Media file '" + file + "' sent successfully!");
            } catch (IOException e) {
                System.err.println("Client Error: Transmission failure - " + e.getMessage());
            }
        }
    }
}
