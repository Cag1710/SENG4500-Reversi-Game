import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;

public final class Reversi {

    private static final String MSG_MOVE   = "MOVE";
    private static final String MSG_PASS   = "PASS";
    private static final String MSG_WIN    = "YOU WIN";
    private static final String MSG_LOSE   = "YOU LOSE";
    private static final String MSG_DRAW   = "DRAW";
    private static final String MSG_ERROR  = "ERROR";

    private Player me;
    private Player opp;
    private Board board;
    private ConsoleUI ui;
    private GameConnection channel;
    
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Usage: java Reversi <BROADCAST_ADDR> <BROADCAST_PORT>");
            System.exit(1);
        }

        try {
            InetAddress bcastAddr = InetAddress.getByName(args[0]);
            int bcastPort = Integer.parseInt(args[1]);

            // Matchmaking: find peer and get connected TCP socket + role
            Matchmaker.Result mm = Matchmaker.findPeer(bcastAddr, bcastPort);

            // Build the Reversi app and run
            Reversi app = new Reversi();
            app.initialize(mm);
            app.runGameLoop();

        } catch (UnknownHostException e) {
            System.err.println("Invalid broadcast address: " + e.getMessage());
            System.exit(2);
        } catch (NumberFormatException e) {
            System.err.println("Broadcast port must be an integer.");
            System.exit(3);
        } catch (IOException e) {
            System.err.println("Networking error: " + e.getMessage());
            System.exit(4);
        }
    }

    private void initialize(Matchmaker.Result mm) throws IOException {
        this.channel = new GameConnection(mm.socket());

        this.board = new Board();
        board.initializeStandard();

        this.ui = new ConsoleUI();

        if (mm.iAmPlayerOne()) {
            this.me = new Player("You", 'X', true);
            this.opp = new Player("Opponent", 'O', false);
            me.setMyTurn(true);
            opp.setMyTurn(false);
        } else {
            this.me = new Player("You", 'O', true);
            this.opp = new Player("Opponent", 'X', false);
            me.setMyTurn(false);
            opp.setMyTurn(true);
        }

        System.out.printf("[Reversi] Connected to %s. You are %s (%c).%n",
                mm.peerAddress().getHostAddress(),
                mm.iAmPlayerOne() ? "Player 1" : "Player 2",
                me.getSymbol());
    }

    private void runGameLoop() throws IOException {

        while (true) {
            if (me.isMyTurn()) {
                doLocalTurn();
                me.setMyTurn(false);
                opp.setMyTurn(true);
            } else {
                doRemoteTurn();
                me.setMyTurn(true);
                opp.setMyTurn(false);
            }
        }
    }

    /** Our turn */
    private void doLocalTurn() throws IOException{

        ui.printBoard(board, this.me, this.opp);

        List<Move> moves = board.getValidMoves(me.getSymbol());

        if (moves.isEmpty()) {
            System.out.println("No Valid Moves - PASS");
            channel.sendPass();
            return;
        }

        ui.showValidMoves(moves);

        Move choice = ui.promptForMove(moves);

        board.applyMove(choice.getRow(), choice.getCol(), me.getSymbol());

        ui.printBoard(board, me, opp);

        channel.sendMove(choice.getRow(), choice.getCol());
        return;
    }

    /** Opposing players turn */
    private void doRemoteTurn() throws IOException {
        String line = channel.readMessage();

        if (line == null) {
            System.out.println("Peer disconnected");
            channel.close();
            System.exit(0);
        }

        line = line.trim();

        if (line.startsWith(MSG_MOVE)) {
            int[] coords = parseRowCol(line);

            if (coords == null) {
                channel.sendError();
                System.out.println("Protocol Error: bad MOVE format");
                channel.close();
                System.exit(0);
            }

            int r = coords[0];
            int c = coords[1];

            if (coords == null || !board.isValidMove(r, c, opp.getSymbol())) {
                channel.sendError();
                System.out.println("Protocol Error: bad MOVE");
                channel.close();
                System.exit(0);
            }

            board.applyMove(r, c, opp.getSymbol());
            ui.printBoard(board, me, opp);
            return;
        } else if (line.equals(MSG_PASS)) {
            List<Move> myMoves = board.getValidMoves(me.getSymbol());

            if (myMoves.isEmpty()) {
                int x = board.countTiles(Board.X);
                int o = board.countTiles(Board.O);
                String result = decideResult(board, me, x, o);
                channel.sendResult(result);
                System.out.printf("Final Score - X: %d | O: %d -> %s%n", x, o, result);
                channel.close();
                System.exit(0);
            } else {
                System.out.println("Opponent Passed - your turn");
                return;
            }
        } else if (line.equals(MSG_WIN) || line.equals(MSG_LOSE) || line.equals(MSG_DRAW)) {
            int x = board.countTiles(Board.X);
            int o = board.countTiles(Board.O);
            String result = decideResult(board, me, x, o);
            channel.sendResult(result);
            System.out.printf("Final Score - X: %d | O: %d -> %s%n", x, o, result);
            channel.close();
            System.exit(0);
        } else if (line.equals(MSG_ERROR)) {
            System.out.println("Peer reported ERROR - exiting");
            channel.close();
            System.exit(0);
        }
        channel.sendError();
        System.out.println("Unknown message - exiting");
        channel.close();
        System.exit(0);
    }

    private static int[] parseRowCol(String moveLine) {
        try {
            int colon = moveLine.indexOf(':');
            String coords = moveLine.substring(colon + 1);
            String[] parts = coords.split(",");
            int r = Integer.parseInt(parts[0].trim());
            int c = Integer.parseInt(parts[1].trim());
            return new int[]{r, c};
        } catch (Exception e) {
            return null;
        }
    }

    /** Decide who wins */
    private static String decideResult(Board board, Player player, int x, int o) {

        if (player.getSymbol() == 'X') {
            if (x > o) return MSG_WIN;
            if (x < o) return MSG_LOSE;
            return MSG_DRAW;
        }
        if (o > x) return MSG_WIN;
        if (o < x) return MSG_LOSE;
        return MSG_DRAW;
    }
}
