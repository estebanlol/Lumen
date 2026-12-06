package com.example.lumen.modelo;

/**
 * Tipo de fondo de un retrato (columna sesion.tipo_fondo).
 * Opciones: Estudio, Exterior, Urbano.
 * Solo exterior cuesta $10.000 extra.
 */
public enum TipoFondo {

    ESTUDIO("Estudio", false),
    EXTERIOR("Exterior", true),
    URBANO("Urbano", false);

    private final String etiqueta;
    private final boolean tieneRecargo;

    TipoFondo(String etiqueta, boolean tieneRecargo) {
        this.etiqueta = etiqueta;
        this.tieneRecargo = tieneRecargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** @return true si cobra los $10.000 de recargo por fondo exterior. */
    public boolean tieneRecargo() {
        return tieneRecargo;
    }

    public static TipoFondo desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return ESTUDIO;
        }
        String limpio = texto.trim().toUpperCase();
        for (TipoFondo f : values()) {
            if (f.name().equals(limpio) || f.etiqueta.equalsIgnoreCase(limpio)) {
                return f;
            }
        }
        return ESTUDIO;
    }
}
