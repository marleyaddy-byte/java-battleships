package battleships.game.gui;

import battleships.Board;
import battleships.BoardFactory;
import battleships.Outcome;
import battleships.game.AbstractPlayer;
import battleships.game.server.ServerInterface;

import javax.swing.*;

public abstract class AbstractGUIPlayer extends AbstractPlayer {
    public static final long RESULT_DISPLAY_DELAY = 100;
    private GamePanel gamePanel;
    protected int[] squareChosenForTurn = null;
    public AbstractGUIPlayer(ServerInterface server, String name, BoardFactory.Size boardSize) {
        super(server, name, boardSize);
    }
    public void setChosenSquare(int x, int y) {
        this.squareChosenForTurn = new int[] { x, y };
    }

    public void setGamePanel(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    public Board getOwnBoard() {
        return this.ownBoard;
    }

    public Board getOtherBoard() {
        return this.otherBoard;
    }

    public boolean hadFirstMove() {
        return this.hadFirstMove;
    }
    @Override
    public void run() {
        if (!this.hadFirstMove) {
            askForOtherTurn();
        } else {
            doTakeTurn();
        }
    }

    @Override
    protected void displayOutcome(Outcome outcome, boolean opponentOutcome) {
        this.gamePanel.displayResult(outcome, opponentOutcome);
        this.gamePanel.repaint();
    }

    @Override
    protected void quitGame(boolean youQuit) {
        this.gamePanel.playerQuit(youQuit ? getPlayerName() : getOpponentName());
    }
    @Override
    protected void askForOtherTurn() {
        SwingUtilities.invokeLater(() -> this.gamePanel.promptOther());
        SwingUtilities.invokeLater(() -> pollForOtherTurn());
    }

    private void pollForOtherTurn() {
        int[] square = this.server.pollTurn(this.playerId);
        if (square == null) {
            SwingUtilities.invokeLater(()-> pollForOtherTurn());
        } else {
            if (square[0] == -1 && square[1] == -1) {
                this.gameOver = true;
                quitGame(false);
            } else {
                Outcome outcome = this.ownBoard.dropBomb(square[0], square[1]);
                this.gameOver = outcome.gameWon();
                displayOutcome(outcome, true);
                if (!this.gameOver) {
                    new DelayedJob(()->doTakeTurn(), RESULT_DISPLAY_DELAY);
                }
            }
        }
    }

    @Override
    protected void doTakeTurn() {
        this.squareChosenForTurn = null;
        if (!this.gameOver) {
            SwingUtilities.invokeLater(() -> this.gamePanel.prompt());
            SwingUtilities.invokeLater(() -> checkForChosenSquare());
        }
    }

    protected void checkForChosenSquare() {
        if (this.squareChosenForTurn == null) {
            SwingUtilities.invokeLater(()->checkForChosenSquare());
        } else {
            if (this.squareChosenForTurn[0] == -1 && this.squareChosenForTurn[1] == -1) {
                this.gameOver = true;
                quitGame(true);
            } else {
                Outcome outcome = this.otherBoard.dropBomb(this.squareChosenForTurn[0], this.squareChosenForTurn[1]);
                this.gameOver = outcome.gameWon();
                displayOutcome(outcome, false);
                if (!this.gameOver) {
                    new DelayedJob(()->askForOtherTurn(), RESULT_DISPLAY_DELAY);
                }
            }
            this.server.sendTurn(this.playerId, this.squareChosenForTurn);
        }
    }

    public static class DelayedJob implements Runnable {
        private final Runnable job;
        private final long triggerTime;
        public DelayedJob(Runnable job, long delay) {
            this.job = job;
            this.triggerTime = System.currentTimeMillis() + delay;
            SwingUtilities.invokeLater(this);
        }
        public void run() {
            if  (System.currentTimeMillis() >= this.triggerTime) {
                SwingUtilities.invokeLater(this.job);
            } else {
                SwingUtilities.invokeLater(this);
            }
        }
    }

}
