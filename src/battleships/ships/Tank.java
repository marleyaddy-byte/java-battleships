package battleships.ships;

public class Tank extends TemplateShip {
    private static final int[][][] TEMPLATES = createRotations(new int[][]{
            {1}
    });

    public Tank() {
        super("Tank", "T", countSquares(TEMPLATES[0]), PlacementRule.LAND_ONLY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }
}
