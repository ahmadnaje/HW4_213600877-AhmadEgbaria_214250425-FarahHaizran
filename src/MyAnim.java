import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.io.BufferedReader;
import java.io.FileReader;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class MyAnim extends JPanel {

    private Letter letter1;
    private Letter letter2;

    public MyAnim() {
	letter1 = new Letter(loadPolygon("E.txt", 50, 100));
	letter2 = new Letter(loadPolygon("H.txt", 200, 100));

	Timer timer = new Timer(40, e -> {
	    letter1.update();
	    letter2.update();
	    repaint();
	});
	timer.start();
    }

    private Polygon loadPolygon(String file, int offsetX, int offsetY) {
	Polygon p = new Polygon();
	try (BufferedReader br = new BufferedReader(new FileReader("src/" + file))) {
	    String line;
	    while ((line = br.readLine()) != null) {
		String[] parts = line.split(",");
		int x = Integer.parseInt(parts[0]) + offsetX;
		int y = Integer.parseInt(parts[1]) + offsetY;
		p.addPoint(x, y);
	    }
	} catch (Exception e) {
	    System.out.println("Error loading file: " + file);
	}
	return p;
    }

    @Override
    protected void paintComponent(Graphics g) {
	super.paintComponent(g);
	letter1.draw((Graphics2D) g);
	letter2.draw((Graphics2D) g);
    }

    public static void main(String[] args) {
	JFrame frame = new JFrame("Dancing Letters");
	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	frame.setSize(500, 300);
	frame.add(new MyAnim());
	frame.setVisible(true);
    }
}
