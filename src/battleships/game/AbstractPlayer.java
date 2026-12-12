
package battleships.game;

import battleships.Board;
import battleships.BoardFactory;
import battleships.Outcome;
import battleships.game.server.ServerInterface;

public abstract class AbstractPlayer implements Runnable {

    protected long playerId;

    protected final String name;
    protected Board ownBoard;

    protected String opponentName;
    protected Board otherBoard;

    protected boolean hadFirstMove;

    protected boolean gameOver;

    protected final ServerInterface server;

    public AbstractPlayer(ServerInterface server, String name, BoardFactory.Size boardSize) {
        this.server = server;
        this.name = name;

        this.ownBoard = BoardFactory.createPopulatedBoard(boardSize);
    }

    public String getPlayerName() {
        return this.name;
    }

    public String getOpponentName() {
        return this.opponentName;
    }

    public abstract boolean isHuman();

    public void register() {
        this.playerId = this.server.register();
    }

    public void obtainMatch() {
        while(!this.server.getGame(this.playerId)) {
            try { Thread.sleep(1000); } catch(InterruptedException x) {}
        }
        this.server.submitBoard(this.playerId, this.name, this.ownBoard);
    }

    public void obtainOpponent() {
        ServerInterface.Opponent opponent = null;
        while(opponent == null) {
            opponent = this.server.getOpponent(this.playerId);
            try { Thread.sleep(1000); } catch(InterruptedException x) {}
        }

        this.hadFirstMove = !opponent.goesFirst();

        this.otherBoard = opponent.board();
        this.opponentName = opponent.name();
    }

    protected abstract void doTakeTurn();

    protected abstract void askForOtherTurn();

    protected abstract void displayOutcome(Outcome outcome, boolean opponentOutcome);

    protected abstract void quitGame(boolean youQuit);

}
