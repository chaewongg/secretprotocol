package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class EfectoRebobinado {

    private static final float DURACION_REBOBINADO = 0.35f;
    private static final float DURACION_ONDA = 0.75f;

    private static final float DURACION_TOTAL =
        DURACION_REBOBINADO + DURACION_ONDA;

    private final Array<Vector2> recorrido =
        new Array<>(false, 120);

    private final Vector2 posicionOrigen = new Vector2();
    private final Vector2 posicionImpacto = new Vector2();

    private float tiempo = 0f;

    public EfectoRebobinado(
        Array<Vector2> recorrido,
        Vector2 posicionImpacto
    ) {

        this.posicionImpacto.set(posicionImpacto);

        for (int i = 0; i < recorrido.size; i++) {

            this.recorrido.add(
                new Vector2(recorrido.get(i))
            );
        }

        if (this.recorrido.size > 0) {
            posicionOrigen.set(this.recorrido.first());
        }
    }

    // ------------------------------------------------ Actualización

    public void actualizar(float delta) {

        if (delta <= 0f || !estaActivo()) {
            return;
        }

        tiempo += delta;

        tiempo = Math.min(
            tiempo,
            DURACION_TOTAL
        );
    }

    public boolean estaActivo() {
        return tiempo < DURACION_TOTAL;
    }

    // ------------------------------------------------ Posiciones

    public float getOrigenX() {
        return posicionOrigen.x;
    }

    public float getOrigenY() {
        return posicionOrigen.y;
    }

    public float getDestinoX() {
        return posicionImpacto.x;
    }

    public float getDestinoY() {
        return posicionImpacto.y;
    }

    // ------------------------------------------------ Onda del origen

    public float getProgresoOndaOrigen() {

        return Math.max(
            0f,
            Math.min(1f, tiempo / DURACION_ONDA)
        );
    }

    public float getIntensidadOndaOrigen() {

        if (tiempo >= DURACION_ONDA) {
            return 0f;
        }

        return 1f - tiempo / DURACION_ONDA;
    }

    // ------------------------------------------------ Onda del destino

    public float getProgresoOndaDestino() {

        if (tiempo < DURACION_REBOBINADO) {
            return 0f;
        }

        return Math.max(
            0f,
            Math.min(
                1f,
                (tiempo - DURACION_REBOBINADO)
                    / DURACION_ONDA
            )
        );
    }

    public float getIntensidadOndaDestino() {

        if (tiempo < DURACION_REBOBINADO) {
            return 0f;
        }

        float progreso =
            (tiempo - DURACION_REBOBINADO) / DURACION_ONDA;

        return Math.max(
            0f,
            1f - progreso
        );
    }

    // ------------------------------------------------ Recorrido

    public Array<Vector2> getRecorrido() {
        return recorrido;
    }

    public float getTiempoTranscurrido() {
        return tiempo;
    }
}

