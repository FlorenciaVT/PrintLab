
package com.example.printlab.model;

public class Cliente {

    private String codigoCliente;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String codigoCliente, String nombreCompleto, String telefono) {
        setCodigoCliente(codigoCliente);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getCodigoCliente() {

        return codigoCliente;
    }

    private void setCodigoCliente(String codigoCliente) {
        if (codigoCliente == null || codigoCliente.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigoCliente = codigoCliente.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono;
    }
}
