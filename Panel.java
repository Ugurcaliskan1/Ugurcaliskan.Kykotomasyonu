package paket.arayuz;

import paket.veritabani.YurtDeposu;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import javax.swing.Timer;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import static paket.arayuz.Tema.*;

abstract class Panel extends JFrame {
    protected final YurtDeposu depo;
    private final JPanel menu = panel(new GridLayout(0, 1, 0, 6));
    private final JPanel icerik = panel(new BorderLayout());
    private final JLabel baslik = etiket("", 26, LACIVERT, true);
    private final JLabel bildirim = etiket(" ", 14, PETROL, true);
    private final Map<String, JButton> dugmeler = new LinkedHashMap<>();
    private final Map<String, Runnable> yukleyiciler = new HashMap<>();
    private final JButton yenile = ikincil("Yenile", this::yenile);
    private final JButton cikis = buton("Çıkış yap", new Color(0x245247), BEYAZ, this::cik);
    private boolean mesgul;
    private final Timer zamanlayici = new Timer(30000, e -> {
        if (isShowing() && isActive() && "Çamaşırhane".equals(baslik.getText()) && !mesgul)
            yenile();
    });

    Panel(YurtDeposu depo) {
        super(depo.kullanici().idare() ? "KYK Kampüs • İdare" : "KYK Kampüs • Öğrenci");
        this.depo = depo;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        var alan = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(950, alan.width), Math.min(630, alan.height)));
        setSize(Math.min(1260, alan.width), Math.min(840, alan.height));
        setLocationRelativeTo(null);
        JPanel sol = new JPanel(new BorderLayout(0, 18));
        sol.setBackground(LACIVERT);
        sol.setBorder(BorderFactory.createEmptyBorder(26, 16, 22, 16));
        sol.setPreferredSize(new Dimension(196, 0));
        var ust = panel(new BorderLayout(0, 32));
        var logo = panel(new GridLayout(2, 1, 0, 2));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        logo.add(etiket("KYK Kampüs", 23, BEYAZ, true));
        logo.add(etiket(depo.kullanici().idare() ? "İDARE PANELİ" : "ÖĞRENCİ PANELİ", 12, BAL, true));
        ust.add(logo, BorderLayout.NORTH);
        ust.add(menu);
        sol.add(ust, BorderLayout.NORTH);
        var profil = panel(new GridLayout(0, 1, 0, 4));
        var k = depo.kullanici();
        profil.add(etiket(k.tamAd(), 15, BEYAZ, true));
        if (!k.oda().isBlank())
            profil.add(etiket("Oda " + k.oda(), 14, NANE, false));
        profil.add(cikis);
        sol.add(profil, BorderLayout.SOUTH);
        add(sol, BorderLayout.WEST);

        JPanel sag = new JPanel(new BorderLayout(0, 16));
        sag.setBackground(ZEMIN);
        sag.setBorder(BorderFactory.createEmptyBorder(22, 26, 15, 26));
        JPanel bas = panel(new BorderLayout());
        bas.add(baslik);
        yenile.setBackground(BEYAZ);
        yenile.setIcon(new Simge("Yenile"));
        yenile.setIconTextGap(8);
        bas.add(yenile, BorderLayout.EAST);
        sag.add(bas, BorderLayout.NORTH);
        sag.add(icerik);
        sag.add(bildirim, BorderLayout.SOUTH);
        add(sag);
    }

    protected void sayfa(String ad, Runnable yukle) {
        JButton b = buton(ad, LACIVERT, BEYAZ, () -> ac(ad));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setIcon(new Simge(ad));
        b.setIconTextGap(12);
        b.setBorder(BorderFactory.createEmptyBorder(13, 14, 13, 10));
        menu.add(b);
        dugmeler.put(ad, b);
        yukleyiciler.put(ad, yukle);
    }

    protected void ac(String ad) {
        if (mesgul)
            return;
        bildirim.setText(" ");
        baslik.setText(ad);
        dugmeler.forEach((key, b) -> b.setBackground(key.equals(ad) ? PETROL : LACIVERT));
        if ("Çamaşırhane".equals(ad))
            zamanlayici.restart();
        else
            zamanlayici.stop();
        goster(etiket("Yükleniyor…", 15, GRI, false));
        yenile();
    }

    protected void yenile() {
        if (!mesgul)
            yukleyiciler.get(baslik.getText()).run();
    }

    protected void goster(JComponent parca) {
        icerik.removeAll();
        icerik.add(parca);
        icerik.revalidate();
        icerik.repaint();
    }

    private void bekle(boolean dolu) {
        mesgul = dolu;
        yenile.setEnabled(!dolu);
        cikis.setEnabled(!dolu);
        setCursor(Cursor.getPredefinedCursor(dolu ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    protected <T> void oku(Callable<T> is, Consumer<T> sonuc) {
        if (mesgul)
            return;
        bekle(true);
        calistir(is, deger -> {
            bekle(false);
            sonuc.accept(deger);
        }, e -> {
            bekle(false);
            goster(etiket("Sayfa yüklenemedi. Yenile düğmesini kullanın.", 15, KIRMIZI, true));
            uyar(hata(e));
        });
    }

    protected void kaydet(Callable<String> is) {
        if (mesgul)
            return;
        bekle(true);
        calistir(is, mesaj -> {
            bekle(false);
            bildirim.setText(mesaj);
            yenile();
        }, e -> {
            bekle(false);
            uyar(hata(e));
        });
    }

    protected void uyar(String text) {
        JOptionPane.showMessageDialog(this, text, "KYK", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean onay(Object icerik, String ad) {
        return !mesgul && JOptionPane.showConfirmDialog(this, icerik, ad, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void cik() {
        new GirisEkrani().setVisible(true);
        dispose();
    }

    @Override
    public void dispose() {
        zamanlayici.stop();
        super.dispose();
    }
}
