package com.secretprotocol.game;

import com.badlogic.gdx.math.Rectangle;

public class DatosCheckpoint {

    private final int orden;
    private final float spawnX;
    private final float spawnY;
    private final Rectangle zona;

    public DatosCheckpoint(int orden, float spawnX, float spawnY, Rectangle zona) {
        this.orden = orden;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.zona = zona;
    }

    public int getOrden() {
        return orden;
    }

    public float getSpawnX() {
        return spawnX;
    }

    public float getSpawnY() {
        return spawnY;
    }

    public Rectangle getZona() {
        return zona;
    }
}
