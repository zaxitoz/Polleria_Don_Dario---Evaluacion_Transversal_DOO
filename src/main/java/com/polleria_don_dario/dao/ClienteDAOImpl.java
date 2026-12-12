package com.polleria_don_dario.dao;

import com.polleria_don_dario.conexion.ConexionBD;
import com.polleria_don_dario.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, rut, nombre_completo, telefono
                FROM cliente
                ORDER BY id
                """;

        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = """
                INSERT INTO cliente (rut, nombre_completo, telefono)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new SQLException("Se esperaba insertar 1 fila y se insertaron " + filas + ".");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del cliente.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = """
                UPDATE cliente
                SET rut = ?, nombre_completo = ?, telefono = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un cliente con el identificador " + cliente.getId() + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un cliente con el identificador " + id + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el cliente (puede tener pedidos asociados).", e);
        }
    }
}