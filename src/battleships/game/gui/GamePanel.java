package battleships.game.gui;

import battleships.Outcome;
import battleships.Ship;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GamePanel extends JPanel {
    private BoardPanel leftBoardPanel;
    private BoardPanel rightBoardPanel;

    private final JLabel messageLabel = new JLabel("Ready to play");
    private final BoardArea boardArea = new BoardArea();
    private final JButton giveUpButton = new JButton("Give up");
    private final JToggleButton showOwnShipsButton = new JToggleButton("Show my ships");

    private AbstractGUIPlayer leftPlayer;

    public GamePanel() {
        super(new BorderLayout(0, 14));
        setBackground(new Color(236, 242, 246));
        setBorder(new EmptyBorder(18, 24, 18, 24));
        setPreferredSize(new Dimension(1040, 720));

        final JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel("BATTLESHIPS");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(20, 42, 62));
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        titleLabel.setBorder(new EmptyBorder(0, 0, 6, 0));
        header.add(titleLabel);

        this.messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        this.messageLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        this.messageLabel.setForeground(new Color(52, 73, 91));
        header.add(this.messageLabel);
        add(header, BorderLayout.NORTH);

        add(this.boardArea, BorderLayout.CENTER);

        this.giveUpButton.setEnabled(false);
        this.giveUpButton.addActionListener((ev) -> giveUpButtonPressed());
        this.showOwnShipsButton.addActionListener((ev) -> this.setShowOwnShipsButtonPressed());
        styleActionButton(this.showOwnShipsButton);
        styleActionButton(this.giveUpButton);

        final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 8));
        buttonPanel.setOpaque(false);
        buttonPanel.add(this.showOwnShipsButton);
        buttonPanel.add(this.giveUpButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private static void styleActionButton(AbstractButton button) {
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(34, 91, 126));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(25, 70, 99)),
                new EmptyBorder(8, 16, 8, 16)));
        button.setOpaque(true);
    }

    private void setShowOwnShipsButtonPressed() {
        this.leftBoardPanel.setShowShips(this.showOwnShipsButton.isSelected());
        this.leftBoardPanel.repaint();
    }

    private void giveUpButtonPressed() {
        this.giveUpButton.setEnabled(false);
        this.leftPlayer.setChosenSquare(-1, -1);
    }

    public void setPlayer(AbstractGUIPlayer leftPlayer) {
        this.leftPlayer = leftPlayer;
        this.leftPlayer.setGamePanel(this);
        this.boardArea.removeAll();

        this.leftBoardPanel = new BoardPanel("Your board", this.leftPlayer.getOwnBoard(), this);
        this.rightBoardPanel = new BoardPanel(this.leftPlayer.getOpponentName(), this.leftPlayer.getOtherBoard(), this);

        this.leftBoardPanel.setShowShips(false);
        this.rightBoardPanel.setShowShips(false);

        this.leftBoardPanel.setEnabled(false);
        this.rightBoardPanel.setEnabled(false);

        this.boardArea.setBoards(this.leftBoardPanel, this.rightBoardPanel);

        String startPlayer = this.leftPlayer.getPlayerName();
        if (!this.leftPlayer.hadFirstMove()) {
            startPlayer = this.leftPlayer.getOpponentName();
        }
        this.messageLabel.setText(startPlayer + " to go first");

        this.leftPlayer.run();

        revalidate();
        repaint();
    }

    public void bombDropped(final int x, final int y) {
        this.giveUpButton.setEnabled(false);
        this.rightBoardPanel.setEnabled(false);
        this.leftPlayer.setChosenSquare(x, y);
    }

    public void prompt() {
        this.messageLabel.setText(">>> " + this.leftPlayer.getPlayerName() + " to bomb " + this.leftPlayer.getOpponentName() + "! >>>");
        this.messageLabel.setForeground(new Color(105, 69, 0));
        this.messageLabel.setOpaque(true);
        this.messageLabel.setBackground(new Color(255, 224, 130));
        this.rightBoardPanel.setEnabled(this.leftPlayer.isHuman());
        this.giveUpButton.setEnabled(this.leftPlayer.isHuman());
    }

    public void promptOther() {
        this.messageLabel.setText("<<< " + this.leftPlayer.getOpponentName() + " to bomb " + this.leftPlayer.getPlayerName() + "! <<<");
        this.messageLabel.setForeground(new Color(52, 73, 91));
        this.messageLabel.setOpaque(false);
    }

    public void playerQuit(String playerName) {
        this.messageLabel.setText(playerName + " quit.");
        this.rightBoardPanel.setEnabled(false);
        this.leftBoardPanel.setShowShips(true);
        this.rightBoardPanel.setShowShips(true);
        this.showOwnShipsButton.setEnabled(false);
    }

    public void displayResult(final Outcome result, final boolean opponentOutcome) {
        BoardPanel boardPanel = this.leftBoardPanel;
        String playerName = this.leftPlayer.getPlayerName();
        if (opponentOutcome) {
            playerName = this.leftPlayer.getOpponentName();
        }
        final BoardButton b = boardPanel.getBoardButton(result.x(), result.y());
        if (result.hit()) {
            final Ship s = result.sunk();
            if (s == null) {
                this.messageLabel.setText("HIT!");
            } else {
                boardPanel.repaint();
                if (result.gameWon()) {
                    this.messageLabel.setText("HIT and " + s.getName() + " destroyed and " + playerName + " wins!");
                    this.rightBoardPanel.setEnabled(false);
                    this.leftBoardPanel.setShowShips(true);
                    this.rightBoardPanel.setShowShips(true);
                    this.giveUpButton.setEnabled(false);
                    this.showOwnShipsButton.setEnabled(false);
                } else {
                    this.messageLabel.setText("HIT and " + s.getName() + " destroyed!");
                }
            }
        } else {
            this.messageLabel.setText("MISS!");
        }
        b.repaint();
    }

    private static final class BoardArea extends JPanel {
        private static final int BOARD_GAP = 28;
        private static final int OUTER_PADDING = 8;
        private BoardPanel leftBoard;
        private BoardPanel rightBoard;

        private BoardArea() {
            setOpaque(false);
        }

        private void setBoards(BoardPanel leftBoard, BoardPanel rightBoard) {
            this.leftBoard = leftBoard;
            this.rightBoard = rightBoard;
            add(leftBoard);
            add(rightBoard);
            revalidate();
            repaint();
        }

        @Override
        public void doLayout() {
            if (this.leftBoard == null || this.rightBoard == null) {
                return;
            }

            int columns = Math.max(this.leftBoard.getBoardWidth(), this.rightBoard.getBoardWidth());
            int rows = Math.max(this.leftBoard.getBoardHeight(), this.rightBoard.getBoardHeight());
            int availableWidth = Math.max(1, getWidth() - 2 * OUTER_PADDING - BOARD_GAP);
            int availableHeight = Math.max(1, getHeight() - 2 * OUTER_PADDING);
            int cardWidthAllowance = 2 * (BoardPanel.CARD_PADDING * 2 + BoardPanel.BORDER_SIZE * 2);
            int cardHeightAllowance = BoardPanel.HEADER_HEIGHT
                    + 2 * (BoardPanel.CARD_PADDING + BoardPanel.BORDER_SIZE);
            int cellGapAllowanceWidth = (columns - 1) * BoardPanel.CELL_GAP;
            int cellGapAllowanceHeight = (rows - 1) * BoardPanel.CELL_GAP;
            int cellSizeByWidth = Math.max(1,
                    (availableWidth - cardWidthAllowance - cellGapAllowanceWidth) / (2 * columns));
            int cellSizeByHeight = Math.max(1,
                    (availableHeight - cardHeightAllowance - cellGapAllowanceHeight) / rows);
            int cellSize = Math.min(cellSizeByWidth, cellSizeByHeight);

            this.leftBoard.setCellSize(cellSize);
            this.rightBoard.setCellSize(cellSize);
            Dimension leftSize = this.leftBoard.getBoardSize();
            Dimension rightSize = this.rightBoard.getBoardSize();
            int totalWidth = leftSize.width + BOARD_GAP + rightSize.width;
            int x = Math.max(0, (getWidth() - totalWidth) / 2);
            int leftY = Math.max(0, (getHeight() - leftSize.height) / 2);
            int rightY = Math.max(0, (getHeight() - rightSize.height) / 2);

            this.leftBoard.setBounds(x, leftY, leftSize.width, leftSize.height);
            this.rightBoard.setBounds(x + leftSize.width + BOARD_GAP, rightY, rightSize.width, rightSize.height);
        }
    }
}
