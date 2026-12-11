package com.example.lumen.modelo;

import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.enums.TipoFondo;
import com.example.lumen.interfaces.Retoque;

import java.time.LocalDate;

public class Retrato extends Sesion implements Retoque {

    private int cantPersonas;
    private TipoFondo tipoFondo;

    public Retrato(int id, String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente, int cantPersonas, TipoFondo tipoFondo) {
        super(id, codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
        setCantPersonas(cantPersonas);
        this.tipoFondo = tipoFondo;
    }

    public Retrato(String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente, int cantPersonas, TipoFondo tipoFondo) {
        super(codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
        setCantPersonas(cantPersonas);
        this.tipoFondo = tipoFondo;
    }

    @Override
    public double calcularValor(){
        double valor = 40000;
        if (cantPersonas > 2) {
            valor += 5000 * (cantPersonas - 2);
        }

        if (tipoFondo == TipoFondo.EXTERIOR) {
            valor += 10000;
        }
        return valor;
    }

    @Override
    public int calcularRetoque() {
        return cantPersonas;
    }

    public int getCantPersonas() {
        return cantPersonas;
    }

    public void setCantPersonas(int cantPersonas) {
        if (cantPersonas < 1 || cantPersonas > 10) {
            throw new IllegalArgumentException("La cantidad de personas debe estar entre 1 y 10");
        }
        this.cantPersonas = cantPersonas;
    }

    public TipoFondo getTipoFondo() {
        return tipoFondo;
    }

    public void setTipoFondo(TipoFondo tipoFondo) {
        this.tipoFondo = tipoFondo;
    }

    @Override
    public int getIdTipo() {
        return 1;
    }

}
