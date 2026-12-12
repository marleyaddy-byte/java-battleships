package battleships.game.strategy;

import battleships.Board;
import battleships.Outcome;
import battleships.game.ComputerPlayerStrategy;

import java.util.ArrayList;
import java.util.List;

public class BasicStrategy implements ComputerPlayerStrategy {
    private List<int[]> lastHits = new ArrayList<>();

    @Override
    public int[] chooseTarget(Board opponentBoard, Board ownBoard) {
        println( "\nChoosing target....");
        if (!this.lastHits.isEmpty()) {
            // look for a square adjacent to one of the hits in lastHits
// that has not been bombed yet and return it as the target
            for(int index = 0; index < this.lastHits.size(); index++) {
                final int[] lastHit = this.lastHits.get(index);
                Adjacent candidate = Adjacent.random();
                int c = 4;
                while(c > 0) {
                    int x = lastHit[0] + candidate.dx;
                    int y = lastHit[1] + candidate.dy;
                    if (inBoundsAndUntried(opponentBoard, x, y) && squareMightBeShip(opponentBoard, x, y)) {
                        return new int[] { x, y };
                    }
                    candidate = candidate.next();
                    c--;
                }
            }
        }
// else choose a random unbombed square and return that
        return chooseRandomSquare(opponentBoard);

    }

    private int[]chooseRandomSquare(Board opponentBoard) {
        println("Choosing random square...");
        while(true) {
            int x = (int)(Math.random() * opponentBoard.getWidth());
            int y = (int)(Math.random() * opponentBoard.getHeight());
            if (!opponentBoard.getSquare(x, y).isTried()) {
                return new int[] { x, y };
            }
        }
    }

    private boolean inBoundsAndUntried(Board board, int x, int y) {
        return board.inBounds(x, y) && !board.getSquare(x, y).isTried();
    }

    private boolean squareMightBeShip(final Board board, final int x, final int y) {
        if (!board.inBounds(x, y)) {
            return false;
        }
        if (board.getSquare(x, y).isMiss()) {
            return false;
        }
        // examine squares around the target being considered
        for(int i = -1; i <= 1; i++) {
            for(int j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) {
                    final int tx = x + i;
                    final int ty = y + j;
                    if (board.inBounds(tx, ty) && board.getSquare(tx, ty).isHit()) {
                        // if the square is a hit in lastHits that is OK as its part of the ship we are part
                        // way through destroying (this method is also used when picking adjacent squares in
                        // that process).
                        if (!isInLastHits( tx, ty)) {
                            println( "Square might be ship boost!");
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean isInLastHits(int x, int y) {
        for(int[] hit : this.lastHits) {
            if (hit[0] == x && hit[1] == y) {
                return true;
            }
        }
        return false;
    }


    @Override
    public void resultOfMove(Outcome outcome) {
        if (outcome.hit()) {
            this.lastHits.add(new int[] { outcome.x(), outcome.y() });
            if (outcome.sunk() != null) {
                this.lastHits.clear();
            }
        }

    }

    public boolean silent() {return true;}
}

