package com.secretprotocol.game;

import com.badlogic.gdx.utils.Array;

public class CreacionEnemigos {

    /**
     * Crea y devuelve un enemigo según el tipo especificado y sus coordenadas.
     *
     * @param tipo El tipo de enemigo (definido en el enum TipoEnemigo).
     * @param x Posición inicial en el eje X.
     * @param y Posición inicial en el eje Y.
     * @param efectosExplosion Referencia opcional requerida por enemigos explosivos.
     * @return Una instancia concreta que hereda de Enemigo.
     */
    public static Enemigo crearEnemigo(TipoEnemigo tipo, float x, float y, Array<EfectoExplosion> efectosExplosion) {
        if (tipo == null) {
            throw new IllegalArgumentException("El TipoEnemigo no puede ser nulo.");
        }

        switch (tipo) {
            case ARTILLERO:
                return new EnemigoArtillero(x, y);

            case DISPARADOR:
                return new EnemigoDisparador(x, y);

            case EXPLOSIVO:
                return new EnemigoExplosivo(x, y, efectosExplosion);

            case MEGA_ARTILLERO:
                return new EnemigoMegaArtillero(x, y);

            default:
                throw new IllegalArgumentException("Tipo de enemigo desconocido: " + tipo);
        }
    }
}