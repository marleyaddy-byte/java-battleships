package battleships;

import battleships.ships.Aeroplane;
import battleships.ships.Battleship;

public class ShipDemo {

    public static void main(String[] args) {

        Ship s = new Aeroplane();

        System.out.println(s);
        for(int i=0; i<4; i++){

        s.rotate();

        System.out.println(s);
    }
}}
