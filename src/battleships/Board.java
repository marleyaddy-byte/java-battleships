package battleships;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Board {

    private static final int[] SHORELINE_OFFSETS = {0, 1, 0, -1};
    private int width;
    private int height;

    private Square[][] board;
    private List<Ship> ships = new ArrayList<>();
    private final Random random = new Random();

    public Board(int height, int width) {
        if (height <= 0 || width <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        this.height = height;
        this.width = width;
        this.board = new Square[height][width];

        for (int i = 0; i < this.board.length; i++) {
            Square[] row = this.board[i];

            for (int j = 0; j < row.length; j++) {
                row[j] = new Square(terrainFor(j, i, this.width));
            }
        }
    }

    public Board(Board toCopy) {
        this(toCopy.height, toCopy.width);
        for (Ship ship : toCopy.getClonedShips()) {
            ship.addToBoard(this);
            this.ships.add(ship);
        }
    }



    public List<Ship> getClonedShips() {
        List<Ship> clones = new ArrayList<>(this.ships.size());
        for(Ship s : this.ships) {
            clones.add(s.clone());
        }
        return clones;
    }


    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Square getSquare(int x, int y) {
        return this.board[y][x];
    }

    public Terrain getTerrain(int x, int y) {
        return terrainFor(x, y, this.width);
    }

    private static Terrain terrainFor(int x, int y, int width) {
        if (width == 1) {
            return Terrain.SEA;
        }
        int seaWidth = width / 2 + SHORELINE_OFFSETS[y % SHORELINE_OFFSETS.length];
        seaWidth = Math.max(1, Math.min(width - 1, seaWidth));
        return x < seaWidth ? Terrain.SEA : Terrain.LAND;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0
                && x < this.width
                && y < this.height;
    }

    public String[] toStringArray(boolean showShips) {
        String[] array = new String[this.height];

        for (int y = 0; y < this.height; y++) {
            StringBuilder builder = new StringBuilder(this.width);

            for (int x = 0; x < this.width; x++) {
                Square square = getSquare(x, y);
                builder.append(square.getCodeCharacter(showShips));
            }

            array[y] = builder.toString();
        }

        return array;
    }

    @Override
    public String toString() {
        String[] array = toStringArray(true);
        StringBuilder builder = new StringBuilder();

        for (int y = 0; y < this.height; y++) {
            builder.append(array[y]);
            builder.append("\n");
        }

        return builder.toString();
    }


    /**
     * Bombs the given square and returns an Outcome object that tells if any ship
     * was hit, and if so if it was sunk, and if so whether that ends the game or not.
     *
     * @param x
     * @param y
     * @return
     */
    public Outcome dropBomb(final int x, final int y) {
        Square square = getSquare(x, y);
        if (!square.isTried()) {
            square.setTried();
            Ship sunkShip = null;
            boolean gameWon = false;
            if (square.isHit()) {
                if (square.getShip().isSunk()) {
                    sunkShip = square.getShip();
                    gameWon = true;
                    for(Ship ship : this.ships) {
                        if (!ship.isSunk()) {
                            gameWon = false;
                            break;
                        }
                    }
                }
            }
            return new Outcome(x, y, square.isHit(), sunkShip, gameWon);
        } else {
            // this is a wasted turn - perhaps an exception would be a better idea?
            throw new IllegalStateException("Square already played!");
        }
    }

    public void setUp(Fleet fleet) {
        clearPlacedShips();
        List<Ship> shipsToPlace = new ArrayList<>(fleet.getShips());
        shipsToPlace.sort(Comparator
                .comparing((Ship ship) -> ship.getPlacementRule() == Ship.PlacementRule.ANY)
                .thenComparing(Comparator.comparingInt(
                        (Ship ship) -> ship.getWidth() * ship.getHeight()).reversed()));

        if (!placeFleet(shipsToPlace, 0)) {
            clearPlacedShips();
            throw new FailedToPlaceShipException("Failed to place the complete fleet on this board.");
        }
    }


    public void placeShip(Ship ship) {
        List<Placement> candidates = findPlacements(ship);
        if (candidates.isEmpty()) {
            throw new FailedToPlaceShipException("No valid placement for " + ship.getName() + ".");
        }

        place(ship, candidates.get(this.random.nextInt(candidates.size())));
    }

    public boolean isTerrainValid(Ship ship, int x, int y) {
        if (x < 0 || y < 0 || x + ship.getWidth() > this.width
                || y + ship.getHeight() > this.height) {
            return false;
        }
        for (int relativeY = 0; relativeY < ship.getHeight(); relativeY++) {
            for (int relativeX = 0; relativeX < ship.getWidth(); relativeX++) {
                if (ship.occupiesAt(relativeX, relativeY)
                        && !ship.getPlacementRule().allows(getTerrain(x + relativeX, y + relativeY))) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isTerrainValid(int[][] template, Ship.PlacementRule rule, int x, int y) {
        int templateHeight = template.length;
        int templateWidth = template[0].length;
        if (x < 0 || y < 0 || x + templateWidth > this.width
                || y + templateHeight > this.height) {
            return false;
        }
        for (int relativeY = 0; relativeY < templateHeight; relativeY++) {
            for (int relativeX = 0; relativeX < template[relativeY].length; relativeX++) {
                if (template[relativeY][relativeX] == 1
                        && !rule.allows(getTerrain(x + relativeX, y + relativeY))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean placeFleet(List<Ship> shipsToPlace, int index) {
        if (index == shipsToPlace.size()) {
            return true;
        }
        Ship ship = shipsToPlace.get(index);
        List<Placement> candidates = findPlacements(ship);
        Collections.shuffle(candidates, this.random);

        for (Placement candidate : candidates) {
            place(ship, candidate);
            if (placeFleet(shipsToPlace, index + 1)) {
                return true;
            }
            remove(ship);
            for (int i = 0; i < (4 - candidate.rotationSteps) % 4; i++) {
                ship.rotate();
            }
            ship.setLocation(0, 0);
        }
        return false;
    }

    private List<Placement> findPlacements(Ship ship) {
        List<Placement> candidates = new ArrayList<>();
        int originalX = ship.getX();
        int originalY = ship.getY();

        for (int rotationSteps = 0; rotationSteps < 4; rotationSteps++) {
            int shipWidth = ship.getWidth();
            int shipHeight = ship.getHeight();
            for (int y = 0; y + shipHeight <= this.height; y++) {
                for (int x = 0; x + shipWidth <= this.width; x++) {
                    ship.setLocation(x, y);
                    if (isTerrainValid(ship, x, y) && doesNotOverlap(ship)) {
                        candidates.add(new Placement(rotationSteps, x, y));
                    }
                }
            }
            ship.rotate();
        }
        ship.setLocation(originalX, originalY);
        return candidates;
    }

    private boolean doesNotOverlap(Ship ship) {
        for (Ship placedShip : this.ships) {
            if (placedShip.overlap(ship)) {
                return false;
            }
        }
        return true;
    }

    private void place(Ship ship, Placement placement) {
        for (int i = 0; i < placement.rotationSteps; i++) {
            ship.rotate();
        }
        ship.setLocation(placement.x, placement.y);
        ship.addToBoard(this);
        this.ships.add(ship);
    }

    private void remove(Ship ship) {
        this.ships.remove(ship);
        for (Square[] row : this.board) {
            for (Square square : row) {
                if (square.getShip() == ship) {
                    square.setShip(null);
                }
            }
        }
    }

    private void clearPlacedShips() {
        for (Square[] row : this.board) {
            for (Square square : row) {
                square.setShip(null);
            }
        }
        for (Ship ship : this.ships) {
            ship.setLocation(0, 0);
        }
        this.ships.clear();
    }

    private record Placement(int rotationSteps, int x, int y) {
    }
}




