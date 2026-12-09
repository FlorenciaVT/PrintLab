package com.example.printlab.model;

import java.time.LocalDate;

public class Documento extends  PedidoImpresion {

    private int cantidadPaginas;
    private boolean aColor;

    public Documento(Cliente cliente, String nombreTrabajo, String codigo, int cantidadPaginas, boolean aColor,
                     LocalDate fechaRegistro) {
        super(cliente, nombreTrabajo, codigo, fechaRegistro);
        setCantidadPaginas(cantidadPaginas);
        this.aColor = aColor;

    }

    public int getCantidadPaginas() {
        return cantidadPaginas;
    }

    public void setCantidadPaginas(int cantidadPaginas) {
        if (cantidadPaginas < 1 || cantidadPaginas > 500) {
            throw new IllegalArgumentException("La cantidad de páginas debe estar entre 1 y 500.");
        }
        this.cantidadPaginas = cantidadPaginas;
    }

    public boolean isaColor() {
        return aColor;
    }


    public void setAColor(boolean aColor) {
        this.aColor = aColor;
    }

    @Override
    public String getTipo(){
        return "Documento";
    }

    @Override
    public int calcularPrecio() {
        if (aColor) {
            return cantidadPaginas * 300;
        }
        return cantidadPaginas * 100;
    }
}
