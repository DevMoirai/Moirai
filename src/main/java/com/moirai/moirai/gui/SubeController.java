package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.SubeServisi;
import com.moirai.moirai.veriyapilari.BagliListe;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class SubeController {

    private static final String HEPSI = "(Hepsi)";

    @FXML private TextField subeKodAlani;
    @FXML private ComboBox<String> dersSecimi;
    @FXML private TextField kontenjanAlani;
    @FXML private ComboBox<String> gunSecimi;
    @FXML private TextField baslangicAlani;
    @FXML private TextField bitisAlani;
    @FXML private ComboBox<String> filtreDers;
    @FXML private ComboBox<String> filtreGun;

    @FXML private TableView<Sube> tablo;
    @FXML private TableColumn<Sube, String> kodSutunu;
    @FXML private TableColumn<Sube, String> dersSutunu;
    @FXML private TableColumn<Sube, String> gunSutunu;
    @FXML private TableColumn<Sube, String> saatSutunu;
    @FXML private TableColumn<Sube, String> dolulukSutunu;
    @FXML private TableColumn<Sube, String> bekleyenSutunu;

    @FXML
    private void initialize() {
        ObservableList<String> gunler = FXCollections.observableArrayList(
                "PAZARTESI", "SALI", "CARSAMBA", "PERSEMBE", "CUMA");
        gunSecimi.setItems(gunler);

        ObservableList<String> filtreGunler = FXCollections.observableArrayList(HEPSI);
        filtreGunler.addAll(gunler);
        filtreGun.setItems(filtreGunler);
        filtreGun.setValue(HEPSI);

        kodSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getSubeKod()));
        dersSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getDersKod()));
        gunSutunu.setCellValueFactory(h -> new SimpleStringProperty(h.getValue().getGun()));
        saatSutunu.setCellValueFactory(h -> new SimpleStringProperty(
                h.getValue().getBaslangic() + "-" + h.getValue().getBitis()));
        dolulukSutunu.setCellValueFactory(h -> new SimpleStringProperty(
                SubeServisi.kayitliSayisi(h.getValue().getSubeKod()) + "/" + h.getValue().getKontenjan()));
        bekleyenSutunu.setCellValueFactory(h -> new SimpleStringProperty(
                String.valueOf(KayitServisi.beklemeListesi(h.getValue().getSubeKod()).boyut())));

        tablo.getSelectionModel().selectedItemProperty().addListener((g, eski, s) -> {
            if (s != null) {
                subeKodAlani.setText(s.getSubeKod());
                dersSecimi.setValue(s.getDersKod());
                kontenjanAlani.setText(String.valueOf(s.getKontenjan()));
                gunSecimi.setValue(s.getGun());
                baslangicAlani.setText(s.getBaslangic());
                bitisAlani.setText(s.getBitis());
            }
        });

        yenile();
    }

    @FXML
    private void yenile() {
        if (tablo == null || filtreDers == null) return;

        // ders listesini tazele (seçimi koru)
        String eskiDers = dersSecimi.getValue();
        String eskiFiltre = filtreDers.getValue();
        ObservableList<String> dersKodlari = FXCollections.observableArrayList();
        ObservableList<String> filtreDersler = FXCollections.observableArrayList(HEPSI);
        for (Ders d : DersServisi.tumu()) {
            dersKodlari.add(d.getKod());
            filtreDersler.add(d.getKod());
        }
        dersSecimi.setItems(dersKodlari);
        dersSecimi.setValue(eskiDers);
        filtreDers.setOnAction(null);
        filtreDers.setItems(filtreDersler);
        filtreDers.setValue(eskiFiltre == null ? HEPSI : eskiFiltre);
        filtreDers.setOnAction(e -> yenile());

        String dersF = filtreDers.getValue();
        String gunF = filtreGun.getValue();

        ObservableList<Sube> satirlar = FXCollections.observableArrayList();
        BagliListe<Sube> liste = SubeServisi.tumu();
        for (Sube s : liste) {
            if (dersF != null && !HEPSI.equals(dersF) && !s.getDersKod().equals(dersF)) continue;
            if (gunF != null && !HEPSI.equals(gunF) && !s.getGun().equals(gunF)) continue;
            satirlar.add(s);
        }
        tablo.setItems(satirlar);
        tablo.refresh();
    }

    private Sube formdanOku() {
        int kontenjan;
        try {
            kontenjan = Integer.parseInt(kontenjanAlani.getText().trim());
        } catch (NumberFormatException e) {
            throw new IslemHatasi("Kontenjan sayı olmalı.");
        }
        if (subeKodAlani.getText().trim().isEmpty()) {
            throw new IslemHatasi("Şube kodu boş olamaz.");
        }
        if (dersSecimi.getValue() == null || gunSecimi.getValue() == null) {
            throw new IslemHatasi("Ders ve gün seçin.");
        }
        return new Sube(subeKodAlani.getText().trim(), dersSecimi.getValue(), kontenjan,
                gunSecimi.getValue(), baslangicAlani.getText().trim(), bitisAlani.getText().trim());
    }

    @FXML
    private void ac() {
        try {
            SubeServisi.ac(formdanOku());
            yenile();
            temizle();
            Uyari.bilgi("Şube açıldı.");
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void guncelle() {
        try {
            SubeServisi.guncelle(formdanOku());
            yenile();
            Uyari.bilgi("Şube güncellendi.");
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void sil() {
        try {
            SubeServisi.sil(subeKodAlani.getText().trim());
            yenile();
            temizle();
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void temizle() {
        subeKodAlani.clear();
        dersSecimi.setValue(null);
        kontenjanAlani.clear();
        gunSecimi.setValue(null);
        baslangicAlani.clear();
        bitisAlani.clear();
        tablo.getSelectionModel().clearSelection();
    }
}