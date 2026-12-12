
package battleships;

public class BoardDemo {

    public static void main(String[] args) {


        Board b1= BoardFactory.createPopulatedBoard(BoardFactory.Size.TINY);
        // Display the original board
        System.out.println(b1.toString());

        // Drop some bombs

        System.out.println("Bombing square x=2, y=0");
        b1.dropBomb(2, 0);
        System.out.println(b1);
        System.out.println();

        System.out.println("Bombing square x=2, y=1");
        b1.dropBomb(2, 1);
        System.out.println(b1);
        System.out.println();

        System.out.println("Bombing square x=2, y=2");
        b1.dropBomb(2, 2);
        System.out.println(b1);
        System.out.println();
        System.out.println("NOW BOMBING TWO WHOLE ROWS TO TRY AND SINK SOMETHING:");
        for(int y = 3; y < 5; y++) {
            for(int x = 0; x < b1.getWidth(); x++) {
                System.out.println("Bombing square x=" + x + ", y=" + y);
                b1.dropBomb(x, y);
                System.out.println(b1);
                System.out.println();
            }
        }

        // Display the board with ships hidden
        System.out.println("Showing the board with the ships hidden:");

        String[] b = b1.toStringArray(false);

        for (String r : b) {
            System.out.println(r);
        }
    }
}
