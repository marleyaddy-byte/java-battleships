
package battleships.ships;

public class AircraftCarrier extends TemplateShip {

    private static final int[][][] TEMPLATES = createRotations(new int[][] {
            new int[] {1, 1, 1, 1, 0},
            new int[] {0, 1, 1, 1, 1}
    });

    public AircraftCarrier() {
        super("aircraft carrier", "C", countSquares(TEMPLATES[0]), PlacementRule.SEA_ONLY);
    }

    @Override
    public int[][] getTemplate(int rotation) {
        return TEMPLATES[Math.floorMod(rotation, TEMPLATES.length)];
    }
}
