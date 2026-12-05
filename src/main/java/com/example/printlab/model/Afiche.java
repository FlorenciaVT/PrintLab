package com.example.printlab.model;

public class Afiche {

    private int cantidadUnidades;


    public Afiche(int cantidaddUnidades) {
        if (cantidaddUnidades < 1 || cantidaddUnidades > 50) {
            throw new IllegalArgumentException("la cantidad de afiche debe estar entre 1 y 50.");
        }
        this.cantidadUnidades = cantidaddUnidades;


    }
}
