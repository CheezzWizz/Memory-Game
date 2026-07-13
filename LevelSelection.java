import java.awt.*;
import java.net.Socket;
import javax.swing.*;

public class LevelSelection extends JFrame {
    @SuppressWarnings("unused")
    public LevelSelection(Socket socket) {
        setTitle("Memory Game");
        setSize(500, 300);
        setLayout(new BorderLayout());

        JLabel headerLabel = new JLabel("Select Difficulty", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.WHITE);

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        buttonsPanel.setOpaque(false);

        JButton easyButton = new JButton("Easy");
        JButton hardButton = new JButton("Hard");

        easyButton.setFont(new Font("Arial", Font.BOLD, 18));
        hardButton.setFont(new Font("Arial", Font.BOLD, 18));

        easyButton.addActionListener(e -> {
            @SuppressWarnings("unused")
            GameWindow gameWindow = new GameWindow("Easy", socket); // Store the instance
            dispose(); // Close the LevelSelection window
        });

        hardButton.addActionListener(e -> {
            @SuppressWarnings("unused")
            GameWindow gameWindow = new GameWindow("Hard", socket); // Store the instance
            dispose(); // Close the LevelSelection window
        });

        buttonsPanel.add(easyButton);
        buttonsPanel.add(hardButton);

        add(headerLabel, BorderLayout.NORTH);
        add(buttonsPanel, BorderLayout.CENTER);

        getContentPane().setBackground(new Color(30, 144, 255));

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }
}
