package com.secretprotocol.game;

public class SistemaCargas {

    private final int cargasMaximas;
    private final float tiempoRecarga;

    private int cargasActuales;
    private float tiempoRestanteRecarga;

    public SistemaCargas(int cargasMaximas, float tiempoRecarga) {

        if (cargasMaximas <= 0) {
            throw new IllegalArgumentException(
                "La cantidad maxima de cargas debe ser mayor que cero."
            );
        }

        if (tiempoRecarga <= 0f) {
            throw new IllegalArgumentException(
                "El tiempo de recarga debe ser mayor que cero."
            );
        }

        this.cargasMaximas = cargasMaximas;
        this.tiempoRecarga = tiempoRecarga;

        this.cargasActuales = cargasMaximas;
        this.tiempoRestanteRecarga = 0f;
    }

    // ------------------------------------------------ Actualizacion

    public void actualizar(float delta) {

        if (cargasActuales >= cargasMaximas) {
            tiempoRestanteRecarga = 0f;
            return;
        }

        if (tiempoRestanteRecarga <= 0f) {
            tiempoRestanteRecarga = tiempoRecarga;
        }

        tiempoRestanteRecarga -= delta;

        if (tiempoRestanteRecarga <= 0f) {

            cargasActuales++;

            if (cargasActuales < cargasMaximas) {
                tiempoRestanteRecarga = tiempoRecarga;
            } else {
                tiempoRestanteRecarga = 0f;
            }
        }
    }

    // ------------------------------------------------ Consumo

    public boolean consumir() {

        if (cargasActuales <= 0) {
            return false;
        }

        cargasActuales--;

        if (tiempoRestanteRecarga <= 0f) {
            tiempoRestanteRecarga = tiempoRecarga;
        }

        return true;
    }

    // ------------------------------------------------ Accesos

    public int getCargasActuales() {
        return cargasActuales;
    }

    public int getCargasMaximas() {
        return cargasMaximas;
    }

    public float getTiempoRestanteRecarga() {
        return tiempoRestanteRecarga;
    }

    public float getProgresoRecarga() {

        if (cargasActuales >= cargasMaximas) {
            return 1f;
        }

        return 1f - (tiempoRestanteRecarga / tiempoRecarga);
    }

    public boolean estaRecargando() {
        return cargasActuales < cargasMaximas;
    }

    public boolean tieneCargas() {
        return cargasActuales > 0;
    }
}
