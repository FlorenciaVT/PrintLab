package com.example.printlab.dao;

import com.example.printlab.config.ConexionBD;
import com.example.printlab.model.Afiche;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.Documento;
import com.example.printlab.model.PedidoImpresion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

    public class PedidoDAOImpl implements PedidoDAO {


        private static final String INSERTAR_PEDIDO = """
            INSERT INTO pedido (
                    codigo_pedido, nombre_trabajo, fecha, estado,
                    tipo_impresion, cantidad, precio_unitario, codigo_cliente
            )
            VALUES ( ?,?,?,?,?,?,?,?)
            """;
        private static final String ACTUALIZAR_PEDIDO = """
           UPDATE pedido
           SET nombre_trabajo = ?, estado = ?, tipo_impresion = ?,
               cantidad = ?, precio_unitario = ?, codigo_cliente = ?
           WHERE codigo_pedido = ?
           """;

        public void guardar(PedidoImpresion pedido) throws SQLException {
            try (Connection conexion = ConexionBD.obtenerConexion("root");
                 PreparedStatement consulta = conexion.prepareStatement(INSERTAR_PEDIDO)) {

                consulta.setString(1, pedido.getCodigo());
                consulta.setString(2, pedido.getNombreTrabajo());
                consulta.setDate(3, java.sql.Date.valueOf(pedido.getFechaRegistro()));
                consulta.setString(4, pedido.getEstado());
                consulta.setString(5, pedido.getTipo());

                int cantidad;
                if (pedido instanceof Documento documento) {
                    cantidad = documento.getCantidadPaginas();
                } else if (pedido instanceof Afiche afiche) {
                    cantidad = afiche.getCantidadUnidades();
                } else {
                    throw new SQLException("tipo de pedido desconocido.");
                }

                consulta.setInt(6, cantidad);
                consulta.setInt(7, pedido.calcularPrecio() / cantidad);
                consulta.setString(8, pedido.getCliente().getCodigoCliente());

                consulta.executeUpdate();

            }


        }

        public List<PedidoImpresion> obtenerTodos() throws SQLException {
            String sql = """ 
                SELECT  p.codigo_pedido, p.nombre_trabajo, p.fecha, p.estado, 
                        p.tipo_impresion, p.cantidad, p.precio_unitario,
                        c.codigo_cliente, c.nombre_completo, c.telefono
                FROM pedido p
                JOIN cliente c ON p.codigo_cliente = c.codigo_cliente
                ORDER BY p.fecha, p.codigo_pedido
                """;
            List<PedidoImpresion> pedidos = new ArrayList<>();

            try (Connection conexion = ConexionBD.obtenerConexion("root");
                 PreparedStatement consulta = conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {
                    Cliente cliente = new Cliente(
                            resultado.getString("codigo_cliente"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono")
                    );

                    String codigo = resultado.getString("codigo_pedido");
                    String nombre = resultado.getString("nombre_trabajo");
                    String tipo = resultado.getString("tipo_impresion");
                    int cantidad = resultado.getInt("cantidad");
                    int precioUnitario = resultado.getInt("precio_unitario");
                    LocalDate fecha = resultado.getDate("fecha").toLocalDate();

                    PedidoImpresion pedido;

                    if ("Documento".equals(tipo)) {
                        if (precioUnitario != 100 && precioUnitario !=300) {
                            throw new SQLException("Precio de documento desconocido en " + codigo);
                        }
                        boolean aColor = precioUnitario == 300;
                        pedido = new Documento(cliente, nombre, codigo, cantidad, aColor, fecha);
                    } else if ("Afiche".equals(tipo)) {
                        String tamanio = switch (precioUnitario) {
                            case 2000 -> "A3";
                            case 4000 -> "A2";
                            case 6000 -> "A1";
                            default -> throw new SQLException("Precio de afiche desconocido en " + codigo);
                        };

                        pedido = new Afiche(cliente, nombre, codigo, cantidad, tamanio, fecha );
                    } else {
                        throw new SQLException("tipo de pedido desconocido en " + codigo);
                    }

                    pedido.setEstado(resultado.getString("estado"));
                    pedidos.add(pedido);
                }


            }

            return pedidos;
        }

        @Override
        public void eliminar(String codigoPedido) throws SQLException {
            String sql = "DELETE FROM pedido WHERE codigo_pedido = ?";

            try (Connection conexion = ConexionBD.obtenerConexion("root");
            PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setString(1, codigoPedido);

                if (consulta.executeUpdate() == 0 ) {
                    throw  new SQLException("No se encontro el pedido " + codigoPedido);
                }
            }

        }

        public void actualizar(PedidoImpresion pedido) throws  SQLException {
            try (Connection conexion = ConexionBD.obtenerConexion("root");
                 PreparedStatement consulta = conexion.prepareStatement(ACTUALIZAR_PEDIDO)) {

                int cantidad;
                if (pedido instanceof Documento documento) {
                    cantidad = documento.getCantidadPaginas();
                } else if (pedido instanceof Afiche afiche) {
                    cantidad = afiche.getCantidadUnidades();
                } else {
                    throw new SQLException("Tipo de pedido desconocido");
                }

                consulta.setString(1,pedido.getNombreTrabajo());
                consulta.setString(2, pedido.getEstado());
                consulta.setString(3, pedido.getTipo());
                consulta.setInt(4, cantidad);
                consulta.setInt(5, pedido.calcularPrecio() / cantidad);
                consulta.setString(6, pedido.getCliente().getCodigoCliente());
                consulta.setString(7, pedido.getCodigo());

                int filasActualizadas = consulta.executeUpdate();
                if (filasActualizadas == 0 ) {
                    throw new SQLException("No se encontro el pedido " + pedido.getCodigo());
                }


            }


        }


    }

