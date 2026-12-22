package paket.arayuz;

import paket.model.Talep;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import static paket.arayuz.Tema.*;

final class TalepEkrani {
    private final Panel ekran;
    private final List<Talep> liste;
    private final JTable tablo;
    private final boolean idare;

    TalepEkrani(Panel ekran, List<Talep> liste) {
        this.ekran = ekran;
        this.liste = liste;
        idare = ekran.depo.kullanici().idare();
        tablo = idare ? tablo("No", "Öğrenci", "Oda", "Kategori", "Açıklama", "Durum")
                : tablo("No", "Kategori", "Açıklama", "Durum");
        var model = (DefaultTableModel) tablo.getModel();
        for (Talep t : liste) {
            model.addRow(idare
                    ? new Object[] { t.id(), t.ogrenci(), t.oda(), t.kategori(), t.aciklama(), t.durum() }
                    : new Object[] { t.id(), t.kategori(), t.aciklama(), t.durum() });
        }
        if (idare)
            tablo.getColumnModel().getColumn(2).setMaxWidth(65);
        tablo.getColumnModel().getColumn(tablo.getColumnCount() - 2).setPreferredWidth(180);
    }

    JPanel sayfa() {
        var p = kart(new BorderLayout(0, 16), 20);
        var ust = panel(new BorderLayout());
        long acik = liste.stream().filter(t -> !"Çözüldü".equals(t.durum())).count();
        ust.add(etiket(liste.size() + " talep    /    " + acik + " açık", 15, GRI, true));
        var detay = ikincil(idare ? "Detay ve durum" : "Ayrıntılar", this::detay);
        detay.setEnabled(false);
        tablo.getSelectionModel()
                .addListSelectionListener(e -> detay.setEnabled(tablo.getSelectedRow() >= 0));
        var islem = satir(detay);
        if (!idare)
            islem.add(birincil("Yeni talep", this::olustur));
        ust.add(islem, BorderLayout.EAST);
        p.add(ust, BorderLayout.NORTH);
        p.add(liste.isEmpty() ? etiket("Henüz teknik talep yok.", 16, GRI, false) : kaydir(tablo));
        return p;
    }

    private void olustur() {
        var kategori = new JComboBox<>(Talep.KATEGORILER.toArray(String[]::new));
        var metin = metin(6);
        Object[] form = { "Arıza kategorisi", kategori, "Sorunu ve bulunduğu yeri açıklayın", kaydir(metin) };
        while (ekran.onay(form, "Teknik talep oluştur")) {
            String tur = (String) kategori.getSelectedItem();
            String aciklama = metin.getText().strip();
            if (aciklama.isEmpty() || aciklama.length() > 3000) {
                ekran.uyar("Açıklama 1–3000 karakter olmalı.");
                continue;
            }
            ekran.kaydet(() -> {
                ekran.depo.talepEkle(tur, aciklama);
                return "Talebiniz idareye iletildi.";
            });
            break;
        }
    }

    private void detay() {
        int r = tablo.getSelectedRow();
        if (r < 0)
            return;
        Talep t = liste.get(tablo.convertRowIndexToModel(r));
        var aciklama = metin(6);
        aciklama.setText(t.aciklama());
        aciklama.setEditable(false);
        aciklama.setCaretPosition(0);
        var sec = new JComboBox<>(Talep.DURUMLAR.toArray(String[]::new));
        sec.setSelectedItem(t.durum());
        String baslik = "Talep #" + t.id();
        var kategori = etiket(t.kategori(), 16, LACIVERT, true);
        if (!idare) {
            JOptionPane.showMessageDialog(ekran, new Object[] { kategori, kaydir(aciklama), t.durum() },
                    baslik, JOptionPane.PLAIN_MESSAGE);
        } else if (ekran
                .onay(new Object[] { kategori, etiket(t.ogrenci() + "   /   Oda " + t.oda(), 14, GRI, false),
                        kaydir(aciklama), "Talep durumu", sec }, baslik)) {
            String yeni = (String) sec.getSelectedItem();
            if (!t.durum().equals(yeni))
                ekran.kaydet(() -> {
                    ekran.depo.durumDegistir(t, yeni);
                    return "Talep #" + t.id() + " güncellendi.";
                });
        }
    }
}
