package paket.arayuz;

import java.awt.*;
import javax.swing.JPanel;
import static paket.arayuz.Tema.*;

/** Pencere boyutuna göre ölçeklenen kampüs çizimi. */
final class YurtResmi extends JPanel {
    YurtResmi() {
        setBackground(LACIVERT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var a = (Graphics2D) g.create();
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double s = Math.min(getWidth() / 400.0, Math.max(1, getHeight() - 180) / 322.0);
        a.translate((getWidth() - 400 * s) / 2, getHeight() - s * 322);
        a.scale(s, s);
        a.setPaint(new GradientPaint(0, 0, LACIVERT, 0, 300, new Color(0x498270)));
        a.fillRect(0, 0, 400, 322);
        a.setColor(new Color(0xFFCB79));
        a.fillOval(231, 34, 118, 118);
        a.setColor(new Color(0x477782));
        for (int x = 0; x < 400; x += 36) {
            int h = 30 + (x * 7) % 69;
            a.fillRect(x, 216 - h, 34, h);
        }
        a.setColor(new Color(0x0E424D));
        a.fillOval(-70, 177, 550, 260);
        for (int k = 0; k < 3; k++) {
            int x = 42 + k * 94, y = new int[] { 135, 74, 112 }[k];
            a.setColor(new Color(0xD6E9DC));
            a.fillRect(x, y, 94, 256 - y);
            a.setColor(new Color(0x5B9291));
            a.fillRect(x + 74, y, 20, 256 - y);
            a.setColor(new Color(0x0C3845));
            a.fillRect(x - 2, y - 4, 98, 6);
            for (int j = y + 16; j < 228; j += 29)
                for (int i = 0; i < 3; i++) {
                    a.setColor(new Color(0x255463));
                    a.fillRect(x + 10 + i * 21, j, 13, 18);
                    if ((j + i + k) % 3 == 0) {
                        a.setColor(new Color(0xFFCB79));
                        a.fillRect(x + 11 + i * 21, j + 1, 11, 14);
                    }
                }
        }
        a.setColor(new Color(0x0B3443));
        a.fillRect(147, 206, 58, 50);
        a.setColor(new Color(0xFFCB79));
        a.fillRect(155, 215, 19, 41);
        a.fillRect(178, 215, 19, 41);
        a.setColor(new Color(0x81B7A7));
        a.fill(new Polygon(new int[] { 155, 197, 252, 95 }, new int[] { 256, 256, 322, 322 }, 4));
        for (int x : new int[] { 17, 54, 101, 270, 327, 370 }) {
            int y = 267 + x % 19, h = 50 + (x * 7) % 72;
            a.setColor(new Color(0x102F43));
            a.fillRect(x - 3, y - h / 2, 6, h / 2);
            a.setColor(new Color(x % 2 == 0 ? 0x168475 : 0x39AB8E));
            a.fillRoundRect(x - 18, y - h, 36, h - 20, 36, 36);
            a.setColor(new Color(0x196660));
            a.drawLine(x, y - h + 17, x, y - 20);
        }
        a.setColor(new Color(0x0F3542));
        a.fillOval(-100, 275, 227, 100);
        a.fillOval(233, 283, 255, 100);
        a.dispose();
    }
}
