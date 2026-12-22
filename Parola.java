package paket.veritabani;

import java.util.Base64;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Parola {
    private Parola() {
    }

    static boolean dogrula(char[] metin, String kayit) {
        var parcalar = kayit.split(":", 2);
        if (parcalar.length != 2)
            return false;
        var tuz = Base64.getDecoder().decode(parcalar[0]);
        var beklenen = Base64.getDecoder().decode(parcalar[1]);
        PBEKeySpec istek = new PBEKeySpec(metin, tuz, 600000, 256);
        try {
            var kdf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return MessageDigest.isEqual(beklenen, kdf.generateSecret(istek).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Şifre denetlenemedi.", e);
        } finally {
            istek.clearPassword();
        }
    }
}
