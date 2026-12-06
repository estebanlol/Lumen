package com.example.lumen;

import com.example.lumen.conexion.ConexionDB;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("view/principal.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 820, 560);
        stage.setTitle("Lumen Estudio Fotográfico");
        stage.setScene(scene);
        stage.show();
        ConexionDB.probarConexion();
    }
}
