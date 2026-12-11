package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

/** Vista mínima de un jugador remoto para la selección de objetivo de la IA. */
public final class ObjetivoRemoto implements ObjetivoEnemigo, OcultableAEnemigos {
    private final Vector2 centro = new Vector2();
    private final boolean destruida;
    private final boolean oculto;

    public ObjetivoRemoto(float x, float y, boolean destruida, boolean oculto) {
        centro.set(x, y);
        this.destruida = destruida;
        this.oculto = oculto;
    }

    @Override public Vector2 getCentro() { return centro; }
    @Override public boolean isDestruida() { return destruida; }
    @Override public boolean estaOcultaAEnemigos() { return oculto; }
}
