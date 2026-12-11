package com.secretprotocol.game;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

public class EfectoVinetado {

    private static final int RESOLUCION = 256;
    private static final float INTENSIDAD = 0.78f;
    private static final float INICIO_VINETADO = 0.35f;

    private final Texture textura;

    public EfectoVinetado() {

        Pixmap pixmap = new Pixmap(
            RESOLUCION,
            RESOLUCION,
            Pixmap.Format.RGBA8888
        );

        for (int y = 0; y < RESOLUCION; y++) {
            for (int x = 0; x < RESOLUCION; x++) {

                float nx = (x / (float) (RESOLUCION - 1)) * 2f - 1f;
                float ny = (y / (float) (RESOLUCION - 1)) * 2f - 1f;

                float distancia = (float) Math.sqrt(
                    nx * nx + ny * ny
                );

                float progreso = MathUtils.clamp(
                    (distancia - INICIO_VINETADO)
                    / (1.4142f - INICIO_VINETADO),
                    0f,
                    1f
                );

                float alpha = progreso * progreso * INTENSIDAD;

                pixmap.setColor(0f, 0f, 0f, alpha);
                pixmap.drawPixel(x, y);
            }
        }

        textura = new Texture(pixmap);
        textura.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        pixmap.dispose();
    }

    public void dibujar(
            SpriteBatch batch,
            OrthographicCamera camara,
            float ancho,
            float alto) {

        float x = camara.position.x - ancho / 2f;
        float y = camara.position.y - alto / 2f;

        batch.setColor(1f, 1f, 1f, 1f);

        batch.begin();
        batch.draw(textura, x, y, ancho, alto);
        batch.end();
    }

    public void dispose() {
        textura.dispose();
    }
}
