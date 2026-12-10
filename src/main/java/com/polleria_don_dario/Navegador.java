package com.polleria_don_dario;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public final class Navegador {
    private static final String RUTA_VISTA = "/com/polleria_don_dario/view/";
    private static Stage stage;


    private Navegador(){

    }

    public static void setStage(Stage stagePrincipal){
        stage = stagePrincipal;
    }

    public static <T> T navegar(String fxml, String titulo){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Navegador.class.getResource(RUTA_VISTA + fxml));
            Parent raiz = fxmlLoader.load();

            if(stage.getScene() == null){
                stage.setScene(new Scene(raiz, 320, 240));
            }else{
                stage.getScene().setRoot(raiz);
            }
            stage.setTitle(titulo);
            return fxmlLoader.getController();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
