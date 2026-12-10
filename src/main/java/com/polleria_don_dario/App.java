package com.polleria_don_dario;

import com.polleria_don_dario.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Navegador.setStage(stage);
        //Ya que estan "pasados por referencia" pueden modificarse fuera de la funcion (Navegador en este caso)
        stage.setMinHeight(600);
        stage.setMinWidth(800);

        MainController controlador = Navegador.navegar("main-view.fxml", "Pedidos");
        controlador.configurar();
        stage.show();
    }
}
