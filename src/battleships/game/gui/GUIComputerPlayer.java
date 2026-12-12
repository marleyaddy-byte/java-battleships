package battleships.game.gui;

import battleships.BoardFactory;
import battleships.Outcome;
import battleships.game.ComputerPlayerStrategy;
import battleships.game.server.ServerInterface;

import javax.swing.*;

public class GUIComputerPlayer extends AbstractGUIPlayer{
    private static final long COMPUTER_THINKING_DELAY = RESULT_DISPLAY_DELAY;
    private ComputerPlayerStrategy strategy;
    public GUIComputerPlayer(ServerInterface server, String name, BoardFactory.Size boardSize, ComputerPlayerStrategy strategy) {
        super(server, name, boardSize);
        this.strategy = strategy;
    }

    @Override
    public boolean isHuman() {
        return false;
    }

    @Override
    protected void checkForChosenSquare() {
        if (this.squareChosenForTurn == null) {
            new DelayedJob(()-> {
                squareChosenForTurn = this.strategy.chooseTarget(this.otherBoard, this.ownBoard);
                SwingUtilities.invokeLater(()->checkForChosenSquare());
            }, COMPUTER_THINKING_DELAY);
        } else {
            super.checkForChosenSquare();
        }
    }

    @Override
    protected void displayOutcome(Outcome outcome, boolean opponentOutcome) {
        if (!opponentOutcome) {
            this.strategy.resultOfMove(outcome);
        }
        super.displayOutcome(outcome, opponentOutcome);
    }
}
