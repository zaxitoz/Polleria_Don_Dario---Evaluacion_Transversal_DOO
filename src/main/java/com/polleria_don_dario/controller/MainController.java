package com.polleria_don_dario.controller;

import com.polleria_don_dario.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {
    @FXML
    private Label welcomeText;

    public void configurar(){

    }


    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    @FXML
    protected void onAddNew(){

        AddController controller = Navegador.navegar("add-view.fxml", "Agregar pedido");
        controller.configurar();
    }
}
