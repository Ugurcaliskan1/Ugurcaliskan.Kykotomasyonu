package paket.arayuz;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

record Simge(String tur) implements Icon {
    public int getIconWidth() {
        return 20;
    }

    public int getIconHeight() {
        return 20;
    }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        var b = (Graphics2D) g.create();
        b.translate(x, y);
        b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        b.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        b.setColor(c.getForeground());
        switch (tur) {
        case "Ana sayfa" -> {
            b.drawPolyline(new int[] { 1, 10, 19 }, new int[] { 9, 2, 9 }, 3);
            b.drawPolyline(new int[] { 4, 4, 8, 8, 12, 12, 16, 16 },
                    new int[] { 8, 18, 18, 12, 12, 18, 18, 8 }, 8);
        }
        case "Kantin", "Yemek menüsü" -> {
            b.drawRoundRect(2, 6, 13, 10, 5, 5);
            b.drawArc(12, 7, 6, 6, -90, 180);
            b.drawLine(6, 2, 6, 3);
            b.drawLine(10, 2, 10, 3);
            b.drawLine(2, 18, 17, 18);
        }
        case "Çamaşırhane" -> {
            b.drawRoundRect(3, 1, 14, 18, 4, 4);
            b.drawOval(6, 7, 8, 8);
            b.drawLine(6, 4, 9, 4);
        }
        case "Yenile" -> {
            b.drawArc(3, 3, 14, 14, 50, 290);
            b.drawLine(15, 2, 15, 6);
            b.drawLine(15, 6, 11, 6);
        }
        case "Kalp", "Favori" -> {
            Path2D p = new Path2D.Double();
            p.moveTo(10, 17);
            p.curveTo(-9, 5, 5, -1, 10, 6);
            p.curveTo(15, -1, 29, 5, 10, 17);
            if (tur.equals("Favori"))
                b.fill(p);
            else
                b.draw(p);
        }
        default -> {
            b.drawRoundRect(2, 2, 16, 13, 6, 6);
            b.drawLine(6, 15, 5, 18);
            b.drawLine(5, 18, 11, 15);
            b.drawLine(6, 7, 14, 7);
            b.drawLine(6, 10, 11, 10);
        }
        }
        b.dispose();
    }
}
