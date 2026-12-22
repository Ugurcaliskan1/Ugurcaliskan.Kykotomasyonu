import paket.model.CamasirMakinesi;
import paket.model.Urun;
import paket.veritabani.YurtDeposu;
import java.math.BigDecimal;
import java.util.Arrays;

/** Veritabanı gerektirmeyen sınır durumları. */
public final class ModelTest {
    private static void kontrol(boolean sonuc, String mesaj) {
        if (!sonuc) throw new AssertionError(mesaj);
    }

    public static void main(String[] args) throws Exception {
        for (String fiyat : new String[]{"45,90", "45.90", " 45,9 "}) {
            kontrol(Urun.fiyatOku(fiyat).compareTo(new BigDecimal("45.90")) == 0, fiyat);
        }
        for (String fiyat : new String[]{"", "0", "-3", "8,999", "NaN", "1e3"}) {
            try {
                Urun.fiyatOku(fiyat);
                throw new AssertionError(fiyat);
            } catch (IllegalArgumentException beklenen) {
                kontrol(!beklenen.getMessage().isBlank(), "Hata mesajı eksik");
            }
        }
        for (long[] sure : new long[][]{{0,0},{1,1},{59,1},{60,1},{61,2},{5400,90}}) {
            var m = new CamasirMakinesi(1, sure[0], "", "", "");
            kontrol(m.kalanDakika() == sure[1], "Kalan dakika");
            kontrol(m.dolu() == (sure[0] > 0), "Makine durumu");
        }
        char[] sifre = "test".toCharArray();
        try {
            YurtDeposu.giris("geçersiz", sifre, "OGRENCI");
            throw new AssertionError("Geçersiz kimlik numarası kabul edildi");
        } catch (IllegalArgumentException beklenen) {
            kontrol(Arrays.equals(sifre, new char[4]), "Şifre temizlenmedi");
        }
        System.out.println("ModelTest OK");
    }
}
