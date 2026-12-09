package com.example.printlab.model;

import java.time.LocalDate;

public abstract class PedidoImpresion implements Resumible {

    private String codigo;
    private Cliente cliente;
    private String nombreTrabajo;
    private final LocalDate fechaRegistro;
    private String estado = "Pendiente";


    public Cliente getCliente() {
        return cliente;
    }

    protected PedidoImpresion(Cliente cliente, String nombreTrabajo, String codigo) {
        this(cliente, nombreTrabajo, codigo, LocalDate.now());

    }

    protected PedidoImpresion(Cliente cliente, String nombreTrabajo, String codigo,
                            LocalDate fechaRegistro) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debes indicar el cliente del pedido. ");

        }

        this.cliente = cliente;
        setNombreTrabajo(nombreTrabajo);
        validarCodigo(codigo);
        this.codigo = codigo;
        this.fechaRegistro = fechaRegistro;
}

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!"Pendiente".equals(estado) && !"En impresión".equals(estado)
        && !"Listo".equals(estado) && !"Entregado".equals(estado)) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En impresión, Listo o Entregado");
        }
        this.estado = estado;
    }

    public String getNombreTrabajo() {
        return nombreTrabajo;
    }

    public void setNombreTrabajo(String nombreTrabajo) {
        if (nombreTrabajo == null  ||  nombreTrabajo.isBlank()){
            throw new IllegalArgumentException("El nombre del trabajo no puede estar vacio.");
        }
        this.nombreTrabajo = nombreTrabajo;
    }

    private static void validarCodigo(String codigo) {
        if (codigo == null || !codigo.matches("IMP-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato IMP-0001.");
        }
    }

    @Override
    public String generarResumen(){
        return getCodigo() + " | " + getNombreTrabajo()
                + " | " + getEstado() + " |$ " + calcularPrecio();
    }
   public abstract String getTipo();

    public abstract int calcularPrecio();
}
