package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class EfectoExplosion {

    // Duración de cada fase de sprites (segundos)
    private static final float DURACION_EXPLOSION = 0.30f;
    private static final float DURACION_HUMO = 0.70f;
    private static final float DURACION_DISIPANDO = 0.40f;
    private static final float DURACION_TOTAL =
        DURACION_EXPLOSION + DURACION_HUMO + DURACION_DISIPANDO;

    // Tamaño con el que se dibuja cada sprite (en píxeles del mundo)
    private static final float TAM_EXPLOSION_INICIAL = 90f;
    private static final float TAM_EXPLOSION_FINAL = 170f;
    private static final float TAM_HUMO = 150f;
    private static final float TAM_DISIPANDO_INICIAL = 150f;
    private static final float TAM_DISIPANDO_FINAL = 190f;

    // Texturas compartidas por todas las explosiones
    private static Texture texturaExplosion;
    private static Texture texturaHumo;
    private static Texture texturaDisipando;

    private final Vector2 centro = new Vector2();

    private float tiempoTranscurrido;
    private boolean activo;

    public EfectoExplosion(Vector2 posicion) {
        cargarTexturas();
        centro.set(posicion);
        activo = true;
    }

    private static void cargarTexturas() {
        if (texturaExplosion != null) return;

        texturaExplosion = new Texture(
            Gdx.files.internal("textures/Explosivo/Explosivo3.png")
        );
        texturaHumo = new Texture(
            Gdx.files.internal("textures/Explosivo/Explosivo4.png")
        );
        texturaDisipando = new Texture(
            Gdx.files.internal("textures/Explosivo/Explosivo5.png")
        );
    }

    /** Se llama una vez al cerrar el mundo para liberar las texturas. */
    public static void liberarTexturas() {
        if (texturaExplosion != null) {
            texturaExplosion.dispose();
            texturaExplosion = null;
        }
        if (texturaHumo != null) {
            texturaHumo.dispose();
            texturaHumo = null;
        }
        if (texturaDisipando != null) {
            texturaDisipando.dispose();
            texturaDisipando = null;
        }
    }

    public void actualizar(float delta) {
        if (!activo) return;

        tiempoTranscurrido += delta;

        if (tiempoTranscurrido >= DURACION_TOTAL) {
            activo = false;
        }
    }

    /**
     * Antes dibujaba los aros de colores. Se deja vacío a propósito
     * para que MundoJuego pueda seguir llamándolo sin cambios.
     */
    public void dibujar(ShapeRenderer renderer) {
    }

    /** Sprites: explosión, humo y humo disipándose. */
    public void dibujar(SpriteBatch batch) {
        if (!activo) return;

        Texture textura;
        float tamanio;
        float opacidad = 1f;

        if (tiempoTranscurrido < DURACION_EXPLOSION) {

            float p = tiempoTranscurrido / DURACION_EXPLOSION;

            textura = texturaExplosion;
            tamanio = MathUtils.lerp(
                TAM_EXPLOSION_INICIAL,
                TAM_EXPLOSION_FINAL,
                p
            );

        } else if (tiempoTranscurrido < DURACION_EXPLOSION + DURACION_HUMO) {

            textura = texturaHumo;
            tamanio = TAM_HUMO;

        } else {

            float p = MathUtils.clamp(
                (tiempoTranscurrido - DURACION_EXPLOSION - DURACION_HUMO)
                    / DURACION_DISIPANDO,
                0f,
                1f
            );

            textura = texturaDisipando;
            tamanio = MathUtils.lerp(
                TAM_DISIPANDO_INICIAL,
                TAM_DISIPANDO_FINAL,
                p
            );
            opacidad = 1f - p;
        }

        batch.setColor(1f, 1f, 1f, opacidad);

        batch.draw(
            textura,
            centro.x - tamanio / 2f,
            centro.y - tamanio / 2f,
            tamanio,
            tamanio
        );

        batch.setColor(1f, 1f, 1f, 1f);
    }

    public boolean estaActivo() {
        return activo;
    }
}
