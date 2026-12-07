module com.example.el_reino_de_los_duelistas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.el_reino_de_los_duelistas to javafx.fxml;
    opens com.example.el_reino_de_los_duelistas.controller to javafx.fxml;
    opens com.example.el_reino_de_los_duelistas.repository to javafx.fxml;
    exports com.example.el_reino_de_los_duelistas;
}