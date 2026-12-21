package com.moirai.moirai.gui;

import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.SubeServisi;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public class KayitController {

    @FXML private TextField ogrNoAlani;
    @FXML private ComboBox<String> subeSecimi;
    @FXML private TextField donemAlani;

    @FXML private TableView<Kayit> tablo;
    @FXML private TableColumn<Kayit, String> ogrSutunu;
    @FXML private TableColumn<Kayit, String> subeSutunu;
    @FXML private TableColumn<Kayit, String> donemSutunu;
    @FXML private TableColumn<Kayit, String> durumSutunu;

    @FXML private ListView<String> beklemeListesi;

    @FXML
    private void initialize() {
        ogrSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getOgrNo()));
        subeSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getSubeKod()));
        donemSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getDonem()));
        durumSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getDurum()));

        tablo.getSelectionModel().selectedItemProperty().addListener((g, eski, k) -> {
            if (k != null) {
                bekleListesiniGoster(k.getSubeKod());
            }
        });
        subeSecimi.valueProperty().addListener((g, eski, yeni) -> {
            if (yeni != null) {
                bekleListesiniGoster(yeni);
            }
        });

        yenile();
    }

    private void yenile() {
        String eskiSube = subeSecimi.getValue();
        ObservableList<String> subeKodlari = FXCollections.observableArrayList();
        for (Sube s : SubeServisi.tumu()) {
            subeKodlari.add(s.getSubeKod());
        }
        subeSecimi.setItems(subeKodlari);
        subeSecimi.setValue(eskiSube);

        ObservableList<Kayit> satirlar = FXCollections.observableArrayList();
        for (Kayit k : KayitServisi.sirala("OGRENCI")) {
            satirlar.add(k);
        }
        tablo.setItems(satirlar);
        tablo.refresh();

        String secili = subeSecimi.getValue();
        if (secili != null) {
            bekleListesiniGoster(secili);
        } else {
            beklemeListesi.setItems(FXCollections.observableArrayList());
        }
    }

    private void bekleListesiniGoster(String subeKod) {
        ObservableList<String> satirlar = FXCollections.observableArrayList();
        int sira = 1;
        for (String ogrNo : KayitServisi.beklemeListesi(subeKod)) {
            satirlar.add(sira + ". " + ogrNo);
            sira++;
        }
        beklemeListesi.setItems(satirlar);
    }

    @FXML
    private void kaydet() {
        try {
            String ogrNo = ogrNoAlani.getText().trim();
            String subeKod = subeSecimi.getValue();
            String donem = donemAlani.getText().trim();
            if (ogrNo.isEmpty() || subeKod == null || donem.isEmpty()) {
                throw new IslemHatasi("Öğrenci no, şube ve dönem girilmeli.");
            }
            Kayit k = KayitServisi.kaydet(ogrNo, subeKod, donem);
            yenile();
            if (Kayit.BEKLEMEDE.equals(k.getDurum())) {
                int sira = KayitServisi.beklemeSirasi(ogrNo, subeKod);
                Uyari.bilgi("Şube dolu, bekleme listesine alındı. Sıranız: " + sira);
            } else {
                Uyari.bilgi("Kaydınız alındı.");
            }
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void kayitSil() {
        try {
            Kayit k = tablo.getSelectionModel().getSelectedItem();
            if (k == null) {
                throw new IslemHatasi("Tablodan bir kayıt seçin.");
            }
            KayitServisi.sil(k.getOgrNo(), k.getSubeKod(), k.getDonem());
            yenile();
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void subeDegistir() {
        try {
            Kayit k = tablo.getSelectionModel().getSelectedItem();
            if (k == null) {
                throw new IslemHatasi("Tablodan bir kayıt seçin.");
            }
            TextInputDialog diyalog = new TextInputDialog();
            diyalog.setTitle("Şube değiştir");
            diyalog.setHeaderText(k.getOgrNo() + " için yeni şube kodu");
            diyalog.setContentText("Yeni şube:");
            Optional<String> cevap = diyalog.showAndWait();
            if (cevap.isEmpty() || cevap.get().trim().isEmpty()) {
                return;
            }
            KayitServisi.subeDegistir(k.getOgrNo(), k.getSubeKod(), cevap.get().trim(), k.getDonem());
            yenile();
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }
}