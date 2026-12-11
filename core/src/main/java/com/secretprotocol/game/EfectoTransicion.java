package com.secretprotocol.game;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

public class EfectoTransicion {

    private static final float DURACION = 1.5f;

    private final Texture texturaNegra;
    private float tiempo;
    private boolean terminado;

    public EfectoTransicion() {

        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixmap.setColor(0f, 0f, 0f, 1f);
        pixmap.fill();

        texturaNegra = new Texture(pixmap);

        pixmap.dispose();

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
        SpriteBatch batch,
        OrthographicCamera camara,
        float ancho,
        float alto
    ) {

        if (terminado) {
            return;
        }

        float progreso = MathUtils.clamp(
            tiempo / DURACION, 0f, 1f
        );

        float alpha = 1f - progreso;

        float x = camara.position.x - ancho / 2f;
        float y = camara.position.y - alto / 2f;

        batch.setColor(1f, 1f, 1f, alpha);

        batch.begin();
        batch.draw(texturaNegra, x, y, ancho, alto);
        batch.end();

        batch.setColor(1f, 1f, 1f, 1f);
    }

    public boolean estaTerminado() {
        return terminado;
    }

    public void dispose() {
        texturaNegra.dispose();
    }
}
