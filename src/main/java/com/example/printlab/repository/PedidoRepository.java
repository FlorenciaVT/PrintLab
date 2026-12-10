package com.example.printlab.repository;

import com.example.printlab.dao.ClienteDAO;
import com.example.printlab.dao.ClienteDAOImpl;
import com.example.printlab.dao.PedidoDAO;
import com.example.printlab.dao.PedidoDAOImpl;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.PedidoImpresion;

import java.sql.SQLException;
import java.util.List;

public class PedidoRepository {
    private final PedidoDAO pedidoDAO  = new PedidoDAOImpl();

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    public Cliente buscarClientePorCodigo(String codigoCliente) throws SQLException {
        return clienteDAO.buscarPorCodigo(codigoCliente);
    }


    public List <PedidoImpresion> obtenerTodos() throws SQLException {
        return pedidoDAO.obtenerTodos();
    }

    public void guardar(PedidoImpresion pedido) throws SQLException {
        pedidoDAO.guardar(pedido);
    }

    public void actualizar(PedidoImpresion pedido) throws SQLException {
        pedidoDAO.actualizar(pedido);
    }

    public void eliminar(String codigoPedido) throws SQLException {
        pedidoDAO.eliminar(codigoPedido);
    }
}
