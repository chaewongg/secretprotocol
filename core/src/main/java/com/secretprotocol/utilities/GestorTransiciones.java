package com.secretprotocol.utilities;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;

public class GestorTransiciones {

    private static final float DURACION_SALIDA_DEFECTO = 0.28f;
    private static final float DURACION_ENTRADA_DEFECTO = 0.35f;

    private enum Estado {
        INACTIVO,
        SALIENDO,
        CAMBIANDO,
        ENTRANDO
    }

    private static GestorTransiciones instancia;

    private ShapeRenderer shapeRenderer;
    private Estado estado = Estado.INACTIVO;

    private float progreso = 0f;
    private float duracionActual = DURACION_ENTRADA_DEFECTO;

    private Game gamePendiente;
    private Screen pantallaOrigen;
    private Screen pantallaDestino;

    private GestorTransiciones() {
        shapeRenderer = new ShapeRenderer();
    }

    public static GestorTransiciones obtener() {
        if (instancia == null) {
            instancia = new GestorTransiciones();
        }
        return instancia;
    }

    public void iniciarFadeIn() {
        iniciarFadeIn(DURACION_ENTRADA_DEFECTO);
    }

    public void iniciarFadeIn(float duracion) {
        this.duracionActual = Math.max(0.05f, duracion);
        this.progreso = 1f;
        this.estado = Estado.ENTRANDO;
        this.gamePendiente = null;
        this.pantallaOrigen = null;
        this.pantallaDestino = null;
    }

    public void cambiarPantalla(Game game, Screen pantallaActual, Screen pantallaNueva) {
        cambiarPantalla(game, pantallaActual, pantallaNueva, DURACION_SALIDA_DEFECTO);
    }

    public void cambiarPantalla(Game game, Screen pantallaActual, Screen pantallaNueva, float duracionSalida) {
        if (estado == Estado.SALIENDO || estado == Estado.CAMBIANDO) {
            return;
        }
        this.gamePendiente = game;
        this.pantallaOrigen = pantallaActual;
        this.pantallaDestino = pantallaNueva;
        this.duracionActual = Math.max(0.05f, duracionSalida);
        this.progreso = 0f;
        this.estado = Estado.SALIENDO;
    }

    public boolean estaEnTransicion() {
        return estado != Estado.INACTIVO;
    }

    public void actualizarYDibujar(float deltaReal) {
        if (estado == Estado.INACTIVO) {
            return;
        }

        float delta = Math.min(deltaReal, 1f / 30f);

        if (estado == Estado.SALIENDO) {
            progreso += delta / duracionActual;
            if (progreso >= 1f) {
                progreso = 1f;
                estado = Estado.CAMBIANDO;
            }
        } else if (estado == Estado.CAMBIANDO) {
            progreso = 1f;
            Game g = gamePendiente;
            Screen origen = pantallaOrigen;
            Screen destino = pantallaDestino;

            gamePendiente = null;
            pantallaOrigen = null;
            pantallaDestino = null;

            if (origen != null) {
                origen.dispose();
            }
            if (g != null && destino != null) {
                g.setScreen(destino);
            }

            estado = Estado.ENTRANDO;
            duracionActual = DURACION_ENTRADA_DEFECTO;
        } else if (estado == Estado.ENTRANDO) {
            progreso -= delta / duracionActual;
            if (progreso <= 0f) {
                progreso = 0f;
                estado = Estado.INACTIVO;
                return;
            }
        }

        float alpha = Interpolation.smooth.apply(MathUtils.clamp(progreso, 0f, 1f));
        if (alpha <= 0.002f) {
            return;
        }

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.getProjectionMatrix().setToOrtho2D(
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
        shapeRenderer.updateMatrices();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, alpha);
        shapeRenderer.rect(0f, 0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
            shapeRenderer = null;
        }
        instancia = null;
    }
}