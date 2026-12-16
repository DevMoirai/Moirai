module com.moirai.moirai {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.moirai.moirai to javafx.fxml;
    exports com.moirai.moirai;

    // JUnit testlerinin bu paketlere girebilmesi için
    opens com.moirai.moirai.veriyapilari;
    opens com.moirai.moirai.model;
}