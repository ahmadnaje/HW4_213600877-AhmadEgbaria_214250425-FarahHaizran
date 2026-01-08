import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;

public class Letter {

    private Polygon polygon;
    private Color color = Color.RED;

    private double angle = 0;
    private double scale = 1.0;
    private int dx = 2;

    public Letter(Polygon polygon) {
	this.polygon = polygon;
    }

    public void update() {
	// תזוזה
	polygon.translate(dx, 0);
	if (polygon.getBounds().x > 400 || polygon.getBounds().x < 0)
	    dx = -dx;

	// סיבוב
	angle += 0.05;

	// שינוי גודל
	scale += 0.01;
	if (scale > 1.3)
	    scale = 0.8;

	// שינוי צבע
	color = new Color((int) (Math.random() * 255), (int) (Math.random() * 255), (int) (Math.random() * 255));
    }

    public void draw(Graphics2D g2) {
	AffineTransform old = g2.getTransform();

	Rectangle b = polygon.getBounds();
	g2.translate(b.getCenterX(), b.getCenterY());
	g2.rotate(angle);
	g2.scale(scale, scale);
	g2.translate(-b.getCenterX(), -b.getCenterY());

	g2.setColor(color);
	g2.fillPolygon(polygon);

	g2.setTransform(old);
    }
}
