package battleships.game.strategy;

import battleships.Board;
import battleships.Outcome;
import battleships.game.ComputerPlayerStrategy;

public class RandomStrategy implements ComputerPlayerStrategy {

    @Override
    public int[] chooseTarget(Board opponentBoard, Board ownBoard) {
        println("Choosing random square...");
        while(true) {
            int x = (int)(Math.random() * opponentBoard.getWidth());
            int y = (int)(Math.random() * opponentBoard.getHeight());
            if (!opponentBoard.getSquare(x, y).isTried()) {
                return new int[] { x, y };
            }
        }
    }

    @Override
    public void resultOfMove(Outcome outcome) {

    }
}