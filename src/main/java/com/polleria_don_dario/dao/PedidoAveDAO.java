package com.polleria_don_dario.dao;

import com.polleria_don_dario.model.PedidoAve;

import java.util.List;

public interface PedidoAveDAO {
    List<PedidoAve> obtenerTodos() throws PersistenciaException;

    void insertar(PedidoAve pedidoAve) throws PersistenciaException;

    void actualizar(PedidoAve pedidoAve) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
