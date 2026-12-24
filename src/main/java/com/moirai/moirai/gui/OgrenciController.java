package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class OgrenciController {
    @FXML private TextField noAlani, adAlani, soyadAlani, bolumAlani, aramaAlani;
    @FXML private ComboBox<Integer> sinifSecimi;
    @FXML private ComboBox<String> siralamaSecimi;
    @FXML private TableView<Ogrenci> tablo;
    @FXML private TableColumn<Ogrenci, String> noSutunu, adSutunu, soyadSutunu, bolumSutunu, gnoSutunu;
    @FXML private TableColumn<Ogrenci, Integer> sinifSutunu;

    @FXML
    private void initialize() {
        noSutunu.setCellValueFactory(new PropertyValueFactory<>("no")); // getNo()'yu çağırır
        adSutunu.setCellValueFactory(new PropertyValueFactory<>("ad"));
        soyadSutunu.setCellValueFactory(new PropertyValueFactory<>("soyad"));
        bolumSutunu.setCellValueFactory(new PropertyValueFactory<>("bolum"));
        sinifSutunu.setCellValueFactory(new PropertyValueFactory<>("sinif"));
        gnoSutunu.setCellValueFactory(h ->
                new SimpleStringProperty(String.format("%.2f", h.getValue().getGno())));

        sinifSecimi.getItems().addAll(1, 2, 3, 4);
        siralamaSecimi.getItems().addAll("Numara", "Ad", "GNO");
        siralamaSecimi.setValue("Numara");

        aramaAlani.textProperty().addListener((o, eski, yeni) -> yenile());
        siralamaSecimi.setOnAction(e -> yenile());
        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, yeni) -> formuDoldur(yeni));
        yenile();
    }

    /** Arama ve sıralama seçimine göre tabloyu servisten yeniden doldurur. */
    private void yenile() {
        BagliListe<Ogrenci> bulunanlar = OgrenciServisi.ara(aramaAlani.getText());
        ObservableList<Ogrenci> satirlar = FXCollections.observableArrayList();
        for (Ogrenci o : OgrenciServisi.sirala(bulunanlar, olcut())) {
            satirlar.add(o);
        }
        tablo.setItems(satirlar);
    }

    private String olcut() {
        return switch (siralamaSecimi.getValue()) {
            case "Ad" -> "AD";
            case "GNO" -> "GNO";
            default -> "NO";
        };
    }

    @FXML
    private void ekle() {
        islemYap(() -> OgrenciServisi.ekle(formdanOku()), "Öğrenci eklendi.");
    }

    @FXML
    private void guncelle() {
        islemYap(() -> OgrenciServisi.guncelle(formdanOku()), "Öğrenci güncellendi.");
    }

    @FXML
    private void sil() {
        Ogrenci o = OgrenciServisi.bul(noAlani.getText().trim());
        if (o == null) {
            Uyari.hata("Silmek için tablodan bir öğrenci seçin.");
            return;
        }
        if (Uyari.onay(o + " ile ders kayıtları ve notları silinsin mi?")) {
            islemYap(() -> OgrenciServisi.sil(o.getNo()), "Öğrenci silindi.");
        }
    }

    /** İşlem başarılıysa formu ve tabloyu yeniler, kural hatasında mesajı gösterir. */
    private void islemYap(Runnable islem, String mesaj) {
        try {
            islem.run();
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
            return;
        }
        temizle();
        yenile();
        AnaPencereController.durumYaz(mesaj);
        AnaPencereController.sayacGuncelle();
    }

    @FXML
    private void temizle() {
        tablo.getSelectionModel().clearSelection();
        noAlani.clear();
        adAlani.clear();
        soyadAlani.clear();
        bolumAlani.clear();
        sinifSecimi.setValue(null);
        noAlani.setDisable(false);
    }

    private Ogrenci formdanOku() {
        if (sinifSecimi.getValue() == null) {
            throw new IslemHatasi("Sınıf seçin");
        }
        return new Ogrenci(noAlani.getText().trim(), adAlani.getText().trim(),
                soyadAlani.getText().trim(), bolumAlani.getText().trim(), sinifSecimi.getValue());
    }

    private void formuDoldur(Ogrenci o) {
        if (o == null) {
            return;
        }
        noAlani.setText(o.getNo());
        noAlani.setDisable(true); // numara değişmez; yeni öğrenci için Temizle
        adAlani.setText(o.getAd());
        soyadAlani.setText(o.getSoyad());
        bolumAlani.setText(o.getBolum());
        sinifSecimi.setValue(o.getSinif());
    }
}
