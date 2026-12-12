
package battleships.game.server;

import battleships.Board;

public interface ServerInterface {

    record Opponent(String name, Board board, boolean goesFirst) {}

    /**
     * Returns a userid to the caller and adds them to the waiting list for games.
     *
     * Players call this method first, then poll {@link #getGame(long)} until
     * it returns true.
     *
     * @return
     */
    long register();

    /**
     * Returns false until caller is paired with opponent.
     * Used by a waiting player to find out if they have been given a
     * game yet.
     *
     * Waiting players poll this method until it returns true, then
     * proceed to call {@link #submitBoard(long, String, Board)}.
     *
     * @param callerId
     * @return
     */
    boolean getGame(long callerId);

    /**
     * A player who has been assigned to a ServerMatch calls this with their desired
     * display name and their populated board. Having done so, they proceed to poll
     * {@link #getOpponent(long)}.
     *
     * @param callerId
     * @param playerDisplayName
     * @param board
     */
    void submitBoard(long callerId, String playerDisplayName, Board board);

    /**
     * After submitting their board, a player polls this method until it
     * returns an Opponent object. This will only happen when both players
     * in a ServerMatch have submitted their boards, until then it returns
     * null.
     *
     * The Opponent object contains the name of the player and an independent
     * copy of the board they submitted. It also contains a flag to determine
     * whether the opponent player should go first or not - set by the
     * server in one of the two opponent objects it returns for a given game.
     *
     * Once the player has received its opponent it can proceed to alternately
     * call {@link #sendTurn(long, int[])} and {@link #pollTurn(long)}, starting
     * with whichever is appropriate according to the go first flag.
     *
     * @param callerId
     * @return
     */
    Opponent getOpponent(long callerId);

    /**
     * Player delivers the coordinate of the square they are attacking,
     * server relays it to opponent.
     */
    void sendTurn(long callerId, int[] square);

    /**
     * Used by a player to obtain the coordinate of one of their squares
     * that has been attacked by their opponent.
     * Returns null until coordinate is available.
     */
    int[] pollTurn(long callerId);

    /**
     * Players should call this once the game is over (whether won, lost or quit).
     * It discards the server's references to the game and players.
     *
     * @param callerId
     */
    void exitGame(long callerId);

}
