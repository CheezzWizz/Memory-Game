import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private final List<ClientHandler> clients = new ArrayList<>(); // Track all connected clients
    private final List<TileState> tiles = new ArrayList<>(); // Server-side representation of tiles
    private int currentPlayer = 0; // Tracks whose turn it is

    public static void main(String[] args) {
        new GameServer().startServer();
    }

    public void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            System.out.println("Server is running... Waiting for clients.");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());

                int playerId = clients.size() + 1; // Assign a unique player ID
                ClientHandler clientHandler = new ClientHandler(clientSocket, playerId);
                clients.add(clientHandler);

                new Thread(clientHandler).start(); // Start a new thread for this client

                // Start the game when two players are connected
                if (clients.size() == 2) {
                    System.out.println("Two players connected. Starting the game...");
                    initializeGame();
                    broadcast("START:Game has begun!");
                    broadcast("TURN:" + (currentPlayer + 1));
                }
            }
        } catch (IOException e) {
        }
    }

    // Initialize the game state
    private void initializeGame() {
        int pairs = 15; // Number of tile pairs for "Hard" mode
        for (int i = 1; i <= pairs; i++) {
            tiles.add(new TileState("Tile " + i));
            tiles.add(new TileState("Tile " + i));
        }
        Collections.shuffle(tiles); // Shuffle tiles
    }

    // Broadcast a message to all clients
    private void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    // Process messages from clients
    private void processClientMessage(String message, ClientHandler client) {
        String[] parts = message.split(":");

        if (parts[0].equals("CLICK")) {
            int tileIndex = Integer.parseInt(parts[1]);
            TileState tile = tiles.get(tileIndex);

            // Flip the tile if it's not already flipped or matched
            if (!tile.isFlipped() && !tile.isMatched()) {
                tile.flip();
                broadcast("FLIP:" + tileIndex + ":" + tile.isMatched());

                // Switch turn to the next player
                currentPlayer = (currentPlayer + 1) % clients.size();
                broadcast("TURN:" + (currentPlayer + 1));
            }
        }
    }

    // Inner class to handle individual client connections
    final class ClientHandler implements Runnable {
        private final int playerId;
        private ObjectInputStream input;
        private ObjectOutputStream output;

        public ClientHandler(Socket socket, int playerId) {
            this.playerId = playerId;
            try {
                input = new ObjectInputStream(socket.getInputStream());
                output = new ObjectOutputStream(socket.getOutputStream());
                sendMessage("WELCOME:You are Player " + playerId);
            } catch (IOException e) {
            }
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String message = (String) input.readObject();
                    System.out.println("Player " + playerId + " sent: " + message);
                    processClientMessage(message, this);
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Player " + playerId + " disconnected.");
            }
        }

        // Send a message to this client
        public void sendMessage(String message) {
            try {
                output.writeObject(message);
            } catch (IOException e) {
            }
        }
    }
}

// Represent the state of a tile
class TileState {
    private final String name;
    private boolean flipped = false;
    private boolean matched = false;

    public TileState(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public void flip() {
        flipped = true;
    }

    public void flipBack() {
        flipped = false;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
    }
}
