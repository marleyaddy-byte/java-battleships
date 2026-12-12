package battleships.game.cli;

import battleships.BoardFactory;
import battleships.game.GameType;
import battleships.game.AbstractPlayer;
import battleships.game.server.BasicServer;
import battleships.game.strategy.RandomStrategy;

public class CLILauncher {

    public static void main(String[] args) {

        BoardFactory.Size boardSize = BoardFactory.Size.TINY;
        GameType gameType = GameType.COMPUTER_V_COMPUTER;

        BasicServer server = new BasicServer();

        AbstractPlayer player1;
        AbstractPlayer player2;

        switch(gameType) {
            case COMPUTER_V_COMPUTER:
                player1 = new CLIComputerPlayer(server, "Computer1", boardSize,false, new RandomStrategy());
                player2 = new CLIComputerPlayer(server, "Computer2", boardSize, false, new RandomStrategy());
                break;
            case HUMAN_V_COMPUTER:
                player1 = new CLIHumanPlayer(server, "Human", boardSize);
                player2 = new CLIComputerPlayer(server, "Computer", boardSize, true, new RandomStrategy());
                break;
            case HUMAN_V_HUMAN:
                player1 = new CLIHumanPlayer(server, "Human1", boardSize);
                player2 = new CLIHumanPlayer(server, "Human2", boardSize);
                break;
            default:
                throw new RuntimeException("Unhandled case: " + gameType);
        }

        new Thread(player1).start();
        new Thread(player2).start();
    }

}