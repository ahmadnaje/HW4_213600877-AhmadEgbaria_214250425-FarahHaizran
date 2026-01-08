import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

public class GUIClient extends JFrame {

    // UI
    private JTextField txtBusinessName;
    private JTextField txtBusinessId;
    private JComboBox<String> cmbItem;
    private JSpinner spnQty;

    private JButton btnSend;
    private JButton btnDisconnect;

    private JLabel lblStatus;

    // Networking
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public GUIClient() {
	super("GUIClient - Orders");

	buildUI();
	connectToServer();

	setSize(520, 320);
	setLocationRelativeTo(null);
	setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	setVisible(true);
    }

    private void buildUI() {
	setLayout(new BorderLayout(10, 10));

	JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
	form.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

	txtBusinessName = new JTextField();
	txtBusinessId = new JTextField();

	cmbItem = new JComboBox<>(new String[] { "1 - Sunglasses", "2 - Belt", "3 - Scarf" });

	spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));

	form.add(new JLabel("Business Name:"));
	form.add(txtBusinessName);

	form.add(new JLabel("Business ID (5 digits):"));
	form.add(txtBusinessId);

	form.add(new JLabel("Item:"));
	form.add(cmbItem);

	form.add(new JLabel("Quantity:"));
	form.add(spnQty);

	// Buttons
	JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
	btnSend = new JButton("Send");
	btnDisconnect = new JButton("Disconnect");
	btnDisconnect.setVisible(false); // visible only after success 100

	buttons.add(btnSend);
	buttons.add(btnDisconnect);

	// Status
	lblStatus = new JLabel("Status: Connected to server (if successful)");
	lblStatus.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));

	add(form, BorderLayout.CENTER);
	add(buttons, BorderLayout.SOUTH);
	add(lblStatus, BorderLayout.NORTH);

	// Actions
	btnSend.addActionListener(e -> sendOrder());
	btnDisconnect.addActionListener(e -> disconnect());
    }

    private void connectToServer() {
	try {
	    socket = new Socket("localhost", 9999);
	    in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
	    out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
	    setStatus("Connected to CentralServer: localhost:9999");
	} catch (IOException e) {
	    setStatus("ERROR: Cannot connect to server: " + e.getMessage());
	    btnSend.setEnabled(false);
	}
    }

    private void sendOrder() {
	if (socket == null || socket.isClosed()) {
	    setStatus("ERROR: Not connected.");
	    return;
	}

	String name = txtBusinessName.getText().trim();
	String id = txtBusinessId.getText().trim();
	int qty = (int) spnQty.getValue();

	// parse itemCode from "1 - Sunglasses"
	String itemText = (String) cmbItem.getSelectedItem();
	int itemCode = Integer.parseInt(itemText.substring(0, 1));

	// Build request
	String req = Protocol.CMD_ORDER + Protocol.SEP_RAW + name + Protocol.SEP_RAW + id + Protocol.SEP_RAW + itemCode
		+ Protocol.SEP_RAW + qty;

	out.println(req);

	// Read response
	try {
	    String resp = in.readLine();
	    if (resp == null) {
		setStatus("ERROR: Server closed connection.");
		return;
	    }
	    handleServerResponse(resp);
	} catch (IOException e) {
	    setStatus("ERROR reading server response: " + e.getMessage());
	}
    }

    private void handleServerResponse(String resp) {
	// Expected: RES|code|message
	String[] parts = resp.split(Protocol.SEP);

	if (parts.length < 3 || !Protocol.CMD_RES.equals(parts[0])) {
	    setStatus("ERROR: Invalid response: " + resp);
	    return;
	}

	int code;
	try {
	    code = Integer.parseInt(parts[1]);
	} catch (NumberFormatException e) {
	    setStatus("ERROR: Invalid code in response: " + resp);
	    return;
	}

	String message = parts[2];

	if (code == Protocol.OK) {
	    setStatus("SUCCESS (100): " + message);
	    btnDisconnect.setVisible(true); // show only after success
	} else if (code == Protocol.ERR_MISSING) {
	    showError("200 - Missing data", message);
	} else if (code == Protocol.ERR_MISMATCH) {
	    showError("201 - Business name/ID mismatch", message);
	} else if (code == Protocol.ERR_INVALID) {
	    showError("202 - Invalid data", message);
	} else {
	    showError("Unknown error code", resp);
	}
    }

    private void showError(String title, String msg) {
	setStatus("ERROR: " + title + " -> " + msg);
	JOptionPane.showMessageDialog(this, msg, title, JOptionPane.ERROR_MESSAGE);
	// Do NOT show disconnect button on error
    }

    private void disconnect() {
	if (socket == null) {
	    dispose();
	    return;
	}

	try {
	    // Send disconnect message
	    String id = txtBusinessId.getText().trim();
	    out.println(Protocol.CMD_DISCONNECT + Protocol.SEP_RAW + id);

	    // (optional) read server ack
	    String resp = in.readLine();
	    if (resp != null)
		setStatus("Disconnected: " + resp);

	} catch (Exception ignored) {
	} finally {
	    try {
		socket.close();
	    } catch (IOException ignored) {
	    }
	    dispose(); // close window
	}
    }

    private void setStatus(String text) {
	lblStatus.setText("Status: " + text);
    }

    public static void main(String[] args) {
	SwingUtilities.invokeLater(GUIClient::new);
    }
}
