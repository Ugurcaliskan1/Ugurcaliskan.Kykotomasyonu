package paket.arayuz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

final class Tema {
    static final Color LACIVERT = new Color(0x103831);
    static final Color PETROL = new Color(0x147454);
    static final Color NANE = new Color(0xE0F3E7);
    static final Color GRI = new Color(0x516961);
    static final Color ZEMIN = new Color(0xF5F6F1);
    static final Color CIZGI = new Color(0xDCE4DA);
    static final Color BEYAZ = Color.WHITE;
    static final Color KIRMIZI = new Color(0xA5313B);
    static final Color BAL = new Color(0xE5F498);

    private Tema() {
    }

    static Font font(int boyut, boolean kalin) {
        return new Font("Segoe UI", kalin ? Font.BOLD : Font.PLAIN, boyut);
    }

    static JLabel etiket(String metin, int boyut, Color renk, boolean kalin) {
        JLabel l = new JLabel();
        l.putClientProperty("html.disable", true);
        l.setText(metin);
        l.setFont(font(boyut, kalin));
        l.setForeground(renk);
        return l;
    }

    static JPanel panel(LayoutManager duzen) {
        JPanel p = new JPanel(duzen);
        p.setOpaque(false);
        return p;
    }

    static JPanel satir(Component... parcalar) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEADING, 7, 0));
        for (Component c : parcalar)
            p.add(c);
        return p;
    }

    static JPanel kart(LayoutManager duzen, int bosluk) {
        JPanel p = new JPanel(duzen) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D b = (Graphics2D) g.create();
                b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                b.setColor(BEYAZ);
                b.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                b.setColor(CIZGI);
                b.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                b.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(bosluk, bosluk, bosluk, bosluk));
        return p;
    }

    static JButton buton(String ad, Color zemin, Color yazi, Runnable islem) {
        JButton dugme = buton(ad, zemin, yazi);
        dugme.addActionListener(e -> islem.run());
        return dugme;
    }

    static JButton buton(String ad, Color zemin, Color yazi) {
        JButton b = new JButton(ad) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D) g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color renk = getBackground();
                if (!isEnabled())
                    renk = CIZGI;
                else if (getModel().isPressed())
                    renk = renk.darker();
                else if (getModel().isRollover())
                    renk = new Color((renk.getRed() * 9 + 43) / 10, (renk.getGreen() * 9 + 126) / 10,
                            (renk.getBlue() * 9 + 119) / 10);
                a.setColor(renk);
                a.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (isFocusOwner()) {
                    a.setColor(getForeground());
                    a.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 10, 10);
                }
                a.dispose();
                super.paintComponent(g);
            }
        };
        b.setBackground(zemin);
        b.setForeground(yazi);
        b.setFont(font(14, true));
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setRolloverEnabled(true);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JButton birincil(String ad, Runnable islem) {
        return buton(ad, PETROL, BEYAZ, islem);
    }

    static JButton ikincil(String ad, Runnable islem) {
        return buton(ad, ZEMIN, LACIVERT, islem);
    }

    static <T extends javax.swing.text.JTextComponent> T alan(T c) {
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(CIZGI),
                new EmptyBorder(10, 12, 10, 12)));
        c.setFont(font(15, false));
        c.setForeground(LACIVERT);
        c.setSelectionColor(NANE);
        c.setSelectedTextColor(LACIVERT);
        return c;
    }

    static JTextArea metin(int satir) {
        var t = alan(new JTextArea(satir, 28));
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        return t;
    }

    static JScrollPane kaydir(Component ic) {
        JScrollPane sp = new JScrollPane(ic);
        sp.setBorder(null);
        sp.getViewport().setBackground(BEYAZ);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        return sp;
    }

    static JTable tablo(String... basliklar) {
        DefaultTableModel model = new DefaultTableModel(basliklar, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 0 ? Integer.class : String.class;
            }
        };
        JTable t = new JTable(model);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setShowGrid(false);
        t.setRowHeight(43);
        t.setFont(font(14, false));
        t.setForeground(LACIVERT);
        t.setSelectionBackground(NANE);
        t.setSelectionForeground(PETROL);
        t.setAutoCreateRowSorter(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(font(13, true));
        t.getTableHeader().setPreferredSize(new Dimension(0, 35));
        t.getColumnModel().getColumn(0).setMaxWidth(65);
        t.setDefaultRenderer(String.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object v, boolean sel, boolean focus,
                    int r, int c) {
                putClientProperty("html.disable", true);
                super.getTableCellRendererComponent(table, v, sel, focus, r, c);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setBackground(sel ? NANE : r % 2 == 0 ? BEYAZ : ZEMIN);
                return this;
            }
        });
        return t;
    }

    static String hata(Throwable t) {
        if (t instanceof IllegalArgumentException || t instanceof SecurityException)
            return t.getMessage();
        if (t instanceof java.io.IOException)
            return "Görsel okunamadı veya kaydedilemedi. Başka bir dosya seçin.";
        if (t instanceof java.sql.SQLException)
            return "Veritabanı işlemi tamamlanamadı. Bağlantıyı kontrol edip tekrar deneyin.";
        return "İşlem tamamlanamadı. Lütfen tekrar deneyin.";
    }

    // Yalnızca veri işi arka planda yürür. Bileşenler Swing olay kuyruğunda güncellenir.
    static <T> void calistir(Callable<T> gorev, Consumer<T> tamam, Consumer<Throwable> hata) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return gorev.call();
            }

            @Override
            protected void done() {
                try {
                    tamam.accept(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable neden = e.getCause();
                    if (!(neden instanceof IllegalArgumentException))
                        neden.printStackTrace();
                    hata.accept(neden);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    hata.accept(e);
                }
            }
        }.execute();
    }
}
