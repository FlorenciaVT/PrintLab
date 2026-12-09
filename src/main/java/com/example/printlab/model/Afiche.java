package com.example.printlab.model;

import java.time.LocalDate;

public class Afiche extends PedidoImpresion{

    private int cantidadUnidades;
    private String tamanio;

    public Afiche(Cliente cliente, String nombreTrabajo, String codigo, int cantidadUnidades, String tamanio,
                  LocalDate fechaRegistro) {
        super(cliente, nombreTrabajo, codigo, fechaRegistro);
        setCantidadUnidades(cantidadUnidades);
        setTamanio(tamanio);
    }

    public void setCantidadUnidades(int cantidadUnidades) {
        if (cantidadUnidades < 1 || cantidadUnidades > 50) {
            throw new IllegalArgumentException("La cantidad de afiches debe estar entre 1 y 50.");
        }
        this.cantidadUnidades = cantidadUnidades;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;

    }

    public void setTamanio(String tamanio) {
        if (!"A3".equals(tamanio) && !"A2".equals(tamanio) && !"A1".equals(tamanio)) {
            throw new IllegalArgumentException("El tamaño del afiche debe ser A3, A2, o A1.");
        }
        this.tamanio = tamanio;
    }

    public String getTamanio() {
        return tamanio;

    }

    @Override
    public String getTipo(){
        return "Afiche";
    }

    @Override
    public int calcularPrecio(){
        if ("A3".equals(tamanio)) {
            return cantidadUnidades * 2000;

        }

        if ("A2".equals(tamanio)) {
            return cantidadUnidades * 4000;

        }
        return  cantidadUnidades * 6000;

    }
}



