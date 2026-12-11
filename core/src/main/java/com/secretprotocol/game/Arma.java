package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.secretprotocol.utilities.GestorSonido;
import java.util.Random;

public abstract class Arma {

    protected final float danio;
    protected final float velocidadProyectil;
    protected final float tamanioProyectil;
    protected final float cadencia;
    protected final int cantidadProyectiles;
    protected final float probabilidadDestructible;
    protected final float alcanceMaximo;
    protected final boolean atraviesaProyectiles;
    protected final boolean usarSpritesAliados;

    private String idSonidoDisparo = GestorProyectiles.SONIDO_DISPARO_KAIRAX;

    private final Random aleatorio = new Random();

    private float tiempoDesdeDisparo;

    protected Arma(
        float danio,
        float velocidadProyectil,
        float tamanioProyectil,
        float cadencia,
        int cantidadProyectiles,
        float probabilidadDestructible
    ) {
        this(
            danio,
            velocidadProyectil,
            tamanioProyectil,
            cadencia,
            cantidadProyectiles,
            probabilidadDestructible,
            Float.POSITIVE_INFINITY,
            false,
            false
        );
    }

    protected Arma(
        float danio,
        float velocidadProyectil,
        float tamanioProyectil,
        float cadencia,
        int cantidadProyectiles,
        float probabilidadDestructible,
        float alcanceMaximo
    ) {
        this(
            danio,
            velocidadProyectil,
            tamanioProyectil,
            cadencia,
            cantidadProyectiles,
            probabilidadDestructible,
            alcanceMaximo,
            false,
            false
        );
    }

    protected Arma(
        float danio,
        float velocidadProyectil,
        float tamanioProyectil,
        float cadencia,
        int cantidadProyectiles,
        float probabilidadDestructible,
        float alcanceMaximo,
        boolean atraviesaProyectiles
    ) {
        this(
            danio,
            velocidadProyectil,
            tamanioProyectil,
            cadencia,
            cantidadProyectiles,
            probabilidadDestructible,
            alcanceMaximo,
            atraviesaProyectiles,
            false
        );
    }

    protected Arma(
        float danio,
        float velocidadProyectil,
        float tamanioProyectil,
        float cadencia,
        int cantidadProyectiles,
        float probabilidadDestructible,
        float alcanceMaximo,
        boolean atraviesaProyectiles,
        boolean usarSpritesAliados
    ) {
        this.danio = danio;
        this.velocidadProyectil = velocidadProyectil;
        this.tamanioProyectil = tamanioProyectil;
        this.cadencia = cadencia;
        this.cantidadProyectiles = Math.max(1, cantidadProyectiles);

        this.probabilidadDestructible = Math.max(
            0f,
            Math.min(1f, probabilidadDestructible)
        );

        this.alcanceMaximo = alcanceMaximo;
        this.atraviesaProyectiles = atraviesaProyectiles;
        this.usarSpritesAliados = usarSpritesAliados;

        this.tiempoDesdeDisparo = cadencia;
    }

    public String getIdSonidoDisparo() {
        return idSonidoDisparo;
    }

    public void setIdSonidoDisparo(String idSonidoDisparo) {
        if (idSonidoDisparo != null && !idSonidoDisparo.isEmpty()) {
            this.idSonidoDisparo = idSonidoDisparo;
        }
    }

    public void actualizar(float delta) {
        tiempoDesdeDisparo += delta;
    }

    public final boolean intentarDisparar(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    ) {
        if (gestor == null || tiempoDesdeDisparo < cadencia) {
            return false;
        }

        tiempoDesdeDisparo = 0f;

        ejecutarDisparo(
            origen,
            direccion,
            esEnemigo,
            gestor
        );

        if (esEnemigo) {
            GestorSonido.reproducir(
                GestorProyectiles.SONIDO_DISPARO_ENEMIGO,
                0.35f,
                1.0f
            );
        } else {
            GestorSonido.reproducir(idSonidoDisparo, 0.7f, 1.0f);
        }

        return true;
    }

    protected abstract void ejecutarDisparo(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    );

    protected final void crearProyectil(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor
    ) {
        float tamanioFinal = esEnemigo
            ? Math.max(20f, tamanioProyectil)
            : tamanioProyectil;

        boolean destructible = esEnemigo
            && aleatorio.nextFloat() < probabilidadDestructible;

        boolean perforaProyectiles = !esEnemigo && atraviesaProyectiles;

        gestor.disparar(
            origen.x - tamanioFinal / 2f,
            origen.y - tamanioFinal / 2f,
            direccion,
            esEnemigo,
            velocidadProyectil,
            tamanioFinal,
            danio,
            destructible,
            alcanceMaximo,
            perforaProyectiles,
            !esEnemigo && usarSpritesAliados
        );
    }

    protected final void crearProyectilExplosivo(
        Vector2 origen,
        Vector2 direccion,
        boolean esEnemigo,
        GestorProyectiles gestor,
        float danioExplosion,
        float radioExplosion
    ) {
        float tamanioFinal = esEnemigo
            ? Math.max(20f, tamanioProyectil)
            : tamanioProyectil;

        boolean destructible = esEnemigo
            && aleatorio.nextFloat() < probabilidadDestructible;

        gestor.dispararExplosivo(
            origen.x - tamanioFinal / 2f,
            origen.y - tamanioFinal / 2f,
            direccion,
            esEnemigo,
            velocidadProyectil,
            tamanioFinal,
            danio,
            destructible,
            alcanceMaximo,
            atraviesaProyectiles,
            danioExplosion,
            radioExplosion,
            !esEnemigo && usarSpritesAliados
        );
    }
}