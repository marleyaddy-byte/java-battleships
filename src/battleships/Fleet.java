package battleships;

import java.util.ArrayList;
import java.util.List;

import battleships.ships.*;

public class Fleet {

    private List<Ship> ships = new ArrayList<>();

    public Fleet(int battleships, int destroyers, int submarines, int aeroplanes, int aircraftCarriers) {
        this(battleships, destroyers, submarines, aeroplanes, aircraftCarriers, 0, 0, 0);
    }

    public Fleet(int battleships, int destroyers, int submarines, int aeroplanes,
                 int aircraftCarriers, int tanks, int bases, int ammoDumps) {
        for (int i = 0; i < ammoDumps; i++) {
            ships.add(new AmmoDump());
        }

        for (int i = 0; i < bases; i++) {
            ships.add(new Base());
        }

        for (int i = 0; i < tanks; i++) {
            ships.add(new Tank());
        }

        for (int i = 0; i < battleships; i++) {
            ships.add(new Battleship());
        }

        for (int i = 0; i < destroyers; i++) {
            ships.add(new Destroyer());
        }

        for (int i = 0; i < submarines; i++) {
            ships.add(new Submarine());
        }
        for (int i = 0; i < aircraftCarriers; i++) {
            ships.add(new AircraftCarrier());
        }

        for (int i = 0; i < aeroplanes; i++) {
            ships.add(new Aeroplane());
        }
    }

    public List<Ship> getShips() {
        return ships;
    }
}
