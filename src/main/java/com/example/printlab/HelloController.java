package com.example.printlab;

import com.example.printlab.model.Afiche;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.Documento;
import java.time.LocalDate;
import com.example.printlab.model.PedidoImpresion;
import com.example.printlab.repository.PedidoRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;


public class HelloController {

    private final PedidoRepository repository = new PedidoRepository();

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombreTrabajo;

    @FXML
    private TextField txtCodigoCliente;

    @FXML
    private TextField txtCantidad;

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
    private Label welcomeText;

    @FXML
    private void initialize () {

        cmbTipoImpresion.getItems().setAll("Documento", "Afiche");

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


        tablaPedidos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado != null ) {
                        cargarPedidoEnFormulario(seleccionado);
                    }
                }
        );
        try {
            tablaPedidos.getItems().setAll(repository.obtenerTodos());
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
            Cliente cliente = repository.buscarClientePorCodigo(codigoCliente);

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

            repository.guardar(pedido);
            tablaPedidos.getItems().add(pedido);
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
}
