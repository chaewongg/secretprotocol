package com.secretprotocol.game;

public class CargaDefinitiva {

    private float porcentaje;

    public CargaDefinitiva() {
        this.porcentaje = 0f;
    }

    public void agregar(float cantidad) {
        if (cantidad <= 0f) {
            return;
        }

        porcentaje = Math.min(100f, porcentaje + cantidad);
    }

    public boolean estaCompleta() {
        return porcentaje >= 100f;
    }

    public boolean consumir() {
        if (!estaCompleta()) {
            return false;
        }

        porcentaje = 0f;
        return true;
    }

    public float getPorcentaje() {
        return porcentaje;
    }

    public void reiniciar() {
        porcentaje = 0f;
    }

    // Método añadido para el Menú Debug
    public void forzarCargaCompleta() {
        this.porcentaje = 100f;
    }
}
