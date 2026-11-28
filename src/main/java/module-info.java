module com.moirai.moirai {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.rmi;


    opens com.moirai.moirai to javafx.fxml;
    exports com.moirai.moirai;
}