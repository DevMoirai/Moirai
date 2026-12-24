package com.moirai.moirai;

import com.moirai.moirai.dosya.OblDosyasi;
import com.moirai.moirai.gui.AnaPencereController;
import com.moirai.moirai.gui.Uyari;
import com.moirai.moirai.servis.VeriDeposu;
import com.moirai.moirai.servis.BelgeServisi;
import com.moirai.moirai.web.WebSunucusu;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCharacterCombination;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Time;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class MoiraiApp extends Application {
private Timeline otomatikKayit;

@Override
    public void start(Stage stage) throws IOException{
    int hatali = OblDosyasi.yukle();

    FXMLLoader yukleyici = new FXMLLoader(MoiraiApp.class.getResource("ana-pencere.fxml"));
    Scene sahne = new Scene(yukleyici.load());
    stage.setTitle("Moirai OBS");
    stage.setScene(sahne);
    stage.show();

    //Web sunucusunu baslat ve durum cubuguna yaz
    String webMesaj;
    try {
        WebSunucusu.baslat(8080);
        webMesaj="Web: http://localhost:8080";
        try {
            WebSunucusu.dogrulamaBaslat(BelgeServisi.DOGRULAMA_PORTU);
        } catch (IOException e) {
            webMesaj+=" (QR doğrulama açılmadı: port dolu)";
        }
    }catch (IOException e){
        webMesaj="Web arayüzü açılmadı: port dolu";
    }
    if (hatali>0){
        AnaPencereController.durumYaz("Yüklendi ("+ hatali + "hatalı satır) ." +webMesaj);
    }else {
        AnaPencereController.durumYaz("Hazır . " + webMesaj);
    }


    //Ctrl+S ile elle kaydetme
    sahne.getAccelerators().put(
            new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),() ->{
                try {
                    OblDosyasi.kaydet();
                    AnaPencereController.durumYaz("Kaydedildi.");
                }catch (IOException e){
                    Uyari.hata("Kaydedilmedi: " + e.getMessage());
                }
            }
    );

    //60 sn'de bir otomatik kayıt
    otomatikKayit=new Timeline(new KeyFrame(Duration.seconds(60),e ->{
        if (!VeriDeposu.al().degistiMi()){
            return;
        }
        String metin = OblDosyasi.metneCevir();
        Task<Void> gorev = new Task<>() {
            @Override
            protected Void call() throws Exception {
                OblDosyasi.metniYaz(metin);
                return null;
            }
        };
        gorev.setOnSucceeded(ev -> {
            VeriDeposu.al().kaydedildi();
            String saat= LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            AnaPencereController.durumYaz("Otomatik kaydedildi " + saat);
        });
        new Thread(gorev).start();
    }));
    otomatikKayit.setCycleCount(Timeline.INDEFINITE);
    otomatikKayit.play();


    //kapanısta kaydedilmemis degisiklik varsa soralım
    stage.setOnCloseRequest(event -> {
        if (!VeriDeposu.al().degistiMi()){
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Çıkış");
        alert.setHeaderText(null);
        alert.setContentText("Kaydedilmemiş değişiklikler var. Kaydedilsin mi?");
        ButtonType kaydetBtn = new ButtonType("Kaydet");
        ButtonType kaydetmeBtn = new ButtonType("Kaydetme");
        ButtonType iptalBtn = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(kaydetBtn,kaydetmeBtn,iptalBtn);

        Optional<ButtonType> secim = alert.showAndWait();
        if (secim.isEmpty() || secim.get() == iptalBtn){
            event.consume();
        } else if (secim.get()==kaydetBtn) {
            try {
                OblDosyasi.kaydet();
            }catch (IOException e){
                Uyari.hata("Kaydedilmedi: " + e.getMessage());
                event.consume();
            }
        }
    });
}
@Override
    public void stop(){
    if (otomatikKayit!=null){
        otomatikKayit.stop();
    }
    WebSunucusu.durdur();
}
}