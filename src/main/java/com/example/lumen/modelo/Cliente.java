package com.example.lumen.modelo;

public class Cliente {

    protected int id;
    protected String nombreCompleto;
    protected String correo;
    protected String numero;


    public Cliente(int id, String Pnombre, String nombreCompleto, String correo, String numero){
        this.id = id;
        setNombreCompleto(nombreCompleto);
        setNumero(numero);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
            if(nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre no puede estar vacio");
            }
            this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if(correo.trim().isEmpty()){
            throw new IllegalArgumentException("Por favor ingrese un correo");
        }
        this.correo = correo;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
            if(numero.length() != 9 || numero == null){
                throw new IllegalArgumentException("Solo se permite tener 9 dijitos");
            }
            this.numero = numero;
    }
}