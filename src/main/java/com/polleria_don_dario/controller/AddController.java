package com.polleria_don_dario.controller;

import com.polleria_don_dario.Navegador;
import javafx.fxml.FXML;

public class AddController {

    @FXML
    public void onBack(){
        Navegador.navegar("main-view.fxml", "Pedidos");
    }

}
