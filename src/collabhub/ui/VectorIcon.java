package collabhub.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Crisp line icons drawn with Java2D — no image files needed. */
public class VectorIcon implements Icon {
    private final String name;
    private final int size;
    private final Color color;

    public VectorIcon(String name, int size, Color color) {
        this.name = name;
        this.size = size;
        this.color = color;
    }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double s = size / 24.0;
        g2.scale(s, s);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (name) {
            case "home":
                g2.draw(new Line2D.Double(3, 11, 12, 3));
                g2.draw(new Line2D.Double(12, 3, 21, 11));
                g2.draw(new RoundRectangle2D.Double(5.5, 10, 13, 10.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(10, 14.5, 4, 6, 1.5, 1.5));
                break;
            case "compass":
                g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D needle = new Path2D.Double();
                needle.moveTo(15.5, 8.5); needle.lineTo(13.4, 13.4); needle.lineTo(8.5, 15.5);
                needle.lineTo(10.6, 10.6); needle.closePath();
                g2.fill(needle);
                break;
            case "folder":
                g2.draw(new RoundRectangle2D.Double(3, 6, 18, 14, 2.5, 2.5));
                g2.draw(new Line2D.Double(3, 9, 10, 9));
                g2.draw(new Line2D.Double(10, 9, 12, 6));
                break;
            case "inbox":
                g2.draw(new RoundRectangle2D.Double(3, 4.5, 18, 15, 2.5, 2.5));
                g2.draw(new Line2D.Double(3, 13, 8.5, 13));
                g2.draw(new Line2D.Double(8.5, 13, 10.5, 16));
                g2.draw(new Line2D.Double(10.5, 16, 13.5, 16));
                g2.draw(new Line2D.Double(13.5, 16, 15.5, 13));
                g2.draw(new Line2D.Double(15.5, 13, 21, 13));
                break;
            case "chat":
                g2.draw(new RoundRectangle2D.Double(3, 4.5, 18, 13, 4, 4));
                Path2D tail = new Path2D.Double();
                tail.moveTo(8, 17.2); tail.lineTo(8, 21); tail.lineTo(12.4, 17.4);
                g2.draw(tail);
                g2.fill(new Ellipse2D.Double(7.4, 9.8, 2, 2));
                g2.fill(new Ellipse2D.Double(11, 9.8, 2, 2));
                g2.fill(new Ellipse2D.Double(14.6, 9.8, 2, 2));
                break;
            case "user":
                g2.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g2.draw(new Arc2D.Double(4.5, 13, 15, 15, 0, 180, Arc2D.OPEN));
                break;
            case "users":
                g2.draw(new Ellipse2D.Double(6, 4.5, 7, 7));
                g2.draw(new Arc2D.Double(2.5, 13, 14, 12, 0, 180, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(14.5, 5.5, 6, 6, 270, 180, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(15.5, 13.5, 7, 10, 0, 100, Arc2D.OPEN));
                break;
            case "logout":
                g2.draw(new Arc2D.Double(3, 3, 13, 18, 60, 240, Arc2D.OPEN));
                g2.draw(new Line2D.Double(12, 12, 21, 12));
                g2.draw(new Line2D.Double(18, 8.5, 21, 12));
                g2.draw(new Line2D.Double(18, 15.5, 21, 12));
                break;
            case "plus":
                g2.draw(new Line2D.Double(12, 5, 12, 19));
                g2.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            case "search":
                g2.draw(new Ellipse2D.Double(4, 4, 12.5, 12.5));
                g2.draw(new Line2D.Double(15.5, 15.5, 20.5, 20.5));
                break;
            case "send":
                Path2D plane = new Path2D.Double();
                plane.moveTo(3.5, 11.5); plane.lineTo(20.5, 4); plane.lineTo(14.5, 20.5);
                plane.lineTo(11, 13.5); plane.closePath();
                g2.draw(plane);
                g2.draw(new Line2D.Double(11, 13.5, 20.5, 4));
                break;
            case "check":
                g2.draw(new Line2D.Double(5, 12.5, 10, 17.5));
                g2.draw(new Line2D.Double(10, 17.5, 19, 7));
                break;
            case "x":
                g2.draw(new Line2D.Double(6, 6, 18, 18));
                g2.draw(new Line2D.Double(18, 6, 6, 18));
                break;
            case "edit":
                g2.draw(new RoundRectangle2D.Double(4, 4, 13, 13, 2, 2));
                g2.draw(new Line2D.Double(12.5, 5.5, 18.5, 11.5));
                g2.draw(new Line2D.Double(11, 17, 20, 8));
                break;
            case "trash":
                g2.draw(new Line2D.Double(4, 7, 20, 7));
                g2.draw(new RoundRectangle2D.Double(6, 7, 12, 14, 2, 2));
                g2.draw(new Line2D.Double(9.5, 4, 14.5, 4));
                g2.draw(new Line2D.Double(10, 11, 10, 17));
                g2.draw(new Line2D.Double(14, 11, 14, 17));
                break;
            case "star":
                Path2D star = new Path2D.Double();
                double[] xs = {12, 14.6, 20.2, 15.9, 17.3, 12, 6.7, 8.1, 3.8, 9.4};
                double[] ys = {3, 8.6, 9.2, 13.2, 19, 15.8, 19, 13.2, 9.2, 8.6};
                star.moveTo(xs[0], ys[0]);
                for (int i = 1; i < xs.length; i++) star.lineTo(xs[i], ys[i]);
                star.closePath();
                g2.draw(star);
                break;
            case "spark":
                Path2D sp = new Path2D.Double();
                sp.moveTo(12, 3); sp.quadTo(13.2, 10.8, 21, 12); sp.quadTo(13.2, 13.2, 12, 21);
                sp.quadTo(10.8, 13.2, 3, 12); sp.quadTo(10.8, 10.8, 12, 3); sp.closePath();
                g2.fill(sp);
                break;
            case "back":
                g2.draw(new Line2D.Double(19, 12, 5, 12));
                g2.draw(new Line2D.Double(10, 6.5, 5, 12));
                g2.draw(new Line2D.Double(10, 17.5, 5, 12));
                break;
            case "clock":
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Line2D.Double(12, 7.5, 12, 12));
                g2.draw(new Line2D.Double(12, 12, 15.5, 14));
                break;
            case "cap":
                Path2D cap = new Path2D.Double();
                cap.moveTo(2.5, 9.5); cap.lineTo(12, 5); cap.lineTo(21.5, 9.5); cap.lineTo(12, 14); cap.closePath();
                g2.draw(cap);
                g2.draw(new Arc2D.Double(6.5, 10.5, 11, 8, 180, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Double(21.5, 9.5, 21.5, 15));
                break;
            default:
                g2.draw(new Ellipse2D.Double(4, 4, 16, 16));
        }
        g2.dispose();
    }
}
