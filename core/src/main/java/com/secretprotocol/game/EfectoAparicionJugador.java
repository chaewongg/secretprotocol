package com.secretprotocol.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class EfectoAparicionJugador {

    private static final float DURACION = 3.0f;
    private static final float RADIO_INICIAL = 8f;
    private static final float RADIO_FINAL = 65f;

    private float tiempo;
    private boolean terminado;

    public EfectoAparicionJugador() {
        reiniciar();
    }

    public void reiniciar() {
        tiempo = 0f;
        terminado = false;
    }

    public void actualizar(float delta) {

        if (terminado) {
            return;
        }

        tiempo += delta;

        if (tiempo >= DURACION) {
            tiempo = DURACION;
            terminado = true;
        }
    }

    public void dibujar(
        ShapeRenderer renderer,
        float centroX,
        float centroY
    ) {

        if (terminado) {
            return;
        }

        float progreso = MathUtils.clamp(
            tiempo / DURACION, 0f, 1f
        );

        float radio = MathUtils.lerp(
            RADIO_INICIAL,
            RADIO_FINAL,
            progreso
        );

        float alpha = 1f - progreso;

        renderer.setColor(
            0.1f, 0.85f, 1f, alpha
        );

        renderer.circle(
            centroX, centroY, radio, 48
        );

        renderer.circle(
            centroX, centroY, radio * 0.65f, 48
        );

        renderer.line(
            centroX - radio, centroY,
            centroX + radio, centroY
        );

        renderer.line(
            centroX, centroY - radio,
            centroX, centroY + radio
        );

        float radioInterior = radio * 0.25f;

        renderer.setColor(
            Color.WHITE.r,
            Color.WHITE.g,
            Color.WHITE.b,
            alpha
        );

        renderer.circle(
            centroX, centroY, radioInterior, 32
        );
    }

    public boolean estaTerminado() {
        return terminado;
    }
}
