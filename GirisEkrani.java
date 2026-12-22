package paket.arayuz;

import paket.veritabani.YurtDeposu;
import javax.swing.*;
import java.awt.*;
import static paket.arayuz.Tema.*;

public final class GirisEkrani extends JFrame {
    private final JTextField tc = alan(new JTextField());
    private final JPasswordField sifre = alan(new JPasswordField());
    private final JLabel uyari = etiket(" ", 13, KIRMIZI, false);
    private final JButton ogrenci = ikincil("Öğrenci", () -> sec(false));
    private final JButton idare = ikincil("İdare", () -> sec(true));
    private final JButton gir = birincil("Giriş yap   →", this::giris);
    private boolean yonetici;

    public GirisEkrani() {
        super("KYK Kampüs • Giriş");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(770, 525));
        setSize(920, 600);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(tanitimPaneli());
        add(girisPaneli());
        tc.getAccessibleContext().setAccessibleName("T.C. kimlik numarası");
        sifre.getAccessibleContext().setAccessibleName("Şifre");
        getRootPane().setDefaultButton(gir);
        sec(false);
    }

    private JPanel tanitimPaneli() {
        YurtResmi sol = new YurtResmi();
        sol.setLayout(new BorderLayout());
        JPanel bas = panel(new GridLayout(3, 1, 0, 0));
        bas.setBorder(BorderFactory.createEmptyBorder(32, 38, 0, 12));
        bas.add(etiket("KYK KAMPÜS     /     YURT HİZMETLERİ", 14, BAL, true));
        bas.add(etiket("Yurt yaşamı", 35, BEYAZ, true));
        bas.add(etiket("tek ekranda.", 35, new Color(0xE5F498), true));
        sol.add(bas, BorderLayout.NORTH);
        return sol;
    }

    private JPanel girisPaneli() {

        JPanel sag = new JPanel(new GridBagLayout());
        sag.setBackground(BEYAZ);
        JPanel form = panel(new GridBagLayout());
        JPanel roller = panel(new GridLayout(1, 2, 5, 0));
        roller.add(ogrenci);
        roller.add(idare);
        JCheckBox goster = new JCheckBox("Şifreyi göster");
        goster.setOpaque(false);
        goster.setFont(font(13, false));
        goster.setForeground(GRI);
        char gizli = sifre.getEchoChar();
        goster.addActionListener(e -> sifre.setEchoChar(goster.isSelected() ? (char) 0 : gizli));
        satirEkle(form, etiket("Hoş geldiniz", 28, LACIVERT, true), 0);
        satirEkle(form, etiket("Hesap türünüzü seçip giriş yapın.", 15, GRI, false), 4);
        satirEkle(form, roller, 23);
        satirEkle(form, etiket("T.C. kimlik numarası", 14, LACIVERT, true), 20);
        satirEkle(form, tc, 6);
        satirEkle(form, etiket("Şifre", 14, LACIVERT, true), 15);
        satirEkle(form, sifre, 6);
        satirEkle(form, goster, 6);
        satirEkle(form, uyari, 7);
        satirEkle(form, gir, 10);

        form.setBorder(BorderFactory.createEmptyBorder(16, 36, 16, 36));
        satirEkle(sag, form, 0);
        return sag;
    }

    private void satirEkle(JPanel panel, JComponent bilesen, int ustBosluk) {
        GridBagConstraints konum = new GridBagConstraints();
        konum.gridx = 0;
        konum.weightx = 1;
        konum.fill = GridBagConstraints.HORIZONTAL;
        konum.insets = new Insets(ustBosluk, 0, 0, 0);
        panel.add(bilesen, konum);
    }

    private void sec(boolean idari) {
        yonetici = idari;
        ogrenci.setBackground(idari ? ZEMIN : LACIVERT);
        ogrenci.setForeground(idari ? GRI : BEYAZ);
        idare.setBackground(idari ? LACIVERT : ZEMIN);
        idare.setForeground(idari ? BEYAZ : GRI);
        uyari.setText(" ");
        sifre.setText("");
        tc.requestFocusInWindow();
    }

    private void bekle(boolean dolu) {
        for (JComponent c : new JComponent[] { tc, sifre, gir, ogrenci, idare })
            c.setEnabled(!dolu);
        gir.setText(dolu ? "Giriş yapılıyor…" : "Giriş yap   →");
    }

    private void paneliAc(YurtDeposu depo) {
        JFrame ekran;
        if (depo.kullanici().idare()) {
            ekran = new IdareAnaEkrani(depo);
        } else {
            ekran = new OgrenciAnaEkrani(depo);
        }
        ekran.setVisible(true);
        dispose();
    }

    private void giris() {
        if (!gir.isEnabled())
            return;
        String no = tc.getText().strip();
        char[] parola = sifre.getPassword();
        String rol = yonetici ? "IDARE" : "OGRENCI";
        uyari.setText(" ");
        sifre.setText("");
        bekle(true);
        calistir(() -> YurtDeposu.giris(no, parola, rol), sonuc -> {
            bekle(false);
            if (sonuc.isEmpty()) {
                uyari.setText("Hesap türü, kimlik numarası veya şifre hatalı.");
                sifre.requestFocusInWindow();
                return;
            }
            paneliAc(sonuc.get());
        }, e -> {
            bekle(false);
            uyari.setText("Giriş yapılamadı.");
            JOptionPane.showMessageDialog(this, hata(e), "Giriş", JOptionPane.WARNING_MESSAGE);
        });
    }
}
