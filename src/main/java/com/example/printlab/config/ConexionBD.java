package com.example.printlab.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/printlab";

    public static Connection obtenerConexion(String usuario) throws SQLException {
        return DriverManager.getConnection(URL, usuario, "");
    }

    public static void main(String[] args) throws SQLException {
        try (Connection conexion = obtenerConexion("root")) {
            System.out.println("Base conectada: " + conexion.getCatalog());

            try (var consulta = conexion.createStatement();
                var tablas = consulta.executeQuery("SHOW TABLES")) {
                while (tablas.next()) {
                    System.out.println(tablas.getString(1));
                }
            }

        }

    }


}


