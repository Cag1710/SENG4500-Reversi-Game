import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Random;
import java.nio.charset.StandardCharsets;

public final class Matchmaker {

    public static final int MIN_GAMEPLAY_PORT = 9000;
    public static final int MAX_GAMEPLAY_PORT = 9100;
    public static final int UDP_LISTEN_MS = 5000;
    public static final int TCP_LISTEN_MS = 5000;

    public record Result(
        Socket socket,
        boolean iAmPlayerOne,
        InetAddress peerAddress,
        int gameplayPort 
    ){}

    /** Find our peer, loop on udp for 5s, if no connection - start hosting our own, if no connection while hosting then loop back to udp listening */
    public static Result findPeer(InetAddress broadcastAddr, int broadcastPort) throws IOException {  

        while (true) {
            try (DatagramSocket udpSocket = new DatagramSocket(null)) {
                udpSocket.setReuseAddress(true);
                udpSocket.bind(new InetSocketAddress(broadcastPort));
                udpSocket.setSoTimeout(UDP_LISTEN_MS);

                byte[] buf = new byte[256];
                DatagramPacket packet = new DatagramPacket(buf, buf.length);

                System.out.println("[Matchmaker] Listening for NEW GAME broadcasts...");

                try {
                    udpSocket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8).trim();

                    if (msg.startsWith("NEW GAME:")) {
                        int gameplayPort = parsePort(msg.substring(9));
                        if (isValidGameplayPort(gameplayPort)) {

                            InetAddress senderAddr = packet.getAddress();

                            
                            
                            System.out.println("[Matchmaker] Found opponent at " + senderAddr + ":" + gameplayPort);
                            Socket conn = new Socket(senderAddr, gameplayPort);
                            return new Result(conn, false, senderAddr, gameplayPort);
                            
                        }
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("[Matchmaker] No broadcasts found, attempting to host...");
                }
            }
            int gameplayPort = pickRandomGameplayPort();
            try (ServerSocket serverSocket = new ServerSocket(gameplayPort)) {
                serverSocket.setSoTimeout(TCP_LISTEN_MS);

                sendNewGameBroadcast(broadcastAddr, broadcastPort, gameplayPort);
                System.out.println("[Matchmaker] Hosting on TCP port " + gameplayPort + " — waiting for a connection...");

                try {
                    Socket conn = serverSocket.accept();
                    System.out.println("[Matchmaker] Opponent Connected! You are Player 1.");
                    return new Result(conn, true, conn.getInetAddress(), gameplayPort);
                } catch (SocketTimeoutException e) {
                    System.out.println("[Matchmaker] No one connected, retrying...");
                } 
            }
        }
    }

    /** Random port */
    private static int pickRandomGameplayPort() {
        return MIN_GAMEPLAY_PORT + new Random().nextInt(MAX_GAMEPLAY_PORT - MIN_GAMEPLAY_PORT + 1);
    }

    /** Within the bounds of 9000-9100 */
    private static boolean isValidGameplayPort(int port) {
        return port >= MIN_GAMEPLAY_PORT && port <= MAX_GAMEPLAY_PORT;
    }

    private static int parsePort(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Send out a new game broadcast */
    private static void sendNewGameBroadcast(InetAddress broadcastAddr, int broadcastPort, int gameplayPort) throws IOException {
        String msg = "NEW GAME:" + gameplayPort;
        byte[] data = msg.getBytes(StandardCharsets.UTF_8);

        try (DatagramSocket ds = new DatagramSocket()) {
            ds.setBroadcast(true);
            DatagramPacket packet = new DatagramPacket(data, data.length, broadcastAddr, broadcastPort);
            ds.send(packet);
        }

        System.out.println("[Matchmaker] Broadcasted: " + msg + " to " + broadcastAddr.getHostAddress() + ":" + broadcastPort);
    }
}