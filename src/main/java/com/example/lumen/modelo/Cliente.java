package com.example.lumen.modelo;

import com.mysql.cj.util.DnsSrv;

public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private String numero;



    public Cliente(int id, String rut, String nombreCompleto, String correo, String numero){
        this.id = id;
        setNombreCompleto(nombreCompleto);
        setNumero(numero);
        setCorreo(correo);
        setRut(rut);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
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