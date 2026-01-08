import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final List<ClientRecord> clients;
    private final ReentrantLock clientsLock;

    public ClientHandler(Socket socket, List<ClientRecord> clients, ReentrantLock clientsLock) {
	this.socket = socket;
	this.clients = clients;
	this.clientsLock = clientsLock;
    }

    @Override
    public void run() {
	try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {
	    String line;
	    while ((line = in.readLine()) != null) {
		line = line.trim();
		if (line.isEmpty()) {
		    send(out, Protocol.ERR_MISSING, "Empty request");
		    continue;
		}

		String[] parts = line.split(Protocol.SEP);
		String cmd = parts[0];

		if (Protocol.CMD_DISCONNECT.equals(cmd)) {
		    send(out, Protocol.OK, "Disconnected");
		    break; // close socket
		}

		if (!Protocol.CMD_ORDER.equals(cmd)) {
		    send(out, Protocol.ERR_INVALID, "Unknown command");
		    continue;
		}

		// Expect: ORDER|name|id|item|qty => 5 parts
		if (parts.length < 5) {
		    send(out, Protocol.ERR_MISSING, "Missing fields");
		    continue;
		}

		String businessName = parts[1].trim();
		String businessId = parts[2].trim();
		String itemStr = parts[3].trim();
		String qtyStr = parts[4].trim();

		// Missing check (200)
		if (businessName.isEmpty() || businessId.isEmpty() || itemStr.isEmpty() || qtyStr.isEmpty()) {
		    send(out, Protocol.ERR_MISSING, "Missing data");
		    continue;
		}

		// Invalid check (202)
		if (!Protocol.isValidBusinessId(businessId)) {
		    send(out, Protocol.ERR_INVALID, "Business ID must be 5 digits");
		    continue;
		}

		int itemCode;
		int qty;
		try {
		    itemCode = Integer.parseInt(itemStr);
		    qty = Integer.parseInt(qtyStr);
		} catch (NumberFormatException ex) {
		    send(out, Protocol.ERR_INVALID, "Item and quantity must be numbers");
		    continue;
		}

		if (!Protocol.isValidItem(itemCode)) {
		    send(out, Protocol.ERR_INVALID, "Invalid item code");
		    continue;
		}

		if (qty <= 0) {
		    send(out, Protocol.ERR_INVALID, "Quantity must be positive");
		    continue;
		}

		// Update shared list with locking
		clientsLock.lock();
		try {
		    ClientRecord existing = findByBusinessId(businessId);

		    if (existing == null) {
			// New client
			ClientRecord rec = new ClientRecord(businessName, businessId);
			rec.addOrder(itemCode, qty);
			clients.add(rec);

			send(out, Protocol.OK, "New business added + order saved");
			System.out.println("Added: " + rec);
		    } else {
			// Existing client: check name matches (201)
			if (!existing.getBusinessName().equalsIgnoreCase(businessName)) {
			    send(out, Protocol.ERR_MISMATCH, "Business name does not match existing ID");
			} else {
			    existing.addOrder(itemCode, qty);
			    send(out, Protocol.OK, "Order updated");
			    System.out.println("Updated: " + existing);
			}
		    }
		} finally {
		    clientsLock.unlock();
		}
	    }

	} catch (IOException e) {
	    System.out.println("Client handler IO error: " + e.getMessage());
	} finally {
	    try {
		socket.close();
	    } catch (IOException ignored) {
	    }
	    System.out.println("Connection closed: " + socket.getRemoteSocketAddress());
	}
    }

    private ClientRecord findByBusinessId(String id) {
	for (ClientRecord c : clients) {
	    if (c.getBusinessId().equals(id))
		return c;
	}
	return null;
    }

    private void send(PrintWriter out, int code, String msg) {
	out.println(Protocol.CMD_RES + Protocol.SEP_RAW + code + Protocol.SEP_RAW + msg);
    }
}
