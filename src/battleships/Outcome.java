package battleships;

public record Outcome(int x, int y, boolean hit, Ship sunk, boolean gameWon) {}
