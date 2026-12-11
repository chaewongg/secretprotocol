package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

public class ArmaDual extends Arma {

    private final float separacion;

    public ArmaDual(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        float separacion,
        float alcanceMaximo
    ) {
        this(
            danio,
            velocidad,
            tamanio,
            cadencia,
            separacion,
            alcanceMaximo,
            true
        );
    }

    public ArmaDual(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        float separacion,
        float alcanceMaximo,
        boolean usarSpritesAliados
    ) {
        super(
            danio,
            velocidad,
            tamanio,
            cadencia,
            2,
            0f,
            alcanceMaximo,
            false,
            true
        );

        this.separacion = separacion;
    }

    @Override
    protected void ejecutarDisparo(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    ) {
        Vector2 perpendicular = new Vector2(
            -direccion.y,
            direccion.x
        ).nor().scl(separacion / 2f);

        Vector2 origenIzquierdo = new Vector2(origen)
            .sub(perpendicular);

        Vector2 origenDerecho = new Vector2(origen)
            .add(perpendicular);

        crearProyectil(
            origenIzquierdo,
            direccion,
            esEnemigo,
            gestor
        );

        crearProyectil(
            origenDerecho,
            direccion,
            esEnemigo,
            gestor
        );
    }
}
