import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    
    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    /** Print the board */
    public void printBoard(Board board, Player me, Player opp) {
        System.out.println("\n   0 1 2 3 4 5 6 7");
        System.out.println("   ---------------");
        for (int r = 0; r < Board.SIZE; r++) {
            System.out.print(r + " |");
            for(int c = 0; c < Board.SIZE; c++) {
                char ch = board.at(r, c);
                System.out.print(ch + " ");
            }
            System.out.print("|\n");
        }
        System.out.println("   ---------------");
        System.out.println(me.getName() + "( " + me.getSymbol() + " )" + ": " + board.countTiles(me.getSymbol()));
        System.out.println(opp.getName() + "( " + opp.getSymbol() + " )" + ": " + board.countTiles(opp.getSymbol()));
    }

    /** Show our valid moves */
    public void showValidMoves(List<Move> validMoves) {
        System.out.println("Your Valid Moves:");
        int i = 0;
        for (Move move : validMoves) {
            System.out.println(i + ") " + move.toString());
            i++;
        }
    }

    /** Prompt the user for a move */
    public Move promptForMove(List<Move> validMoves) {
        while (true) {
            System.out.println("Enter the index of your move:");
            String input = scanner.nextLine();

            try {
                int index = Integer.parseInt(input.trim());

                if (index >= 0 && index < validMoves.size()) {
                    return validMoves.get(index);
                } else {
                    System.out.println("Invalid Choice - try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
