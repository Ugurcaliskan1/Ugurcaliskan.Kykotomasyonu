package paket.veritabani;

import java.io.IOException;
import java.nio.file.*;
import java.sql.*;
import java.util.Properties;

public class VeritabaniBaglantisi {
    public static final Path KONUM = Path
            .of(System.getProperty("kampus.veri",
                    Path.of(System.getenv("LOCALAPPDATA"), "KYK-Kampus", "veri").toString()))
            .toAbsolutePath().normalize();

    public static Connection baglan() throws SQLException {
        Path home = KONUM;
        Properties config = new Properties();
        try (var in = Files.newInputStream(home.resolve("app.properties"))) {
            config.load(in);
        } catch (IOException e) {
            throw new SQLException("Yerel MySQL ayarları okunamadı.", e);
        }
        config.setProperty("sslMode", "REQUIRED");
        config.setProperty("connectTimeout", "3500");
        config.setProperty("socketTimeout", "12000");
        return DriverManager.getConnection("jdbc:mysql://127.0.0.1:33872/kyk_kampus", config);
    }
}
