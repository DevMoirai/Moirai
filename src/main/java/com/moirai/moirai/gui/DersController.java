package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.veriyapilari.BagliListe;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Ders Yönetimi ekranı.
 * Veri DersServisi'nde durur. Tablo ve öneri listesi her yenilemede servisten baştan doldurulur
 * (ObservableList sadece ekranda göstermek için, veri orada saklanmaz).
 */
public class DersController {

    @FXML private TextField kodAlani, adAlani, krediAlani, yariyilAlani, aramaAlani;
    @FXML private ListView<String> oneriListesi;
    @FXML private ComboBox<String> siralamaKutusu;
    @FXML private TableView<Ders> tablo;
    @FXML private TableColumn<Ders, String> kodSutunu, adSutunu, krediSutunu, yariyilSutunu, onKosulSutunu;

    /** ComboBox'ta görünen yazılar ve DersServisi.sirala'ya giden ölçütler (aynı sırada). */
    private static final String[] SIRALAMA_YAZILARI = {"Koda göre", "Ada göre", "Krediye göre", "Yarıyıla göre"};
    private static final String[] SIRALAMA_OLCUTLERI = {"KOD", "AD", "KREDI", "YARIYIL"};

    /** Öneri listesinde görünen derslerin kodları (listedeki sırayla). */
    private String[] oneriKodlari = new String[0];

    /** FXML yüklenince JavaFX bu metodu kendiliğinden çağırır (adı tam olarak initialize olmalı). */
    @FXML
    private void initialize() {
        // Sütunlar: her satırdaki Ders nesnesinden hangi yazının gösterileceği
        kodSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getKod()));
        adSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getAd()));
        krediSutunu.setCellValueFactory(h -> new SimpleStringProperty(String.valueOf(h.getValue().getKredi())));
        yariyilSutunu.setCellValueFactory(h -> new SimpleStringProperty(String.valueOf(h.getValue().getYariyil())));
        onKosulSutunu.setCellValueFactory(h -> new SimpleStringProperty(onKosulYazisi(h.getValue().getKod())));

        siralamaKutusu.setItems(FXCollections.observableArrayList(SIRALAMA_YAZILARI));
        siralamaKutusu.getSelectionModel().select(0);

        // Tabloda bir satır seçilince form o dersle dolsun
        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, yeni) -> {
            if (yeni != null) {
                formuDoldur(yeni);
            }
        });

        // Arama kutusunda her tuşta Trie'den öneri al
        aramaAlani.textProperty().addListener((o, eski, yeni) -> onerileriGoster(yeni));

        // Öneriye tıklanınca tabloda o dersi seç
        oneriListesi.getSelectionModel().selectedIndexProperty().addListener((o, eski, yeni) -> {
            int i = yeni.intValue();
            if (i >= 0 && i < oneriKodlari.length) {
                tablodaSec(oneriKodlari[i]);
            }
        });

        tabloyuYenile();
    }

    // ---------------- Butonlar ----------------

    @FXML
    private void ekle() {
        try {
            Ders d = formdanDers();
            DersServisi.ekle(d);
            tabloyuYenile();
            tablodaSec(d.getKod());
            AnaPencereController.durumYaz(d.getKod() + " eklendi");
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void guncelle() {
        try {
            Ders d = formdanDers();
            DersServisi.guncelle(d);
            tabloyuYenile();
            tablodaSec(d.getKod());
            AnaPencereController.durumYaz(d.getKod() + " güncellendi");
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void sil() {
        String kod = kodAlani.getText().trim();
        if (kod.isEmpty()) {
            Uyari.hata("Silmek için önce bir ders seçin.");
            return;
        }
        if (!Uyari.onay(kod + " dersi ve ön koşul ilişkileri silinsin mi?")) {
            return;
        }
        try {
            DersServisi.sil(kod);
            temizle();
            tabloyuYenile();
            AnaPencereController.durumYaz(kod + " silindi");
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void temizle() {
        kodAlani.clear();
        adAlani.clear();
        krediAlani.clear();
        yariyilAlani.clear();
        tablo.getSelectionModel().clearSelection();
    }

    @FXML
    private void siralamaDegisti() {
        tabloyuYenile();
    }

    // ---------------- Yardımcılar ----------------

    /** Tabloyu seçili sıralama ölçütüne göre servisten baştan doldurur. */
    private void tabloyuYenile() {
        int secim = siralamaKutusu.getSelectionModel().getSelectedIndex();
        String olcut = secim >= 0 ? SIRALAMA_OLCUTLERI[secim] : "KOD";

        ObservableList<Ders> satirlar = FXCollections.observableArrayList();
        for (Ders d : DersServisi.sirala(olcut)) {
            satirlar.add(d);
        }
        tablo.setItems(satirlar);
        tablo.refresh();

        onerileriGoster(aramaAlani.getText()); // ad değiştiyse öneriler de güncellensin
    }

    /** Arama kutusundaki öneke göre öneri listesini doldurur. */
    private void onerileriGoster(String onek) {
        BagliListe<Ders> sonuc = DersServisi.oneri(onek);
        oneriKodlari = new String[sonuc.boyut()];
        ObservableList<String> yazilar = FXCollections.observableArrayList();
        int i = 0;
        for (Ders d : sonuc) {
            oneriKodlari[i++] = d.getKod();
            yazilar.add(d.toString()); // "BM201 - Veri Yapilari"
        }
        oneriListesi.setItems(yazilar);
    }

    /** Kodu verilen dersi tabloda seçer ve görünür yapar. */
    private void tablodaSec(String kod) {
        for (Ders d : tablo.getItems()) {
            if (d.getKod().equals(kod)) {
                tablo.getSelectionModel().select(d);
                tablo.scrollTo(d);
                return;
            }
        }
    }

    private void formuDoldur(Ders d) {
        kodAlani.setText(d.getKod());
        adAlani.setText(d.getAd());
        krediAlani.setText(String.valueOf(d.getKredi()));
        yariyilAlani.setText(String.valueOf(d.getYariyil()));
    }

    /** Formdaki yazılardan Ders oluşturur. Sayı alanları hatalıysa IslemHatasi fırlatır. */
    private Ders formdanDers() {
        int kredi;
        int yariyil;
        try {
            kredi = Integer.parseInt(krediAlani.getText().trim());
            yariyil = Integer.parseInt(yariyilAlani.getText().trim());
        } catch (NumberFormatException e) {
            throw new IslemHatasi("Kredi ve yarıyıl sayı olmalı.");
        }
        return new Ders(kodAlani.getText().trim(), adAlani.getText().trim(), kredi, yariyil);
    }

    /** Tablodaki "Ön koşullar" sütunu için: "BM101, MT101" gibi. */
    private String onKosulYazisi(String kod) {
        String[] onKosullar = DersServisi.onKosullariGetir(kod);
        String yazi = "";
        for (int i = 0; i < onKosullar.length; i++) {
            if (onKosullar[i] == null) {
                continue;
            }
            if (!yazi.isEmpty()) {
                yazi += ", ";
            }
            yazi += onKosullar[i];
        }
        return yazi.isEmpty() ? "-" : yazi;
    }
}
