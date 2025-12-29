import java.io.*;
import java.net.*;

public class ChessServer {
    private ServerSocket serverSocket;
    private Socket clientSocket;
    private PrintWriter out;
    private BufferedReader in;

    public void start(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Server started. Waiting for client to connect...");
        clientSocket = serverSocket.accept();
        System.out.println("Client connected!");

        out = new PrintWriter(clientSocket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        String move;
        while ((move = in.readLine()) != null) {
            System.out.println("Received move: " + move);
            // Process the move and update the game state
            // Send the updated game state back to the client
            out.println("Move received: " + move);
        }
    }

    public void stop() throws IOException {
        in.close();
        out.close();
        clientSocket.close();
        serverSocket.close();
    }

    public static void main(String[] args) throws IOException {
        ChessServer server = new ChessServer();
        server.start(5555); // Start server on port 5555
    }
}
