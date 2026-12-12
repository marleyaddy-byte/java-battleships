package battleships.ships;


public class Destroyer extends TemplateShip {
    private static final int[][][] TEMPLATES = createRotations(new int[][]{
            {1},
            {1},
            {1},
            {1}
    });

    public Destroyer() {
        super("Destroyer", "D", countSquares(TEMPLATES[0]), PlacementRule.SEA_ONLY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }
}
