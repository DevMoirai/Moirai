package com.moirai.moirai.gui;

import com.moirai.moirai.MoiraiApp;
import com.moirai.moirai.servis.VeriDeposu;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class AnaPencereController {
    @FXML
    private StackPane icerikAlani;
    @FXML
    private Label durumYazisi, sayacYazisi;
    @FXML
    private Button anaSayfaButonu, ogrenciButonu, dersButonu, onKosulButonu, subeButonu, kayitButonu, notButonu, raporButonu;

    private static AnaPencereController ornek;

    @FXML
    private void initialize() {
        ornek = this;
        sayfaAc("ana-sayfa.fxml", anaSayfaButonu);
    }

    private void sayfaAc(String fxml, Button aktifButon) {
        try {
            Parent sayfa = FXMLLoader.load(MoiraiApp.class.getResource(fxml));
            icerikAlani.getChildren().setAll(sayfa);

            Button[] butonlar = {anaSayfaButonu, ogrenciButonu, dersButonu, onKosulButonu, subeButonu, kayitButonu, notButonu, raporButonu};

            for (Button b : butonlar) {
                b.getStyleClass().remove("active");
            }
            aktifButon.getStyleClass().add("active");
            sayacGuncelle();
        } catch (IOException e) {
            Uyari.hata("Sayfa açılmadı: " + fxml);
        }
    }

    @FXML
    private void anaSayfaAc() {
        sayfaAc("ana-sayfa.fxml", anaSayfaButonu);
    }
    @FXML
    private void ogrenciAc() {
        sayfaAc("ogrenci.fxml", ogrenciButonu);
    }
    @FXML private void dersAc() {
        sayfaAc("ders.fxml", dersButonu);
    }
    @FXML private void onKosulAc () {
            sayfaAc("onkosul-plan.fxml", onKosulButonu);
    }
    @FXML private void subeAc () {
            sayfaAc("sube.fxml", subeButonu);
    }
    @FXML private void kayitAc () {
            sayfaAc("kayit.fxml", kayitButonu);
    }
    @FXML private void notAc () {
            sayfaAc("not.fxml", notButonu);
    }
    @FXML private void raporAc () {
            sayfaAc("raporlar.fxml", raporButonu);
    }
    public static void durumYaz(String mesaj){
        if(ornek != null){
            ornek.durumYazisi.setText(mesaj);
        }
    }
    public static void sayacGuncelle(){
        if (ornek!=null){
            VeriDeposu d=VeriDeposu.al();
            ornek.sayacYazisi.setText(
                    "Öğrenci: " + d.ogrenciler.getBoyut()
                    + " · Ders: " +d.dersler.getBoyut()
                    + " · Not: " +d.notlar.boyut()
            );
        }
    }

}
