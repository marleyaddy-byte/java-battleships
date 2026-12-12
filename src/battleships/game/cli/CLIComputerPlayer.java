
package battleships.game.cli;

import battleships.BoardFactory;
import battleships.game.ComputerPlayerStrategy;
import battleships.game.server.BasicServer;

public class CLIComputerPlayer extends AbstractCLIPlayer {

    private ComputerPlayerStrategy strategy;

    public CLIComputerPlayer(BasicServer server, String name, BoardFactory.Size boardSize, boolean silent, ComputerPlayerStrategy strategy) {
        super(server, name, boardSize, silent);
        this.strategy = strategy;
    }

    @Override
    public boolean isHuman() {
        return false;
    }

    @Override
    protected int[] chooseSquareForTurn() {
        displayBoards(false);
        print(getPlayerName() + " enter move (row,column): ");
        int[] target = this.strategy.chooseTarget(this.otherBoard, this.ownBoard);
        println(coordToString(target[0], target[1]));
        return target;
    }
}
