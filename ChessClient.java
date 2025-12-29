import java.io.*;
import java.net.*;

public class ChessClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public void startConnection(String ip, int port) throws IOException {
        socket = new Socket(ip, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public void sendMove(String move) throws IOException {
        out.println(move);
        String response = in.readLine();
        System.out.println("Server response: " + response);
    }

    public void stopConnection() throws IOException {
        in.close();
        out.close();
        socket.close();
    }

    public static void main(String[] args) throws IOException {
        ChessClient client = new ChessClient();
        client.startConnection("127.0.0.1", 5555); // Connect to server at localhost:5555
        client.sendMove("e2e4"); // Send a sample move
        client.stopConnection();
    }
}
