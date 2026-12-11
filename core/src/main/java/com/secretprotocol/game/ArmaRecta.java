package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

public class ArmaRecta extends Arma {

    public ArmaRecta(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        int cantidad
    ) {
        this(
            danio,
            velocidad,
            tamanio,
            cadencia,
            cantidad,
            0f,
            Float.POSITIVE_INFINITY,
            false,
            true
        );
    }

    public ArmaRecta(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        int cantidad,
        boolean atraviesaProyectiles
    ) {
        this(
            danio,
            velocidad,
            tamanio,
            cadencia,
            cantidad,
            0f,
            Float.POSITIVE_INFINITY,
            atraviesaProyectiles,
            true
        );
    }

    public ArmaRecta(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        int cantidad,
        float probabilidadDestructible
    ) {
        this(
            danio,
            velocidad,
            tamanio,
            cadencia,
            cantidad,
            probabilidadDestructible,
            Float.POSITIVE_INFINITY,
            false,
            true
        );
    }

    public ArmaRecta(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        int cantidad,
        float probabilidadDestructible,
        float alcanceMaximo,
        boolean atraviesaProyectiles
    ) {
        this(
            danio,
            velocidad,
            tamanio,
            cadencia,
            cantidad,
            probabilidadDestructible,
            alcanceMaximo,
            atraviesaProyectiles,
            true
        );
    }

    public ArmaRecta(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        int cantidad,
        float probabilidadDestructible,
        float alcanceMaximo,
        boolean atraviesaProyectiles,
        boolean usarSpritesAliados
    ) {
        super(
            danio,
            velocidad,
            tamanio,
            cadencia,
            cantidad,
            probabilidadDestructible,
            alcanceMaximo,
            atraviesaProyectiles,
            true
        );
    }

    @Override
    protected void ejecutarDisparo(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    ) {
        for (int i = 0; i < cantidadProyectiles; i++) {
            crearProyectil(
                origen,
                direccion,
                esEnemigo,
                gestor
            );
        }
    }
}

