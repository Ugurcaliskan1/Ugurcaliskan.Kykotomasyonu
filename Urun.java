package paket.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;

public record Urun(int id, String isim, BigDecimal fiyat, String resim, String kategori, String porsiyon,
        boolean favori) {
    public static final List<String> KATEGORILER = List.of("Yiyecek", "İçecek", "Tatlı",
            "Atıştırmalık");

    public static BigDecimal fiyatOku(String metin) {
        String sayi = metin.strip().replace(',', '.');
        if (!sayi.matches("[0-9]{1,9}([.][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Geçerli bir fiyat yazın. Örnek: 24,50");
        }
        BigDecimal fiyat = new BigDecimal(sayi);
        if (fiyat.signum() <= 0) {
            throw new IllegalArgumentException("Fiyat sıfırdan büyük olmalı.");
        }
        return fiyat;
    }

    public Urun favoriyiDegistir() {
        return new Urun(id, isim, fiyat, resim, kategori, porsiyon, !favori);
    }

    public String fiyatYaz() {
        var bicim = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        bicim.setMinimumFractionDigits(fiyat.stripTrailingZeros().scale() > 0 ? 2 : 0);
        return bicim.format(fiyat) + " ₺";
    }
}
