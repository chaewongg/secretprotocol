package com.secretprotocol.game;

import com.secretprotocol.naves.Nave;

public interface MovimientoEnemigo {

    void actualizar(
        Enemigo enemigo,
        float delta,
        ObjetivoEnemigo objetivo,
        Escenario escenario
    );
}