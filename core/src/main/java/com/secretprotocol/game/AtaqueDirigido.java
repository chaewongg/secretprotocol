package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.secretprotocol.naves.Nave;

public class AtaqueDirigido implements AtaqueEnemigo {

    private static final float DISTANCIA_DISPARO = 42f;

    private final Arma arma;
    private final Vector2 direccion = new Vector2();
    private final Vector2 origenDisparo = new Vector2();

    public AtaqueDirigido(Arma arma) {
        this.arma = arma;
    }

    @Override
    public void actualizar(
        Enemigo enemigo,
        float delta,
        ObjetivoEnemigo objetivo,
        GestorProyectiles gestorProyectiles,
        Escenario escenario
    ) {
        arma.actualizar(delta);

        if (objetivo == null
                || objetivo.isDestruida()
                || !enemigo.puedeVerObjetivo()) {
            return;
        }

        Vector2 centroEnemigo = enemigo.getCentro();
        Vector2 centroObjetivo = Enemigo.obtenerCentroObjetivo(objetivo);

        if (escenario == null
                || !escenario.hayLineaDeVision(
                    centroEnemigo,
                    centroObjetivo
                )) {
            return;
        }

        direccion.set(centroObjetivo).sub(centroEnemigo);

        if (direccion.isZero()) {
            return;
        }

        direccion.nor();

        origenDisparo.set(centroEnemigo)
            .mulAdd(direccion, DISTANCIA_DISPARO);

        arma.intentarDisparar(
            origenDisparo,
            direccion,
            true,
            gestorProyectiles
        );
    }
}