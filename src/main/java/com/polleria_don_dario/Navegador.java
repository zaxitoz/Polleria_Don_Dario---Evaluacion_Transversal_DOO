package com.polleria_don_dario;

import com.polleria_don_dario.controller.AddController;
import com.polleria_don_dario.controller.MainController;
import com.polleria_don_dario.model.PedidoAve;
import com.polleria_don_dario.repository.PedidoAveRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public final class Navegador {
    private static final String RUTA_VISTA = "/com/polleria_don_dario/view/";
    private static Stage stage;

    private Navegador() {
    }

    public static void setStage(Stage stagePrincipal) {
        stage = stagePrincipal;
    }

    public static MainController abrirVistaPrincipal() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Navegador.class.getResource(RUTA_VISTA + "main-view.fxml"));
            Parent raiz = fxmlLoader.load();

            if (stage.getScene() == null) {
                stage.setScene(new Scene(raiz, 1086, 582));
            } else {
                stage.getScene().setRoot(raiz);
            }
            stage.setTitle("Pedidos");
            return fxmlLoader.getController();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void abrirFormulario(String titulo, PedidoAve pedido, PedidoAveRepository repositorio) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Navegador.class.getResource(RUTA_VISTA + "add-view.fxml"));
            Parent raiz = fxmlLoader.load();

            AddController controlador = fxmlLoader.getController();
            controlador.configurar(pedido, repositorio);

            ScrollPane scroll = new ScrollPane(raiz);
            scroll.setFitToWidth(true);

            Stage ventana = new Stage();
            ventana.initOwner(stage);
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(scroll, 620, 700));
            ventana.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}