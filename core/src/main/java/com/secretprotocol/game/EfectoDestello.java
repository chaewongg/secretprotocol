package com.secretprotocol.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class EfectoDestello {

    private static final float DURACION = 0.4f;
    private static final int SEGMENTOS = 32;

    private final Vector2 origen = new Vector2();
    private final Vector2 destino = new Vector2();

    private float tiempo = 0f;
    private boolean activo = true;

    public EfectoDestello(Vector2 origen, Vector2 destino) {

        this.origen.set(origen);
        this.destino.set(destino);
    }

    // ------------------------------------------------------------
    // Actualización
    // ------------------------------------------------------------

    public void actualizar(float delta) {

        if (!activo) {
            return;
        }

        tiempo += delta;

        if (tiempo >= DURACION) {
            tiempo = DURACION;
            activo = false;
        }
    }

    // ------------------------------------------------------------
    // Dibujo provisional
    // Se retirará cuando conectemos el shader.
    // ------------------------------------------------------------

    public void dibujar(ShapeRenderer renderer) {

        if (!activo) {
            return;
        }

        float progreso = getProgreso();
        float alpha = 1f - progreso;

        dibujarDistorsion(
            renderer,
            origen,
            progreso,
            alpha
        );

        dibujarDistorsion(
            renderer,
            destino,
            progreso,
            alpha
        );
    }

    private void dibujarDistorsion(
        ShapeRenderer renderer,
        Vector2 posicion,
        float progreso,
        float alpha
    ) {

        for (int i = 0; i < 3; i++) {

            float desfase = i * 0.18f;
            float avance = progreso - desfase;

            if (avance < 0f) {
                continue;
            }

            avance = Math.min(1f, avance / (1f - desfase));

            float radio = 12f + avance * 65f;
            float transparencia = alpha * (1f - avance);

            if (i % 2 == 0) {
                renderer.setColor(
                    0.1f,
                    0.9f,
                    1f,
                    transparencia
                );
            } else {
                renderer.setColor(
                    0.9f,
                    0.25f,
                    1f,
                    transparencia
                );
            }

            renderer.circle(
                posicion.x,
                posicion.y,
                radio,
                SEGMENTOS
            );
        }

        float radioCentro = 5f + progreso * 18f;

        renderer.setColor(
            0.65f,
            0.95f,
            1f,
            alpha * 0.8f
        );

        renderer.circle(
            posicion.x,
            posicion.y,
            radioCentro,
            SEGMENTOS
        );
    }

    // ------------------------------------------------------------
    // Datos para el shader
    // ------------------------------------------------------------

    public float getOrigenX() {
        return origen.x;
    }

    public float getOrigenY() {
        return origen.y;
    }

    public float getDestinoX() {
        return destino.x;
    }

    public float getDestinoY() {
        return destino.y;
    }

    public float getProgreso() {

        return Math.min(
            1f,
            tiempo / DURACION
        );
    }

    public float getIntensidad() {
        return activo ? 1f : 0f;
    }

    public boolean estaActivo() {
        return activo;
    }
}
