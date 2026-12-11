package com.secretprotocol.game;

import com.secretprotocol.naves.Nave;

public interface AtaqueEnemigo {

    void actualizar(
        Enemigo enemigo,
        float delta,
        ObjetivoEnemigo objetivo,
        GestorProyectiles gestorProyectiles,
        Escenario escenario
    );
}