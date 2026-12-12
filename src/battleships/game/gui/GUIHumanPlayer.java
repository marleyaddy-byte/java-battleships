package battleships.game.gui;

import battleships.BoardFactory;
import battleships.game.server.ServerInterface;

public class GUIHumanPlayer extends AbstractGUIPlayer {
    public GUIHumanPlayer(ServerInterface server, String name, BoardFactory.Size boardSize) {
        super(server, name, boardSize);
    }

    @Override
    public boolean isHuman() {
        return true;
    }
}
