package com.example.printlab.model;

public abstract class PedidoImpresion {

    private Cliente cliente;

    protected PedidoImpresion(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debes indicar el cliente del pedido.");
        }
        this.cliente = cliente;
}
public abstract int calcularPrecio();
}
