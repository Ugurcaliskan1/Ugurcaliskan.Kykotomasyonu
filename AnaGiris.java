import java.awt.EventQueue;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
import java.sql.*;
import java.util.concurrent.TimeUnit;
import javax.swing.JOptionPane;
import paket.arayuz.GirisEkrani;
import paket.veritabani.VeritabaniBaglantisi;

public class AnaGiris {
    private static final Path DB = VeritabaniBaglantisi.KONUM;
    private static final Path BIN = Path.of("C:/Program Files/MySQL/MySQL Server 8.0/bin");
    private static FileChannel lockFile;
    private static FileLock lock;
    private static Process server;

    private static Process run(String name, String... options) throws Exception {
        var command = new java.util.ArrayList<String>();
        command.add(BIN.resolve(name + ".exe").toString());
        java.util.Collections.addAll(command, options);
        return new ProcessBuilder(command).directory(DB.toFile()).redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(DB.resolve("startup.log").toFile())).start();
    }

    private static void stop() {
        try {
            if (server != null && server.isAlive()) {
                run("mysqladmin", "--defaults-file=stop.ini", "--connect-timeout=3", "shutdown").waitFor(12,
                        TimeUnit.SECONDS);
                server.waitFor(8, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            System.err.println("MySQL kapatılamadı: " + e.getMessage());
        }
    }

    private static String rastgele() {
        byte[] veri = new byte[24];
        new java.security.SecureRandom().nextBytes(veri);
        return java.util.HexFormat.of().formatHex(veri);
    }

    private static void ilkKurulum() throws Exception {
        if (!Files.isRegularFile(DB.resolve("local/auto.cnf"))) {
            if (Files.exists(DB.resolve("local"))) {
                throw new IllegalStateException("Önceki kurulum yarım kalmış. Verileriniz korunuyor.");
            }
            var islem = run("mysqld", "--no-defaults", "--initialize", "--datadir=./local",
                    "--log-error=ilk-kurulum.err", "--mysqlx=OFF", "--skip-log-bin",
                    "--innodb-buffer-pool-size=64M");
            if (islem.waitFor() != 0)
                throw new IllegalStateException("MySQL veri dizini oluşturulamadı.");
        }
        if (!Files.exists(DB.resolve("kurulum.sql"))) {
            String uygulama = rastgele(), kapat = rastgele();
            String sql = Files.readString(Path.of("db", "kampus.sql"))
                    + "\nCREATE USER IF NOT EXISTS 'kampus_ui'@'localhost' IDENTIFIED BY '" + uygulama
                    + "';\n"
                    + "GRANT SELECT, INSERT, UPDATE, DELETE ON kyk_kampus.* TO 'kampus_ui'@'localhost';\n"
                    + "CREATE USER IF NOT EXISTS 'kampus_stop'@'localhost' IDENTIFIED BY '" + kapat + "';\n"
                    + "GRANT SHUTDOWN ON *.* TO 'kampus_stop'@'localhost';\n";
            Files.writeString(DB.resolve("app.properties"), "user=kampus_ui\npassword=" + uygulama + "\n");
            Files.writeString(DB.resolve("stop.ini"), "[client]\nuser=kampus_stop\npassword=" + kapat
                    + "\nprotocol=TCP\nhost=127.0.0.1\nport=33872\ndefault-character-set=utf8mb4\n");
            Files.copy(Path.of("db", "local.ini"), DB.resolve("local.ini"),
                    StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(DB.resolve("kurulum.sql"), sql);
        }
    }

    public static void main(String[] args) {
        try {
            Files.createDirectories(DB);
            lockFile = FileChannel.open(DB.resolve("app.lock"), StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE);
            lock = lockFile.tryLock();
            if (lock == null) {
                JOptionPane.showMessageDialog(null, "Uygulama zaten açık veya kapanıyor.");
                return;
            }
            boolean hazir = Files.isRegularFile(DB.resolve("hazir"));
            if (!hazir)
                ilkKurulum();
            server = hazir ? run("mysqld", "--defaults-file=local.ini")
                    : run("mysqld", "--defaults-file=local.ini", "--init-file=../kurulum.sql");
            Runtime.getRuntime().addShutdownHook(new Thread(AnaGiris::stop));
            long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(35);
            while (true) {
                Thread.sleep(400);
                if (!server.isAlive())
                    throw new IllegalStateException("Yerel MySQL başlatılamadı.");
                try (var c = VeritabaniBaglantisi.baglan();
                        var s = c.createStatement();
                        var r = s.executeQuery("SELECT COUNT(*) FROM kullanicilar")) {
                    if (r.next())
                        break;
                } catch (SQLException e) {
                    if (System.nanoTime() > limit || !"08S01".equals(e.getSQLState()))
                        throw e;
                }
            }
            if (!hazir) {
                Files.writeString(DB.resolve("hazir"), "KYK Kampüs 1");
                Files.deleteIfExists(DB.resolve("kurulum.sql"));
            }
            EventQueue.invokeLater(() -> new GirisEkrani().setVisible(true));
        } catch (Exception e) {
            System.err.println(e);
            JOptionPane.showMessageDialog(null,
                    "Başlatma hatası: " + e.getMessage() + "\nMySQL günlüğü: "
                            + DB.resolve("local/kyk-server.err"),
                    "Yurt Otomasyonu", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
