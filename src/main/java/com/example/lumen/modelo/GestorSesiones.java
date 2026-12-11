package com.example.lumen.modelo;

import com.example.lumen.enums.EstadoSesion;
import com.example.lumen.enums.TipoSesion;

public class GestorSesiones {

    public static final int MAXIMO_SESIONES_POR_CLIENTE = 4;
    public static final int MAXIMO_RETRATOS_SIN_ENTREGAR = 8;
    public static final int MAXIMO_BODAS_SIN_ENTREGAR = 4;
    public static final int MAXIMO_EVENTOS_SIN_ENTREGAR = 5;

    public void validar(Sesion sesion, long sesionesDelCliente, long noEntregadosDelTipo) {
        validarCliente(sesionesDelCliente);
        validarNoEntregados(sesion, noEntregadosDelTipo);
    }

    private void validarCliente(long sesionesDelCliente) {
        if (sesionesDelCliente + 1 > MAXIMO_SESIONES_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "Regla R2: un cliente puede tener como máximo "
                    + MAXIMO_SESIONES_POR_CLIENTE + " sesiones; este cliente ya tiene "
                    + sesionesDelCliente + ".");
        }
    }

    private void validarNoEntregados(Sesion sesion, long noEntregadosDelTipo) {
        long quedarian = noEntregadosDelTipo
                + (sesion.getEstado() == EstadoSesion.ENTREGADA ? 0 : 1);
        int limite = limiteNoEntregados(TipoSesion.desdeId(sesion.getIdTipo()));
        if (quedarian > limite) {
            throw new IllegalArgumentException(
                    "Regla R3: máximo " + limite + " sesiones sin entregar de este tipo; "
                    + "quedarían " + quedarian + ".");
        }
    }

    public int limiteNoEntregados(TipoSesion tipo) {
        return switch (tipo) {
            case RETRATO -> MAXIMO_RETRATOS_SIN_ENTREGAR;
            case BODA -> MAXIMO_BODAS_SIN_ENTREGAR;
            case EVENTO_CORPORATIVO -> MAXIMO_EVENTOS_SIN_ENTREGAR;
        };
    }
}
