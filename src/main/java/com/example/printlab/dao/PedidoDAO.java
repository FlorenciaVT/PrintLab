package com.example.printlab.dao;

import com.example.printlab.model.PedidoImpresion;

import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {
    void actualizar(PedidoImpresion pedido) throws SQLException;
    void guardar(PedidoImpresion pedido) throws SQLException;
    List <PedidoImpresion> obtenerTodos() throws SQLException;
    void eliminar(String codigoPedido) throws SQLException;

}
