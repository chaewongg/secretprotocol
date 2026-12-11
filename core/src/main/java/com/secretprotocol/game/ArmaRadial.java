package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

public class ArmaRadial extends Arma {

    public ArmaRadial(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        int cantidad
    ) {
        super(
            danio,
            velocidad,
            tamanio,
            cadencia,
            cantidad,
            0f
        );
    }

    @Override
    protected void ejecutarDisparo(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    ) {
        float incremento = 360f / cantidadProyectiles;

        for (int i = 0; i < cantidadProyectiles; i++) {

            Vector2 direccionDisparo = new Vector2(0f, 1f)
                .rotateDeg(incremento * i);

            crearProyectil(
                origen,
                direccionDisparo,
                esEnemigo,
                gestor
            );
        }
    }
}
