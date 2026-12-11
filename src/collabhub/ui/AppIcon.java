package collabhub.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** The CollabHub app icon, drawn programmatically. */
public final class AppIcon {
    private AppIcon() {}

    public static Image create() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        paint(g, 64);
        g.dispose();
        return img;
    }

    public static void paint(Graphics2D g2, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double s = size / 64.0;
        g2.scale(s, s);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x6366F1), 64, 64, new Color(0x8B5CF6)));
        g2.fill(new RoundRectangle2D.Double(2, 2, 60, 60, 18, 18));
        // Three connected nodes = collaboration
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(22, 24, 42, 20);
        g2.drawLine(22, 24, 32, 44);
        g2.drawLine(42, 20, 32, 44);
        g2.fillOval(15, 17, 14, 14);
        g2.fillOval(35, 13, 14, 14);
        g2.fillOval(25, 37, 14, 14);
    }

    public static class IconImpl implements Icon {
        private final int size;
        public IconImpl(int size) { this.size = size; }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            paint(g2, size);
            g2.dispose();
        }
    }
}
