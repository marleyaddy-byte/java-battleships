package battleships.ships;

public class Submarine extends TemplateShip {
    private static final int[][][] TEMPLATES = createRotations(new int[][]{
            {1},
            {1},
            {1}
    });

    public Submarine() {
        super("Submarine", "S", countSquares(TEMPLATES[0]), PlacementRule.SEA_ONLY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }
}
