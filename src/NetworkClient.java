import javax.swing.*;
import java.io.*;
import java.net.*;

public class  NetworkClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private TicTacToe game;

    public NetworkClient(TicTacToe game) throws IOException {
        this.game = game;
        socket = new Socket("localhost", 5000);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        listen();
    }

    public void sendMove(int r, int c) {
        out.println("MOVE " + r + " " + c);
    }

    private void listen() {
        new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    handleMessage(msg);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void handleMessage(String msg) {
        if (msg.startsWith("START")) {
            String symbol = msg.split(" ")[1];
            SwingUtilities.invokeLater(() -> game.setPlayer(symbol));
        }
        else if (msg.startsWith("MOVE")) {
            String[] p = msg.split(" ");
            int r = Integer.parseInt(p[1]);
            int c = Integer.parseInt(p[2]);
            SwingUtilities.invokeLater(() -> game.remoteMove(r, c));
        }
    }

}
