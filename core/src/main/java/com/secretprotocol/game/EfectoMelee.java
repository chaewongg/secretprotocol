package com.secretprotocol.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.MathUtils;

public class EfectoMelee {

    private static final float DURACION = 0.18f;
    private static final float RADIO_INICIAL = 12f;
    private static final float RADIO_FINAL = 220f;

    private float tiempoTranscurrido;
    private boolean activo;
    private boolean meleeAnterior;

    private final Vector2 centro = new Vector2();

    public void actualizar(
            float delta,
            Melee melee,
            Vector2 posicionCentro) {

        boolean meleeActual = melee.estaActivo();

        if (meleeActual && !meleeAnterior) {
            activo = true;
            tiempoTranscurrido = 0f;
        }

        meleeAnterior = meleeActual;

        if (!activo) return;

        centro.set(posicionCentro);
        tiempoTranscurrido += delta;

        if (tiempoTranscurrido >= DURACION) {
            activo = false;
        }
    }

    public void dibujar(ShapeRenderer shapeRenderer) {

        if (!activo) return;

        float progreso = MathUtils.clamp(
            tiempoTranscurrido / DURACION,
            0f,
            1f
        );

        float radio = MathUtils.lerp(
            RADIO_INICIAL,
            RADIO_FINAL,
            progreso
        );

        float opacidad = 1f - progreso;

        // Anillo exterior.
        shapeRenderer.setColor(
            0.05f, 0.65f, 1f, opacidad
        );
        shapeRenderer.circle(
            centro.x, centro.y, radio, 64
        );

        // Anillo intermedio.
        shapeRenderer.setColor(
            0.2f, 0.9f, 1f, opacidad
        );
        shapeRenderer.circle(
            centro.x, centro.y, radio * 0.85f, 64
        );

        // Anillo interior.
        shapeRenderer.setColor(
            0.65f, 1f, 1f, opacidad
        );
        shapeRenderer.circle(
            centro.x, centro.y, radio * 0.65f, 64
        );
    }
}

