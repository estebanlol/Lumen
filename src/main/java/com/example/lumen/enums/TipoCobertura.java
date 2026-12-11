package com.example.lumen.enums;

public enum TipoCobertura {

    CONFERENCIA("Conferencia", false),
    LANZAMIENTO("Lanzamiento", true),
    CELEBRACION("Celebración", false);

    private final String etiqueta;
    private final boolean tieneRecargo;

    TipoCobertura(String etiqueta, boolean tieneRecargo) {
        this.etiqueta = etiqueta;
        this.tieneRecargo = tieneRecargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean tieneRecargo() {
        return tieneRecargo;
    }

    public static TipoCobertura desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return CONFERENCIA;
        }
        String limpio = texto.trim().toUpperCase();
        for (TipoCobertura c : values()) {
            if (c.name().equals(limpio) || c.etiqueta.equalsIgnoreCase(limpio)) {
                return c;
            }
        }
        return CONFERENCIA;
    }
}
