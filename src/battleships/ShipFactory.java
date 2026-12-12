package battleships;

import battleships.ships.Aeroplane;
import battleships.ships.AircraftCarrier;
import battleships.ships.AmmoDump;
import battleships.ships.Base;
import battleships.ships.Battleship;
import battleships.ships.Destroyer;
import battleships.ships.Submarine;
import battleships.ships.Tank;

public final class ShipFactory {
    private ShipFactory() {
    }

    public static Ship createShip(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Ship name must not be null");
        }

        switch (name) {
            case "aeroplane":
                return new Aeroplane();
            case "aircraft carrier":
                return new AircraftCarrier();
            case "Battleship":
                return new Battleship();
            case "Destroyer":
                return new Destroyer();
            case "Submarine":
                return new Submarine();
            case "Tank":
                return new Tank();
            case "Base":
                return new Base();
            case "AmmoDump":
                return new AmmoDump();
            default:
                throw new IllegalArgumentException("Unknown ship name: " + name);
        }
    }
}
