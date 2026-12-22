package paket.model;

public record CamasirMakinesi(int no, long kalanSaniye, String ad, String soyad, String oda) {
    public static final int ADET = 30;
    public static final int SURE_DK = 90;

    public boolean dolu() {
        return kalanSaniye > 0;
    }

    public long kalanDakika() {
        return Math.ceilDiv(kalanSaniye, 60);
    }
}
