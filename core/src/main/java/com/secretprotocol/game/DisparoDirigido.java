package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;


import com.badlogic.gdx.math.Vector2;

public class DisparoDirigido implements AtaqueEnemigo {

    private final Arma arma;

    public DisparoDirigido(Arma arma) {
        if (arma == null) {
            throw new IllegalArgumentException(
                "El arma no puede ser null."
            );
        }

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

        Vector2 origen = enemigo.getCentro();

        Vector2 direccion = new Vector2(objetivo.getCentro())
            .sub(origen);

        if (direccion.isZero()) return;

        arma.intentarDisparar(
            origen,
            direccion.nor(),
            true,
            gestorProyectiles
        );
    }
}

