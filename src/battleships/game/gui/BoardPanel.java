package battleships.game.gui;

import battleships.Board;
import battleships.BoardFactory;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class BoardPanel extends JPanel {
    static final int CARD_PADDING = 12;
    static final int HEADER_HEIGHT = 32;
    static final int BORDER_SIZE = 1;
    static final int CELL_GAP = 1;

    private final Board board;
    private final BoardButton[][] boardButtons;
    private final JPanel gridPanel;
    private final JLabel titleLabel;
    private final GamePanel gamePanel;
    private int cellSize = 16;

    public BoardPanel(String playerName, Board board, GamePanel gamePanel) {
        this.board = board;
        this.gamePanel = gamePanel;
        this.boardButtons = new BoardButton[board.getHeight()][board.getWidth()];
        setLayout(null);
        setBackground(new Color(24, 43, 61));
        setBorder(new LineBorder(new Color(56, 78, 96), BORDER_SIZE, true));

        this.titleLabel = new JLabel(playerName, SwingConstants.CENTER);
        this.titleLabel.setForeground(new Color(239, 246, 250));
        this.titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        add(this.titleLabel);

        this.gridPanel = new JPanel(new GridLayout(board.getHeight(), board.getWidth(), CELL_GAP, CELL_GAP));
        this.gridPanel.setBackground(new Color(19, 34, 48));
        for (int y = 0; y < board.getHeight(); y++) {
            int finalY = y;

            for (int x = 0; x < board.getWidth(); x++) {
                int finalX = x;
                BoardButton button = new BoardButton(board.getSquare(x, y));
                button.addActionListener(e -> handleButton(finalX, finalY));
                this.boardButtons[y][x] = button;
                this.gridPanel.add(button);
            }
        }
        add(this.gridPanel);
    }

    private void handleButton(final int x, final int y) {
        if (!this.board.getSquare(x, y).isTried()) {
            this.gamePanel.bombDropped(x, y);
        }
    }

    void setCellSize(int cellSize) {
        this.cellSize = Math.max(1, cellSize);
    }

    int getBoardWidth() {
        return this.board.getWidth();
    }

    int getBoardHeight() {
        return this.board.getHeight();
    }

    Dimension getBoardSize() {
        int gridWidth = this.board.getWidth() * this.cellSize
                + (this.board.getWidth() - 1) * CELL_GAP;
        int gridHeight = this.board.getHeight() * this.cellSize
                + (this.board.getHeight() - 1) * CELL_GAP;
        Insets insets = getInsets();
        return new Dimension(gridWidth + 2 * CARD_PADDING + insets.left + insets.right,
                gridHeight + HEADER_HEIGHT + 2 * CARD_PADDING + insets.top + insets.bottom);
    }

    @Override
    public void doLayout() {
        Insets insets = getInsets();
        int contentX = insets.left + CARD_PADDING;
        int contentY = insets.top + CARD_PADDING;
        int contentWidth = getWidth() - insets.left - insets.right - 2 * CARD_PADDING;
        int gridWidth = this.board.getWidth() * this.cellSize
                + (this.board.getWidth() - 1) * CELL_GAP;
        int gridHeight = this.board.getHeight() * this.cellSize
                + (this.board.getHeight() - 1) * CELL_GAP;
        this.titleLabel.setBounds(contentX, contentY, contentWidth, HEADER_HEIGHT);
        this.gridPanel.setBounds(contentX + (contentWidth - gridWidth) / 2,
                contentY + HEADER_HEIGHT, gridWidth, gridHeight);
    }

    public void setShowShips(final boolean showShips) {
        for (int y = 0; y < this.boardButtons.length; y++) {
            for (int x = 0; x < this.boardButtons[y].length; x++) {
                this.boardButtons[y][x].setShowShips(showShips);
            }
        }
    }

    @Override
    public void setEnabled(final boolean enabled) {
        for (int y = 0; y < this.boardButtons.length; y++) {
            for (int x = 0; x < this.boardButtons[y].length; x++) {
                this.boardButtons[y][x].setEnabled(enabled);
            }
        }
    }

    public BoardButton getBoardButton(int x, int y) {
        return this.boardButtons[y][x];
    }

    public static void launch(String[] args) {
        JFrame f = new JFrame();
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Board board = BoardFactory.createPopulatedBoard(BoardFactory.Size.BIG);
        BoardPanel bp = new BoardPanel("Player 1", board, null);

        bp.setShowShips(true);
        bp.setEnabled(false);

        f.add(bp);
        f.pack();
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> launch(args));
    }
}
