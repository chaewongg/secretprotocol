package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import com.secretprotocol.naves.Nave;

public class EnemigoArtillero extends Enemigo {

    private static final float TAMANIO = 45f;

    private final Texture texturaArriba;
    private final Texture texturaAbajo;
    private final Texture texturaIzquierda;
    private final Texture texturaDerecha;

    private final Texture siluetaArriba;
    private final Texture siluetaAbajo;
    private final Texture siluetaIzquierda;
    private final Texture siluetaDerecha;

    private final Vector2 direccionObjetivo = new Vector2(1f, 0f);

    private boolean recursosLiberados;

    public EnemigoArtillero(float x, float y) {

        super(
            x, y,
            TAMANIO, TAMANIO,
            90f,
            4f,

            new MovimientoDistancia(100f, 240f),

            new AtaqueDirigido(
                new ArmaRecta(
                    15f,
                    200f,
                    8f,
                    0.9f,
                    1,
                    0.8f
                )
            )
        );

        Pixmap arriba = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_arriba.png"
            )
        );

        texturaArriba = new Texture(arriba);
        siluetaArriba = crearSilueta(arriba);
        arriba.dispose();

        Pixmap abajo = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_abajo.png"
            )
        );

        texturaAbajo = new Texture(abajo);
        siluetaAbajo = crearSilueta(abajo);
        abajo.dispose();

        Pixmap izquierda = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_izquierda.png"
            )
        );

        texturaIzquierda = new Texture(izquierda);
        siluetaIzquierda = crearSilueta(izquierda);
        izquierda.dispose();

        Pixmap derecha = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_derecha.png"
            )
        );

        texturaDerecha = new Texture(derecha);
        siluetaDerecha = crearSilueta(derecha);
        derecha.dispose();

        textura = texturaDerecha;
        texturaDestello = siluetaDerecha;
    }

    @Override
    public void actualizar(
            float delta,
            ObjetivoEnemigo objetivo,
            GestorProyectiles gestorProyectiles,
            Escenario escenario) {

        super.actualizar(
            delta,
            objetivo,
            gestorProyectiles,
            escenario
        );

        if (!activa
                || objetivo == null
                || objetivo.isDestruida()) {
            return;
        }

        direccionObjetivo
            .set(Enemigo.obtenerCentroObjetivo(objetivo))
            .sub(getCentro());

        if (direccionObjetivo.isZero()) {
            direccionObjetivo.set(1f, 0f);
        }
    }

    private int obtenerOrientacion() {

        float x = direccionObjetivo.x;
        float y = direccionObjetivo.y;

        if (Math.abs(x) >= Math.abs(y)) {
            return x >= 0f ? 3 : 2;
        }

        return y >= 0f ? 0 : 1;
    }

    @Override
    protected Texture getTexturaActual() {

        switch (obtenerOrientacion()) {

            case 0:
                return texturaArriba;

            case 1:
                return texturaAbajo;

            case 2:
                return texturaIzquierda;

            default:
                return texturaDerecha;
        }
    }

    @Override
    protected Texture getTexturaDestelloActual() {

        switch (obtenerOrientacion()) {

            case 0:
                return siluetaArriba;

            case 1:
                return siluetaAbajo;

            case 2:
                return siluetaIzquierda;

            default:
                return siluetaDerecha;
        }
    }

    @Override
    public void dibujar(ShapeRenderer shapeRenderer) {
        // El artillero utiliza exclusivamente sus sprites.
    }

    @Override
    public void disposeTextura() {

        if (recursosLiberados) {
            return;
        }

        recursosLiberados = true;

        texturaArriba.dispose();
        texturaAbajo.dispose();
        texturaIzquierda.dispose();
        texturaDerecha.dispose();

        siluetaArriba.dispose();
        siluetaAbajo.dispose();
        siluetaIzquierda.dispose();
        siluetaDerecha.dispose();

        textura = null;
        texturaDestello = null;
    }
}