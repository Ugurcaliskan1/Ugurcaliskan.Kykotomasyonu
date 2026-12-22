package paket.model;

import java.util.List;

public record Talep(int id, String ogrenci, String oda, String kategori, String aciklama, String durum) {
    public static final List<String> DURUMLAR = List.of("Beklemede", "İşlemde", "Çözüldü");
    public static final List<String> KATEGORILER = List.of("Banyo Arızası", "Elektrik Sorunu",
            "Mobilya Kırığı", "İnternet Bağlantısı", "Diğer");
}
