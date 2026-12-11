package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.secretprotocol.naves.Nave;

public class DisparoRadial implements AtaqueEnemigo {

    private final Arma arma;

    public DisparoRadial(Arma arma) {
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

        arma.intentarDisparar(
            enemigo.getCentro(),
            new Vector2(0, 1),
            true,
            gestorProyectiles
        );
    }
}