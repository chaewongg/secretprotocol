package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

public class ArmaExplosiva extends Arma {

    private final float danioExplosion;
    private final float radioExplosion;

    public ArmaExplosiva(
        float danio,
        float velocidad,
        float tamanio,
        float cadencia,
        float alcanceMaximo,
        float danioExplosion,
        float radioExplosion
    ) {
        super(
            danio,
            velocidad,
            tamanio,
            cadencia,
            1,
            0f,
            alcanceMaximo,
            false
        );

        this.danioExplosion = danioExplosion;
        this.radioExplosion = radioExplosion;
    }

    @Override
    protected void ejecutarDisparo(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    ) {
        crearProyectilExplosivo(
            origen,
            direccion,
            esEnemigo,
            gestor,
            danioExplosion,
            radioExplosion
        );
    }

    public float getDanioExplosion() {
        return danioExplosion;
    }

    public float getRadioExplosion() {
        return radioExplosion;
    }
}
