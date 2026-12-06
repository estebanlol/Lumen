package com.example.lumen.modelo;

/**
 * Los 3 tipos de sesión del caso, con su id en la tabla tipo_sesion
 * y el prefijo del código único (RET-, BOD-, COR-).
 */
public enum TipoSesion {

    RETRATO(1, "Retrato", "RET"),
    BODA(2, "Boda", "BOD"),
    EVENTO_CORPORATIVO(3, "Evento corporativo", "COR");

    private final int id;
    private final String etiqueta;
    private final String prefijo;

    TipoSesion(int id, String etiqueta, String prefijo) {
        this.id = id;
        this.etiqueta = etiqueta;
        this.prefijo = prefijo;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public static TipoSesion desdeId(int id) {
        for (TipoSesion t : values()) {
            if (t.id == id) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de sesión desconocido: " + id);
    }

    public static TipoSesion desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return RETRATO;
        }
        String limpio = texto.trim().toUpperCase();
        for (TipoSesion t : values()) {
            if (t.name().equals(limpio) || t.etiqueta.equalsIgnoreCase(limpio)) {
                return t;
            }
        }
        return RETRATO;
    }
}
