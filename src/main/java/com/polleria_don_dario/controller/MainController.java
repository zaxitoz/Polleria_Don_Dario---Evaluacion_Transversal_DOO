package com.polleria_don_dario.controller;

import com.polleria_don_dario.Navegador;
import com.polleria_don_dario.dao.PersistenciaException;
import com.polleria_don_dario.model.Cliente;
import com.polleria_don_dario.model.CortePollo;
import com.polleria_don_dario.model.PedidoAve;
import com.polleria_don_dario.model.PolloEntero;
import com.polleria_don_dario.model.Rotulable;
import com.polleria_don_dario.repository.PedidoAveRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Optional;

public class MainController {

    @FXML
    private TableView<PedidoAve> tabla;

    @FXML
    private TableColumn<PedidoAve, String> colCodigo;

    @FXML
    private TableColumn<PedidoAve, String> colTipo;

    @FXML
    private TableColumn<PedidoAve, String> colCliente;

    @FXML
    private TableColumn<PedidoAve, String> colDetalle;

    @FXML
    private TableColumn<PedidoAve, String> colPeso;

    @FXML
    private TableColumn<PedidoAve, String> colEstado;

    @FXML
    private TableColumn<PedidoAve, String> colTotalVenta;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Label lblMensaje;

    // Se recibe desde App (inyección): el controlador solo habla con el Repository.
    private PedidoAveRepository repositorio;

    private final ObservableList<PedidoAve> pedidos = FXCollections.observableArrayList();

    // Se ejecuta automáticamente al cargar el FXML: aquí se enlazan las columnas!!! :D
    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(nombreCliente(c.getValue())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(detalle(c.getValue())));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getPesoKg())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(nombreEstado(c.getValue())));
        colTotalVenta.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularTotalVenta())));

        tabla.setItems(pedidos);

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro());
    }

    // Lo llama App después de cargar esta vista, entregando el Repository.
    public void configurar(PedidoAveRepository repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            repositorio.cargar();
            aplicarFiltro();
            lblMensaje.setText("");
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private void aplicarFiltro() {
        if (repositorio == null) {
            return;
        }
        pedidos.setAll(repositorio.buscar(txtBuscar.getText()));
    }

    @FXML
    protected void onNuevoPedido() {
        // Abre el formulario en una ventana aparte y espera a que se cierre.
        Navegador.<AddController>abrirVentana("add-view.fxml", "Agregar pedido",
                controller -> controller.configurar(null, repositorio));
        cargarDatos();
    }

    @FXML
    protected void onEditarPedido() {
        PedidoAve seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un pedido de la tabla para editarlo.");
            return;
        }
        Navegador.<AddController>abrirVentana("add-view.fxml", "Editar pedido",
                controller -> controller.configurar(seleccionado, repositorio));
        cargarDatos();
    }

    @FXML
    protected void onEliminarPedido() {
        PedidoAve seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un pedido de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar pedido");
        confirmacion.setHeaderText("¿Eliminar el pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            repositorio.eliminarPedido(seleccionado.getId());
            cargarDatos();
            lblMensaje.setText("Pedido " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    protected void onVerRotulo() {
        PedidoAve seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un pedido de la tabla para ver su rótulo.");
            return;
        }
        if (seleccionado instanceof Rotulable rotulable) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Rótulo");
            alerta.setHeaderText("Rótulo del pedido " + seleccionado.getCodigo());
            alerta.setContentText(rotulable.obtenerRotulo());
            alerta.showAndWait();
        }
    }

    private String nombreCliente(PedidoAve pedido) {
        Cliente cliente = repositorio.buscarCliente(pedido.getIdCliente());
        return cliente != null ? cliente.getNombre() : "Cliente no encontrado";
    }

    private String nombreEstado(PedidoAve pedido) {
        return PedidoAve.ESTADO.get(pedido.getIdEstado() - 1);
    }

    private String detalle(PedidoAve pedido) {
        if (pedido instanceof PolloEntero entero) {
            return entero.getCategoria() + (entero.isIncluyeMenudencia() ? ", con menudencia" : ", sin menudencia");
        }
        if (pedido instanceof CortePollo corte) {
            return corte.getCorte() + (corte.isDeshuesado() ? ", deshuesado" : ", con hueso");
        }
        return "";
    }
}