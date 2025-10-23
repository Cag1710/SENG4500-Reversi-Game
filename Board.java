import java.util.ArrayList;
import java.util.List;

public class Board {
    
    public static final int SIZE = 8;
    public static final char EMPTY = '.';
    public static final char X = 'X';
    public static final char O = 'O';

    // 8 directions: N, NE, E, SE, S, SW, W, NW
    private static final int[][] DIRS = {
        {-1, 0}, {-1, 1}, {0, 1}, {1, 1},
        {1, 0},  {1, -1}, {0, -1}, {-1, -1}
    };

    private final char[][] grid = new char[SIZE][SIZE];

    public void initializeStandard() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                grid[r][c] = EMPTY;

        // initialize middle tiles
        int mid = SIZE / 2; // 4
        grid[mid-1][mid-1] = O; // (3,3)
        grid[mid-1][mid]   = X; // (3,4)
        grid[mid][mid-1]   = X; // (4,3)
        grid[mid][mid]     = O; // (4,4)
    }

    /** Queries **/
    public char at(int r, int c) { return grid[r][c]; }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    public static char opponentOf(char p) { return (p == X ? O : X); }

    /** Count tiles for given player symbol */
    public int countTiles(char player) {
        int n = 0;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (grid[r][c] == player) n++;
        return n;
    }

    /** Returns true if player has at least one valid move */
    public boolean hasAnyValidMove(char player) {
        return !getValidMoves(player).isEmpty();
    }

    /** Game is over if neither player has any moves */
    public boolean isGameOver() {
        return !hasAnyValidMove(X) && !hasAnyValidMove(O);
    }

    /** Returns the moves currently valid for the player */
    public List<Move> getValidMoves(char player) {
        List<Move> moves = new ArrayList<>();

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] != EMPTY) {
                    continue;
                }
                if (isValidMove(r, c, player)) {
                    moves.add(new Move(r, c));
                }
            }
        }

        return moves;
    }

    /** Checks if the move is valid  */
    public boolean isValidMove(int r, int c, char player) {

        // out of bounds
        if (!inBounds(r, c)) {
            return false;
        }

        // occupied cell check
        if (grid[r][c] != EMPTY) {
            return false;
        }

        char opp = opponentOf(player);

        for (int[] dir : DIRS) {
            // each pair is a direction
            int dr = dir[0];
            int dc = dir[1];

            // look at neighbour cell
            int row = r + dr;
            int col = c + dc;

            // if the first square in this direction is not an opp disc, skip the direction
            if (!inBounds(row, col) || grid[row][col] != opp) {
                continue;
            }

            // walk along the line as long as you see opp discs and arent out of bounds
            while (inBounds(row, col) && grid[row][col] == opp) {

                row += dr;
                col += dc;

            }

            // if still on the board and stopped at your own peice e.g. (your new piece, opp, your piece) then thats valid as well
            if (inBounds(row, col) && grid[row][col] == player) {
                return true;
            }
        }

        // checked every dir and didnt find a valid capture
        return false;
    }

    /** Applies the move */
    public void applyMove(int r, int c, char player) {
        grid[r][c] = player;

        char opp = opponentOf(player);

        for (int[] dir : DIRS) {
            int dr = dir[0];
            int dc = dir[1];

            int row = r + dr;
            int col = c + dc;

            if (!inBounds(row, col) || grid[row][col] != opp) {
                continue;
            }

            while (inBounds(row, col) && grid[row][col] == opp) {
                row += dr;
                col += dc;
            }

            if (!inBounds(row, col) || grid[row][col] != player) {
                continue;
            }

            int flipRow = r + dr;
            int flipCol = c + dc;
            while (flipRow != row || flipCol != col) {
                grid[flipRow][flipCol] = player;
                flipRow += dr;
                flipCol += dc;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("   0 1 2 3 4 5 6 7\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append(r).append("  ");
            for (int c = 0; c < SIZE; c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
