package com.example.printlab.dao;

import com.example.printlab.model.Cliente;
import java.sql.SQLException;

public interface ClienteDAO {
    Cliente buscarPorCodigo(String codigoClinte) throws SQLException;

    void guardar(Cliente cliente) throws SQLException;
}
