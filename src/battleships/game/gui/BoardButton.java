
package battleships.game.gui;

import battleships.Square;
import battleships.Terrain;
import battleships.ships.Submarine;

import javax.swing.*;
import java.awt.*;

public class BoardButton extends JButton {

    private Square square;
    private boolean showShips;

    public BoardButton(Square square) {
        this.square = square;
        setPreferredSize(new Dimension(16, 16));
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setMargin(new Insets(0, 0, 0, 0));
    }

    public void setShowShips(boolean showShips) {
        this.showShips = showShips;
        repaint ();
    }



    protected void paintComponent(Graphics g) {
        Graphics2D graphics = (Graphics2D) g.create();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color terrainColor = this.square.getTerrain() == Terrain.SEA ? Color.BLUE : Color.GREEN;
        int inset = Math.max(2, Math.min(getWidth(), getHeight()) / 4);
        int markerSize = Math.max(0, Math.min(getWidth(), getHeight()) - 2 * inset);

        if (this.square.isTried()) {
            if (this.square.isHit()) {
                // hit ship
                graphics.setColor(Color.DARK_GRAY);
                graphics.fillRect(0, 0, getWidth(), getHeight());
                if (this.square.getShip().isSunk()) {
                    graphics.setColor(new Color(192, 0, 0));
                } else {
                    graphics.setColor(Color.ORANGE);
                }
                graphics.fillOval(inset, inset, markerSize, markerSize);

            } else if (this.square.isMiss()) {
                graphics.setColor(terrainColor);
                graphics.fillRect(0, 0, getWidth(), getHeight());
                graphics.setColor(Color.WHITE);
                graphics.drawOval(inset, inset, markerSize, markerSize);

            }
        } else {
            if (this.showShips && (this.square.getShip() != null)) {
                // ship
                graphics.setColor(Color.DARK_GRAY);
                graphics.fillRect(0, 0, getWidth(), getHeight());
            } else {
                graphics.setColor(terrainColor);
                graphics.fillRect(0, 0, getWidth(), getHeight());
            }

        }
        graphics.dispose();
    }

    public static void launch(String[] args) {
        JFrame f = new JFrame();
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Square square = new Square();
        BoardButton boardButton = new BoardButton(square);
        Submarine submarine = new Submarine();
        square.setShip(submarine);
        //square.setTried();
        boardButton.setShowShips(true);
        submarine.incrementHitCount();
        submarine.incrementHitCount();

        JPanel panel = new JPanel();
        panel.add(boardButton);
        f.add(panel);
        f.add(boardButton);
        f.pack();
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> launch(args));
    }
}
