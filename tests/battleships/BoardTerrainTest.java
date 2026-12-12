package battleships;

import battleships.game.strategy.BasicStrategy;
import battleships.game.strategy.BruteForceStrategy;
import battleships.game.strategy.CleverStrategy;
import battleships.game.strategy.RandomStrategy;
import battleships.game.gui.BoardButton;
import battleships.ships.Aeroplane;
import battleships.ships.AmmoDump;
import battleships.ships.Base;
import battleships.ships.Tank;
import battleships.ships.TemplateShip;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class BoardTerrainTest {
    private BoardTerrainTest() {
    }

    public static void main(String[] args) {
        testTerrainMap();
        testTargetTemplatesAndFactory();
        testFleetPlacement();
        testCombatAndStrategies();
        testGuiTerrain();
        System.out.println("Board terrain tests passed");
    }

    private static void testTerrainMap() {
        Board board = new Board(12, 12);
        boolean hasSea = false;
        boolean hasLand = false;
        boolean boundaryChanges = false;
        int firstBoundary = -1;
        for (int y = 0; y < board.getHeight(); y++) {
            int rowBoundary = 0;
            for (int x = 0; x < board.getWidth(); x++) {
                if (board.getTerrain(x, y) == Terrain.SEA) {
                    rowBoundary++;
                }
                hasSea |= board.getTerrain(x, y) == Terrain.SEA;
                hasLand |= board.getTerrain(x, y) == Terrain.LAND;
            }
            if (firstBoundary == -1) {
                firstBoundary = rowBoundary;
            } else if (rowBoundary != firstBoundary) {
                boundaryChanges = true;
            }
            check(rowBoundary > 0 && rowBoundary < board.getWidth(), "both terrains on each row");
        }
        check(hasSea && hasLand, "board contains both terrains");
        check(boundaryChanges, "shoreline is irregular");

        Board copy = new Board(BoardFactory.createPopulatedBoard(BoardFactory.Size.TINY));
        check(copy.getWidth() == 12 && copy.getHeight() == 12, "board copy dimensions");
        for (int y = 0; y < copy.getHeight(); y++) {
            for (int x = 0; x < copy.getWidth(); x++) {
                check(copy.getTerrain(x, y) == copy.getSquare(x, y).getTerrain(), "copied terrain");
            }
        }
    }

    private static void testTargetTemplatesAndFactory() {
        TemplateShip[] targets = {new Tank(), new Base(), new AmmoDump()};
        int[] squareCounts = {1, 4, 7};
        String[] names = {"Tank", "Base", "AmmoDump"};
        for (int i = 0; i < targets.length; i++) {
            check(targets[i].getSquareCount() == squareCounts[i], "target square count");
            check(targets[i].getName().equals(names[i]), "target name");
            check(ShipFactory.createShip(names[i]).getClass() == targets[i].getClass(), "target factory");
            for (int rotation = 0; rotation < 4; rotation++) {
                int[][] template = targets[i].getTemplate(rotation);
                check(countCells(template) == squareCounts[i], "rotated template area");
                targets[i].rotate();
                check(targets[i].getRotation() == (rotation + 1) % 4, "rotation index");
                check(targets[i].getWidth() == template[0].length
                        && targets[i].getHeight() == template.length, "rotated dimensions");
            }
            check(targets[i].getPlacementRule() == Ship.PlacementRule.LAND_ONLY, "land-only target");
        }

        int[][] firstTemplate = new AmmoDump().getTemplate(0);
        check(firstTemplate[0][0] == 1 && firstTemplate[0][1] == 0 && firstTemplate[0][2] == 1,
                "ammo dump top row");
        check(firstTemplate[1][0] == 1 && firstTemplate[1][1] == 1 && firstTemplate[1][2] == 1,
                "ammo dump middle row");
        check(firstTemplate[2][0] == 1 && firstTemplate[2][1] == 0 && firstTemplate[2][2] == 1,
                "ammo dump bottom row");
        check(new Tank().getTemplate(0) == new Tank().getTemplate(0), "templates shared by instances");

        Aeroplane aeroplane = new Aeroplane();
        Board board = new Board(12, 12);
        boolean canStraddleShore = false;
        for (int rotation = 0; rotation < 4 && !canStraddleShore; rotation++) {
            int[][] template = aeroplane.getTemplate(rotation);
            for (int y = 0; y + template.length <= board.getHeight() && !canStraddleShore; y++) {
                for (int x = 0; x + template[0].length <= board.getWidth(); x++) {
                    boolean sea = false;
                    boolean land = false;
                    for (int dy = 0; dy < template.length; dy++) {
                        for (int dx = 0; dx < template[dy].length; dx++) {
                            if (template[dy][dx] == 1) {
                                sea |= board.getTerrain(x + dx, y + dy) == Terrain.SEA;
                                land |= board.getTerrain(x + dx, y + dy) == Terrain.LAND;
                            }
                        }
                    }
                    if (sea && land && board.isTerrainValid(template, Ship.PlacementRule.ANY, x, y)) {
                        canStraddleShore = true;
                        break;
                    }
                }
            }
        }
        check(canStraddleShore, "aeroplane may straddle the shoreline");
    }

    private static void testFleetPlacement() {
        for (BoardFactory.Size size : BoardFactory.Size.values()) {
            for (int attempt = 0; attempt < 20; attempt++) {
                Board board = BoardFactory.createPopulatedBoard(size);
                java.util.List<Ship> ships = board.getClonedShips();
                check(ships.size() == BoardFactory.createFleet(size).getShips().size(),
                        "every fleet ship placed");
                for (int i = 0; i < ships.size(); i++) {
                    Ship ship = ships.get(i);
                    check(board.isTerrainValid(ship, ship.getX(), ship.getY()), "placement respects terrain");
                    for (int j = i + 1; j < ships.size(); j++) {
                        check(!ship.overlap(ships.get(j)), "ships do not overlap");
                    }
                }
                for (String targetName : new String[]{"Tank", "Base", "AmmoDump"}) {
                    check(ships.stream().anyMatch(ship -> ship.getName().equals(targetName)),
                            "fleet includes " + targetName);
                }
            }
        }
    }

    private static void testCombatAndStrategies() {
        Board board = new Board(12, 12);
        Tank tank = new Tank();
        board.placeShip(tank);
        Outcome hit = board.dropBomb(tank.getX(), tank.getY());
        check(hit.hit() && hit.sunk() == tank && hit.gameWon(), "tank can be hit and sunk");

        for (TemplateShip target : new TemplateShip[]{new Base(), new AmmoDump()}) {
            Board targetBoard = new Board(12, 12);
            targetBoard.placeShip(target);
            int[][] template = target.getTemplate(target.getRotation());
            Outcome lastOutcome = null;
            for (int y = 0; y < template.length; y++) {
                for (int x = 0; x < template[y].length; x++) {
                    if (template[y][x] == 1) {
                        lastOutcome = targetBoard.dropBomb(target.getX() + x, target.getY() + y);
                        check(lastOutcome.hit(), "target occupied cell is a hit");
                    }
                }
            }
            check(lastOutcome != null && lastOutcome.sunk() == target && lastOutcome.gameWon(),
                    "multi-square target can be sunk");
        }

        Board landMissBoard = new Board(12, 12);
        int landX = 11;
        Outcome miss = landMissBoard.dropBomb(landX, 0);
        check(!miss.hit() && landMissBoard.getSquare(landX, 0).isMiss(), "land miss is recorded");
        check(landMissBoard.getSquare(landX, 0).getCodeCharacter(false).equals("."),
                "miss indicator is preserved");

        Board opponentBoard = BoardFactory.createPopulatedBoard(BoardFactory.Size.TINY);
        Board ownBoard = BoardFactory.createPopulatedBoard(BoardFactory.Size.TINY);
        int[] randomTarget = new RandomStrategy().chooseTarget(opponentBoard, ownBoard);
        int[] basicTarget = new BasicStrategy().chooseTarget(opponentBoard, ownBoard);
        int[] cleverTarget = new CleverStrategy().chooseTarget(opponentBoard, ownBoard);
        PrintStream originalOut = System.out;
        int[] bruteForceTarget;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            bruteForceTarget = new BruteForceStrategy().chooseTarget(opponentBoard, ownBoard);
        } finally {
            System.setOut(originalOut);
        }
        for (int[] target : new int[][]{randomTarget, basicTarget, cleverTarget, bruteForceTarget}) {
            check(opponentBoard.inBounds(target[0], target[1]), "strategy target is in bounds");
            check(!opponentBoard.getSquare(target[0], target[1]).isTried(), "strategy target is untried");
        }
    }

    private static void testGuiTerrain() {
        check(renderPixel(new Square(Terrain.SEA), 1, 1).equals(Color.BLUE), "GUI sea is blue");
        check(renderPixel(new Square(Terrain.LAND), 1, 1).equals(Color.GREEN), "GUI land is green");

        Square miss = new Square(Terrain.LAND);
        miss.setTried();
        check(renderPixel(miss, 1, 1).equals(Color.GREEN), "GUI land miss retains terrain");

        Square hit = new Square(Terrain.SEA);
        Base base = new Base();
        hit.setShip(base);
        hit.setTried();
        check(renderPixel(hit, 8, 8).equals(Color.ORANGE), "GUI hit indicator is preserved");
        for (int i = 0; i < base.getSquareCount() - 1; i++) {
            base.incrementHitCount();
        }
        check(renderPixel(hit, 8, 8).equals(new Color(192, 0, 0)), "GUI destroyed indicator is preserved");
    }

    private static Color renderPixel(Square square, int x, int y) {
        TestBoardButton button = new TestBoardButton(square);
        button.setSize(16, 16);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        button.render(graphics);
        graphics.dispose();
        return new Color(image.getRGB(x, y), true);
    }

    private static final class TestBoardButton extends BoardButton {
        private TestBoardButton(Square square) {
            super(square);
        }

        private void render(Graphics2D graphics) {
            paintComponent(graphics);
        }
    }

    private static int countCells(int[][] template) {
        int count = 0;
        for (int[] row : template) {
            for (int cell : row) {
                count += cell;
            }
        }
        return count;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
