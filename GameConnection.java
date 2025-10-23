import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class GameConnection {

    Socket socket;
    BufferedReader in;
    PrintWriter out;
    
    public GameConnection (Socket socket) throws IOException {
        this.socket = socket;
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    /**
     * Each function here just sends out a subsequent message to the channel and to the opposing player
     * 
     */


    public void sendMove(int r, int c) throws IOException{
        out.println("MOVE:" + r + "," + c);
    }

    public void sendPass() {
        out.println("PASS");
    }

    public void sendResult(String result) {
        if (!result.equals("YOU WIN") &&
            !result.equals("YOU LOSE") &&
            !result.equals("DRAW")) {
            throw new IllegalArgumentException("Invalid result message: " + result);
        }

        out.println(result);
    }

    public void sendError() {
        out.println("ERROR");
    }

    public String readMessage() throws IOException {
        String line = in.readLine();
        if (line == null) {
            return null;
        }

        return line.trim();
    }

    public void close() {
        try {
            if (in != null) in.close();
        } catch (IOException ignored) {}

        if (out != null) out.close();

        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }

}
