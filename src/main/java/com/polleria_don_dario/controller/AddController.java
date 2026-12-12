package com.polleria_don_dario.controller;

import com.polleria_don_dario.dao.PersistenciaException;
import com.polleria_don_dario.model.Cliente;
import com.polleria_don_dario.model.CortePollo;
import com.polleria_don_dario.model.PedidoAve;
import com.polleria_don_dario.model.PolloEntero;
import com.polleria_don_dario.repository.PedidoAveRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class AddController {

    private static final String CON_HUESO = "Con hueso";
    private static final String DESHUESADO = "Deshuesado";
    private static final int MYSQL_DUPLICADO = 1062;

    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<String> cbTpo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtPeso;
    @FXML
    private TextField txtPrecio;
    @FXML
    private ComboBox<String> cbEstado;
    @FXML
    private ComboBox<String> cbCategoria;
    @FXML
    private CheckBox chkIncluyeMenudencia;
    @FXML
    private ComboBox<String> cbCorte;
    @FXML
    private ComboBox<String> cdPresentacion;
    @FXML
    private ComboBox<Cliente> cbClienteRegistrado;
    @FXML
    private CheckBox chkRegistrarNuevoCliente;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombreCompleto;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnCancelar;

    // Lo entrega MainController al abrir la ventana yyy el controlador solo habla con el Repository.
    private PedidoAveRepository repositorio;

    private PedidoAve pedidoEditando;

    @FXML
    public void initialize() {
        cbTpo.setItems(FXCollections.observableArrayList(PolloEntero.TIPO, CortePollo.TIPO));
        cbCategoria.setItems(FXCollections.observableArrayList(PolloEntero.CATEGORIA));
        cbCorte.setItems(FXCollections.observableArrayList(CortePollo.CORTE));
        cdPresentacion.setItems(FXCollections.observableArrayList(CON_HUESO, DESHUESADO));
        cbEstado.setItems(FXCollections.observableArrayList(PedidoAve.ESTADO));

        cbClienteRegistrado.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return cliente == null ? "" : cliente.getNombre() + " (" + cliente.getRut() + ")";
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        // al elegir el tipo, solo quedan habilitados los datos propios de ese tipo :P
        cbTpo.valueProperty().addListener((obs, anterior, tipo) -> actualizarCamposPorTipo(tipo));
        actualizarCamposPorTipo(null);

        chkRegistrarNuevoCliente.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarModoCliente(nuevo));
        actualizarModoCliente(false);
    }

    public void configurar(PedidoAve pedido, PedidoAveRepository repositorio) {
        this.repositorio = repositorio;
        this.pedidoEditando = pedido;
        cargarClientes();

        if (pedido == null) {
            prepararNuevo();
        } else {
            prepararEdicion(pedido);
        }
    }

    private void prepararNuevo() {
        lblTitulo.setText("Agregar pedido");
        btnRegistrar.setText("Registrar");
        cbEstado.setValue(PedidoAve.ESTADO.get(0));
        cbEstado.setDisable(true);
    }

    private void prepararEdicion(PedidoAve pedido) {
        lblTitulo.setText("Editar pedido");
        btnRegistrar.setText("Guardar cambios");

        cbTpo.setValue(pedido.getTipo());
        cbTpo.setDisable(true);
        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setDisable(true);

        txtPeso.setText(formatearNumero(pedido.getPesoKg()));
        txtPrecio.setText(formatearNumero(pedido.getPrecioKg()));

        cbEstado.setItems(FXCollections.observableArrayList(PedidoAve.ESTADO));
        cbEstado.setValue(PedidoAve.ESTADO.get(pedido.getIdEstado() - 1));

        for (Cliente cliente : cbClienteRegistrado.getItems()) {
            if (cliente.getId() == pedido.getIdCliente()) {
                cbClienteRegistrado.setValue(cliente);
                break;
            }
        }

        if (pedido instanceof PolloEntero entero) {
            cbCategoria.setValue(entero.getCategoria());
            chkIncluyeMenudencia.setSelected(entero.isIncluyeMenudencia());
        } else if (pedido instanceof CortePollo corte) {
            cbCorte.setValue(corte.getCorte());
            cdPresentacion.setValue(corte.isDeshuesado() ? DESHUESADO : CON_HUESO);
        }
    }

    private void cargarClientes() {
        cbClienteRegistrado.setItems(FXCollections.observableArrayList(repositorio.obtenerClientes()));
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esEntero = PolloEntero.TIPO.equals(tipo);
        boolean esCorte = CortePollo.TIPO.equals(tipo);

        cbCategoria.setDisable(!esEntero);
        chkIncluyeMenudencia.setDisable(!esEntero);
        cbCorte.setDisable(!esCorte);
        cdPresentacion.setDisable(!esCorte);

        if (!esEntero) {
            cbCategoria.setValue(null);
            chkIncluyeMenudencia.setSelected(false);
        }
        if (!esCorte) {
            cbCorte.setValue(null);
            cdPresentacion.setValue(null);
        }
    }

    private void actualizarModoCliente(boolean registrarNuevo) {
        cbClienteRegistrado.setDisable(registrarNuevo);
        txtRut.setDisable(!registrarNuevo);
        txtNombreCompleto.setDisable(!registrarNuevo);
        txtTelefono.setDisable(!registrarNuevo);

        if (registrarNuevo) {
            cbClienteRegistrado.setValue(null);
        } else {
            txtRut.clear();
            txtNombreCompleto.clear();
            txtTelefono.clear();
        }
    }

    @FXML
    public void onGuardar() {
        try {
            String tipo = cbTpo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Seleccione el tipo de pedido.");
            }

            // Se validan los datos del cliente (sin guardarlo todavía) porsiaca
            Cliente clienteExistente = null;
            Cliente clienteNuevo = null;
            if (chkRegistrarNuevoCliente.isSelected()) {
                clienteNuevo = leerClienteNuevo();
            } else {
                clienteExistente = cbClienteRegistrado.getValue();
                if (clienteExistente == null) {
                    throw new IllegalArgumentException(
                            "Seleccione un cliente registrado o marque 'Registrar cliente nuevo'.");
                }
            }

            // Se validan los datos del pedido. Si el cliente es nuevo, aún no tiene id
            // se usa uno temporal solo para validar y se reemplaza al guardarlo para qe quede tpdp registrado
            int idEstado = PedidoAve.ESTADO.indexOf(cbEstado.getValue()) + 1;
            int idCliente = clienteExistente != null ? clienteExistente.getId() : 1;
            PedidoAve pedido = construirPedido(tipo, idCliente, idEstado);

            // RECIEN lo guarda
            if (clienteNuevo != null) {
                insertarClienteNuevo(clienteNuevo);
                pedido.setIdCliente(clienteNuevo.getId());
            }

            if (pedidoEditando == null) {
                repositorio.registrarPedido(pedido);
            } else {
                pedido.setId(pedidoEditando.getId());
                repositorio.actualizarPedido(pedido);
            }
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            if (esDuplicado(e)) {
                mostrarError("Ya existe un pedido con ese código. Ingrese un código distinto.");
            } else {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    public void onCancelar() {
        cerrarVentana();
    }

    private PedidoAve construirPedido(String tipo, int idCliente, int idEstado) {
        String codigo = pedidoEditando != null ? pedidoEditando.getCodigo() : txtCodigo.getText();
        double peso = leerNumero(txtPeso, "peso");
        double precio = leerNumero(txtPrecio, "precio por kg");

        if (PolloEntero.TIPO.equals(tipo)) {
            return new PolloEntero(codigo, idCliente, idEstado, peso, precio,
                    cbCategoria.getValue(), chkIncluyeMenudencia.isSelected());
        }

        if (cdPresentacion.getValue() == null) {
            throw new IllegalArgumentException("Seleccione la presentación del corte (con hueso o deshuesado).");
        }
        return new CortePollo(codigo, idCliente, idEstado, peso, precio,
                cbCorte.getValue(), DESHUESADO.equals(cdPresentacion.getValue()));
    }

    private Cliente leerClienteNuevo() {
        Cliente cliente = new Cliente(0, null, null, null);
        cliente.setRut(txtRut.getText());
        cliente.setNombre(txtNombreCompleto.getText() == null ? null : txtNombreCompleto.getText().trim());
        cliente.setTelefono(txtTelefono.getText() == null ? null : txtTelefono.getText().trim());
        return cliente;
    }

    private void insertarClienteNuevo(Cliente cliente) throws PersistenciaException {
        try {
            repositorio.registrarCliente(cliente);
        } catch (PersistenciaException e) {
            if (esDuplicado(e)) {
                throw new PersistenciaException("Ya existe un cliente con el RUT " + cliente.getRut()
                        + ". Selecciónelo en la lista de clientes registrados.", e);
            }
            throw e;
        }
    }

    private double leerNumero(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("El " + nombre + " no puede estar vacío.");
        }
        try {
            double valor = Double.parseDouble(texto);
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El " + nombre + " debe ser un número válido.");
        }
    }

    private String formatearNumero(double valor) {
        return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
    }

    // duplicadoss
    private boolean esDuplicado(PersistenciaException e) {
        return e.getCause() instanceof SQLException sql && sql.getErrorCode() == MYSQL_DUPLICADO;
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Datos no válidos");
        alerta.setHeaderText("No se pudo guardar el pedido");
        alerta.setContentText(mensaje);
        if (btnRegistrar.getScene() != null) {
            alerta.initOwner(btnRegistrar.getScene().getWindow());
        }
        alerta.showAndWait();
    }

    private void cerrarVentana() {
        ((Stage) btnRegistrar.getScene().getWindow()).close();
    }
}