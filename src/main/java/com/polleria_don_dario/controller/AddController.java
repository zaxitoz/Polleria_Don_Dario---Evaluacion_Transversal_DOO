package com.polleria_don_dario.controller;

import com.polleria_don_dario.Navegador;
import javafx.fxml.FXML;

public class AddController {

    public void configurar(){

    }

    @FXML
    public void onBack(){
        MainController controller =  Navegador.navegar("main-view.fxml", "Pedidos");
        controller.configurar();
    }


}
