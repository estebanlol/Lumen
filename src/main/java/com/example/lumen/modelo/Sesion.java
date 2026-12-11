package com.example.lumen.modelo;

import com.example.lumen.enums.EstadoSesion;

import java.time.LocalDate;

public abstract class Sesion {

    private int id;
    private String codigo;
    private String descripcion;
    private String lugar;
    private LocalDate fecha;
    private int duracionHoras;

    private EstadoSesion estado;
    private Cliente cliente;

    protected Sesion(int id, String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.fecha = fecha;
        setDuracionHoras(duracionHoras);
        this.estado = estado;
        this.cliente = cliente;
    }

    protected Sesion(String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente) {
        this(0, codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        if (duracionHoras < 1 || duracionHoras > 12) {
            throw new IllegalArgumentException("La duracion debe estar entre 1 y 12 horas");
        }
        this.duracionHoras = duracionHoras;
    }

    public EstadoSesion getEstado() {
        return estado;
    }

    public void setEstado(EstadoSesion estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public abstract double calcularValor();

    public abstract int getIdTipo();
}
