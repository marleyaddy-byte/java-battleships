package battleships.game.server;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import battleships.Board;

public class BasicServer implements ServerInterface {

    private long idCount = 0;

    /** UserIds that are waiting to be paired for a game. */
    private TreeSet<Long> waiting = new TreeSet<>();

    /** Map of userid to ServerMatch objects in which the ID is player1 of the match. */
    private TreeMap<Long,ServerMatch> serverMatches1 = new TreeMap<>();
    /** Map of userid to ServerMatch objects in which the ID is player2 of the match. */
    private TreeMap<Long,ServerMatch> serverMatches2 = new TreeMap<>();

    /**
     * Map userids to coordinates of squares last attacked by the user.
     * This is used to remember the square a user has attacked until the
     * opponent asks for it.
     */
    private Map<Long,int[]> turns = new HashMap<>();

    /**
     * Returns a userid to the caller and adds them to the waiting list for games.
     * <p>
     * Players call this method first, then poll {@link #getGame(long)} until
     * it returns true.
     *
     * @return
     */
    @Override
    public synchronized long register() {
        long id = this.idCount++;
        this.waiting.add(id);
        return id;
    }

    /**
     * Returns false until caller is paired with opponent.
     * Used by a waiting player to find out if they have been given a
     * game yet.
     * <p>
     * Waiting players poll this method until it returns true, then
     * proceed to call {@link #submitBoard(long, String, Board)}.
     *
     * @param callerId
     * @return
     */
    @Override
    public synchronized boolean getGame(long callerId) {
        if (this.waiting.contains(callerId)) {
            if (this.waiting.size() > 1) {
                this.waiting.remove(callerId);
                ServerMatch match = null;
                if (Math.random() >= 0.5) {
                    match = new ServerMatch(callerId, this.waiting.removeFirst());
                } else {
                    match = new ServerMatch(this.waiting.removeFirst(), callerId);
                }
                this.serverMatches1.put(match.getId1(), match);
                this.serverMatches2.put(match.getId2(), match);
                return true;
            }
            return false;
        } else {
            if (this.serverMatches1.containsKey(callerId) || this.serverMatches2.containsKey(callerId)) {
                return true;
            }
            throw new RuntimeException("Unregistered client");
        }
    }

    /**
     * A player who has been assigned to a ServerMatch calls this with their desired
     * display name and their populated board. Having done so, they proceed to poll
     * {@link #getOpponent(long)}.
     *
     * @param callerId
     * @param playerDisplayName
     * @param board
     */
    @Override
    public synchronized void submitBoard(long callerId, String playerDisplayName, Board board) {
        board = new Board(board); // make a copy of the board to provide to their opponent
        ServerMatch match = this.serverMatches1.get(callerId);
        if (match != null) {
            match.setBoard1(board);
            match.setName1(playerDisplayName);
        } else {
            match = this.serverMatches2.get(callerId);
            if (match != null) {
                match.setBoard2(board);
                match.setName2(playerDisplayName);
            } else {
                throw new RuntimeException("No match for id " + callerId);
            }
        }
    }

    /**
     * After submitting their board, a player polls this method until it
     * returns an Opponent object. This will only happen when both players
     * in a ServerMatch have submitted their boards, until then it returns
     * null.
     * <p>
     * The Opponent object contains the name of the player and an independent
     * copy of the board they submitted. It also contains a flag to determine
     * whether the opponent player should go first or not - set by the
     * server in one of the two opponent objects it returns for a given game.
     * <p>
     * Once the player has received its opponent it can proceed to alternately
     * call {@link #sendTurn(long, int[])} and {@link #pollTurn(long)}, starting
     * with whichever is appropriate according to the go first flag.
     *
     * @param callerId
     * @return
     */
    @Override
    public synchronized Opponent getOpponent(long callerId) {
        ServerMatch match = this.serverMatches1.get(callerId);
        if (match != null) {
            if (match.isReady()) {
                return new Opponent(match.getName2(), match.getBoard2(), false);
            } else {
                return null;
            }
        } else {
            match = this.serverMatches2.get(callerId);
            if (match != null) {
                if (match.isReady()) {
                    return new Opponent(match.getName1(), match.getBoard1(), true);
                } else {
                    return null;
                }
            } else {
                throw new RuntimeException("No match for id " + callerId);
            }
        }
    }

    /**
     * Player delivers the coordinate of the square they are attacking,
     * server relays it to opponent.
     */
    @Override
    public synchronized void sendTurn(long callerId, int[] square) {
        ServerMatch match = this.serverMatches1.get(callerId);
        if (match != null) {
            this.turns.put(match.getId2(), square);
        } else {
            match = this.serverMatches2.get(callerId);
            if (match != null) {
                this.turns.put(match.getId1(), square);
            } else {
                throw new RuntimeException("No match for id " + callerId);
            }
        }
    }

    /**
     * Used by a player to obtain the coordinate of one of their squares
     * that has been attacked by their opponent.
     * Returns null until coordinate is available.
     */
    @Override
    public synchronized int[] pollTurn(long callerId) {
        return this.turns.remove(callerId);
    }

    /**
     * Players should call this once the game is over (whether won, lost or quit).
     * It discards the server's references to the game and players.
     *
     * @param callerId
     */
    @Override
    public synchronized void exitGame(long callerId) {
        //System.out.println("SERVER: " + callerId);
        ServerMatch match = this.serverMatches1.get(callerId);
        if (match != null) {
            match.setPlayer1Exited();
        } else {
            match = this.serverMatches2.get(callerId);
            if (match != null) {
                match.setPlayer2Exited();
            }
        }
        if (match != null && match.bothPlayersExited()) {
            this.serverMatches1.remove(match.getId1());
            this.serverMatches2.remove(match.getId2());
            this.turns.remove(match.getId1());
            this.turns.remove(match.getId2());
            //System.out.println("SERVER: " + match.getId1() + " v " + match.getId2() + " deleted.");
        }
    }

    private static class ServerMatch {

        private final long id1;
        private String name1;
        private Board board1;

        private final long id2;
        private String name2;
        private Board board2;

        private boolean player1Exited;
        private boolean player2Exited;

        public ServerMatch(long id1, long id2) {
            this.id1 = id1;
            this.id2 = id2;
        }

        public String getName1() {
            return this.name1;
        }

        public void setName1(String name1) {
            this.name1 = name1;
        }

        public Board getBoard1() {
            return this.board1;
        }

        public void setBoard1(Board board1) {
            this.board1 = board1;
        }

        public String getName2() {
            return this.name2;
        }

        public void setName2(String name2) {
            this.name2 = name2;
        }

        public Board getBoard2() {
            return this.board2;
        }

        public void setBoard2(Board board2) {
            this.board2 = board2;
        }

        public long getId1() {
            return this.id1;
        }

        public long getId2() {
            return this.id2;
        }

        public boolean includes(long id) {
            return this.id1 == id || this.id2 == id;
        }

        public boolean isReady() {
            return this.board1 != null && this.board2 != null;
        }

        public void setPlayer1Exited() {
            this.player1Exited = true;
        }

        public void setPlayer2Exited() {
            this.player2Exited = true;
        }

        public boolean bothPlayersExited() {
            return this.player1Exited && this.player2Exited;
        }
    }

}