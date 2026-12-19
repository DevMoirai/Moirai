package com.moirai.moirai;

import com.moirai.moirai.gui.AnaPencereController;
import com.moirai.moirai.web.WebSunucusu;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MoiraiApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader yukleyici = new FXMLLoader(MoiraiApp.class.getResource("ana-pencere.fxml"));
        Scene sahne = new Scene(yukleyici.load());
        stage.setTitle("Moirai OBS");
        stage.setScene(sahne);
        stage.show();

        try {
            WebSunucusu.baslat(8080);
            AnaPencereController.durumYaz("Hazır · Web:http:/localhost:8080");
        }catch (IOException e){
            AnaPencereController.durumYaz("Web Arayüzü açılamadı: port dolu");
        }
    }

    @Override
    public void stop(){
        WebSunucusu.durdur();
    }
}