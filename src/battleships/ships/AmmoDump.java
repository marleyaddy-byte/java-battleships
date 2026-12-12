package battleships.ships;

public class AmmoDump extends TemplateShip {
    private static final int[][][] TEMPLATES = createRotations(new int[][]{
            {1, 0, 1},
            {1, 1, 1},
            {1, 0, 1}
    });

    public AmmoDump() {
        super("AmmoDump", "M", countSquares(TEMPLATES[0]), PlacementRule.LAND_ONLY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }
}
