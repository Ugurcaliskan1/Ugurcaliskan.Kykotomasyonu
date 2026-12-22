package paket.arayuz;

import paket.model.Urun;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import static paket.arayuz.Tema.*;

final class Katalog {
    private record Kart(Urun urun, ImageIcon gorsel) {
    }

    private final Panel pencere;
    private final Consumer<Urun> form;
    private final List<Kart> tumu;
    private final Map<String, JButton> gruplar = new LinkedHashMap<>();
    private final JPanel icerik = panel(new BorderLayout(0, 14));
    private final JPanel satirlar = panel(new BorderLayout());
    private final GridLayout duzen = new GridLayout(0, 4, 15, 16);
    private final JPanel grid = panel(duzen);
    private final JScrollPane kaydirma = kaydir(satirlar);
    private final JLabel adet = etiket("", 14, GRI, true);
    private final JTextField arama = alan(new JTextField(15));
    private final JComboBox<String> sirala = new JComboBox<>(
            new String[] { "Önerilen sıra", "Fiyat artan", "Fiyat azalan", "Ürün adı" });
    private String grup = "Tümü";

    static void ac(Panel pencere, Consumer<Urun> form) {
        pencere.oku(() -> kartlariYukle(pencere), kartlar -> {
            Katalog katalog = new Katalog(pencere, form, kartlar);
            pencere.goster(katalog.icerik);
        });
    }

    private static List<Kart> kartlariYukle(Panel pencere) throws Exception {
        List<Kart> kartlar = new ArrayList<>();
        for (Urun urun : pencere.depo.urunler()) {
            ImageIcon resim = Gorseller.kucuk(urun.resim());
            kartlar.add(new Kart(urun, resim));
        }
        return kartlar;
    }

    private Katalog(Panel p, Consumer<Urun> duzenle, List<Kart> veri) {
        pencere = p;
        form = duzenle;
        tumu = veri;
        JPanel ust = panel(new BorderLayout(0, 12));
        ust.add(aramaCubugu(), BorderLayout.NORTH);
        ust.add(kategoriCubugu());
        icerik.add(ust, BorderLayout.NORTH);
        icerik.add(kaydirma);
        listeyiAyarla();
        filtrele();
    }

    private JPanel aramaCubugu() {
        var aramaSatiri = panel(new BorderLayout(12, 0));
        arama.getAccessibleContext().setAccessibleName("Kantinde ara");
        var sol = panel(new BorderLayout(10, 0));
        sol.add(etiket("Ürün ara", 14, LACIVERT, true), BorderLayout.WEST);
        sol.add(arama);
        aramaSatiri.add(sol);
        sirala.setFont(font(14, false));
        sirala.setBackground(BEYAZ);
        sirala.setPreferredSize(new Dimension(150, 40));
        sirala.addActionListener(e -> filtrele());
        var sag = satir(sirala);
        if (form != null)
            sag.add(birincil("+  Ürün ekle", () -> form.accept(null)));
        aramaSatiri.add(sag, BorderLayout.EAST);
        return aramaSatiri;
    }

    private JPanel kategoriCubugu() {
        var turler = panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        List<String> isimler = new ArrayList<>();
        isimler.add("Tümü");
        isimler.addAll(Urun.KATEGORILER);
        if (form == null)
            isimler.add("Favoriler");
        for (String tur : isimler) {
            var buton = ikincil(tur, () -> {
                grup = tur;
                filtrele();
            });
            buton.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            gruplar.put(tur, buton);
            turler.add(buton);
        }
        var filtre = panel(new BorderLayout());
        filtre.add(turler);
        filtre.add(adet, BorderLayout.EAST);
        return filtre;
    }

    private void listeyiAyarla() {
        arama.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                filtrele();
            }

            public void insertUpdate(DocumentEvent e) {
                filtrele();
            }

            public void removeUpdate(DocumentEvent e) {
                filtrele();
            }
        });
        kaydirma.getViewport().setBackground(ZEMIN);
        kaydirma.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.getVerticalScrollBar().setUnitIncrement(28);
        kaydirma.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = kaydirma.getViewport().getExtentSize().width;
                int kolon = Math.min(5, Math.max(2, (w + 15) / 224));
                if (duzen.getColumns() != kolon) {
                    duzen.setColumns(kolon);
                    grid.revalidate();
                }
            }
        });
    }

    private static String sade(String isim) {
        return isim.toLowerCase(Locale.forLanguageTag("tr-TR")).replace('ı', 'i').replace('ş', 's')
                .replace('ğ', 'g').replace('ö', 'o').replace('ç', 'c').replace('ü', 'u');
    }

    private boolean grubaUygun(Urun urun) {
        if (grup.equals("Tümü")) return true;
        if (grup.equals("Favoriler")) return urun.favori();
        return grup.equals(urun.kategori());
    }

    private List<Kart> urunleriBul(String aranan) {
        List<Kart> sonuc = new ArrayList<>();
        for (Kart kart : tumu) {
            Urun urun = kart.urun();
            if (grubaUygun(urun) && sade(urun.isim()).contains(aranan)) {
                sonuc.add(kart);
            }
        }
        // Varsayılan görünümde ürünler veritabanındaki sırasını korur.
        switch (sirala.getSelectedIndex()) {
            case 1 -> sonuc.sort(Comparator.comparing(kart -> kart.urun().fiyat()));
            case 2 -> sonuc.sort((a, b) -> b.urun().fiyat().compareTo(a.urun().fiyat()));
            case 3 -> sonuc.sort(Comparator.comparing(kart -> sade(kart.urun().isim())));
        }
        return sonuc;
    }

    private void filtrele() {
        for (String ad : gruplar.keySet()) {
            JButton dugme = gruplar.get(ad);
            boolean secili = grup.equals(ad);
            dugme.setBackground(secili ? LACIVERT : BEYAZ);
            dugme.setForeground(secili ? BEYAZ : GRI);
        }
        String aranan = sade(arama.getText().strip());
        List<Kart> liste = urunleriBul(aranan);
        grid.removeAll();
        satirlar.removeAll();
        adet.setText(liste.size() + " ürün");
        for (Kart k : liste)
            grid.add(kartOlustur(k));
        if (liste.isEmpty()) {
            var bos = etiket(grup.equals("Favoriler") && aranan.isEmpty()
                    ? "Beğendiğiniz ürünleri kalp simgesiyle buraya ekleyin."
                    : "Bu seçimle eşleşen ürün yok.", 16, GRI, false);
            bos.setHorizontalAlignment(SwingConstants.CENTER);
            satirlar.add(bos);
        } else
            satirlar.add(grid, BorderLayout.NORTH);
        satirlar.revalidate();
        satirlar.repaint();
        kaydirma.getVerticalScrollBar().setValue(0);
    }

    private JPanel kartOlustur(Kart kart) {
        var u = kart.urun;
        var panel = kart(new BorderLayout(0, 8), 10);
        panel.setPreferredSize(new Dimension(180, form == null ? 238 : 282));
        var gorsel = new Fotograf(kart.gorsel, u.isim());
        gorsel.setPreferredSize(new Dimension(175, 148));
        gorsel.addActionListener(e -> detay(kart));
        panel.add(gorsel);
        var alt = panel(new BorderLayout(0, 6));
        var ad = etiket(u.isim(), 16, LACIVERT, true);
        ad.setToolTipText(u.isim());
        alt.add(ad, BorderLayout.NORTH);
        var bilgi = panel(new BorderLayout(6, 0));
        bilgi.add(etiket(u.porsiyon(), 13, GRI, false));
        bilgi.add(etiket(u.fiyatYaz(), 18, PETROL, true), BorderLayout.EAST);
        alt.add(bilgi);
        if (form != null) {
            alt.add(idareDugmeleri(u), BorderLayout.SOUTH);
        } else {
            JPanel ust = panel(new FlowLayout(FlowLayout.RIGHT, 7, 7));
            ust.add(favoriDugmesi(kart));
            gorsel.setLayout(new BorderLayout());
            gorsel.add(ust, BorderLayout.NORTH);
        }
        panel.add(alt, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel idareDugmeleri(Urun urun) {
        JPanel islemler = panel(new GridLayout(1, 2, 6, 0));
        islemler.add(ikincil("Düzenle", () -> form.accept(urun)));
        islemler.add(buton("Sil", new Color(0xFFF0F0), KIRMIZI, () -> urunSil(urun)));
        return islemler;
    }

    private void urunSil(Urun urun) {
        JLabel soru = etiket(urun.isim() + " listeden silinsin mi?", 15, LACIVERT, false);
        if (!pencere.onay(soru, "Ürünü sil")) return;

        pencere.kaydet(() -> {
            pencere.depo.urunSil(urun.id());
            return "Ürün silindi.";
        });
    }

    private JButton favoriDugmesi(Kart kart) {
        boolean favori = kart.urun().favori();
        JButton kalp = buton("", BEYAZ, favori ? KIRMIZI : LACIVERT);
        kalp.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        kalp.setIcon(new Simge(favori ? "Favori" : "Kalp"));
        kalp.setToolTipText(favori ? "Favorilerden çıkar" : "Favorilere ekle");
        kalp.getAccessibleContext().setAccessibleName(kalp.getToolTipText());
        kalp.addActionListener(e -> favoriDegistir(kart, kalp));
        return kalp;
    }

    private void favoriDegistir(Kart kart, JButton kalp) {
        kalp.setEnabled(false);
        Urun yeni = kart.urun().favoriyiDegistir();
        calistir(() -> {
            pencere.depo.favori(yeni.id(), yeni.favori());
            return new Kart(yeni, kart.gorsel());
        }, yeniKart -> {
            int sira = tumu.indexOf(kart);
            if (sira < 0) return;
            tumu.set(sira, yeniKart);
            JScrollBar cubuk = kaydirma.getVerticalScrollBar();
            int konum = cubuk.getValue();
            filtrele();
            cubuk.setValue(konum);
        }, hata -> {
            kalp.setEnabled(true);
            pencere.uyar(Tema.hata(hata));
        });
    }

    private void detay(Kart k) {
        var u = k.urun;
        var foto = new Fotograf(k.gorsel, u.isim());
        foto.setPreferredSize(new Dimension(400, 300));
        Object[] alanlar = { foto, etiket(u.isim(), 22, LACIVERT, true),
                etiket(u.kategori() + "    /    " + u.porsiyon(), 15, GRI, false),
                etiket(u.fiyatYaz(), 20, PETROL, true) };
        JOptionPane.showMessageDialog(pencere, alanlar, "Ürün bilgisi", JOptionPane.PLAIN_MESSAGE);
    }

    private static final class Fotograf extends JButton {
        private final ImageIcon ikon;

        Fotograf(ImageIcon ikon, String ad) {
            this.ikon = ikon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName(ad + " ayrıntıları");
        }

        @Override
        protected void paintComponent(Graphics g) {
            var b = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();
            b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            b.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            var sekil = new RoundRectangle2D.Double(0, 0, w, h, 16, 16);
            b.clip(sekil);
            b.setColor(NANE);
            b.fillRect(0, 0, w, h);
            if (ikon == null) {
                b.setColor(PETROL);
                b.setFont(font(16, true));
                b.drawString("Görsel yok", w / 2 - 40, h / 2);
            } else {
                double s = Math.max(w / (double) ikon.getIconWidth(), h / (double) ikon.getIconHeight());
                if (getModel().isRollover())
                    s *= 1.04;
                int dx = (int) Math.ceil(ikon.getIconWidth() * s),
                        dy = (int) Math.ceil(ikon.getIconHeight() * s);
                b.drawImage(ikon.getImage(), (w - dx) / 2, (h - dy) / 2, dx, dy, null);
            }
            if (hasFocus()) {
                b.setStroke(new BasicStroke(4));
                b.setColor(PETROL);
                b.draw(sekil);
            }
            b.dispose();
        }
    }
}
