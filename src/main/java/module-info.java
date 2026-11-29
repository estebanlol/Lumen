module com.example.lumen {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.lumen to javafx.fxml;
    exports com.example.lumen;
}