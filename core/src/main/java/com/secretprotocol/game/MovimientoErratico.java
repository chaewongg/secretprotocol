package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import java.util.Random;

public class MovimientoErratico {

    private static final float DISTANCIA_MINIMA = 100f;
    private static final float DISTANCIA_MAXIMA = 240f;
    private static final float DISTANCIA_LLEGADA = 12f;
    private static final float TIEMPO_MINIMO = 1.5f;
    private static final float TIEMPO_MAXIMO = 3.5f;

    private final float velocidad;
    private final Random random = new Random();

    private final Vector2 destino = new Vector2();
    private final Vector2 direccion = new Vector2();

    private boolean tieneDestino;
    private float tiempoDestino;

    public MovimientoErratico(float velocidad) {
        this.velocidad = velocidad;
    }

    public void actualizar(
            Enemigo enemigo,
            float delta,
            Escenario escenario) {

        if (escenario == null) {
            return;
        }

        tiempoDestino -= delta;

        Vector2 centro = enemigo.getCentro();

        if (tieneDestino) {
            if (centro.dst2(destino)
                    <= DISTANCIA_LLEGADA * DISTANCIA_LLEGADA
                    || tiempoDestino <= 0f) {

                tieneDestino = false;
            }
        }

        if (!tieneDestino) {
            elegirDestino(enemigo, escenario);
        }

        if (!tieneDestino) {
            return;
        }

        centro = enemigo.getCentro();

        direccion.set(destino).sub(centro);

        if (direccion.isZero()) {
            tieneDestino = false;
            return;
        }

        direccion.nor().scl(velocidad * delta);

        float radio = Math.max(
            enemigo.getAncho(),
            enemigo.getAlto()
        ) / 2f;

        float nuevaX = enemigo.getPosicion().x + direccion.x;
        float nuevaY = enemigo.getPosicion().y + direccion.y;

        Vector2 posicionActual = enemigo.getCentro();

        boolean puedeMoverX = escenario.cabe(
            posicionActual.x + direccion.x,
            posicionActual.y,
            radio
        );

        if (puedeMoverX) {
            enemigo.getPosicion().x = nuevaX;
        }

        posicionActual = enemigo.getCentro();

        boolean puedeMoverY = escenario.cabe(
            posicionActual.x,
            posicionActual.y + direccion.y,
            radio
        );

        if (puedeMoverY) {
            enemigo.getPosicion().y = nuevaY;
        }

        // Si una pared bloquea completamente el desplazamiento,
        // elegirá otro destino en la siguiente actualización.
        if (!puedeMoverX && !puedeMoverY) {
            tieneDestino = false;
        }
    }

    private void elegirDestino(
            Enemigo enemigo,
            Escenario escenario) {

        Vector2 centro = enemigo.getCentro();

        float radio = Math.max(
            enemigo.getAncho(),
            enemigo.getAlto()
        ) / 2f;

        for (int intento = 0; intento < 12; intento++) {

            float angulo = random.nextFloat()
                * (float) (Math.PI * 2.0);

            float distancia = DISTANCIA_MINIMA
                + random.nextFloat()
                * (DISTANCIA_MAXIMA - DISTANCIA_MINIMA);

            float candidatoX = centro.x
                + (float) Math.cos(angulo) * distancia;

            float candidatoY = centro.y
                + (float) Math.sin(angulo) * distancia;

            if (escenario.cabe(candidatoX, candidatoY, radio)) {

                destino.set(candidatoX, candidatoY);

                tiempoDestino = TIEMPO_MINIMO
                    + random.nextFloat()
                    * (TIEMPO_MAXIMO - TIEMPO_MINIMO);

                tieneDestino = true;
                return;
            }
        }

        tieneDestino = false;
    }
}