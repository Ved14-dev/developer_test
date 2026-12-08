import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;

public class MediaServer {
    private static final int LISTEN_PORT = 5000;
    private static final int BUFFER_SIZE = 8192;

    private static final Set<String> AUDIO_FORMATS = Set.of(".mp3", ".wav", ".aac");
    private static final Set<String> VIDEO_FORMATS = Set.of(".mp4", ".mkv", ".avi");

    private static boolean checkFormat(String name, Set<String> formats) {
        if (name == null) return false;
        String lowerName = name.toLowerCase();
        return formats.stream().anyMatch(lowerName::endsWith);
    }

    public static void main(String[] args) {
        System.out.println("Media Server waiting on port " + LISTEN_PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(LISTEN_PORT);
             Socket activeSocket = serverSocket.accept();
             BufferedReader textReader = new BufferedReader(new InputStreamReader(activeSocket.getInputStream()))) {

            System.out.println("Client connected!");

            String incomingMediaName = textReader.readLine();
            System.out.println("Incoming file: " + incomingMediaName);

            String savedFileName = "";

            if (checkFormat(incomingMediaName, AUDIO_FORMATS)) {
                savedFileName = "received_" + incomingMediaName;
                System.out.println("[+] Valid Audio format accepted.");
            } else if (checkFormat(incomingMediaName, VIDEO_FORMATS)) {
                savedFileName = "received_" + incomingMediaName;
                System.out.println("[+] Valid Video format accepted.");
            } else {
                System.out.println("[!] ERROR: Unsupported file type rejected!");
                return;
            }

            try (InputStream networkInputStream = activeSocket.getInputStream();
                 FileOutputStream fileWriterStream = new FileOutputStream(savedFileName)) {

                byte[] dataBuffer = new byte[BUFFER_SIZE];
                int readBytes;

                while ((readBytes = networkInputStream.read(dataBuffer)) != -1) {
                    fileWriterStream.write(dataBuffer, 0, readBytes);
                }

                System.out.println("File successfully received and saved as: " + savedFileName);
            }

        } catch (IOException e) {
            System.err.println("Server Error: Unable to receive media stream - " + e.getMessage());
        }
    }
}