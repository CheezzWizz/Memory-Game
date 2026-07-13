import java.io.*;
import java.net.*;

public class MemoryGame {
    public static void main(String[] args) {
        String host = "localhost"; // Change if server is hosted remotely
        int port = 12345;

        try {
            Socket socket = new Socket(host, port);
            @SuppressWarnings("unused")
            LevelSelection levelSelection = new LevelSelection(socket); // Open the level selection
        } catch (IOException e) {
        }
    }
}
