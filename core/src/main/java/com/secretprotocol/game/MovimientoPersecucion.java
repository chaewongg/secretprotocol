package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.naves.Nave;

public class MovimientoPersecucion implements MovimientoEnemigo {

    private static final float INTERVALO_RUTA = 0.5f;
    private static final float DISTANCIA_RECALCULO = 48f;
    private static final float DISTANCIA_PUNTO = 8f;

    private final BuscadorRutas buscadorRutas;
    private final MovimientoErratico movimientoErratico;
    private final float velocidad;

    private final Array<Vector2> ruta = new Array<>();

    private final Vector2 ultimaPosicionObjetivo = new Vector2();
    private final Vector2 direccion = new Vector2();

    private int indiceRuta;
    private float tiempoRecalculo;
    private boolean modoAutonomo;

    public MovimientoPersecucion(float velocidad) {
        this.velocidad = velocidad;
        this.buscadorRutas = new BuscadorRutas();
        this.movimientoErratico = new MovimientoErratico(velocidad);
        this.indiceRuta = 0;
        this.tiempoRecalculo = 0f;
    }

    @Override
    public void actualizar(
            Enemigo enemigo,
            float delta,
            ObjetivoEnemigo objetivo,
            Escenario escenario) {

        if (objetivo == null
                || objetivo.isDestruida()
                || !enemigo.puedeVerObjetivo()) {

            modoAutonomo = true;
            movimientoErratico.actualizar(enemigo, delta, escenario);
            return;
        }

        if (modoAutonomo) {
            ruta.clear();
            indiceRuta = 0;
            tiempoRecalculo = 0f;
            modoAutonomo = false;
        }

        tiempoRecalculo -= delta;

        Vector2 posicionObjetivo = Enemigo.obtenerCentroObjetivo(objetivo);

        boolean objetivoDesplazado =
            ultimaPosicionObjetivo.dst2(posicionObjetivo)
            >= DISTANCIA_RECALCULO * DISTANCIA_RECALCULO;

        if (ruta.size == 0
                || tiempoRecalculo <= 0f
                || objetivoDesplazado) {

            calcularNuevaRuta(enemigo, posicionObjetivo, escenario);

            tiempoRecalculo = INTERVALO_RUTA;
        }

        seguirRuta(enemigo, delta, escenario);
    }

    private void calcularNuevaRuta(
            Enemigo enemigo,
            Vector2 posicionObjetivo,
            Escenario escenario) {

        Vector2 centroEnemigo = enemigo.getCentro();

        float radio = Math.max(
            enemigo.getAncho(),
            enemigo.getAlto()
        ) / 2f;

        ruta.clear();
        indiceRuta = 0;

        ruta.addAll(buscadorRutas.calcularRuta(
            centroEnemigo,
            posicionObjetivo,
            escenario,
            radio
        ));

        ultimaPosicionObjetivo.set(posicionObjetivo);

        if (ruta.size > 0) {
            indiceRuta = 1;
        }
    }

    private void seguirRuta(
            Enemigo enemigo,
            float delta,
            Escenario escenario) {

        if (indiceRuta >= ruta.size) {
            return;
        }

        Vector2 centroEnemigo = enemigo.getCentro();
        Vector2 siguientePunto = ruta.get(indiceRuta);

        direccion.set(siguientePunto).sub(centroEnemigo);

        if (direccion.len2() <= DISTANCIA_PUNTO * DISTANCIA_PUNTO) {
            indiceRuta++;

            if (indiceRuta >= ruta.size) {
                return;
            }

            siguientePunto = ruta.get(indiceRuta);
            direccion.set(siguientePunto).sub(centroEnemigo);
        }

        if (direccion.isZero()) {
            return;
        }

        direccion.nor().scl(velocidad * delta);

        float nuevaX = enemigo.getPosicion().x + direccion.x;
        float nuevaY = enemigo.getPosicion().y + direccion.y;

        float radio = Math.max(
            enemigo.getAncho(),
            enemigo.getAlto()
        ) / 2f;

        Vector2 posicionActual = enemigo.getCentro();

        if (escenario.cabe(
                posicionActual.x + direccion.x,
                posicionActual.y,
                radio)) {

            enemigo.getPosicion().x = nuevaX;
        }

        posicionActual = enemigo.getCentro();

        if (escenario.cabe(
                posicionActual.x,
                posicionActual.y + direccion.y,
                radio)) {

            enemigo.getPosicion().y = nuevaY;
        }
    }
}