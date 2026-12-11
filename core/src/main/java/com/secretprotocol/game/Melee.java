package com.secretprotocol.game;

public class Melee {

    private final float danio;
    private final float alcance;
    private final float duracion;
    private final float enfriamiento;

    private float tiempoEnfriamiento;
    private float tiempoActivo;

    public Melee() {
        this(100f, 220f, 0.18f, 1.2f);
    }

    public Melee(
        float danio,
        float alcance,
        float duracion,
        float enfriamiento
    ) {
        this.danio = danio;
        this.alcance = alcance;
        this.duracion = duracion;
        this.enfriamiento = enfriamiento;
    }

    public void actualizar(float delta) {

        if (tiempoEnfriamiento > 0f) {
            tiempoEnfriamiento = Math.max(
                0f,
                tiempoEnfriamiento - delta
            );
        }

        if (tiempoActivo > 0f) {
            tiempoActivo = Math.max(
                0f,
                tiempoActivo - delta
            );
        }
    }

    public boolean activar() {

        if (tiempoEnfriamiento > 0f) {
            return false;
        }

        tiempoActivo = duracion;
        tiempoEnfriamiento = enfriamiento;

        return true;
    }

    public boolean estaActivo() {
        return tiempoActivo > 0f;
    }

    public float getDanio() {
        return danio;
    }

    public float getAlcance() {
        return alcance;
    }

    public float getTiempoEnfriamiento() {
        return tiempoEnfriamiento;
    }

    public float getPorcentajeEnfriamiento() {
        return enfriamiento > 0f
            ? tiempoEnfriamiento / enfriamiento
            : 0f;
    }
}

