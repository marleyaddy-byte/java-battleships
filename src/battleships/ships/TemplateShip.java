package battleships.ships;

import battleships.Board;
import battleships.Ship;

public abstract class TemplateShip extends Ship {
    private int rotation;

    protected TemplateShip(String name, String code, int squareCount, PlacementRule placementRule) {
        super(name, code, squareCount, placementRule);
    }

    public int getRotation() {
        return this.rotation;
    }

    public abstract int[][] getTemplate(int rotation);

    @Override
    public boolean occupiesAt(int relativeX, int relativeY) {
        int[][] template = getTemplate(this.rotation);
        return relativeY >= 0 && relativeY < template.length
                && relativeX >= 0 && relativeX < template[relativeY].length
                && template[relativeY][relativeX] == 1;
    }

    @Override
    public void rotate() {
        this.rotation = (this.rotation + 1) % 4;
    }

    @Override
    public int getWidth() {
        return getTemplate(this.rotation)[0].length;
    }

    @Override
    public int getHeight() {
        return getTemplate(this.rotation).length;
    }

    @Override
    public void addToBoard(final Board board) {
        int[][] template = getTemplate(this.rotation);
        for (int y = 0; y < template.length; y++) {
            for (int x = 0; x < template[y].length; x++) {
                if (template[y][x] == 1) {
                    board.getSquare(x + this.x, y + this.y).setShip(this);
                }
            }
        }
    }

    @Override
    public String toString() {
        int[][] template = getTemplate(this.rotation);
        StringBuilder builder = new StringBuilder();
        for (int[] row : template) {
            for (int cell : row) {
                builder.append(cell == 0 ? "~" : "O");
            }
            builder.append("\n");
        }
        return builder.toString();
    }

    protected static int countSquares(int[][] template) {
        int count = 0;
        for (int[] row : template) {
            for (int cell : row) {
                if (cell == 1) {
                    count++;
                }
            }
        }
        return count;
    }

    protected static int[][][] createRotations(int[][] initialTemplate) {
        int[][][] templates = new int[4][][];
        templates[0] = initialTemplate;
        for (int rotation = 1; rotation < templates.length; rotation++) {
            templates[rotation] = rotateClockwise(templates[rotation - 1]);
        }
        return templates;
    }

    private static int[][] rotateClockwise(int[][] template) {
        int height = template.length;
        int width = template[0].length;
        int[][] rotated = new int[width][height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                rotated[x][height - 1 - y] = template[y][x];
            }
        }
        return rotated;
    }

    @Override
    public TemplateShip clone() {
        return (TemplateShip) super.clone();
    }
}
