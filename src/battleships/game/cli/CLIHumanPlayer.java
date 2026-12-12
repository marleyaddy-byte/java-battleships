
package battleships.game.cli;

import battleships.Board;
import battleships.BoardFactory;
import battleships.game.server.BasicServer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

import static battleships.game.cli.AbstractCLIPlayer.coordToString;

public class CLIHumanPlayer extends AbstractCLIPlayer {

    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public CLIHumanPlayer(BasicServer server, String name, BoardFactory.Size boardSize) {
        super(server, name, boardSize, false);
    }

    @Override
    public boolean isHuman() {
        return true;
    }

    @Override
    public int[] chooseSquareForTurn() {
        displayBoards(false);
        try {
            final Board opponentBoard = this.otherBoard;
            while(true) {
                print(getPlayerName() + " enter move (row,column): ");
                final String line = this.reader.readLine().trim();
                if (line.equalsIgnoreCase("quit")) {
                    return new int[] { -1, -1}; // signal quit
                } else {
                    try {
                        if (line.length() != 2) {
                            throw new RuntimeException("Bad input: enter just two characters such as 'ab'.");
                        }
                        final int y = line.charAt(0) - 97;
                        final int x = line.charAt(1) - 97;
                        if (opponentBoard.inBounds(x, y)) {
                            if (!opponentBoard.getSquare(x, y).isTried()) {
                                return new int[] { x, y};
                            } else {
                                throw new RuntimeException("You already played '" + line + "'!");
                            }
                        } else {
                            throw new RuntimeException("'" + line + "' is not on the board!");
                        }
                    } catch(final Exception x) {
                        println(x.getMessage());
                        println("Enter yx where a <= y <= " + Character.toString((char) (opponentBoard.getHeight() + 96)) +
                                " and a <= x <= " + Character.toString((char) (opponentBoard.getWidth() + 96)) + " or enter 'quit' to quit.");
                    }
                }
            }
        } catch(final IOException x) {
            throw new RuntimeException(x);
        }
    }
}
