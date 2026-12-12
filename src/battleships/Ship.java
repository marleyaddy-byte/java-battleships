package battleships;
import java.awt.geom.Rectangle2D;

public abstract class Ship implements Cloneable{

    public enum PlacementRule {
        ANY,
        SEA_ONLY,
        LAND_ONLY;

        public boolean allows(Terrain terrain) {
            return this == ANY
                    || (this == SEA_ONLY && terrain == Terrain.SEA)
                    || (this == LAND_ONLY && terrain == Terrain.LAND);
        }
    }

    private String name;
    private String code;
    private final PlacementRule placementRule;

    protected int squareCount;
    private int hits;
    protected int x;
    protected int y;


    public Ship(String name, String code, int squareCount) {
        this(name, code, squareCount, PlacementRule.ANY);
    }

    public Ship(String name, String code, int squareCount, PlacementRule placementRule) {
        this.name = name;
        this.code = code;
        this.squareCount = squareCount;
        this.placementRule = placementRule;
    }

    public String getCode() {
        return this.code;
    }

    public String getName() {
        return this.name;
    }

    public PlacementRule getPlacementRule() {
        return this.placementRule;
    }

    public boolean occupiesAt(int relativeX, int relativeY) {
        return relativeX >= 0 && relativeX < getWidth()
                && relativeY >= 0 && relativeY < getHeight();
    }

    public int getX() {
        return x;
    }

    public int getSquareCount() {
        return squareCount;
    }


    public int getY() {
        return y;
    }

    public void setLocation(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract void rotate ();

    public abstract int getWidth();

    public abstract int getHeight();
    public abstract void addToBoard(Board board);

    public void incrementHitCount() {
        if (this.hits < this.squareCount) {
            this.hits++;
        }
    }

    public boolean isSunk() {
        return this.hits ==squareCount;
    }


    public boolean overlap(Ship other) {
        Rectangle2D rectThis = new Rectangle2D.Double(this.x, this.y, this.getWidth(), this.getHeight());
        Rectangle2D rectOther = new Rectangle2D.Double(other.x, other.y, other.getWidth(), other.getHeight());
        Rectangle2D intersection = rectThis.createIntersection(rectOther);
        return (intersection.getWidth() >= 0) && (intersection.getHeight() >= 0);

    }
@Override
public Ship clone() {
    try {
        return (Ship) super.clone();
    } catch (CloneNotSupportedException e) {
        throw new AssertionError(); // Should never happen
    }
}}






