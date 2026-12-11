package com.example.printlab;

import com.example.printlab.dao.ClienteDAO;
import com.example.printlab.dao.ClienteDAOImpl;
import com.example.printlab.dao.PedidoDAO;
import com.example.printlab.dao.PedidoDAOImpl;
import com.example.printlab.model.Afiche;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.Documento;
import java.time.LocalDate;
import com.example.printlab.model.PedidoImpresion;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class HelloController {

    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private List<PedidoImpresion> listaPedidos = new ArrayList<>();

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombreTrabajo;

    @FXML
    private TextField txtCodigoCliente;

    @FXML
    private TextField txtNombreCliente;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCantidad;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbTipoImpresion;

    @FXML
    private ComboBox<String> cmbOpcionImpresion;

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
    private Label welcomeText;

    @FXML
    private void initialize () {

        cmbTipoImpresion.getItems().setAll("Documento", "Afiche");
        txtBuscar.textProperty().addListener((observable, anterior, nuevo)-> {
            buscarPedidos();
        });

        cmbTipoImpresion.setOnAction(evento -> {
            String tipo = cmbTipoImpresion.getValue();
            cmbOpcionImpresion.setValue(null);
            if ("Documento".equals(tipo)) {
                cmbOpcionImpresion.getItems().setAll("Blanco y negro", "A color");

            } else if ("Afiche".equals(tipo)) {
                cmbOpcionImpresion.getItems().setAll("A3", "A2", "A1");

            }else {
                cmbOpcionImpresion.getItems().clear();
            }

            cmbOpcionImpresion.setDisable(cmbOpcionImpresion.getItems().isEmpty());
        });

        colCodigo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getCodigo()));

        colNombreTrabajo.setCellValueFactory(fila->
                new ReadOnlyStringWrapper(fila.getValue().getNombreTrabajo()));

        colEstado.setCellValueFactory(fila->
                new ReadOnlyStringWrapper(fila.getValue().getEstado()));

        colTotal.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper("$" + fila.getValue().calcularPrecio()));


        tablaPedidos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado != null ) {
                        cargarPedidoEnFormulario(seleccionado);
                    }
                }
        );
        try {
            listaPedidos = pedidoDAO.obtenerTodos();
            tablaPedidos.getItems().setAll(listaPedidos);
        } catch (SQLException e) {
            welcomeText.setText("No se pudieron cargar los pedidos: " + e.getMessage());
        }

    }
    private void cargarPedidoEnFormulario(PedidoImpresion pedido) {
        txtCodigo.setText(pedido.getCodigo());
        txtNombreTrabajo.setText(pedido.getNombreTrabajo());
        txtCodigoCliente.setText(pedido.getCliente().getCodigoCliente());

        cmbTipoImpresion.setValue(pedido.getTipo());

        if (pedido instanceof Documento documento) {
            txtCantidad.setText(String.valueOf(documento.getCantidadPaginas()));

            if (documento.isaColor()) {
                cmbOpcionImpresion.setValue("A color");

            }else {
                cmbOpcionImpresion.setValue("Blanco y negro");

            }

        } else if (pedido instanceof Afiche afiche) {
            txtCantidad.setText(String.valueOf(afiche.getCantidadUnidades()));
            cmbOpcionImpresion.setValue(afiche.getTamanio());

        }
    }

    @FXML
    private void onGuardarPedidoClick() {
        String codigoCliente = txtCodigoCliente.getText().trim();

        if (codigoCliente.isEmpty()) {
            welcomeText.setText("Escribe el código del cliente. ");
            return;
        }
        try {
            Cliente cliente = clienteDAO.buscarPorCodigo(codigoCliente);

            if (cliente == null) {
                welcomeText.setText("Cliente no encontrado: " + codigoCliente);
                return;
            }
            welcomeText.setText("Cliente encontrado: " + cliente.getNombreCompleto());
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombreTrabajo.getText().trim();
            String tipo = cmbTipoImpresion.getValue();
            String opcion = cmbOpcionImpresion.getValue();
            if (tipo == null || opcion == null ) {
                welcomeText.setText("Selecciona el tipo de impresion y una opcion. ");
                return;
            }
             int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            LocalDate fechaRegistro = LocalDate.now();


            PedidoImpresion pedido;

            if ("Documento".equals(tipo)) {
                boolean aColor = "A color".equals(opcion);
                pedido = new Documento(cliente, nombre, codigo, cantidad,aColor,fechaRegistro);

            } else if ("Afiches".equals(tipo)) {
                pedido = new Afiche(cliente, nombre, codigo, cantidad, opcion, fechaRegistro);

            }else {
                welcomeText.setText("Selecciona un tipo de impresion valido. ");
                return;
            }

            validarCantidadPedidos(codigoCliente);
            validarLimiteImpresion(tipo);
            pedidoDAO.guardar(pedido);
            listaPedidos.add(pedido);
            buscarPedidos();
            limpiarFormulario();

           welcomeText.setText(
                   "Pedido guardado: " + pedido.getCodigo()
                   + " | Total: $" + pedido.calcularPrecio()
           );

        } catch (NumberFormatException e ) {
            welcomeText.setText("Esccribe la cantidad como un número entero");

        }catch (IllegalArgumentException e)  {
            welcomeText.setText(e.getMessage());

        }catch (SQLException e) {
            welcomeText.setText("No se pudo guardar el pedido: " + e.getMessage());
        }

    }
    @FXML
    private void onActualizarPedidoClick() {
        PedidoImpresion seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            welcomeText.setText("Selecciona un pedido de la tabla.");
            return;
        }

        if (!seleccionado.getCodigo().equals(txtCodigo.getText().trim())) {
            welcomeText.setText("El código del pedido debe seguir siendo " + seleccionado.getCodigo());
            return;
        }

        String nombre = txtNombreTrabajo.getText().trim();
        String codigoCliente = txtCodigoCliente.getText().trim();
        String tipo = cmbTipoImpresion.getValue();
        String opcion = cmbOpcionImpresion.getValue();

        if (tipo == null || opcion == null) {
            welcomeText.setText("Selecciona el tipo y la opción de impresión.");
            return;
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            Cliente cliente = clienteDAO.buscarPorCodigo(codigoCliente);

            if (cliente == null) {
                welcomeText.setText("No se encontró el cliente con código " + codigoCliente);
                return;
            }

            String codigo = seleccionado.getCodigo();
            LocalDate fecha = seleccionado.getFechaRegistro();
            PedidoImpresion actualizado;

            if ("Documento".equals(tipo)) {
                boolean aColor = "A color".equals(opcion);
                actualizado = new Documento(cliente, nombre, codigo, cantidad, aColor, fecha);
            } else if ("Afiche".equals(tipo)) {
                actualizado = new Afiche(cliente, nombre, codigo, cantidad, opcion, fecha);
            } else {
                welcomeText.setText("Selecciona un tipo de impresión válido.");
                return;
            }

            actualizado.setEstado(seleccionado.getEstado());

            if (!seleccionado.getCliente().getCodigoCliente().equalsIgnoreCase(codigoCliente)) {
                validarCantidadPedidos(codigoCliente);
            }

            if (!seleccionado.getTipo().equals(tipo)
                && !"Entregado".equals(seleccionado.getEstado())) {
                validarLimiteImpresion(tipo);
            }
            pedidoDAO.actualizar(actualizado);

            int fila = listaPedidos.indexOf(seleccionado);
            listaPedidos.set(fila, actualizado);
            buscarPedidos();
            welcomeText.setText("Pedido " + codigo + " actualizado.");

        } catch (NumberFormatException e) {
            welcomeText.setText("Escribe un número entero en la cantidad.");
        } catch (IllegalArgumentException e) {
            welcomeText.setText(e.getMessage());
        } catch (SQLException e) {
            welcomeText.setText("No se pudo actualizar el pedido: " + e.getMessage());
        }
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
    }

    @FXML
    private void onGuardarClienteClick() {
        String codigo = txtCodigoCliente.getText().trim();
        String nombre = txtCodigoCliente.getText().trim();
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
        txtCodigo.clear();
        txtNombreTrabajo.clear();
        txtCodigoCliente.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtCodigo.clear();

        cmbTipoImpresion.setValue(null);
        cmbOpcionImpresion.setValue(null);
        cmbOpcionImpresion.setDisable(true);

        tablaPedidos.getSelectionModel().clearSelection();

        welcomeText.setText("");

    }

}

