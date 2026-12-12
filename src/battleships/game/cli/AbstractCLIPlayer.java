package battleships.game.cli;

import battleships.Outcome;
import battleships.Ship;
import battleships.BoardFactory;
import battleships.game.AbstractPlayer;
import battleships.game.server.BasicServer;

public abstract class AbstractCLIPlayer extends AbstractPlayer {

    private boolean silent;

    public AbstractCLIPlayer(BasicServer server, String name, BoardFactory.Size boardSize, boolean silent) {
        super(server, name, boardSize);
        this.silent = silent;
    }

    protected void println(Object o) {
        if (!this.silent) { Output.INSTANCE.println(o); }
    }

    protected void print(Object o) {
        if (!this.silent) { Output.INSTANCE.print(o); }
    }

    public void initialise() {
        register();
        obtainMatch();
        obtainOpponent();
    }

    @Override
    public void run() {
        initialise();

        if (!this.hadFirstMove) {
            askForOtherTurn();
        }

        while(!this.gameOver) {
            doTakeTurn();
            if (this.gameOver) {
                break;
            }
            askForOtherTurn();
        }

        this.server.exitGame(this.playerId);
    }

    @Override
    protected void askForOtherTurn() {
        int[] square = null;
        while(square == null) {
            square = this.server.pollTurn(this.playerId);
            try { Thread.sleep(1000); } catch(InterruptedException x) {}
        }
        Output.INSTANCE.takeControl(this.silent ? null : "\n---- " + this.getPlayerName() + " OUTPUT ----");
        if (square[0] == -1 && square[1] == -1) {
            this.gameOver = true;
            quitGame(false);
        } else {
            Outcome outcome = this.ownBoard.dropBomb(square[0], square[1]);
            this.gameOver = outcome.gameWon();
            displayOutcome(outcome, true);
        }
        Output.INSTANCE.releaseControl(null);//this.silent ? null : "---- " + this.getPlayerName() + " END ----");
    }

    @Override
    protected void doTakeTurn() {
        Output.INSTANCE.takeControl(this.silent ? null : "\n---- " + this.getPlayerName() + " OUTPUT ----");
        int[] square = chooseSquareForTurn(); // obtain from user or ai
        if (square[0] == -1 && square[1] == -1) {
            this.gameOver = true;
            quitGame(true);
        } else {
            Outcome outcome = this.otherBoard.dropBomb(square[0], square[1]);
            this.gameOver = outcome.gameWon();
            displayOutcome(outcome, false);
        }
        Output.INSTANCE.releaseControl(null);//this.silent ? null : "---- " + this.getPlayerName() + " END ----");
        this.server.sendTurn(this.playerId, square);
    }

    protected abstract int[] chooseSquareForTurn();

    @Override
    public void displayOutcome(Outcome result, boolean opponentOutcome) {
        String coord = coordToString(result.x(), result.y());
        print((opponentOutcome ? this.opponentName : this.getPlayerName()) + " played '" + coord + "': ");
        if (result.hit()) {
            print("**** HIT");
            Ship sunk = result.sunk();
            if (sunk != null) {
                print(" AND " + sunk.getName() + " DESTROYED");
                if (result.gameWon()) {
                    print(" AND WON THE GAME!");
                }
            }
            println(" ****");
            if (result.gameWon()) {
                println("Final boards:");
                displayBoards(true); // display boards with all ships showing
            }
        } else {
            println("---- MISS ----");
        }
        // short pause to help follow the game!
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
    }

    protected void displayBoards(boolean allShips) {
        final String[] y = this.ownBoard.toStringArray(allShips);
        final String[] o = this.otherBoard.toStringArray(allShips);
        final int leftColumn = Math.max(y[0].length() + 6, getPlayerName().length() + 4);

        final StringBuilder heading = new StringBuilder(getPlayerName());
        while(heading.length() < leftColumn) { heading.append(" "); }
        heading.append(this.opponentName);
        println(heading.toString());

        final StringBuilder letters = new StringBuilder("  ");
        for(int i = 0; i < y[0].length(); i++) {
            letters.append((char) (i+97));
        }
        while(letters.length() < leftColumn + 2) { letters.append(" "); }
        for(int i = 0; i < y[0].length(); i++) {
            letters.append((char) (i+97));
        }
        println(letters);

        for(int i = 0; i < y.length; i++) {
            StringBuilder line = new StringBuilder();
            line.append(Character.toString((char) (i+97)));
            line.append(" ");
            line.append(y[i]);
            while(line.length() < leftColumn) { line.append(" "); }
            line.append(Character.toString((char) (i+97)));
            line.append(" ");
            line.append(o[i]);
            println(line.toString());
        }
    }

    @Override
    protected void quitGame(boolean youQuit) {
        if (youQuit) {
            println("You quit!");
        } else {
            println("Opponent quit!");
        }
    }

    public static String coordToString(int x, int y) {
        return (char)(y + 97) + "" + (char)(x + 97);
    }
}
