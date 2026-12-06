package com.example.lumen.modelo;

public class Cliente {

    protected int id;
    protected String nombreCompleto;
    protected String correo;
    protected String numero;


    public Cliente(int id, String Pnombre, String Snombre, String Aapellido, String Mapellido, String correo, String numero){
        this.id = id;
        this.nombreCompleto = Pnombre + " " + Snombre + " " + Aapellido + " " + Mapellido;
        this.numero = numero;
        this.correo = correo;
    }

}