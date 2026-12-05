package com.example.printlab.model;

public class Documento extends  PedidoImpresion{

    private int cantidadPaginas;
    private boolean aColor;

    public Documento(Cliente cliente) {
        super(cliente);

        if (cantidadPaginas < 1 || cantidadPaginas > 500) {
            throw new IllegalArgumentException("La cantidad de páginas debe estar entre 1 y 500.");
        }
        this.cantidadPaginas = cantidadPaginas;
        this.aColor = aColor;
    }

    @Override
    public int calcularPrecio() {
        if (aColor) {
            return cantidadPaginas * 300;
        }
        return cantidadPaginas * 100;
    }
}
