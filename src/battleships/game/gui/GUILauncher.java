package battleships.game.gui;

import java.awt.Toolkit;
import battleships.game.strategy.BruteForceStrategy;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import battleships.BoardFactory;
import battleships.game.GameType;
import battleships.game.server.BasicServer;
import battleships.game.strategy.BasicStrategy;
import battleships.game.strategy.CleverStrategy;
import battleships.game.strategy.RandomStrategy;

import static battleships.game.GameType.*;

public class GUILauncher {

    private static void createGUI(AbstractGUIPlayer player, boolean left, boolean visible) {
        final GamePanel gp = new GamePanel();
        player.setGamePanel(gp);
        gp.setPlayer(player);

        final JFrame f = new JFrame();
        f.setTitle(player.getPlayerName());
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.add(gp);
        f.pack();
        if (f.getWidth() < 500) {
            f.setSize(500, f.getHeight());
        }
        if (!left) {
            int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
            f.setLocation(screenWidth - f.getWidth(), 0);
        }
        f.setVisible(visible);
    }

    public static void launch(final String[] args) {

        BoardFactory.Size boardSize = BoardFactory.Size.BIG;
        GameType gameType = GameType.HUMAN_V_COMPUTER;

        BasicServer server = new BasicServer();

        AbstractGUIPlayer player1;
        AbstractGUIPlayer player2;

        switch(gameType) {
            case COMPUTER_V_COMPUTER:
                player1 = new GUIComputerPlayer(server, "Computer1", boardSize, new BruteForceStrategy());
                player2 = new GUIComputerPlayer(server, "Computer2", boardSize, new BasicStrategy());
                break;
            case HUMAN_V_COMPUTER:
                player1 = new GUIHumanPlayer(server, "Human", boardSize);
                player2 = new GUIComputerPlayer(server, "Computer", boardSize, new RandomStrategy());
                break;
            case HUMAN_V_HUMAN:
                player1 = new GUIHumanPlayer(server, "Human1", boardSize);
                player2 = new GUIHumanPlayer(server, "Human2", boardSize);
                break;
            default:
                throw new RuntimeException("Unhandled case: " + gameType);
        }

        player1.register();
        player2.register();
        player1.obtainMatch();
        player2.obtainMatch();
        player1.obtainOpponent();
        player2.obtainOpponent();

        boolean secondWindow = gameType != GameType.HUMAN_V_COMPUTER;
        createGUI(player1, true, true);
        createGUI(player2, false, secondWindow);

    }

    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> launch(args));
    }

}
