package com.secretprotocol.game;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class EnemigoDisparador extends Enemigo {

    private static final float TAMANIO = 50f;

    public EnemigoDisparador(float x, float y) {

        super(
            x,
            y,
            TAMANIO,
            TAMANIO,
            250f,
            15f,
            new MovimientoPersecucion(120f),
            new DisparoRadial(
                new ArmaRadial(
                    25f,
                    420f,
                    8f,
                    3f,
                    4
                )
            ),
            "textures/Disparador/Sprite.png"
        );
    }

    @Override
    public void dibujar(ShapeRenderer shapeRenderer) {
    }

    @Override
    public void dibujar(SpriteBatch batch) {
        super.dibujar(batch);
    }
}