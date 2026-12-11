package com.secretprotocol.game;

import com.secretprotocol.utilities.GestorSonido;

public class Salud {

    private static final float RETRASO_REGENERACION = 5.0f;
    private static final float TASA_REGENERACION = 0.09f;

    private final float vidaMaxima;
    private float vidaActual;
    private float tiempoDesdeUltimoDanio;

    private boolean sonidoRegeneracionHabilitado = false;
    private boolean regeneracionIniciada = false;

    public Salud(float vidaMaxima) {

        if (vidaMaxima <= 0) {
            throw new IllegalArgumentException(
                "La vida máxima debe ser mayor que cero."
            );
        }

        this.vidaMaxima = vidaMaxima;
        this.vidaActual = vidaMaxima;
        this.tiempoDesdeUltimoDanio = 0;
    }

    public void habilitarSonidoRegeneracion(boolean habilitado) {
        this.sonidoRegeneracionHabilitado = habilitado;
    }

    public void recibirDanio(float cantidad) {

        if (cantidad <= 0 || !estaVivo()) {
            return;
        }

        vidaActual = Math.max(0, vidaActual - cantidad);
        tiempoDesdeUltimoDanio = 0;
        regeneracionIniciada = false;
    }

    public void curar(float cantidad) {

        if (cantidad <= 0 || !estaVivo()) {
            return;
        }

        vidaActual = Math.min(
            vidaMaxima,
            vidaActual + cantidad
        );
    }

    public void actualizar(float delta) {

        if (delta <= 0 || !estaVivo() || vidaActual >= vidaMaxima) {
            return;
        }

        float tiempoAnterior = tiempoDesdeUltimoDanio;
        tiempoDesdeUltimoDanio += delta;

        float tiempoRegeneracion = Math.max(
            0,
            tiempoDesdeUltimoDanio - RETRASO_REGENERACION
        ) - Math.max(
            0,
            tiempoAnterior - RETRASO_REGENERACION
        );

        if (tiempoRegeneracion > 0) {
            if (sonidoRegeneracionHabilitado && !regeneracionIniciada) {
                regeneracionIniciada = true;
                GestorSonido.reproducir(
                    GestorSonido.SONIDO_HUD_HEALTHBAR,
                    0.85f,
                    1.0f
                );
            }

            float cantidadRegenerada =
                vidaMaxima * TASA_REGENERACION * tiempoRegeneracion;

            curar(cantidadRegenerada);
        }
    }

    public void restaurar() {
        vidaActual = vidaMaxima;
        tiempoDesdeUltimoDanio = 0;
        regeneracionIniciada = false;
    }

    public void restaurarVida(float cantidad) {
        vidaActual = Math.max(
            0f,
            Math.min(vidaMaxima, cantidad)
        );
    }

    public boolean estaVivo() {
        return vidaActual > 0;
    }

    public float getVidaActual() {
        return vidaActual;
    }

    public float getVidaMaxima() {
        return vidaMaxima;
    }

    public float getPorcentajeVida() {
        return vidaActual / vidaMaxima;
    }
}