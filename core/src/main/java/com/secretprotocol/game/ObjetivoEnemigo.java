package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

/** Objetivo abstracto que la IA puede perseguir, sea local o remoto. */
public interface ObjetivoEnemigo {
    Vector2 getCentro();
    boolean isDestruida();
}
