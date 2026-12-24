package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.BelgeServisi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.web.QrKod;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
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

    /** Seçili öğrencinin doğrulama QR'ını gösterir; telefonla okutulunca belge doğrulanır. */
    @FXML
    private void belgeGoster() {
        Ogrenci o = OgrenciServisi.bul(noAlani.getText().trim());
        if (o == null) {
            Uyari.hata("Belge için tablodan bir öğrenci seçin.");
            return;
        }
        String adres;
        String kod;
        try {
            adres = BelgeServisi.dogrulamaAdresi(o.getNo());
            kod = BelgeServisi.dogrulamaKodu(o.getNo());
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
            return;
        }
        boolean[][] m = QrKod.matris(adres);
        int kare = Math.max(4, 260 / m.length);
        Canvas tuval = new Canvas(m.length * kare, m.length * kare);
        GraphicsContext g = tuval.getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, tuval.getWidth(), tuval.getHeight());
        g.setFill(Color.BLACK);
        for (int y = 0; y < m.length; y++) {
            for (int x = 0; x < m.length; x++) {
                if (m[y][x]) {
                    g.fillRect(x * kare, y * kare, kare, kare);
                }
            }
        }
        Label bilgi = new Label(o.getAd() + " " + o.getSoyad() + " · " + o.getNo()
                + "\nGNO: " + String.format("%.2f", o.getGno()) + " · Doğrulama kodu: " + kod);
        Label not = new Label("Telefon aynı Wi-Fi ağında olmalı. Not ya da bilgi değişirse eski QR geçersiz olur.\n"
                + "Yazdırılabilir belge: http://localhost:8080/belge?no=" + o.getNo());
        not.setWrapText(true);
        not.setMaxWidth(340);
        VBox kutu = new VBox(10, tuval, bilgi, not);
        kutu.setAlignment(Pos.CENTER);
        kutu.setPadding(new Insets(10));

        Alert pencere = new Alert(Alert.AlertType.INFORMATION);
        pencere.setTitle("Öğrenci belgesi");
        pencere.setHeaderText("Belgeyi doğrulamak için QR'ı okutun");
        pencere.getDialogPane().setContent(kutu);
        pencere.showAndWait();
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
