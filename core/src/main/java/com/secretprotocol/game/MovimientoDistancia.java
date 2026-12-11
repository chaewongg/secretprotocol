package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.naves.Nave;

public class MovimientoDistancia implements MovimientoEnemigo {

    private static final float INTERVALO_RUTA = 0.5f;
    private static final float DISTANCIA_RECALCULO = 48f;
    private static final float TOLERANCIA_DISTANCIA = 32f;
    private static final float DISTANCIA_PUNTO = 8f;

    private final BuscadorRutas buscadorRutas;
    private final MovimientoErratico movimientoErratico;
    private final float velocidad;
    private final float distanciaDeseada;

    private final Array<Vector2> ruta = new Array<>();

    private final Vector2 ultimaPosicionObjetivo = new Vector2();
    private final Vector2 destino = new Vector2();
    private final Vector2 direccion = new Vector2();

    private int indiceRuta;
    private float tiempoRecalculo;
    private boolean modoAutonomo;

    public MovimientoDistancia(float velocidad, float distanciaDeseada) {
        this.velocidad = velocidad;
        this.distanciaDeseada = distanciaDeseada;
        this.buscadorRutas = new BuscadorRutas();
        this.movimientoErratico = new MovimientoErratico(velocidad);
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

        Vector2 centroEnemigo = enemigo.getCentro();
        Vector2 centroObjetivo = Enemigo.obtenerCentroObjetivo(objetivo);

        float distanciaActual = centroEnemigo.dst(centroObjetivo);

        if (distanciaActual >= distanciaDeseada - TOLERANCIA_DISTANCIA
                && distanciaActual <= distanciaDeseada + TOLERANCIA_DISTANCIA) {

            ruta.clear();
            indiceRuta = 0;
            tiempoRecalculo = INTERVALO_RUTA;

            return;
        }

        tiempoRecalculo -= delta;

        boolean objetivoDesplazado =
            ultimaPosicionObjetivo.dst2(centroObjetivo)
            >= DISTANCIA_RECALCULO * DISTANCIA_RECALCULO;

        if (ruta.size == 0 || tiempoRecalculo <= 0f || objetivoDesplazado) {
            calcularNuevaRuta(enemigo, centroObjetivo, escenario);
            tiempoRecalculo = INTERVALO_RUTA;
        }

        seguirRuta(enemigo, delta, escenario);
    }

    private void calcularNuevaRuta(
            Enemigo enemigo,
            Vector2 centroObjetivo,
            Escenario escenario) {

        Vector2 centroEnemigo = enemigo.getCentro();

        direccion.set(centroEnemigo).sub(centroObjetivo);

        if (direccion.isZero()) {
            direccion.set(1f, 0f);
        } else {
            direccion.nor();
        }

        destino.set(centroObjetivo).mulAdd(
            direccion,
            distanciaDeseada
        );

        float radio = Math.max(
            enemigo.getAncho(),
            enemigo.getAlto()
        ) / 2f;

        ruta.clear();
        indiceRuta = 0;

        ruta.addAll(buscadorRutas.calcularRuta(
            centroEnemigo,
            destino,
            escenario,
            radio
        ));

        ultimaPosicionObjetivo.set(centroObjetivo);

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

        float radio = Math.max(
            enemigo.getAncho(),
            enemigo.getAlto()
        ) / 2f;

        float nuevaX = enemigo.getPosicion().x + direccion.x;
        float nuevaY = enemigo.getPosicion().y + direccion.y;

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