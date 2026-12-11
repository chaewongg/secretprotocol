package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.secretprotocol.naves.Nave;

public class AtaqueDetonacion implements AtaqueEnemigo {

    private static final float RADIO_ACTIVACION = 65f;
    private static final float TIEMPO_MECHA = 0.7f;

    private enum Estado {
        ESPERANDO,
        PREPARANDO,
        DETONADA
    }

    private Estado estado = Estado.ESPERANDO;
    private float tiempoMecha;

    private final Vector2 diferencia = new Vector2();

    public boolean estaPreparando() {
        return estado == Estado.PREPARANDO;
    }

    public boolean haDetonado() {
        return estado == Estado.DETONADA;
    }

    public void forzarDetonacion() {
        estado = Estado.DETONADA;
    }

    @Override
    public void actualizar(
        Enemigo enemigo,
        float delta,
        ObjetivoEnemigo objetivo,
        GestorProyectiles gestorProyectiles,
        Escenario escenario
    ) {
        if (estado == Estado.DETONADA) {
            return;
        }

        if (estado == Estado.ESPERANDO) {

            if (objetivo == null
                    || objetivo.isDestruida()
                    || !enemigo.puedeVerObjetivo()) {
                return;
            }

            diferencia.set(Enemigo.obtenerCentroObjetivo(objetivo))
                .sub(enemigo.getCentro());

            if (diferencia.len2() > RADIO_ACTIVACION * RADIO_ACTIVACION) {
                return;
            }

            estado = Estado.PREPARANDO;
            tiempoMecha = TIEMPO_MECHA;
        }

        tiempoMecha -= delta;

        if (tiempoMecha > 0f) {
            return;
        }

        estado = Estado.DETONADA;
        enemigo.destruir();
    }
}