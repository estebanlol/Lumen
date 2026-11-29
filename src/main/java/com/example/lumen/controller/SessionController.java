package com.example.lumen.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class SessionController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
