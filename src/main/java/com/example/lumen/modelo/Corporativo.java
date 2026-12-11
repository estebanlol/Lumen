package com.example.lumen.modelo;

import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.enums.TipoCobertura;

import java.time.LocalDate;

public class Corporativo extends Sesion {

    private int cantAsistentes;
    private TipoCobertura tipoCobertura;

    public Corporativo(int id, String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente, int cantAsistentes, TipoCobertura tipoCobertura) {
        super(id, codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
        setCantAsistentes(cantAsistentes);
        this.tipoCobertura = tipoCobertura;
    }

    public Corporativo(String codigo, String descripcion, String lugar, LocalDate fecha, int duracionHoras, EstadoSesion estado, Cliente cliente, int cantAsistentes, TipoCobertura tipoCobertura) {
        super(codigo, descripcion, lugar, fecha, duracionHoras, estado, cliente);
        setCantAsistentes(cantAsistentes);
        this.tipoCobertura = tipoCobertura;
    }

    @Override
    public double calcularValor() {
        double valor = 90000 + 30000 * getDuracionHoras();
        if (tipoCobertura == TipoCobertura.LANZAMIENTO) {
            valor += 40000;
        }
        return valor;
    }

    public int getCantAsistentes() {
        return cantAsistentes;
    }

    public void setCantAsistentes(int cantAsistentes) {
        if (cantAsistentes < 10 || cantAsistentes > 1000) {
            throw new IllegalArgumentException("Cantidad de Asistentes entre 10 a 1000");
        }
        this.cantAsistentes = cantAsistentes;
    }

    public TipoCobertura getTipoCobertura() {
        return tipoCobertura;
    }

    public void setTipoCobertura(TipoCobertura tipoCobertura) {
        this.tipoCobertura = tipoCobertura;
    }

    @Override
    public int getIdTipo() {
        return 3;
    }
}
