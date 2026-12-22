package paket.model;

/** Çamaşırhane kayıtlarında yalnızca gereken profil bilgilerini taşır. */
public record Ogrenci(String ad, String soyad, String oda) {
    public Ogrenci {
        if (ad.isBlank() || oda.isBlank() || ad.length() > 50 || soyad.length() > 50 || oda.length() > 10) {
            throw new IllegalArgumentException("Ad ve oda numarasını kontrol edin.");
        }
    }
}
