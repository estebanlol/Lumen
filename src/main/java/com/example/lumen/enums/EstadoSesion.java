package com.example.lumen.enums;

public enum EstadoSesion {

    AGENDADA("Agendada"),
    EN_EDICION("En edición"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoSesion desdeTexto(String texto) {
        if (texto == null) {
            return AGENDADA;
        }
        String limpio = texto.trim().toUpperCase().replace(' ', '_');
        try {
            return valueOf(limpio);
        } catch (IllegalArgumentException e) {
            return AGENDADA;
        }
    }
}
