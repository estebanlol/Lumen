package com.example.lumen.modelo;

/**
 * Etapas por las que pasa una sesión, en orden:
 * AGENDADA -> EN_EDICION -> ENTREGADA.
 * Se guarda en la columna sesion.estado (VARCHAR 12).
 */
public enum EstadoSesion {

    AGENDADA("Agendada"),
    EN_EDICION("En edición"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return texto tal como se muestra en la tabla de la interfaz. */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte lo que viene de la BD (AGENDADA, EN_EDICION, ENTREGADA)
     * al enum, sin fallar si el valor es desconocido.
     */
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
