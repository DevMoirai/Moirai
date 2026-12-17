package com.moirai.moirai.gui;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public final class Uyari {
    private Uyari(){
    }

    public static void hata(String mesaj){
        Alert alert= new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Hata");
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }
    public static void bilgi(String mesaj){
        Alert alert=new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Bilgi");
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }
    public static boolean onay(String mesaj){
        Alert alert=new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Onay");
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        Optional<ButtonType> sonuc = alert.showAndWait();
        return sonuc.isPresent() && sonuc.get() == ButtonType.OK;

    }
}

