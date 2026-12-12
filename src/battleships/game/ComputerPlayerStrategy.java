package battleships.game;

import battleships.Board;
import battleships.Outcome;

public interface ComputerPlayerStrategy {

    /**
     * Choose and return the coordinate of a square on the opponent's board to attack.
     * The returned square should be a valid move (not already played).
     * Implementations could conceivably want to know the state of the computer's own
     * board, perhaps to use a more desperate approach if near to losing, but most
     * likely this would not be used.
     *
     * @param opponentBoard
     * @param ownBoard
     * @return
     */
    int[] chooseTarget(Board opponentBoard, Board ownBoard);

    /**
     * After returning a chosen target from the above method, this method will be called
     * with the Outcome object for that target.
     *
     * @param outcome
     */
    void resultOfMove(Outcome outcome);

    /**
     * If this returns true, the strategy will not print any output to the console.
     * This is important when running a CLI based game but for debugging or testing
     * returning false will allow the strategy to print its processing to the console.
     *
     * @return
     */
    default boolean silent() {
        return true;
    }

    /**
     * Used to print information about the strategy's processing to the console,
     * but only if silent() returns false.
     */
    default void print(Object o) {
        if (!silent()) { System.out.print(o); }
    }

    /**
     * Used to print information about the strategy's processing to the console,
     * but only if silent() returns false.
     */
    default void println(Object o) {
        if (!silent()) { System.out.println(o); }
    }

    /**
     * Used to print an EOL character to the console,
     * but only if silent() returns false.
     */
    default void println() {
        if (!silent()) { System.out.println(); }
    }

}
