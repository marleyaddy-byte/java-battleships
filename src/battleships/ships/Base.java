package battleships.ships;

public class Base extends TemplateShip {
    private static final int[][][] TEMPLATES = createRotations(new int[][]{
            {1, 1},
            {1, 1}
    });

    public Base() {
        super("Base", "A", countSquares(TEMPLATES[0]), PlacementRule.LAND_ONLY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }
}
