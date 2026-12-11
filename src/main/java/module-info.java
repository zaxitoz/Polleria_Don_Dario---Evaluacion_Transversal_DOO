module com.polleria_don_dario {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires java.sql;

    opens com.polleria_don_dario.controller to javafx.fxml;

    exports com.polleria_don_dario;
}