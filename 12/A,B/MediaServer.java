import java.io.*;
import java.net.*;
import java.util.Set;

public class MediaServer {
    public static void main(String[] args) {
        System.out.println("Media Server waiting on port 5000...");

        try (ServerSocket server = new ServerSocket(5000);
             Socket socket = server.accept();
             InputStream in = socket.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {

            System.out.println("Client connected!");
            String file = reader.readLine();
            System.out.println("Incoming file: " + file);

            String lower = file == null ? "" : file.toLowerCase();
            boolean isAudio = Set.of(".mp3", ".wav", ".aac").stream().anyMatch(lower::endsWith);
            boolean isVideo = !isAudio && Set.of(".mp4", ".mkv", ".avi").stream().anyMatch(lower::endsWith);

            if (!isAudio && !isVideo) {
                System.out.println("[!] ERROR: Unsupported file type rejected!");
                return;
            }
            System.out.println(isAudio ? "[+] Valid Audio format accepted." : "[+] Valid Video format accepted.");

            try (FileOutputStream fos = new FileOutputStream("received_" + file)) {
                byte[] buf = new byte[8192];
                for (int len; (len = in.read(buf)) != -1; ) fos.write(buf, 0, len);
                System.out.println("File successfully received and saved as: received_" + file);
            }
        } catch (IOException e) {
            System.err.println("Server Error: Unable to receive media stream - " + e.getMessage());
        }
    }
}
