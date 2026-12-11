package com.secretprotocol.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class IndicadorSpawn {

    private static final float DURACION_ADVERTENCIA = 1f;
    private static final float DURACION_MATERIALIZACION = 0.4f;

    private static final float RADIO_INICIAL = 12f;
    private static final float RADIO_FINAL = 48f;

    private final Vector2 centro;
    private float temporizador;
    private boolean terminado;

    public IndicadorSpawn(float x, float y) {
        centro = new Vector2(x, y);
        temporizador = 0f;
        terminado = false;
    }

    public void actualizar(float delta) {
        if (terminado) {
            return;
        }

        temporizador += delta;

        if (temporizador >=
                DURACION_ADVERTENCIA + DURACION_MATERIALIZACION) {
            terminado = true;
        }
    }

    public void dibujar(ShapeRenderer renderer) {

        if (terminado) {
            return;
        }

        float radio;
        float alpha;

        if (temporizador < DURACION_ADVERTENCIA) {

            float progreso = temporizador / DURACION_ADVERTENCIA;

            radio = RADIO_INICIAL
                + (RADIO_FINAL - RADIO_INICIAL)
                * progreso;

            alpha = 0.45f + 0.35f
                * MathUtils.sin(progreso * MathUtils.PI);

        } else {

            float progreso =
                (temporizador - DURACION_ADVERTENCIA)
                / DURACION_MATERIALIZACION;

            progreso = MathUtils.clamp(progreso, 0f, 1f);

            radio = RADIO_FINAL * (1f - progreso);
            alpha = 1f - progreso;
        }

        renderer.setColor(0.1f, 0.85f, 1f, alpha);

        renderer.circle(
            centro.x,
            centro.y,
            radio,
            48
        );

        renderer.circle(
            centro.x,
            centro.y,
            radio * 0.65f,
            48
        );

        renderer.line(
            centro.x - radio,
            centro.y,
            centro.x + radio,
            centro.y
        );

        renderer.line(
            centro.x,
            centro.y - radio,
            centro.x,
            centro.y + radio
        );
    }

    public boolean estaTerminado() {
        return terminado;
    }
}
