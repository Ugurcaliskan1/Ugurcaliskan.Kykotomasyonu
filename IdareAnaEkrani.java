package paket.arayuz;

import paket.model.Urun;
import paket.veritabani.YurtDeposu;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.math.BigDecimal;
import java.nio.file.*;
import static paket.arayuz.Tema.*;

public final class IdareAnaEkrani extends Panel {
    private Path secilenResim;

    public IdareAnaEkrani(YurtDeposu depo) {
        super(depo);
        sayfa("Teknik talepler", () -> oku(depo::talepler, talepler -> goster(new TalepEkrani(this, talepler).sayfa())));
        sayfa("Kantin", () -> Katalog.ac(this, this::urunFormu));
        sayfa("Yemek menüsü", () -> oku(depo::menu, this::menu));
        ac("Teknik talepler");
    }

    private void resimSec(JLabel bilgi) {
        JFileChooser secim = new JFileChooser();
        secim.setFileFilter(new FileNameExtensionFilter("PNG ve JPEG", "png", "jpg", "jpeg"));
        if (secim.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            secilenResim = secim.getSelectedFile().toPath();
            bilgi.setText(secilenResim.getFileName().toString());
        }
    }

    private void urunFormu(Urun eski) {
        secilenResim = null;
        var ad = alan(new JTextField(eski == null ? "" : eski.isim(), 25));
        var fiyat = alan(
                new JTextField(eski == null ? "" : eski.fiyat().stripTrailingZeros().toPlainString()));
        var kategori = new JComboBox<>(Urun.KATEGORILER.toArray(String[]::new));
        if (eski != null)
            kategori.setSelectedItem(eski.kategori());
        var porsiyon = alan(new JTextField(eski == null ? "1 adet" : eski.porsiyon()));
        JLabel bilgi = etiket(
                eski == null || eski.resim().isBlank() ? "Görsel isteğe bağlı" : "Mevcut görsel korunacak",
                13, GRI, false);
        JButton sec = ikincil("Görsel seç", () -> resimSec(bilgi));
        Object[] form = { "Ürün adı", ad, "Kategori", kategori, "Porsiyon / miktar", porsiyon, "Fiyat (TL)",
                fiyat, sec, bilgi };
        while (onay(form, eski == null ? "Yeni ürün" : "Ürünü düzenle")) {
            String isim = ad.getText().strip();
            if (isim.isEmpty() || isim.length() > 100) {
                uyar("Ürün adı 1–100 karakter olmalı.");
                continue;
            }
            BigDecimal tutar;
            try {
                tutar = Urun.fiyatOku(fiyat.getText());
            } catch (IllegalArgumentException e) {
                uyar(e.getMessage());
                continue;
            }
            String tur = (String) kategori.getSelectedItem();
            String miktar = porsiyon.getText().strip();
            if (miktar.isEmpty() || miktar.length() > 36) {
                uyar("Miktar 1–36 karakter olmalı.");
                continue;
            }
            Path dosya = secilenResim;
            kaydet(() -> urunuKaydet(eski, dosya, isim, tutar, tur, miktar));
            return;
        }
    }

    private String urunuKaydet(Urun eski, Path dosya, String isim, BigDecimal tutar, String tur,
            String miktar) throws Exception {
        Path yeni = dosya == null ? null : Gorseller.kaydet(dosya);
        String yol = eski == null ? "" : eski.resim();
        if (yeni != null)
            yol = "images/" + yeni.getFileName();
        try {
            depo.urunKaydet(eski == null ? 0 : eski.id(), isim, tutar, yol, tur, miktar);
        } catch (Exception ex) {
            if (yeni != null)
                Files.deleteIfExists(yeni);
            throw ex;
        }
        return "Ürün kaydedildi.";
    }

    private void menu(String liste) {
        var kart = kart(new BorderLayout(0, 18), 24);
        kart.add(etiket("Bugünün menüsü", 20, LACIVERT, true), BorderLayout.NORTH);
        var icerik = metin(7);
        icerik.setText(liste.isBlank() ? "Bugün için menü yayımlanmadı." : liste);
        icerik.setEditable(false);
        kart.add(kaydir(icerik));
        kart.add(birincil("Menüyü düzenle", () -> menuDuzenle(liste)), BorderLayout.SOUTH);
        goster(kart);
    }

    private void menuDuzenle(String liste) {
        var yeni = metin(8);
        yeni.setText(liste);
        while (onay(kaydir(yeni), "Günün menüsünü yayımla")) {
            String yazi = yeni.getText().strip();
            if (yazi.isEmpty() || yazi.length() > 3000) {
                uyar("Menü 1–3000 karakter olmalı.");
                continue;
            }
            kaydet(() -> {
                depo.menuKaydet(yazi);
                return "Bugünün menüsü yayımlandı.";
            });
            break;
        }
    }
}
