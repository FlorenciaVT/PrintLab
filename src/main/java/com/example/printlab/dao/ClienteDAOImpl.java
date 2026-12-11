package com.example.printlab.dao;


import com.example.printlab.config.ConexionBD;
import com.example.printlab.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public Cliente buscarPorCodigo(String codigoCliente) throws SQLException {
        String sql = """
                SELECT codigo_cliente, nombre_completo, telefono
                FROM cliente
                WHERE codigo_cliente = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion("root");
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1,codigoCliente);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return new Cliente(
                            resultado.getString("codigo_cliente"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono")

                    );
                }
                return null;
            }



        }

    }

    @Override
    public void guardar(Cliente cliente) throws SQLException {

        String sql = """
                INSERT INTO cliente(codigo_cliente, nombre_completo, telefono)
                VALUES (?,?,?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion("root");
        PreparedStatement consulta = conexion.prepareStatement(sql))  {

            consulta.setString(1, cliente.getCodigoCliente());
            consulta.setString(2, cliente.getNombreCompleto());
            consulta.setString(3, cliente.getTelefono());

            consulta.executeUpdate();
        }

    }


}
