package com.moirai.moirai.gui;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.servis.VeriDeposu;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import com.moirai.moirai.veriyapilari.BagliListe;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class NotController {
    @FXML private TextField ogrNoAlani,puanAlani,donemAlani,filtreAlani;
    @FXML private ComboBox<String> dersSecimi,siralaSecimi;
    @FXML private Button geriAlButonu;
    @FXML private TableView<NotKaydi> notTablosu;
    @FXML private TableColumn<NotKaydi,String> ogrSutunu,dersSutunu,harfSutunu,donemSutunu;
    @FXML private TableColumn<NotKaydi,Integer> puanSutunu;


    @FXML
    private void initialize(){
        ogrSutunu.setCellValueFactory(new PropertyValueFactory<>("ogrNo"));
        dersSutunu.setCellValueFactory(new PropertyValueFactory<>("dersKod"));
        puanSutunu.setCellValueFactory(new PropertyValueFactory<>("puan"));
        donemSutunu.setCellValueFactory(new PropertyValueFactory<>("donem"));
        harfSutunu.setCellValueFactory(veri -> new SimpleStringProperty(NotServisi.harfNotu(veri.getValue().getPuan())));

        for (Ders d: VeriDeposu.al().dersler.tumDegerler()){
            dersSecimi.getItems().add(d.getKod());
        }
        siralaSecimi.getItems().addAll("OGRENCI","DERS","PUAN");
        siralaSecimi.setValue("OGRENCI");

        filtreAlani.textProperty().addListener((obs,eski,yeni) -> tabloyuYenile());
        siralaSecimi.setOnAction(e -> tabloyuYenile());


        notTablosu.getSelectionModel().selectedItemProperty().addListener((obs,eski,secilen) ->{
            if (secilen!=null){
                ogrNoAlani.setText(secilen.getOgrNo());
                dersSecimi.setValue(secilen.getDersKod());
                puanAlani.setText(String.valueOf(secilen.getPuan()));
                donemAlani.setText(secilen.getDonem());
            }
        });
        tabloyuYenile();
    }
    @FXML
    private void notGir(){
        try {
            int puan = Integer.parseInt(puanAlani.getText().trim());
            NotServisi.notGir(ogrNoAlani.getText().trim(),dersSecimi.getValue(),puan,donemAlani.getText().trim());
            tabloyuYenile();
            AnaPencereController.durumYaz("Not girildi.");
        }catch (NumberFormatException e){
            Uyari.hata("Puan tam sayı olmalıdır.");
        }catch (IslemHatasi e){
            Uyari.hata(e.getMessage());
        }
    }


    @FXML
    private void notDuzelt(){
        try {
            int yeniPuan=Integer.parseInt(puanAlani.getText().trim());
            NotServisi.notDuzelt(ogrNoAlani.getText().trim(),dersSecimi.getValue(),donemAlani.getText().trim(),yeniPuan);
            tabloyuYenile();
            AnaPencereController.durumYaz("Not düzeltildi.");
        }catch (NumberFormatException e){
            Uyari.hata("Puan tam sayı olmalıdır.");
        }catch (IslemHatasi e){
            Uyari.hata(e.getMessage());
        }
    }
    @FXML
    private void notSil(){
        try {
            NotServisi.notSil(ogrNoAlani.getText().trim(),dersSecimi.getValue(),donemAlani.getText().trim());
            tabloyuYenile();
            AnaPencereController.durumYaz("Not Silindi.");
        }catch (IslemHatasi e){
            Uyari.hata(e.getMessage());
        }
    }

    @FXML
    private void geriAl(){
        try {
            String mesaj=NotServisi.geriAl();
            tabloyuYenile();
            AnaPencereController.durumYaz(mesaj);
        }catch (IslemHatasi e){
            Uyari.hata(e.getMessage());
        }
    }

    private void tabloyuYenile() {
        String olcut = siralaSecimi.getValue() != null ? siralaSecimi.getValue() : "OGRENCI";
        BagliListe<NotKaydi> sirali = NotServisi.sirala(olcut);

        String aranan = filtreAlani.getText() == null ? "" : filtreAlani.getText().trim().toLowerCase();
        ObservableList<NotKaydi> satirlar = FXCollections.observableArrayList();
        for (NotKaydi n : sirali) {
            if (aranan.isEmpty()
                    || n.getOgrNo().toLowerCase().contains(aranan)
                    || n.getDersKod().toLowerCase().contains(aranan)) {
                satirlar.add(n);
            }
        }
        notTablosu.setItems(satirlar);
        geriAlButonu.setText("Geri al (" + VeriDeposu.al().geriAlYigini.size() + ")");
    }

}
