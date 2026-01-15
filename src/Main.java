public class Main {
    public static void main(String[] args) throws Exception {
        TicTacToe game = new TicTacToe();
        game.network = new NetworkClient(game);
    }
}
