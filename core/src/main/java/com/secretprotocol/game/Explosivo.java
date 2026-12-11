package com.secretprotocol.game;

/**
 * Enemigo que al morir o detonar provoca una explosión con área de daño.
 */
public interface Explosivo {

    /** Devuelve true una sola vez, cuando la explosión debe ocurrir. */
    boolean consumirExplosionPendiente();

    float getRadioExplosion();

    float getDanioExplosionJugador();

    float getDanioExplosionEnemigos();

    /** Se llama cuando el enemigo toca a la nave del jugador. */
    void alTocarJugador();
}