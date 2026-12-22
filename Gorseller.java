package paket.arayuz;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

final class Gorseller {
    private static final Path DIZIN = Path.of("images").toAbsolutePath().normalize();

    private Gorseller() {
    }

    private static BufferedImage oku(Path dosya, int sinir) throws IOException {
        if (Files.size(dosya) > 16 * 1024 * 1024)
            throw new IllegalArgumentException("Görsel en fazla 16 MB olabilir.");
        try (var giris = ImageIO.createImageInputStream(dosya.toFile())) {
            if (giris == null)
                throw new IOException("Dosya açılamadı");
            var okurlar = ImageIO.getImageReaders(giris);
            if (!okurlar.hasNext())
                throw new IOException("Geçersiz dosya biçimi");
            var okuyucu = okurlar.next();
            try {
                okuyucu.setInput(giris);
                int w = okuyucu.getWidth(0), h = okuyucu.getHeight(0);
                if ((long) w * h > 40000000L)
                    throw new IllegalArgumentException("Görsel çözünürlüğü çok yüksek.");
                int adim = Math.max(1, Math.max(w, h) / sinir);
                var ayar = okuyucu.getDefaultReadParam();
                ayar.setSourceSubsampling(adim, adim, 0, 0);
                return okuyucu.read(0, ayar);
            } finally {
                okuyucu.dispose();
            }
        }
    }

    static ImageIcon kucuk(String yol) {
        if (yol.isBlank())
            return null;
        try {
            Path p = Path.of(yol).toAbsolutePath().normalize();
            if (!p.startsWith(DIZIN) || !Files.isRegularFile(p)
                    || !p.toRealPath().startsWith(DIZIN.toRealPath()))
                return null;
            return new ImageIcon(oku(p, 600));
        } catch (IOException | IllegalArgumentException e) {
            // Eski kayıttaki görsel yoksa kart metinle gösterilir.
            return null;
        }
    }

    static Path kaydet(Path kaynak) throws IOException {
        var resim = oku(kaynak, 1000);
        Files.createDirectories(DIZIN);
        Path hedef = Files.createTempFile(DIZIN, "urun-", ".png");
        try {
            if (!ImageIO.write(resim, "png", hedef.toFile()))
                throw new IOException("PNG oluşturulamadı");
            return hedef;
        } catch (IOException e) {
            Files.deleteIfExists(hedef);
            throw e;
        }
    }
}
