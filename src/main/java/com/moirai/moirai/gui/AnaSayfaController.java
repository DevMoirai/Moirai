package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.servis.SubeServisi;
import com.moirai.moirai.servis.VeriDeposu;
import com.moirai.moirai.veriyapilari.BagliListe;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

public class AnaSayfaController {
    /** Doluluk kartında gösterilecek şube sayısı (en dolu olanlar). */
    private static final int GOSTERILEN_SUBE = 5;

    @FXML private Label ogrenciSayisi, dersSayisi, subeSayisi, kayitSayisi;
    @FXML private VBox subeListesi, dikkatListesi;

    @FXML
    private void initialize() {
        VeriDeposu d = VeriDeposu.al();
        ogrenciSayisi.setText(String.valueOf(d.ogrenciler.getBoyut()));
        dersSayisi.setText(String.valueOf(d.dersler.getBoyut()));
        subeSayisi.setText(String.valueOf(d.subeler.getBoyut()));

        int kayitli = 0;
        for (Kayit k : KayitServisi.tumu()) {
            if (Kayit.KAYITLI.equals(k.getDurum())) {
                kayitli++;
            }
        }
        kayitSayisi.setText(String.valueOf(kayitli));

        doluluklariGoster();
        dikkatleriGoster();
    }

    /** SubeServisi.sirala("DOLULUK") küçükten büyüğe sıralar; en dolu 5 şube listenin sonundadır. */
    private void doluluklariGoster() {
        subeListesi.getChildren().clear();
        BagliListe<Sube> sirali = SubeServisi.sirala("DOLULUK");
        if (sirali.bosMu()) {
            Label bos = new Label("Henüz açılmış şube yok.");
            bos.getStyleClass().add("page-subtitle");
            subeListesi.getChildren().add(bos);
            return;
        }
        int ilk = Math.max(0, sirali.boyut() - GOSTERILEN_SUBE);
        for (int i = sirali.boyut() - 1; i >= ilk; i--) {
            subeListesi.getChildren().add(dolulukSatiri(sirali.get(i)));
        }
    }

    private VBox dolulukSatiri(Sube s) {
        int kayitli = SubeServisi.kayitliSayisi(s.getSubeKod());
        Ders ders = DersServisi.bul(s.getDersKod());

        Label kod = new Label(s.getSubeKod());
        kod.getStyleClass().add("branch-code");
        Label ad = new Label(ders == null ? "" : ders.getAd());
        ad.getStyleClass().add("branch-name");
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        Label sayi = new Label(kayitli + "/" + s.getKontenjan());
        sayi.getStyleClass().add("branch-count");
        HBox ust = new HBox(8, kod, ad, bosluk, sayi);
        ust.setAlignment(Pos.CENTER_LEFT);

        ProgressBar cubuk = new ProgressBar(Math.min(1.0, (double) kayitli / s.getKontenjan()));
        cubuk.setMaxWidth(Double.MAX_VALUE);
        cubuk.getStyleClass().add("fill-bar");
        if (kayitli >= s.getKontenjan()) {
            cubuk.getStyleClass().add("full");
        }
        return new VBox(6, ust, cubuk);
    }

    private void dikkatleriGoster() {
        int dolu = 0;
        for (Sube s : SubeServisi.tumu()) {
            if (SubeServisi.doluMu(s.getSubeKod())) {
                dolu++;
            }
        }
        if (dolu > 0) {
            dikkatEkle(dolu + " şubenin kontenjanı dolu", "dot-critical");
        }
        int bekleyen = KayitServisi.tumBekleyenler().boyut();
        if (bekleyen > 0) {
            dikkatEkle(bekleyen + " öğrenci bekleme listesinde", "dot-warning");
        }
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
