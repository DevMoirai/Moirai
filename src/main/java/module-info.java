module com.moirai.moirai {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.httpserver;
    requires java.sql;
    requires com.google.zxing;


    opens com.moirai.moirai to javafx.fxml;
    opens com.moirai.moirai.gui to javafx.fxml;
    exports com.moirai.moirai;

    // JUnit testlerinin bu paketlere girebilmesi için
    opens com.moirai.moirai.veriyapilari;
    opens com.moirai.moirai.veriyapilari.kuyruk;
    opens com.moirai.moirai.model;
    opens com.moirai.moirai.dosya;
    opens com.moirai.moirai.servis;
}