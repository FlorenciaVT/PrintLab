package com.example.printlab;

import com.example.printlab.dao.ClienteDAO;
import com.example.printlab.dao.ClienteDAOImpl;
import com.example.printlab.dao.PedidoDAO;
import com.example.printlab.dao.PedidoDAOImpl;
import com.example.printlab.model.Afiche;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.Documento;
import com.example.printlab.model.PedidoImpresion;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PedidoFormularioController {

    private  final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private PedidoImpresion pedidoEnEdicion;

     @FXML
    private ComboBox<String> cmbTipoImpresion;

     @FXML
    private ComboBox<String> cmbOpcionImpresion;


     @FXML
    private TextField txtCodigoCliente;

     @FXML
    private TextField txtCodigo;

     @FXML
    private  TextField txtNombreTrabajo;

     @FXML
    private TextField txtCantidad;

     @FXML
    private Button btnGuardarPedido;

     @FXML
    private Label lblMensaje;

     @FXML
     private void initialize () {
         cmbTipoImpresion.getItems().setAll("Documento","Afiche");

         cmbTipoImpresion.setOnAction(evento -> {
             String tipo = cmbTipoImpresion.getValue();
             cmbOpcionImpresion.setValue(null);

             if ("Documento".equals(tipo)) {
                 cmbOpcionImpresion.getItems().setAll("Blanco y negro", "A color");

             } else if ("Afiche".equals(tipo)) {
                 cmbOpcionImpresion.getItems().setAll("A3", "A2", "A1");

             } else {
                 cmbOpcionImpresion.getItems().clear();

             }

             cmbOpcionImpresion.setDisable(cmbOpcionImpresion.getItems().isEmpty
                     ());
             });


             btnGuardarPedido.setOnAction(evento -> guardarPedido());
         }

         void cargarPedido(PedidoImpresion pedido) {
         pedidoEnEdicion = pedido;
         btnGuardarPedido.setText("Guardar cambios");

         txtCodigoCliente.setText(pedido.getCliente().getCodigoCliente());
         txtCodigo.setText(pedido.getCliente().getCodigoCliente());
         txtCodigo.setEditable(false);
         txtNombreTrabajo.setText(pedido.getNombreTrabajo());

         cmbTipoImpresion.setValue(pedido.getTipo());

         if (pedido instanceof Documento documento) {
             txtCantidad.setText(String.valueOf(documento.getCantidadPaginas()));

             if (documento.isaColor()) {
                 cmbOpcionImpresion.setValue("A color");

             }else {
                 cmbOpcionImpresion.setValue("Blanco y negro ");

             }

         } else if (pedido instanceof Afiche afiche) {
             txtCantidad.setText(String.valueOf(afiche.getCantidadUnidades()));
             cmbOpcionImpresion.setValue(afiche.getTamanio());

         }
         }

         private void guardarPedido(){
             String codigoCliente = txtCodigoCliente.getText().trim();

             if (codigoCliente.isEmpty()) {
                 lblMensaje.setText("Escribe el código del cliente");
                 return;
             }

            try {
                Cliente cliente = clienteDAO.buscarPorCodigo(codigoCliente);

                if (cliente == null) {
                    lblMensaje.setText("No existe un cliente con este código" + codigoCliente);
                    return;
                }

                String codigo = txtCodigo.getText().trim();
                String nombre = txtNombreTrabajo.getText().trim();
                String tipo = cmbTipoImpresion.getValue();
                String opcion = cmbOpcionImpresion.getValue();

                if (tipo == null || opcion == null ) {
                    lblMensaje.setText("Selecciona el tipo y la opción de impresión.");
                    return;
                }

                int cantidad = Integer.parseInt(txtCantidad.getText().trim());

                LocalDate fechaRegistro = LocalDate.now();
                if (pedidoEnEdicion != null) {
                    fechaRegistro = pedidoEnEdicion.getFechaRegistro();
                }

                PedidoImpresion pedido;

                if ("Documento".equals(tipo)) {
                    boolean aColor = "A color".equals(opcion);
                    pedido = new Documento(cliente, nombre, codigo, cantidad, aColor, fechaRegistro);

                } else if ("Afiche".equals(tipo)) {
                    pedido = new Afiche(cliente, nombre, codigo, cantidad, opcion, fechaRegistro);

                } else {
                    lblMensaje.setText("Selecciona un tipo de impresión válido. ");
                    return;
                }
                if (pedidoEnEdicion == null) {
                    validarCantidadPedidos(codigoCliente);
                    validarLimiteImpresion(tipo);
                    pedidoDAO.guardar(pedido);

                    lblMensaje.setText("Pedido guardado: " + pedido.getCodigo()
                            + " | Total: $" + pedido.calcularPrecio());

                }else {
                    String clienteAnterior = pedidoEnEdicion.getCliente().getCodigoCliente();

                    if (!clienteAnterior.equalsIgnoreCase(codigoCliente)) {
                        validarCantidadPedidos(codigoCliente);
                    }

                    if (!pedidoEnEdicion.getTipo().equals(tipo)
                            && !"Entregado".equals(pedidoEnEdicion.getEstado())) {
                        validarLimiteImpresion(tipo);

                    }

                    pedido.setEstado(pedidoEnEdicion.getEstado());
                    pedidoDAO.actualizar(pedido);
                    pedidoEnEdicion = pedido;

                    lblMensaje.setText("Pedido actualizado: " + pedido.getCodigo()
                    + " | Total: $ " + pedido.calcularPrecio());
                }

            } catch (NumberFormatException e) {
                lblMensaje.setText("Escribe un número entero en la cantidad.");
            }catch (IllegalArgumentException e) {
                lblMensaje.setText(e.getMessage());
            }catch (SQLException e) {
                lblMensaje.setText("No se pudo guardar el pedido: " + e.getMessage());
            }

         }

    private void validarCantidadPedidos(String codigoCliente) throws  SQLException {
        int cantidad = 0;

        List<PedidoImpresion> pedidos = pedidoDAO.obtenerTodos();

        for (PedidoImpresion pedido : pedidos) {
            if (pedido.getCliente().getCodigoCliente().equalsIgnoreCase(codigoCliente)) {
                cantidad++;
            }
        }

        if (cantidad >= 5) {
            throw new IllegalArgumentException("El cliente ya tiene 5 pedidos");
        }

    }

    private void validarLimiteImpresion(String tipo) throws SQLException {
        int documentos = 0;
        int afiches = 0;

        List<PedidoImpresion> pedidos = pedidoDAO.obtenerTodos();

        for (PedidoImpresion pedido : pedidos) {
            if(!"Entregado".equals(pedido.getTipo())) {
                if ("Documento".equals(pedido.getTipo())) {
                    documentos++;

                } else if ("Afiche".equals(pedido.getTipo())) {
                    afiches++;

                }
            }
        }
        if ("Documento".equals(tipo) && documentos >= 30) {
            throw new IllegalArgumentException("Se alcanzó el limite de 30 documentos sin entregar.");

        }
        if ("Afiche".equals(tipo) && afiches >= 15) {
            throw new IllegalArgumentException("Se alcanzó el limite de 15 afiches sin entregar.");
        }
    }

}



