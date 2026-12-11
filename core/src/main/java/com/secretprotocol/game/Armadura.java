package com.secretprotocol.game;

public class Armadura {

    private static final float RETRASO_REGENERACION = 3.0f;
    private static final float TASA_REGENERACION = 0.05f;

    private final float armaduraBaseMaxima;
    private float armaduraBaseActual;

    private float armaduraAdicionalActual;
    private float armaduraAdicionalMaxima;

    private float tiempoDesdeUltimoDanio;

    public Armadura(float armaduraBaseMaxima) {

        if (armaduraBaseMaxima < 0) {
            throw new IllegalArgumentException(
                "La armadura base no puede ser negativa."
            );
        }

        this.armaduraBaseMaxima = armaduraBaseMaxima;
        this.armaduraBaseActual = armaduraBaseMaxima;

        this.armaduraAdicionalActual = 0f;
        this.armaduraAdicionalMaxima = 0f;

        this.tiempoDesdeUltimoDanio = 0f;
    }

    // ------------------------------------------------ Daño

    public float recibirDanio(float cantidad) {

        if (cantidad <= 0 || !tieneArmadura()) {
            return cantidad > 0 ? cantidad : 0f;
        }

        float danioRestante = cantidad;

        // Primero consume la armadura adicional.
        float danioAdicional = Math.min(
            armaduraAdicionalActual,
            danioRestante
        );

        armaduraAdicionalActual -= danioAdicional;
        danioRestante -= danioAdicional;

        // Después consume la armadura base.
        float danioBase = Math.min(
            armaduraBaseActual,
            danioRestante
        );

        armaduraBaseActual -= danioBase;
        danioRestante -= danioBase;

        // El retraso de regeneración se reinicia
        // únicamente cuando recibe daño la armadura base.
        if (danioBase > 0f) {
            tiempoDesdeUltimoDanio = 0f;
        }

        return danioRestante;
    }

    // ------------------------------------------------ Armadura adicional

    public void agregarArmaduraAdicional(float cantidad) {

        if (cantidad <= 0) {
            return;
        }

        armaduraAdicionalActual += cantidad;
        armaduraAdicionalMaxima += cantidad;
    }

    // ------------------------------------------------ Reparación de armadura base

    public void repararArmaduraBase(float cantidad) {

        if (cantidad <= 0f || armaduraBaseMaxima <= 0f) {
            return;
        }

        armaduraBaseActual = Math.min(
            armaduraBaseMaxima,
            armaduraBaseActual + cantidad
        );
    }

    // ------------------------------------------------ Regeneración

    public void actualizar(float delta) {
        actualizar(delta, true);
    }

    public void actualizar(float delta, boolean permitirRegeneracion) {

        if (delta <= 0
                || armaduraBaseMaxima <= 0
                || armaduraBaseActual >= armaduraBaseMaxima) {
            return;
        }

        float tiempoAnterior = tiempoDesdeUltimoDanio;

        // El temporizador avanza independientemente de la salud.
        tiempoDesdeUltimoDanio += delta;

        // No recupera puntos mientras la salud esté incompleta.
        if (!permitirRegeneracion) {
            return;
        }

        float tiempoRegeneracion = Math.max(
            0f,
            tiempoDesdeUltimoDanio - RETRASO_REGENERACION
        ) - Math.max(
            0f,
            tiempoAnterior - RETRASO_REGENERACION
        );

        if (tiempoRegeneracion > 0f) {

            float cantidadRegenerada =
                armaduraBaseMaxima
                * TASA_REGENERACION
                * tiempoRegeneracion;

            armaduraBaseActual = Math.min(
                armaduraBaseMaxima,
                armaduraBaseActual + cantidadRegenerada
            );
        }
    }

    // ------------------------------------------------ Restauración

    public void restaurarArmaduraBase() {

        armaduraBaseActual = armaduraBaseMaxima;
        tiempoDesdeUltimoDanio = 0f;
    }

    public void restaurarArmaduraAdicional() {

        armaduraAdicionalActual = 0f;
        armaduraAdicionalMaxima = 0f;
    }

    public void restaurar() {

        restaurarArmaduraBase();
        restaurarArmaduraAdicional();
    }

    // ------------------------------------------------ Consultas

    public boolean tieneArmadura() {
        return getArmaduraActual() > 0f;
    }

    public float getArmaduraActual() {
        return armaduraBaseActual + armaduraAdicionalActual;
    }

    public float getArmaduraBaseActual() {
        return armaduraBaseActual;
    }

    public float getArmaduraBaseMaxima() {
        return armaduraBaseMaxima;
    }

    public float getArmaduraAdicionalActual() {
        return armaduraAdicionalActual;
    }

    public float getArmaduraAdicionalMaxima() {
        return armaduraAdicionalMaxima;
    }

    public float getPorcentajeArmaduraBase() {

        if (armaduraBaseMaxima <= 0) {
            return 0f;
        }

        return armaduraBaseActual / armaduraBaseMaxima;
    }
}