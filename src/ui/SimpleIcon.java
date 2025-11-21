package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class SimpleIcon implements Icon {
    public enum Type { BACK, SEARCH, ADD, PROFILE, SETTINGS, PAY, EDIT, DELETE }

    private final Type type;
    private final int size;
    private final Color color;

    public SimpleIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.translate(x, y);

        Stroke stdStroke = new BasicStroke(Math.max(1.5f, size / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        g2.setStroke(stdStroke);

        switch (type) {
            case BACK:
                Path2D back = new Path2D.Double();
                back.moveTo(size * 0.6, size * 0.2);
                back.lineTo(size * 0.3, size * 0.5);
                back.lineTo(size * 0.6, size * 0.8);
                g2.draw(back);
                g2.draw(new Line2D.Double(size * 0.3, size * 0.5, size * 0.9, size * 0.5));
                break;
            case SEARCH:
                int r = (int)(size * 0.35);
                g2.drawOval((int)(size * 0.1), (int)(size * 0.1), r * 2, r * 2);
                g2.draw(new Line2D.Double(size * 0.65, size * 0.65, size * 0.85, size * 0.85));
                break;
            case ADD:
                g2.draw(new Line2D.Double(size * 0.5, size * 0.2, size * 0.5, size * 0.8));
                g2.draw(new Line2D.Double(size * 0.2, size * 0.5, size * 0.8, size * 0.5));
                break;
            case SETTINGS:
                g2.drawOval((int)(size*0.35), (int)(size*0.35), (int)(size*0.3), (int)(size*0.3));
                Stroke gearStroke = new BasicStroke((float)(size*0.15), BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL);
                g2.setStroke(gearStroke);
                for(int i=0; i<6; i++) {
                    double angle = Math.toRadians(i * 60);
                    double x1 = size * 0.5 + Math.cos(angle) * size * 0.25;
                    double y1 = size * 0.5 + Math.sin(angle) * size * 0.25;
                    double x2 = size * 0.5 + Math.cos(angle) * size * 0.42;
                    double y2 = size * 0.5 + Math.sin(angle) * size * 0.42;
                    g2.draw(new Line2D.Double(x1, y1, x2, y2));
                }
                g2.setStroke(stdStroke);
                g2.drawOval((int)(size*0.25), (int)(size*0.25), (int)(size*0.5), (int)(size*0.5));
                break;
            case PAY:
                g2.drawRoundRect((int)(size*0.1), (int)(size*0.25), (int)(size*0.8), (int)(size*0.5), 5, 5);
                g2.drawLine((int)(size*0.1), (int)(size*0.4), (int)(size*0.9), (int)(size*0.4));
                break;
            case EDIT:
                Path2D pen = new Path2D.Double();
                pen.moveTo(size * 0.7, size * 0.2);
                pen.lineTo(size * 0.8, size * 0.3);
                pen.lineTo(size * 0.4, size * 0.7);
                pen.lineTo(size * 0.3, size * 0.7);
                pen.lineTo(size * 0.3, size * 0.6);
                pen.closePath();
                g2.draw(pen);
                break;
            case PROFILE:
                g2.drawArc((int)(size*0.2), (int)(size*0.6), (int)(size*0.6), (int)(size*0.4), 0, 180);
                g2.drawOval((int)(size*0.35), (int)(size*0.2), (int)(size*0.3), (int)(size*0.3));
                break;
            case DELETE:
                // Trash Can
                g2.draw(new Line2D.Double(size * 0.3, size * 0.2, size * 0.7, size * 0.2)); // Lid
                g2.draw(new Line2D.Double(size * 0.35, size * 0.2, size * 0.35, size * 0.15)); // Handle L
                g2.draw(new Line2D.Double(size * 0.65, size * 0.2, size * 0.65, size * 0.15)); // Handle R
                g2.draw(new Line2D.Double(size * 0.35, size * 0.15, size * 0.65, size * 0.15)); // Handle Top

                // Bin
                g2.draw(new Line2D.Double(size * 0.35, size * 0.2, size * 0.4, size * 0.85)); // Left side
                g2.draw(new Line2D.Double(size * 0.65, size * 0.2, size * 0.6, size * 0.85)); // Right side
                g2.draw(new Line2D.Double(size * 0.4, size * 0.85, size * 0.6, size * 0.85)); // Bottom
                break;
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() { return size; }
    @Override
    public int getIconHeight() { return size; }
}