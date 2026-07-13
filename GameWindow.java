import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.*;

public class GameWindow extends JFrame {
    private final JPanel gamePanel;
    private final List<Tile> flippedTiles = new ArrayList<>();
    private boolean isMultiplayer;
    private JLabel player1Label, player2Label;
    private ObjectInputStream inputStream;
    private ObjectOutputStream outputStream;

    public GameWindow(String level, Socket serverSocket) {
        isMultiplayer = level.equals("Hard");

        try {
            inputStream = new ObjectInputStream(serverSocket.getInputStream());
            outputStream = new ObjectOutputStream(serverSocket.getOutputStream());
        } catch (IOException e) {
        }

        setTitle("Memory Game - " + level + " Mode");
        gamePanel = new JPanel();

        // Set grid size and tile configuration based on level
        int rows = level.equals("Easy") ? 4 : 5;
        int cols = level.equals("Easy") ? 4 : 6;
        int pairs = level.equals("Easy") ? 8 : 15;
        int tileSize = level.equals("Easy") ? 100 : 80;

        gamePanel.setLayout(new GridLayout(rows, cols, 5, 5));

        List<String> images = loadImagesForLevel(pairs);
        Collections.shuffle(images);

        // Initialize tiles and add to game panel
        for (String image : images) {
            Tile tile = new Tile(image, tileSize);
            tile.hideTile(); // Ensure tiles start hidden
            tile.addActionListener(e -> handleTileClick(tile)); // Link click action
            gamePanel.add(tile);
        }

        add(gamePanel, BorderLayout.CENTER);

        // Multiplayer: Add score panel
        if (isMultiplayer) {
            JPanel scorePanel = new JPanel();
            player1Label = new JLabel("Player 1: 0");
            player2Label = new JLabel("Player 2: 0");
            scorePanel.add(player1Label);
            scorePanel.add(player2Label);
            add(scorePanel, BorderLayout.SOUTH);
        }

        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        // Start listening for server updates
        new Thread(this::listenForServerUpdates).start();
    }

    // Load images for the level
    private List<String> loadImagesForLevel(int pairs) {
        List<String> images = new ArrayList<>();
        for (int i = 1; i <= pairs; i++) {
            images.add("images/image" + i + ".jpg");
            images.add("images/image" + i + ".jpg");
        }
        return images;
    }

    // Handle tile click logic
    private void handleTileClick(Tile tile) {
        if (tile.isMatched() || flippedTiles.size() >= 2 || flippedTiles.contains(tile)) {
            return;
        }

        try {
            // Send the clicked tile's index to the server
            int tileIndex = gamePanel.getComponentZOrder(tile);
            outputStream.writeObject("CLICK:" + tileIndex);
        } catch (IOException e) {
        }
    }

    // Listen for updates from the server
    private void listenForServerUpdates() {
        try {
            while (true) {
                String serverMessage = (String) inputStream.readObject();
                processServerMessage(serverMessage);
            }
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Disconnected from server.", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    // Process messages from the server
    private void processServerMessage(String serverMessage) {
        System.out.println("Server message received: " + serverMessage); // Debug log
        String[] parts = serverMessage.split(":");
    
        switch (parts[0]) {
            case "FLIP" -> updateTile(Integer.parseInt(parts[1]), Boolean.parseBoolean(parts[2]));
    
            case "TURN" -> System.out.println("It's Player " + parts[1] + "'s turn!"); // Debug log
    
            case "SCORE" -> updateScores(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    
            case "END" -> declareWinner(parts[1]);
        }
    }
    

    // Update the visual state of a tile
    private void updateTile(int tileIndex, boolean matched) {
        Tile tile = (Tile) gamePanel.getComponent(tileIndex);
        tile.showTile();
        if (matched) {
            tile.setMatched(true);
        }
    }

    // Update the turn indicator
    @SuppressWarnings("unused")
    private void updateTurnIndicator(String currentPlayer) {
        JOptionPane.showMessageDialog(this, "It's " + currentPlayer + "'s turn!");
    }

    // Update scores for multiplayer
    private void updateScores(int player1Score, int player2Score) {
        player1Label.setText("Player 1: " + player1Score);
        player2Label.setText("Player 2: " + player2Score);
    }

    // Declare the winner
    private void declareWinner(String winner) {
        JOptionPane.showMessageDialog(this, winner);
        dispose();
    }

    public List<Tile> getFlippedTiles() {
        return flippedTiles;
    }
}
