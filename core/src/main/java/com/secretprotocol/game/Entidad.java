package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;

public abstract class Entidad {

    protected final Vector2 posicion;
    protected final Vector2 velocidad;

    protected float ancho;
    protected float alto;

    protected boolean activa;

    public Entidad(float x, float y, float ancho, float alto) {
        this.posicion = new Vector2(x, y);
        this.velocidad = new Vector2();

        this.ancho = ancho;
        this.alto = alto;

        this.activa = true;
    }

    public Vector2 getPosicion() {
        return posicion;
    }

    public Vector2 getVelocidad() {
        return velocidad;
    }

    public float getAncho() {
        return ancho;
    }

    public float getAlto() {
        return alto;
    }

    public boolean estaActiva() {
        return activa;
    }

    public void destruir() {
        activa = false;
    }
}