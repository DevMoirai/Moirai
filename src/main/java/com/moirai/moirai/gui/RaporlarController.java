package com.moirai.moirai.gui;

import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.servis.SubeServisi;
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
    @FXML private TableView<String[]> bekleyenTablo;

    @FXML
    private void initialize() {
        sutunlariKur(enYuksekTablo);
        sutunlariKur(riskliTablo);
        adetSecimi.valueProperty().addListener((o, eski, yeni) -> enYuksekGoster());
        enYuksekGoster();
        tabloyaYaz(riskliTablo, OgrenciServisi.riskliOgrenciler());
        bekleyenleriGoster();
    }

    /** Her şubenin kuyruğu baştan sona okunur; sıra numarası kuyruktaki yerdir. */
    private void bekleyenleriGoster() {
        String[] basliklar = {"Şube", "Sıra", "No", "Ad Soyad", "Dönem"};
        double[] genislikler = {120, 70, 100, 220, 110};
        for (int i = 0; i < basliklar.length; i++) {
            final int sutunNo = i;
            TableColumn<String[], String> sutun = new TableColumn<>(basliklar[i]);
            sutun.setPrefWidth(genislikler[i]);
            sutun.setSortable(false);
            sutun.setCellValueFactory(h -> new SimpleStringProperty(h.getValue()[sutunNo]));
            bekleyenTablo.getColumns().add(sutun);
        }
        bekleyenTablo.setPlaceholder(new Label("Bekleme listesinde öğrenci yok."));

        ObservableList<String[]> satirlar = FXCollections.observableArrayList();
        for (Sube s : SubeServisi.tumu()) {
            int sira = 1;
            for (String no : KayitServisi.beklemeListesi(s.getSubeKod())) {
                Ogrenci o = OgrenciServisi.bul(no);
                String ad = o == null ? "-" : o.getAd() + " " + o.getSoyad();
                satirlar.add(new String[] {s.getSubeKod(), String.valueOf(sira), no, ad, donemi(no, s.getSubeKod())});
                sira++;
            }
        }
        bekleyenTablo.setItems(satirlar);
    }

    private String donemi(String no, String subeKod) {
        for (Kayit k : KayitServisi.tumBekleyenler()) {
            if (k.getOgrNo().equals(no) && k.getSubeKod().equals(subeKod)) {
                return k.getDonem();
            }
        }
        return "-";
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
