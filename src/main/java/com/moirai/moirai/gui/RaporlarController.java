package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class RaporlarController {
    @FXML private Spinner<Integer> adetSecimi;
    @FXML private TableView<Ogrenci> enYuksekTablo, riskliTablo;

    @FXML
    private void initialize() {
        sutunlariKur(enYuksekTablo);
        sutunlariKur(riskliTablo);
        adetSecimi.valueProperty().addListener((o, eski, yeni) -> enYuksekGoster());
        enYuksekGoster();
        tabloyaYaz(riskliTablo, OgrenciServisi.riskliOgrenciler());
    }

    private void enYuksekGoster() {
        Integer n = adetSecimi.getValue();
        if (n != null) {
            tabloyaYaz(enYuksekTablo, OgrenciServisi.enYuksekGno(n));
        }
    }

    private void sutunlariKur(TableView<Ogrenci> tablo) {
        sutunEkle(tablo, "No", 100, Ogrenci::getNo);
        sutunEkle(tablo, "Ad", 150, Ogrenci::getAd);
        sutunEkle(tablo, "Soyad", 150, Ogrenci::getSoyad);
        sutunEkle(tablo, "Bölüm", 180, Ogrenci::getBolum);
        sutunEkle(tablo, "Sınıf", 80, o -> String.valueOf(o.getSinif()));
        sutunEkle(tablo, "GNO", 80, o -> String.format("%.2f", o.getGno()));
        tablo.setPlaceholder(new Label("Gösterilecek öğrenci yok."));
    }

    private void sutunEkle(TableView<Ogrenci> tablo, String baslik, double genislik,
                           Function<Ogrenci, String> deger) {
        TableColumn<Ogrenci, String> sutun = new TableColumn<>(baslik);
        sutun.setPrefWidth(genislik);
        sutun.setSortable(false); // sıra heap'ten geliyor
        sutun.setCellValueFactory(h -> new SimpleStringProperty(deger.apply(h.getValue())));
        tablo.getColumns().add(sutun);
    }

    private void tabloyaYaz(TableView<Ogrenci> tablo, BagliListe<Ogrenci> liste) {
        ObservableList<Ogrenci> satirlar = FXCollections.observableArrayList();
        for (Ogrenci o : liste) {
            satirlar.add(o);
        }
        tablo.setItems(satirlar);
    }
}
