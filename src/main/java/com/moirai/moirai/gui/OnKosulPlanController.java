package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.veriyapilari.BagliListe;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Ön Koşul ve Dönem Planı ekranı.
 * Üstte ön koşul ekleme/kaldırma (döngü DersServisi'nde DFS ile reddedilir),
 * altta kredi sınırlı dönem planı (Kahn). Her dönem bir kart olarak gösterilir.
 */
public class OnKosulPlanController {

    @FXML private ComboBox<String> dersKutusu, onKosulKutusu;
    @FXML private Label dogrudanYazisi, planOzeti;
    @FXML private ListView<String> zincirListesi;
    @FXML private Spinner<Integer> krediSiniri;
    @FXML private HBox donemKutusu;

    /** Açılır kutulardaki derslerin kodları (kutudaki sırayla). */
    private String[] kodlar = new String[0];

    @FXML
    private void initialize() {
        krediSiniri.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 60, DersServisi.VARSAYILAN_KREDI_SINIRI));
        kutulariDoldur();
    }

    // ---------------- Ön koşul ----------------

    @FXML
    private void onKosulEkle() {
        String ders = secilenKod(dersKutusu);
        String onKosul = secilenKod(onKosulKutusu);
        if (ders == null || onKosul == null) {
            Uyari.hata("Önce ders ve ön koşul seçin.");
            return;
        }
        try {
            DersServisi.onKosulEkle(onKosul, ders);
            AnaPencereController.durumYaz(onKosul + " → " + ders + " ön koşulu eklendi");
            onKosullariGoster();
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage()); // döngü olursa: "Bu ön koşul döngü oluşturur"
        }
    }

    @FXML
    private void onKosulKaldir() {
        String ders = secilenKod(dersKutusu);
        String onKosul = secilenKod(onKosulKutusu);
        if (ders == null || onKosul == null) {
            Uyari.hata("Önce ders ve ön koşul seçin.");
            return;
        }
        try {
            DersServisi.onKosulKaldir(onKosul, ders);
            AnaPencereController.durumYaz(onKosul + " → " + ders + " ön koşulu kaldırıldı");
            onKosullariGoster();
        } catch (IslemHatasi e) {
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void dersSecildi() {
        onKosullariGoster();
    }

    /** Seçili dersin doğrudan ön koşullarını yazar, bütün zinciri (dolaylılar dahil) listeler. */
    private void onKosullariGoster() {
        String kod = secilenKod(dersKutusu);
        ObservableList<String> satirlar = FXCollections.observableArrayList();
        if (kod == null) {
            dogrudanYazisi.setText("Soldan bir ders seçin.");
            zincirListesi.setItems(satirlar);
            return;
        }

        String[] dogrudan = DersServisi.onKosullariGetir(kod);
        String[] zincir = DersServisi.tumOnKosullariGetir(kod);

        if (dogrudan.length == 0) {
            dogrudanYazisi.setText(kod + " dersinin ön koşulu yok.");
        } else {
            dogrudanYazisi.setText(kod + " için doğrudan: " + String.join(", ", dogrudan)
                    + "  ·  zincirin tamamı: " + zincir.length + " ders");
        }

        for (int i = 0; i < zincir.length; i++) {
            String tur = iceriyor(dogrudan, zincir[i]) ? "doğrudan" : "dolaylı";
            Ders d = DersServisi.bul(zincir[i]);
            String ad = d == null ? "" : " - " + d.getAd();
            satirlar.add(zincir[i] + ad + "  (" + tur + ")");
        }
        zincirListesi.setItems(satirlar);
    }

    // ---------------- Dönem planı ----------------

    @FXML
    private void planOlustur() {
        int sinir = krediSiniri.getValue();
        BagliListe<BagliListe<Ders>> plan = DersServisi.donemPlaniOlustur(sinir);
        donemKutusu.getChildren().clear();

        if (plan == null) {
            planOzeti.setText("Plan oluşturulamadı.");
            Uyari.hata("Ön koşullarda döngü var, dönem planı oluşturulamadı.");
            return;
        }
        if (plan.bosMu()) {
            planOzeti.setText("Henüz ders yok. Önce Ders Yönetimi'nden ders ekleyin.");
            return;
        }

        int donemNo = 1;
        int toplamKredi = 0;
        for (BagliListe<Ders> donem : plan) {
            int donemKredisi = 0;
            for (Ders d : donem) {
                donemKredisi += d.getKredi();
            }
            toplamKredi += donemKredisi;
            donemKutusu.getChildren().add(donemKarti(donemNo, donemKredisi, donem));
            donemNo++;
        }
        planOzeti.setText((donemNo - 1) + " dönem · toplam " + toplamKredi + " kredi · dönem sınırı " + sinir);
        AnaPencereController.durumYaz("Dönem planı oluşturuldu (" + (donemNo - 1) + " dönem)");
    }

    /** "1. Dönem · 12 kredi" başlıklı, altında dersleri olan bir kart. */
    private VBox donemKarti(int donemNo, int kredi, BagliListe<Ders> dersler) {
        VBox kart = new VBox(6);
        kart.getStyleClass().add("card");
        kart.setPrefWidth(190);
        kart.setMinWidth(190);

        Label baslik = new Label(donemNo + ". Dönem · " + kredi + " kredi");
        baslik.getStyleClass().add("card-title");
        kart.getChildren().add(baslik);

        for (Ders d : dersler) {
            Label kod = new Label(d.getKod() + "  (" + d.getKredi() + " kr)");
            kod.getStyleClass().add("branch-code");
            Label ad = new Label(d.getAd());
            ad.getStyleClass().add("branch-name");
            ad.setWrapText(true);
            kart.getChildren().addAll(kod, ad);
        }
        return kart;
    }

    // ---------------- Yardımcılar ----------------

    /** İki açılır kutuyu da "BM201 - Veri Yapilari" yazılarıyla doldurur. */
    private void kutulariDoldur() {
        BagliListe<Ders> tum = DersServisi.tumu();
        kodlar = new String[tum.boyut()];
        ObservableList<String> yazilar = FXCollections.observableArrayList();
        int i = 0;
        for (Ders d : tum) {
            kodlar[i++] = d.getKod();
            yazilar.add(d.toString());
        }
        dersKutusu.setItems(yazilar);
        onKosulKutusu.setItems(FXCollections.observableArrayList(yazilar));
    }

    /** Kutuda seçili dersin kodu, seçim yoksa null. */
    private String secilenKod(ComboBox<String> kutu) {
        int i = kutu.getSelectionModel().getSelectedIndex();
        if (i < 0 || i >= kodlar.length) {
            return null;
        }
        return kodlar[i];
    }

    private boolean iceriyor(String[] dizi, String aranan) {
        for (int i = 0; i < dizi.length; i++) {
            if (dizi[i].equals(aranan)) {
                return true;
            }
        }
        return false;
    }
}