import java.io.*;
import java.net.*;

public class TicTacToeServer {

    private static final int PORT = 5000;
    private static ClientHandler[] players = new ClientHandler[2];
    private static int currentPlayer = 0;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server avviato...");

        for (int i = 0; i < 2; i++) {
            Socket socket = serverSocket.accept();
            players[i] = new ClientHandler(socket, i);
            players[i].start();
            players[i].send("START " + (i == 0 ? "X" : "O"));
        }
    }

    static synchronized void broadcastMove(int r, int c) {
        for (ClientHandler p : players) {
            p.send("MOVE " + r + " " + c);
        }
        currentPlayer = 1 - currentPlayer;
    }

    static class ClientHandler extends Thread {
        Socket socket;
        BufferedReader in;
        PrintWriter out;
        int id;

        ClientHandler(Socket socket, int id) throws IOException {
            this.socket = socket;
            this.id = id;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        void send(String msg) {
            out.println(msg);
        }

        public void run() {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.startsWith("MOVE") && id == currentPlayer) {
                        String[] parts = msg.split(" ");
                        int r = Integer.parseInt(parts[1]);
                        int c = Integer.parseInt(parts[2]);
                        broadcastMove(r, c);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
