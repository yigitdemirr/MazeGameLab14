package com.example.mazegame;

/**
 * Maze model.
 *
 * The maze is stored as a 2D array of integers (int[][]).
 * Each room value is a bitmask describing the available doors:
 *
 *   1  (2^0) -> door to the LEFT
 *   2  (2^1) -> door to the RIGHT
 *   4  (2^2) -> door UP
 *   8  (2^3) -> door DOWN
 *   16 (2^4) -> START room marker (NOT a movement direction!)
 *
 * A room with value 0 is the END room: entering it finishes the game.
 *
 * Important rules implemented here:
 *  - One-way moves are allowed: only the CURRENT room's bitmask decides
 *    whether a move is possible (we never check the neighbour's doors).
 *  - The start marker bit (16) is ignored for door availability
 *    (we always mask the value with DOOR_MASK = 1|2|4|8 = 15).
 *  - Boundary validation: even if a door bit is set, moving outside
 *    of the grid is treated as not allowed.
 */
public final class Maze {


    public static final int DOOR_LEFT  = 1;  // 2^0
    public static final int DOOR_RIGHT = 2;  // 2^1
    public static final int DOOR_UP    = 4;  // 2^2
    public static final int DOOR_DOWN  = 8;  // 2^3


    public static final int START_MARKER = 16;


    public static final int DOOR_MASK = DOOR_LEFT | DOOR_RIGHT | DOOR_UP | DOOR_DOWN; // = 15


    public static final int END_ROOM = 0;

    /**
     * Mandatory example maze (4x4) from the assignment.
     * Cell (1,0) has value 28 = 16 (start marker) + 12 (UP + DOWN doors),
     * so the START room is at row 1, column 0.
     * The END room (value 0) is at row 1, column 2.
     */
    public static final int[][] GRID = {
            {10,  8, 10,  9},
            {28,  1,  0, 12},   // 28 = 16 + 8 + 4 -> START room with doors UP and DOWN
            {12, 10,  9, 13},
            { 6,  5,  6,  5}
    };

    private Maze() {
        // utility class, no instances
    }

    public static int rows() {
        return GRID.length;
    }

    public static int cols() {
        return GRID[0].length;
    }

    /** Raw room value (may include the start marker bit). */
    public static int valueAt(int row, int col) {
        return GRID[row][col];
    }

    /** Door bits only (start marker bit 16 is removed). */
    public static int doorsAt(int row, int col) {
        return GRID[row][col] & DOOR_MASK;
    }

    public static boolean isEndRoom(int row, int col) {
        return GRID[row][col] == END_ROOM;
    }

    public static boolean isStartRoom(int row, int col) {
        return (GRID[row][col] & START_MARKER) != 0;
    }

    public static boolean inBounds(int row, int col) {
        return row >= 0 && row < rows() && col >= 0 && col < cols();
    }

    /**
     * Checks if the player can move from (row, col) in the direction
     * described by doorBit, landing on (row + dRow, col + dCol).
     *
     * A move is allowed only if:
     *  1) the current room's bitmask contains the door bit, AND
     *  2) the target cell is inside the grid (boundary validation).
     */
    public static boolean canMove(int row, int col, int doorBit, int dRow, int dCol) {
        if ((doorsAt(row, col) & doorBit) == 0) {
            return false; // no door in that direction
        }
        return inBounds(row + dRow, col + dCol);
    }

    /**
     * Finds the start room: the first cell whose value contains bit 16.
     * Falls back to (0,0) if no marker is present (should not happen
     * with the maze used in this app).
     *
     * @return int[]{row, col}
     */
    public static int[] findStart() {
        for (int r = 0; r < rows(); r++) {
            for (int c = 0; c < cols(); c++) {
                if ((GRID[r][c] & START_MARKER) != 0) {
                    return new int[]{r, c};
                }
            }
        }
        return new int[]{0, 0};
    }
}
