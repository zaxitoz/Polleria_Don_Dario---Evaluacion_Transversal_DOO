package com.polleria_don_dario.dao;

import com.polleria_don_dario.conexion.ConexionBD;
import com.polleria_don_dario.model.CortePollo;
import com.polleria_don_dario.model.PedidoAve;
import com.polleria_don_dario.model.PolloEntero;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoAveDAOImpl implements PedidoAveDAO{

    private static final int TIPO_ENTERO = 1;
    private static final int TIPO_CORTE = 2;

    private static final String DESHUESADO = "Deshuesado";
    private static final String CON_HUESO = "Con hueso";

    @Override
    public List<PedidoAve> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, codigo, id_cliente, id_tipo, id_estado, peso_kg, precio_kg,
                       categoria, incluye_menudencia,
                       corte, presentacion
                FROM pedido_ave
                ORDER BY id
                """;
        List<PedidoAve> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()){
                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                int idCliente = rs.getInt("id_cliente");
                int idTipo = rs.getInt("id_tipo");
                int idEstado = rs.getInt("id_estado");
                double pesoKg = rs.getDouble("peso_kg");
                double precioKg = rs.getDouble("precio_kg");

                PedidoAve pedidoAve;
                if(idTipo == TIPO_CORTE){
                    pedidoAve = new CortePollo(
                            codigo,
                            idCliente,
                            idEstado,
                            pesoKg,
                            precioKg,
                            rs.getString("corte"),
                            "Deshuesado".equals(rs.getString("presentacion"))
                    );
                }else{
                    pedidoAve = new PolloEntero(
                            codigo,
                            idCliente,
                            idEstado,
                            pesoKg,
                            precioKg,
                            rs.getString("categoria"),
                            rs.getBoolean("incluye_menudencia")
                    );
                }
                pedidoAve.setId(id);
                lista.add(pedidoAve);
            }
            return lista;
        } catch (SQLException e){
            throw new PersistenciaException("No fue posible obtener la lista de pedidos desde la base de datos.", e);

        }
    }

    @Override
    public void insertar(PedidoAve pedidoAve) throws PersistenciaException {
        String sql = """
                INSERT INTO pedido_ave (codigo, id_cliente, id_tipo, id_estado, peso_kg, precio_kg,
                                        categoria, incluye_menudencia,
                                        corte, presentacion)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (pedidoAve instanceof CortePollo corte) {
                ps.setString(1, corte.getCodigo());
                ps.setInt(2, corte.getIdCliente());
                ps.setInt(3, TIPO_CORTE);
                ps.setInt(4, corte.getIdEstado());
                ps.setDouble(5, corte.getPesoKg());
                ps.setDouble(6, corte.getPrecioKg());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setString(9, corte.getCorte());
                ps.setString(10, corte.isDeshuesado() ? "Deshuesado" : "Con hueso");

            } else if (pedidoAve instanceof PolloEntero entero) {
                ps.setString(1, entero.getCodigo());
                ps.setInt(2, entero.getIdCliente());
                ps.setInt(3, TIPO_ENTERO);
                ps.setInt(4, entero.getIdEstado());
                ps.setDouble(5, entero.getPesoKg());
                ps.setDouble(6, entero.getPrecioKg());
                ps.setString(7, entero.getCategoria());
                ps.setBoolean(8, entero.isIncluyeMenudencia());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            }
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new SQLException("Se esperaba insertar 1 fila y se insertaron " + filas + ".");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pedidoAve.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del pedido.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el pedido en la base de datos.", e);
        }


    }

    @Override
    public void actualizar(PedidoAve pedidoAve) throws PersistenciaException {
        String sql = """
                UPDATE pedido_ave
                SET id_cliente = ?, id_tipo = ?, id_estado = ?, peso_kg = ?, precio_kg = ?,
                    categoria = ?, incluye_menudencia = ?,
                    corte = ?, presentacion = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (pedidoAve instanceof CortePollo corte) {
                ps.setInt(1, corte.getIdCliente());
                ps.setInt(2, TIPO_CORTE);
                ps.setInt(3, corte.getIdEstado());
                ps.setDouble(4, corte.getPesoKg());
                ps.setDouble(5, corte.getPrecioKg());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.BOOLEAN);
                ps.setString(8, corte.getCorte());
                ps.setString(9, corte.isDeshuesado() ? "Deshuesado" : "Con hueso");
            } else if (pedidoAve instanceof PolloEntero entero) {
                ps.setInt(1, entero.getIdCliente());
                ps.setInt(2, TIPO_ENTERO);
                ps.setInt(3, entero.getIdEstado());
                ps.setDouble(4, entero.getPesoKg());
                ps.setDouble(5, entero.getPrecioKg());
                ps.setString(6, entero.getCategoria());
                ps.setBoolean(7, entero.isIncluyeMenudencia());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            }
            ps.setInt(10, pedidoAve.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un pedido con el identificador " + pedidoAve.getId() + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del pedido.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM pedido_ave WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un pedido con el identificador " + id + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el pedido.", e);
        }
    }
}