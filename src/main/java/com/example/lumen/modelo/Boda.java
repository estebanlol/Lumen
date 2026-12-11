package com.example.lumen.modelo;

import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.interfaces.Retoque;

import java.time.LocalDate;

public class Boda extends Sesion implements Retoque {

    private int cantInvitados;
    private int cantFotografos;

    public Boda(int id, String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente, int cantInvitados, int cantFotografos) {
        super(id, codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
        setCantInvitados(cantInvitados);
        setCantFotografos(cantFotografos);
    }

    public Boda(String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente, int cantInvitados, int cantFotografos) {
        super(codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
        setCantInvitados(cantInvitados);
        setCantFotografos(cantFotografos);
    }

    @Override
    public double calcularValor(){
        return 350000 + 80000 * (cantFotografos - 1);
    }

    @Override
    public int calcularRetoque() {
        return (cantInvitados / 25) + (2 * cantFotografos);
    }

    public int getCantInvitados() {
        return cantInvitados;
    }

    public void setCantInvitados(int cantInvitados) {
        if (cantInvitados < 10 || cantInvitados > 500) {
            throw new IllegalArgumentException("Los invitados tienen que estar entre 10 a 500");
        }
        this.cantInvitados = cantInvitados;
    }

    public int getCantFotografos() {
        return cantFotografos;
    }

    public void setCantFotografos(int cantFotografos) {
        if (cantFotografos < 1 || cantFotografos > 3) {
            throw new IllegalArgumentException("Los fotografos deben estar entre 1 y 3");
        }
        this.cantFotografos = cantFotografos;

    }

    @Override
    public int getIdTipo() {
        return 2;
    }
}
