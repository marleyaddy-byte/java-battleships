package battleships;

public class Square {

    private final Terrain terrain;
    private boolean tried;

    private Ship ship;

    public Square() {
        this(Terrain.SEA);
    }

    public Square(Terrain terrain) {
        this.terrain = terrain;
    }

    public Terrain getTerrain() {
        return terrain;
    }

    public Ship getShip() {
        return ship;
    }

    public void setShip(Ship ship) {
        this.ship = ship;
    }

    public void setTried() {
        this.tried = true;
        if (this.ship != null) {
            this.ship.incrementHitCount();
        }
    }

    public boolean isTried() {
        return this.tried;
    }

    public boolean hasShip() {
        return this.ship != null;
    }

    public boolean isHit() {
        return this.tried && this.hasShip();
    }

    public boolean isMiss() {
        return this.tried && !this.hasShip();
    }

    public String getCodeCharacter(boolean showShips) {
        if (isHit()) {
            return "*";
        } else if (isMiss()) {
            return ".";
        } else if (showShips && hasShip()) {
            return ship.getCode();
        } else {
            return terrain == Terrain.SEA ? "~" : "#";
        }
    }
}