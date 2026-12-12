package battleships;

public class BoardFactory {

    public enum Size { TINY, SMALL, BIG }

    public static Fleet createFleet(Size size) {
        switch(size) {
            case BIG:
                return new Fleet(1, 2, 3, 4, 1, 1, 1, 1);
            case SMALL:
                return new Fleet(1, 1, 0, 1, 1, 1, 1, 1);
            case TINY:
                return new Fleet(0, 0, 1, 1, 0, 1, 1, 1);
            default:
                throw new RuntimeException("Unhandled case: " + size);
        }
    }

    public static Board createBoard(Size size) {
        switch(size) {
            case BIG:
                return new Board(18, 18);
            case SMALL:
                return new Board(14, 14);
            case TINY:
                return new Board(12, 12);
            default:
                throw new RuntimeException("Unhandled case: " + size);
        }
    }

    public static Board createPopulatedBoard(Size size) {
        Board board = createBoard(size);
        board.setUp(createFleet(size));
        return board;
    }

}