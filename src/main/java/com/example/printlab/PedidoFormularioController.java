package com.example.printlab.model;


import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class PedidoFormularioController {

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




}