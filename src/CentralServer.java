import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class CentralServer {
    private static final int PORT = 9999;

    // Shared state
    private final List<ClientRecord> clients = new ArrayList<>();
    private final ReentrantLock clientsLock = new ReentrantLock();

    public void start() {
	try (ServerSocket serverSocket = new ServerSocket(PORT)) {
	    System.out.println("CentralServer started on port " + PORT);

	    while (true) {
		Socket clientSocket = serverSocket.accept();
		System.out.println("New connection: " + clientSocket.getRemoteSocketAddress());

		ClientHandler handler = new ClientHandler(clientSocket, clients, clientsLock);
		handler.start(); // thread per client
	    }
	} catch (IOException e) {
	    System.out.println("Server error: " + e.getMessage());
	}
    }

    public static void main(String[] args) {
	new CentralServer().start();
    }
}
