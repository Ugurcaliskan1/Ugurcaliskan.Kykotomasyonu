package paket.model;

public record Kullanici(int id, String ad, String soyad, String rol, String oda) {
    public boolean idare() {
        return "IDARE".equals(rol);
    }

    public String tamAd() {
        return (ad + " " + soyad).strip();
    }
}
