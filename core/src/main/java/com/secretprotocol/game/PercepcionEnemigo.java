package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.seraphm12.HabilidadShiftSeraphm12;
import com.secretprotocol.naves.seraphm12.Seraphm12;

public class PercepcionEnemigo {

    private boolean objetivoVisible;

    private final Vector2 posicionObjetivo = new Vector2();
    private final Vector2 posicionEnemigo = new Vector2();

    public void actualizar(Enemigo enemigo, ObjetivoEnemigo objetivo, Escenario escenario) {

        objetivoVisible = false;

        if (enemigo == null
                || objetivo == null
                || escenario == null
                || !enemigo.estaActiva()
                || !enemigo.getSalud().estaVivo()
                || objetivo.isDestruida()) {
            return;
        }

        if (objetivo instanceof Seraphm12) {
            HabilidadShiftSeraphm12 shift =
                ((Seraphm12) objetivo).getHabilidadShift();

            if (shift != null && shift.estaActivo()) {
                posicionEnemigo.set(enemigo.getCentro());
                posicionObjetivo.set(shift.getPosicionCentro());

                objetivoVisible = escenario.hayLineaDeVision(
                    posicionEnemigo,
                    posicionObjetivo
                );
                return;
            }
        }

        if (objetivo instanceof OcultableAEnemigos
                && ((OcultableAEnemigos) objetivo).estaOcultaAEnemigos()) {
            return;
        }

        posicionEnemigo.set(enemigo.getCentro());
        posicionObjetivo.set(objetivo.getCentro());

        objetivoVisible = escenario.hayLineaDeVision(
            posicionEnemigo,
            posicionObjetivo
        );
    }

    public boolean puedeVerObjetivo() {
        return objetivoVisible;
    }
}