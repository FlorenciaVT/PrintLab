package com.example.printlab;

import com.example.printlab.dao.ClienteDAO;
import com.example.printlab.dao.ClienteDAOImpl;
import com.example.printlab.dao.PedidoDAO;
import com.example.printlab.dao.PedidoDAOImpl;
import com.example.printlab.model.Afiche;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.Documento;

import java.io.IOException;
import java.time.LocalDate;
import com.example.printlab.model.PedidoImpresion;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.scene.Scene;

public class HelloController {

    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private List<PedidoImpresion> listaPedidos = new ArrayList<>();





    @FXML
    private TextField txtCodigoCliente;

    @FXML
    private TextField txtNombreCliente;

    @FXML
    private TextField txtTelefono;


    @FXML
    private TextField txtBuscar;


    @FXML
    private TableView<PedidoImpresion> tablaPedidos;

    @FXML
    private TableColumn<PedidoImpresion, String > colCodigo;

    @FXML
    private TableColumn<PedidoImpresion,String> colNombreTrabajo;

    @FXML
    private TableColumn<PedidoImpresion, String> colEstado;

    @FXML
    private TableColumn<PedidoImpresion,String>colTotal;

    @FXML
    private TableColumn<PedidoImpresion, String> colCodigoCliente;

    @FXML
    private TableColumn<PedidoImpresion, String> colCliente;

    @FXML
    private TableColumn<PedidoImpresion, String> colTipo;

    @FXML
    private TableColumn<PedidoImpresion, String> colOpcion;

    @FXML
    private TableColumn<PedidoImpresion, String> colCantidad;

    @FXML
    private Label welcomeText;

    @FXML
    private void initialize () {


        colCodigo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().getCodigo()));

        colNombreTrabajo.setCellValueFactory(fila->
                new ReadOnlyStringWrapper(
                        fila.getValue().getNombreTrabajo()));

        colEstado.setCellValueFactory(fila->
                new ReadOnlyStringWrapper(
                        fila.getValue().getEstado()));

        colTotal.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        "$" + fila.getValue().calcularPrecio()));

        colCodigoCliente.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().getCliente().getCodigoCliente()));

        colCliente.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().getCliente().getNombreCompleto()));

        colTipo.setCellValueFactory(fila->
                new ReadOnlyStringWrapper(
                        fila.getValue().getTipo()));

        colOpcion.setCellValueFactory(fila ->{
            PedidoImpresion pedido = fila.getValue();

            if (pedido instanceof Documento documento) {
                if (documento.isaColor()) {
                    return new ReadOnlyStringWrapper("A color");
                }
                return  new ReadOnlyStringWrapper("Blanco y negro");
            }
            if (pedido instanceof Afiche afiche) {
                return new ReadOnlyStringWrapper(afiche.getTamanio());
            }
            return  new ReadOnlyStringWrapper("");
        });

        colCantidad.setCellValueFactory(fila -> {
            PedidoImpresion pedido = fila.getValue();

            if (pedido instanceof Documento documento) {
                return new ReadOnlyStringWrapper(
                        String.valueOf(documento.getCantidadPaginas()));
            }
            if (pedido instanceof  Afiche afiche) {
                return  new ReadOnlyStringWrapper(
                        String.valueOf(afiche.getCantidadUnidades()));
            }
            return new ReadOnlyStringWrapper("");
        });


        try {
            listaPedidos = pedidoDAO.obtenerTodos();
            tablaPedidos.getItems().setAll(listaPedidos);
        } catch (SQLException e) {
            welcomeText.setText("No se pudieron cargar los pedidos: " + e.getMessage());
        }

    }


    @FXML
    private void onActualizarPedidoClick() {
        PedidoImpresion seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            welcomeText.setText("Selecciona un pedido de la tabla.");
            return;
        }

        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarPedidoClick() {
        PedidoImpresion seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            welcomeText.setText("Seleccions un pedido para eliminar. ");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar pedido");
        alerta.setHeaderText("¿Desea eliminar el pedido?");
        alerta.setContentText(seleccionado.getCodigo());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            pedidoDAO.eliminar(seleccionado.getCodigo());
            listaPedidos.remove(seleccionado);
            buscarPedidos();
        } catch (SQLException e) {
            welcomeText.setText("Error al eliminar el pedido: " + e.getMessage());
        }

    }
    @FXML
    private void onAvanzarEstadoClick() {
        PedidoImpresion pedido = tablaPedidos.getSelectionModel().getSelectedItem();

        if (pedido == null) {
            welcomeText.setText("Selecciona un pedido de la tabla.");
            return;
        }

        String estadoAnterior = pedido.getEstado();
        String estadoSiguiente;

        if ("Pendiente".equals(estadoAnterior)) {
            estadoSiguiente = "En impresión";

        } else if ("En impresión".equals(estadoAnterior)) {
            estadoSiguiente = "Listo";

        } else if ("Listo".equals(estadoAnterior)) {
            estadoSiguiente = "Entregado";

        } else {
            welcomeText.setText("El pedido ya está entregado.");
            return;
        }

        try {
            pedido.setEstado(estadoSiguiente);
            pedidoDAO.actualizar(pedido);
            tablaPedidos.refresh();
            welcomeText.setText("estado actualizado correctamente.");

        } catch (SQLException e) {
            pedido.setEstado(estadoAnterior);
            welcomeText.setText("Error al actualizar el estado: " + e.getMessage());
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

    @FXML
    private  void onNuevoPedidoClick() {
        abrirFormulario(null);
    }

    private void abrirFormulario(PedidoImpresion seleccionado) {
        FXMLLoader cargador = new FXMLLoader(
                HelloController.class.getResource("/com/example/printlab/pedido-formulario.fxml")
        );

        try {
            Scene escena = new Scene(cargador.load());
            Stage ventana = new Stage();

            if (seleccionado != null) {
                PedidoFormularioController controlador = cargador.getController();
                controlador.cargarPedido(seleccionado);
            }

            ventana.setTitle("Nuevo pedido");
            ventana.initOwner(tablaPedidos.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();
        }catch (IOException e) {
            e.printStackTrace();
            welcomeText.setText("No se pudo abrir el formulario: " + e.getMessage());
            return;
        }

        try {
            listaPedidos = pedidoDAO.obtenerTodos();
            buscarPedidos();
        }catch (SQLException e) {
            welcomeText.setText("No se puddo actualizar la tabla: " + e.getMessage());
        }

    }

    private void buscarPedidos() {
        String texto = txtBuscar.getText().trim().toLowerCase();

        List<PedidoImpresion> resultados = new ArrayList<>();

        for (PedidoImpresion pedido : listaPedidos) {

            if (pedido.getCodigo().toLowerCase().contains(texto)
                || pedido.getNombreTrabajo().toLowerCase().contains(texto)
                || pedido.getCliente().getNombreCompleto().toLowerCase().contains(texto)) {

                resultados.add(pedido);
            }
        }

        tablaPedidos.getItems().setAll(resultados);
    }

    @FXML
    private void onGuardarClienteClick() {
        String codigo = txtCodigoCliente.getText().trim();
        String nombre = txtNombreCliente.getText().trim();
        String telefono = txtTelefono.getText().trim();

        try {
            Cliente existente = clienteDAO.buscarPorCodigo(codigo);

            if (existente != null) {
                welcomeText.setText("El cliente ya está registrado.");
                return;
            }

            Cliente cliente = new Cliente(codigo, nombre, telefono);

            clienteDAO.guardar(cliente);

            welcomeText.setText("Cliente registrado correctamente.");

            txtNombreCliente.clear();
            txtTelefono.clear();

        } catch (IllegalArgumentException e) {
            welcomeText.setText(e.getMessage());

        } catch (SQLException e) {
            welcomeText.setText("Error al guardar el cliente: " + e.getMessage());

        }
    }

    @FXML
    private void limpiarFormulario() {
        txtCodigoCliente.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        tablaPedidos.getSelectionModel().clearSelection();
        welcomeText.setText("");


    }

}

