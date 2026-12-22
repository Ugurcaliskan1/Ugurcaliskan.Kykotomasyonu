package paket.arayuz;

import paket.model.*;
import paket.veritabani.YurtDeposu;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static paket.arayuz.Tema.*;

public final class OgrenciAnaEkrani extends Panel {
    public OgrenciAnaEkrani(YurtDeposu depo) {
        super(depo);
        sayfa("Ana sayfa", () -> oku(depo::menu, this::anaSayfa));
        sayfa("Kantin", () -> Katalog.ac(this, null));
        sayfa("Çamaşırhane", () -> oku(depo::makineler, this::makineler));
        sayfa("Teknik destek", () -> oku(depo::talepler, talepler -> goster(new TalepEkrani(this, talepler).sayfa())));
        ac("Ana sayfa");
    }

    private void anaSayfa(String menu) {
        var p = panel(new BorderLayout(0, 20));
        var ust = kart(new BorderLayout(0, 16), 24);
        DateTimeFormatter tarih = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR"));
        String bugun = LocalDate.now().format(tarih);
        ust.add(etiket(bugun, 15, PETROL, true), BorderLayout.NORTH);
        var baslik = panel(new GridLayout(2, 1, 0, 4));
        baslik.add(etiket("Merhaba, " + depo.kullanici().ad(), 27, LACIVERT, true));
        baslik.add(etiket("Yurt hizmetleri", 15, GRI, false));
        ust.add(baslik);
        var hizmetler = panel(new GridLayout(1, 3, 12, 0));
        for (String ad : List.of("Kantin", "Çamaşırhane", "Teknik destek")) {
            var b = birincil(ad + "   →", () -> ac(ad));
            b.setPreferredSize(new Dimension(160, 70));
            hizmetler.add(b);
        }
        ust.add(hizmetler, BorderLayout.SOUTH);
        p.add(ust, BorderLayout.NORTH);
        var yemek = kart(new BorderLayout(0, 15), 24);
        yemek.add(etiket("Günün menüsü", 20, LACIVERT, true), BorderLayout.NORTH);
        var liste = metin(4);
        liste.setText(menu.isBlank() ? "Bugünün menüsü henüz yayımlanmadı." : menu);
        liste.setEditable(false);
        liste.setCaretPosition(0);
        liste.setBorder(null);
        yemek.add(kaydir(liste));
        p.add(yemek);
        goster(p);
    }

    private void makineler(Map<Integer, CamasirMakinesi> dolu) {
        var p = kart(new BorderLayout(0, 18), 20);
        int bos = CamasirMakinesi.ADET - dolu.size();
        p.add(etiket(bos + " uygun    /    " + dolu.size() + " kullanımda     •     Yıkama süresi "
                + CamasirMakinesi.SURE_DK + " dakika", 15, LACIVERT, true), BorderLayout.NORTH);
        var grid = panel(new GridLayout(0, 5, 9, 9));
        for (int no = 1; no <= CamasirMakinesi.ADET; no++) {
            grid.add(makineDugmesi(no, dolu.get(no)));
        }
        p.add(grid);
        p.add(etiket("Başlatmak için uygun bir makine seçin. Liste 30 saniyede bir yenilenir.", 13, GRI,
                false), BorderLayout.SOUTH);
        goster(p);
    }

    private JButton makineDugmesi(int no, CamasirMakinesi makine) {
        String durum = "Uygun";
        Color zemin = NANE;
        Color yazi = PETROL;
        if (makine != null) {
            durum = makine.kalanDakika() + " dk";
            zemin = new Color(0xFFF0D9);
            yazi = new Color(0x84450B);
        }
        JButton dugme = buton("M" + no + "  ·  " + durum, zemin, yazi, () -> makineSec(no, makine));
        dugme.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        return dugme;
    }

    private void makineSec(int no, CamasirMakinesi m) {
        if (m != null) {
            JOptionPane.showMessageDialog(this, "Kalan süre: " + m.kalanDakika() + " dk\nKullanıcı: " + m.ad()
                    + " " + m.soyad() + "\nOda: " + m.oda(), "Makine " + no, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        var k = depo.kullanici();
        var oda = alan(new JTextField(k.oda(), 14));
        oda.setEditable(k.oda().isBlank());
        if (onay(new Object[] { etiket(k.tamAd(), 16, LACIVERT, true), "Oda numarası", oda,
                CamasirMakinesi.SURE_DK + " dakikalık yıkama başlatılsın mı?" }, "Makine " + no)) {
            String odaNo = oda.getText().strip();
            kaydet(() -> depo.baslat(no, new Ogrenci(k.ad(), k.soyad(), odaNo))
                    ? "Makine " + no + " için süre başladı."
                    : "Makine az önce alındı. Başka bir makine seçin.");
        }
    }
}
