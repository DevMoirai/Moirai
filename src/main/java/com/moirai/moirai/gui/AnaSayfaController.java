package com.moirai.moirai.gui;

import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.servis.VeriDeposu;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

public class AnaSayfaController {
    @FXML private Label ogrenciSayisi, dersSayisi, subeSayisi, kayitSayisi;
    @FXML private VBox subeListesi, dikkatListesi;

    @FXML
    private void initialize() {
        VeriDeposu d = VeriDeposu.al();
        ogrenciSayisi.setText(String.valueOf(d.ogrenciler.getBoyut()));
        dersSayisi.setText(String.valueOf(d.dersler.getBoyut()));
        // TODO: SubeServisi ve KayitServisi (Üye 3) gelince subeSayisi, kayitSayisi,
        // subeListesi, bekleyen öğrenci sayısı ve dolu şubeler de buradan doldurulacak.

        int riskli = OgrenciServisi.riskliOgrenciler().boyut();
        if (riskli > 0) {
            dikkatEkle(riskli + " öğrencinin GNO'su 2.00 altında", "dot-critical");
        }
        if (dikkatListesi.getChildren().isEmpty()) {
            Label bos = new Label("Dikkat gerektiren bir durum yok.");
            bos.getStyleClass().add("page-subtitle");
            dikkatListesi.getChildren().add(bos);
        }
    }

    private void dikkatEkle(String mesaj, String noktaStili) {
        Circle nokta = new Circle(3.5);
        nokta.getStyleClass().add(noktaStili);
        Label yazi = new Label(mesaj);
        yazi.getStyleClass().add("alert-text");
        HBox satir = new HBox(11, nokta, yazi);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.getStyleClass().add("alert-row");
        dikkatListesi.getChildren().add(satir);
    }

    /** Tıklanan bağlantının userData'sında yazan sol menü butonuna basar. */
    @FXML
    private void sayfayaGit(ActionEvent olay) {
        Node tiklanan = (Node) olay.getSource();
        Button menu = (Button) tiklanan.getScene().lookup("#" + tiklanan.getUserData());
        menu.fire();
    }
}
