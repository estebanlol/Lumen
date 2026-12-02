module com.example.lumen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires io.github.cdimascio.dotenv.java;


    opens com.example.lumen to javafx.fxml;
    opens com.example.lumen.controller to javafx.fxml;
    exports com.example.lumen;
}