package com.polleria_don_dario.repository;

import com.polleria_don_dario.dao.ClienteDAO;
import com.polleria_don_dario.dao.PedidoAveDAO;
import com.polleria_don_dario.dao.PersistenciaException;
import com.polleria_don_dario.model.Cliente;
import com.polleria_don_dario.model.PedidoAve;

import java.util.ArrayList;
import java.util.List;

/**
 * Centraliza las operaciones sobre la colección de pedidos y sus clientes.
 * Trabaja solo con las interfaces DAO (no conoce las implementaciones JDBC):
 * quien crea el repositorio le inyecta los DAO concretos.
 */
public class PedidoAveRepository {

    private final PedidoAveDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    private final List<PedidoAve> pedidos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();

    public PedidoAveRepository(PedidoAveDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    // Vuelve a leer pedidos y clientes desde la base de datos.
    public void cargar() throws PersistenciaException {
        // Primero se lee todo; si algo falla, la colección actual no queda a medias.
        List<Cliente> clientesActuales = clienteDAO.obtenerTodos();
        List<PedidoAve> pedidosActuales = pedidoDAO.obtenerTodos();

        clientes.clear();
        clientes.addAll(clientesActuales);
        pedidos.clear();
        pedidos.addAll(pedidosActuales);
    }

    public List<PedidoAve> obtenerTodos() {
        return new ArrayList<>(pedidos);
    }

    public List<Cliente> obtenerClientes() {
        return new ArrayList<>(clientes);
    }

    public Cliente buscarCliente(int idCliente) {
        for (Cliente cliente : clientes) {
            if (cliente.getId() == idCliente) {
                return cliente;
            }
        }
        return null;
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
        clientes.add(cliente);
    }

    public void registrarPedido(PedidoAve pedido) throws PersistenciaException {
        pedidoDAO.insertar(pedido);
        pedidos.add(pedido);
    }

    public void actualizarPedido(PedidoAve pedido) throws PersistenciaException {
        pedidoDAO.actualizar(pedido);

        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId() == pedido.getId()) {
                pedidos.set(i, pedido);
                return;
            }
        }
    }

    public void eliminarPedido(int id) throws PersistenciaException {
        pedidoDAO.eliminar(id);
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId() == id) {
                pedidos.remove(i);
                return;
            }
        }
    }

    // Sobrecarga: sin indicar tipo, busca en todos los tipos.
    public List<PedidoAve> buscar(String texto) {
        return buscar(texto, null);
    }

    // Busca por código o por datos del cliente (nombre, RUT o teléfono).
    // Si tipo no es null ni vacío, solo devuelve los pedidos de ese tipo.
    public List<PedidoAve> buscar(String texto, String tipo) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        List<PedidoAve> resultado = new ArrayList<>();

        for (PedidoAve pedido : pedidos) {
            boolean coincideTipo = tipo == null || tipo.isBlank() || pedido.getTipo().equals(tipo);
            if (coincideTipo && coincideTexto(pedido, criterio)) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    private boolean coincideTexto(PedidoAve pedido, String criterio) {
        if (criterio.isEmpty() || pedido.getCodigo().toLowerCase().contains(criterio)) {
            return true;
        }
        Cliente cliente = buscarCliente(pedido.getIdCliente());
        return cliente != null
                && (cliente.getNombre().toLowerCase().contains(criterio)
                || cliente.getRut().toLowerCase().contains(criterio)
                || cliente.getTelefono().contains(criterio));
    }
}