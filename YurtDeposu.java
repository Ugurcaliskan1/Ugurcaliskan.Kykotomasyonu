package paket.veritabani;

import paket.model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public final class YurtDeposu {
    private final Kullanici aktif;

    private YurtDeposu(Kullanici aktif) {
        this.aktif = aktif;
    }

    public Kullanici kullanici() {
        return aktif;
    }

    public static Optional<YurtDeposu> giris(String tc, char[] parola, String rol) throws SQLException {
        try {
            if (!tc.matches("[0-9]{11}") || parola.length == 0)
                throw new IllegalArgumentException("11 haneli T.C. numaranızı ve şifrenizi girin.");
            if (!Set.of("IDARE", "OGRENCI").contains(rol))
                throw new IllegalArgumentException("Rol seçin.");
            String sql = """
                    SELECT id, COALESCE(ad,''), COALESCE(soyad,''), COALESCE(oda_no,''), sifre
                    FROM kullanicilar WHERE tc=? AND tip=?
                    """;
            try (var c = VeritabaniBaglantisi.baglan(); var s = c.prepareStatement(sql)) {
                s.setString(1, tc);
                s.setString(2, rol);
                try (var r = s.executeQuery()) {
                    if (!r.next() || !Parola.dogrula(parola, r.getString(5)))
                        return Optional.empty();
                    var k = new Kullanici(r.getInt(1), r.getString(2), r.getString(3), rol, r.getString(4));
                    return Optional.of(new YurtDeposu(k));
                }
            }
        } finally {
            Arrays.fill(parola, '\0');
        }
    }

    private void yetki(boolean idare) {
        if (aktif.idare() != idare)
            throw new SecurityException("Bu işlem için yetkiniz yok.");
    }

    @FunctionalInterface
    private interface Satir<T> {
        T oku(ResultSet rs) throws SQLException;
    }

    private static void bagla(PreparedStatement s, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++)
            s.setObject(i + 1, args[i]);
    }

    private static <T> List<T> liste(String sql, Satir<T> satir, Object... args) throws SQLException {
        try (var c = VeritabaniBaglantisi.baglan(); var s = c.prepareStatement(sql)) {
            bagla(s, args);
            try (var r = s.executeQuery()) {
                List<T> sonuc = new ArrayList<>();
                while (r.next())
                    sonuc.add(satir.oku(r));
                return sonuc;
            }
        }
    }

    private static int yaz(String sql, Object... args) throws SQLException {
        try (var c = VeritabaniBaglantisi.baglan(); var s = c.prepareStatement(sql)) {
            bagla(s, args);
            return s.executeUpdate();
        }
    }

    public String menu() throws SQLException {
        return liste("SELECT COALESCE(liste,'') FROM yemek_menusu WHERE tarih=CURDATE()", r -> r.getString(1))
                .stream().findFirst().orElse("");
    }

    public void menuKaydet(String icerik) throws SQLException {
        yetki(true);
        if (icerik.isBlank() || icerik.length() > 3000)
            throw new IllegalArgumentException("Menü 1 ile 3000 karakter arasında olmalı.");
        yaz("INSERT INTO yemek_menusu(tarih,liste) VALUES(CURDATE(),?) ON DUPLICATE KEY UPDATE liste=?",
                icerik.strip(), icerik.strip());
    }

    public List<Urun> urunler() throws SQLException {
        return liste("""
                SELECT u.id,u.isim,u.fiyat,u.resim_yolu,u.kategori,u.porsiyon,f.urun_id IS NOT NULL
                FROM urunler u LEFT JOIN favoriler f ON f.urun_id=u.id AND f.kullanici_id=?
                ORDER BY u.id
                """, r -> new Urun(r.getInt(1), r.getString(2), r.getBigDecimal(3), r.getString(4),
                r.getString(5), r.getString(6), r.getBoolean(7)), aktif.id());
    }

    public void favori(int urun, boolean ekle) throws SQLException {
        yetki(false);
        if (ekle)
            yaz("INSERT INTO favoriler(kullanici_id,urun_id) VALUES(?,?) ON DUPLICATE KEY UPDATE urun_id=?",
                    aktif.id(), urun, urun);
        else
            yaz("DELETE FROM favoriler WHERE kullanici_id=? AND urun_id=?", aktif.id(), urun);
    }

    public void urunKaydet(int id, String isim, BigDecimal fiyat, String yol, String kategori,
            String porsiyon) throws SQLException {
        yetki(true);
        if (isim.isBlank() || isim.length() > 100 || !Urun.KATEGORILER.contains(kategori)
                || porsiyon.isBlank() || porsiyon.length() > 36)
            throw new IllegalArgumentException("Ürün adını, kategoriyi ve porsiyonu kontrol edin.");
        Urun.fiyatOku(fiyat.toPlainString());
        if (id == 0)
            yaz("INSERT INTO urunler(isim,fiyat,resim_yolu,kategori,porsiyon) VALUES(?,?,?,?,?)",
                    isim.strip(), fiyat, yol, kategori, porsiyon.strip());
        else if (yaz("UPDATE urunler SET isim=?,fiyat=?,resim_yolu=?,kategori=?,porsiyon=? WHERE id=?",
                isim.strip(), fiyat, yol, kategori, porsiyon.strip(), id) == 0)
            throw new IllegalArgumentException("Ürün artık listede yok. Listeyi yenileyin.");
    }

    public void urunSil(int id) throws SQLException {
        yetki(true);
        if (yaz("DELETE FROM urunler WHERE id=?", id) == 0)
            throw new IllegalArgumentException("Ürün zaten silinmiş. Listeyi yenileyin.");
    }

    public List<Talep> talepler() throws SQLException {
        String sql = """
                SELECT t.id, CONCAT_WS(' ',k.ad,k.soyad), COALESCE(k.oda_no,'–'), t.kategori,
                       t.aciklama, COALESCE(t.durum,'Beklemede')
                FROM teknik_talepler t LEFT JOIN kullanicilar k ON k.id=t.ogrenci_id
                """;
        if (!aktif.idare())
            sql += " WHERE t.ogrenci_id=?";
        return liste(
                sql + " ORDER BY t.id DESC", r -> new Talep(r.getInt(1), r.getString(2), r.getString(3),
                        r.getString(4), r.getString(5), r.getString(6)),
                aktif.idare() ? new Object[0] : new Object[] { aktif.id() });
    }

    public void talepEkle(String kategori, String aciklama) throws SQLException {
        yetki(false);
        if (!Talep.KATEGORILER.contains(kategori) || aciklama.isBlank() || aciklama.length() > 3000)
            throw new IllegalArgumentException(
                    "Kategori seçin ve açıklamayı 1–3000 karakter arasında yazın.");
        yaz("INSERT INTO teknik_talepler(ogrenci_id,kategori,aciklama,durum) VALUES(?,?,?,?)", aktif.id(),
                kategori, aciklama.strip(), "Beklemede");
    }

    public void durumDegistir(Talep t, String yeni) throws SQLException {
        yetki(true);
        if (!Talep.DURUMLAR.contains(yeni))
            throw new IllegalArgumentException("Geçerli bir durum seçin.");
        if (yaz("UPDATE teknik_talepler SET durum=? WHERE id=? AND COALESCE(durum,'Beklemede')=?", yeni,
                t.id(), t.durum()) == 0)
            throw new IllegalArgumentException("Talep değişmiş. Listeyi yenileyin.");
    }

    public Map<Integer, CamasirMakinesi> makineler() throws SQLException {
        yetki(false);
        var dolu = new HashMap<Integer, CamasirMakinesi>();
        String sql = """
                SELECT makine_no, TIMESTAMPDIFF(SECOND,NOW(),bitis_zamani),
                       COALESCE(ogr_ad,''), COALESCE(ogr_soyad,''), COALESCE(ogr_oda,'')
                FROM makineler WHERE bitis_zamani > NOW() AND makine_no BETWEEN 1 AND ?
                """;
        for (var m : liste(sql, r -> new CamasirMakinesi(r.getInt(1), r.getLong(2), r.getString(3),
                r.getString(4), r.getString(5)), CamasirMakinesi.ADET)) {
            if (m.dolu())
                dolu.put(m.no(), m);
        }
        return dolu;
    }

    public boolean baslat(int no, Ogrenci ogrenci) throws SQLException {
        yetki(false);
        if (no < 1 || no > CamasirMakinesi.ADET)
            throw new IllegalArgumentException("Geçersiz makine.");
        // Benzersiz makine_no ile aynı satırı kilitle. Süresi dolmayan kaydı değiştirme.
        String olustur = "INSERT INTO makineler(makine_no) VALUES(?) ON DUPLICATE KEY UPDATE makine_no=?";
        String ayir = """
                UPDATE makineler SET bitis_zamani=DATE_ADD(NOW(),INTERVAL ? MINUTE),
                       dolu_mu=1, ogr_ad=?, ogr_soyad=?, ogr_oda=?, ogr_tel=NULL
                WHERE makine_no=? AND (bitis_zamani IS NULL OR bitis_zamani<=NOW())
                """;
        try (var c = VeritabaniBaglantisi.baglan()) {
            c.setAutoCommit(false);
            try (var ilk = c.prepareStatement(olustur); var son = c.prepareStatement(ayir)) {
                bagla(ilk, no, no);
                ilk.executeUpdate();
                bagla(son, CamasirMakinesi.SURE_DK, ogrenci.ad(), ogrenci.soyad(), ogrenci.oda(), no);
                boolean basarili = son.executeUpdate() == 1;
                c.commit();
                return basarili;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
