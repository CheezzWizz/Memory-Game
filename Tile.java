import java.awt.*;
import javax.swing.*;

public final class Tile extends JButton {
    private final String imageName;
    private boolean matched = false;
    private final ImageIcon imageIcon;

    public Tile(String imageName, int tileSize) {
        this.imageName = imageName;
        setPreferredSize(new Dimension(tileSize, tileSize));
        this.imageIcon = new ImageIcon(new ImageIcon(imageName).getImage()
      .getScaledInstance(tileSize, tileSize, Image.SCALE_SMOOTH));
        hideTile(); // Initially hide the tile
    }

    public void showTile() {
        setIcon(imageIcon);
    }

    public void hideTile() {
        setIcon(null);
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    public String getImageName() {
        return imageName;
    }
}