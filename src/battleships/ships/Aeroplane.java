package battleships.ships;

public class Aeroplane extends TemplateShip {

    private static final int[][][] TEMPLATES = createRotations(new int[][]{
            new int[]{1, 1, 1},
            new int[]{0, 1, 0}
    });

    public Aeroplane() {
        super("aeroplane", "P", countSquares(TEMPLATES[0]), PlacementRule.ANY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }

}
