package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.seraphm12.HabilidadShiftSeraphm12;
import com.secretprotocol.naves.seraphm12.Seraphm12;


import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Administra el contacto físico entre el jugador y los enemigos.
 *
 * Incluye separación de entidades, daño, retroceso y comprobación
 * de colisiones con las paredes del escenario.
 */
public class ColisionesContacto {

    private static final float FUERZA_RETROCESO = 1000f;
    private static final float SEPARACION_CONTACTO = 0.5f;

    private final Rectangle rectEnemigo = new Rectangle();
    private final Rectangle rectJugador = new Rectangle();
    private final Rectangle rectSenuelo = new Rectangle();

    private final Vector2 direccionRetroceso = new Vector2();

    private final Array<Enemigo> enemigosEnContacto =
        new Array<>(false, 16);

    private final Array<Enemigo> contactosActuales =
        new Array<>(false, 16);

    private final Array<Enemigo> enemigosEnContactoSenuelo =
        new Array<>(false, 16);

    private final Array<Enemigo> contactosActualesSenuelo =
        new Array<>(false, 16);

    public void actualizar(
            Array<Enemigo> enemigos,
            Nave jugador,
            Escenario escenario) {

        detectarContactoSenuelo(enemigos, jugador);
        detectarContacto(enemigos, jugador, escenario);
    }

    private void detectarContactoSenuelo(
            Array<Enemigo> enemigos,
            Nave jugador) {

        contactosActualesSenuelo.clear();

        if (!(jugador instanceof Seraphm12)) {
            enemigosEnContactoSenuelo.clear();
            return;
        }

        HabilidadShiftSeraphm12 shift =
            ((Seraphm12) jugador).getHabilidadShift();

        if (shift == null || !shift.estaActivo()) {
            enemigosEnContactoSenuelo.clear();
            return;
        }

        rectSenuelo.set(
            shift.getX(),
            shift.getY(),
            shift.getAncho(),
            shift.getAlto()
        );

        final int numEnemigos = enemigos.size;

        for (int i = 0; i < numEnemigos; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (!enemigo.estaActiva()
                    || enemigo instanceof EnemigoNucleo
                    || enemigo.estaSiendoEmpujadoPorDestello()) {
                continue;
            }

            rectEnemigo.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (!rectSenuelo.overlaps(rectEnemigo)) {
                continue;
            }

            contactosActualesSenuelo.add(enemigo);

            if (enemigo instanceof Explosivo) {
                Explosivo explosivo = (Explosivo) enemigo;
                explosivo.alTocarJugador();
                shift.recibirDanio(
                    Math.max(1f, explosivo.getDanioExplosionJugador())
                );
                continue;
            }

            if (!enemigosEnContactoSenuelo.contains(enemigo, true)) {
                shift.recibirDanio(
                    Math.max(1f, enemigo.getDanioContacto())
                );
            }
        }

        enemigosEnContactoSenuelo.clear();
        enemigosEnContactoSenuelo.addAll(contactosActualesSenuelo);
    }

    private void detectarContacto(
            Array<Enemigo> enemigos,
            Nave jugador,
            Escenario escenario) {

        contactosActuales.clear();

        if (jugador.isDestruida()) {
            enemigosEnContacto.clear();
            return;
        }

        // Una nave oculta no participa en colisiones de contacto.
        if (jugador instanceof OcultableAEnemigos
                && ((OcultableAEnemigos) jugador).estaOcultaAEnemigos()) {
            enemigosEnContacto.clear();
            return;
        }

        float diferencia =
            (jugador.getTamanio() - jugador.getHitbox()) / 2f;

        rectJugador.set(
            jugador.getPosicion().x + diferencia,
            jugador.getPosicion().y + diferencia,
            jugador.getHitbox(),
            jugador.getHitbox()
        );

        final int numEnemigos = enemigos.size;

        for (int i = 0; i < numEnemigos; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (!enemigo.estaActiva()) {
                continue;
            }

            rectEnemigo.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (!rectJugador.overlaps(rectEnemigo)) {
                continue;
            }

            contactosActuales.add(enemigo);

            // --------------------------------------------
            // NÚCLEO: OBSTÁCULO FÍSICO
            // --------------------------------------------

            if (enemigo instanceof EnemigoNucleo) {

                calcularDireccionRetroceso();

                separarJugador(
                    jugador,
                    escenario,
                    diferencia
                );

                // No inflige daño ni aplica retroceso.
                continue;
            }

            /*
             * Destello tiene prioridad durante el desplazamiento:
             * no se separa al jugador ni se aplica daño de contacto.
             */
            if (enemigo.estaSiendoEmpujadoPorDestello()) {
                continue;
            }

            // Los explosivos detonan al tocar a la nave.
            if (enemigo instanceof Explosivo) {
                ((Explosivo) enemigo).alTocarJugador();
                continue;
            }

            calcularDireccionRetroceso();

            separarJugador(
                jugador,
                escenario,
                diferencia
            );

            if (!enemigosEnContacto.contains(enemigo, true)) {

                jugador.recibirDanio(
                    Math.max(1, Math.round(enemigo.getDanioContacto()))
                );

                jugador.aplicarRetroceso(
                    direccionRetroceso,
                    FUERZA_RETROCESO
                );
            }
        }

        enemigosEnContacto.clear();
        enemigosEnContacto.addAll(contactosActuales);
    }

    // ------------------------------------------------ Dirección de empuje

    private void calcularDireccionRetroceso() {

        direccionRetroceso.set(
            rectJugador.x + rectJugador.width / 2f
                - (rectEnemigo.x + rectEnemigo.width / 2f),

            rectJugador.y + rectJugador.height / 2f
                - (rectEnemigo.y + rectEnemigo.height / 2f)
        );

        if (direccionRetroceso.isZero()) {
            direccionRetroceso.set(1f, 0f);
        }
    }

    // -------------------------------------------- Separación segura

    private void separarJugador(
            Nave jugador,
            Escenario escenario,
            float diferencia) {

        float mejorDistancia = Float.MAX_VALUE;

        float mejorX = 0f;
        float mejorY = 0f;

        boolean encontroPosicion = false;

        // Posición a la izquierda del enemigo.
        float desplazamientoIzquierda =
            rectEnemigo.x
                - (rectJugador.x + rectJugador.width)
                - SEPARACION_CONTACTO;

        if (esSeparacionValida(
                desplazamientoIzquierda,
                0f,
                escenario)) {

            float distancia = Math.abs(desplazamientoIzquierda);

            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejorX = desplazamientoIzquierda;
                mejorY = 0f;
                encontroPosicion = true;
            }
        }

        // Posición a la derecha del enemigo.
        float desplazamientoDerecha =
            rectEnemigo.x
            + rectEnemigo.width
                - rectJugador.x
            + SEPARACION_CONTACTO;

        if (esSeparacionValida(
                desplazamientoDerecha,
                0f,
                escenario)) {

            float distancia = Math.abs(desplazamientoDerecha);

            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejorX = desplazamientoDerecha;
                mejorY = 0f;
                encontroPosicion = true;
            }
        }

        // Posición debajo del enemigo.
        float desplazamientoAbajo =
            rectEnemigo.y
                - (rectJugador.y + rectJugador.height)
                - SEPARACION_CONTACTO;

        if (esSeparacionValida(
                0f,
                desplazamientoAbajo,
                escenario)) {

            float distancia = Math.abs(desplazamientoAbajo);

            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejorX = 0f;
                mejorY = desplazamientoAbajo;
                encontroPosicion = true;
            }
        }

        // Posición encima del enemigo.
        float desplazamientoArriba =
            rectEnemigo.y
            + rectEnemigo.height
                - rectJugador.y
            + SEPARACION_CONTACTO;

        if (esSeparacionValida(
                0f,
                desplazamientoArriba,
                escenario)) {

            float distancia = Math.abs(desplazamientoArriba);

            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejorX = 0f;
                mejorY = desplazamientoArriba;
                encontroPosicion = true;
            }
        }

        // Solo desplaza al jugador si encontró una posición transitable.
        if (encontroPosicion) {

            jugador.getPosicion().add(
                mejorX,
                mejorY
            );

            rectJugador.x += mejorX;
            rectJugador.y += mejorY;
        }
    }

    /**
     * Comprueba si una separación deja al jugador fuera del enemigo
     * y completamente dentro de una zona transitable del escenario.
     */
    private boolean esSeparacionValida(
            float desplazamientoX,
            float desplazamientoY,
            Escenario escenario) {

        float nuevoCentroX =
            rectJugador.x
            + desplazamientoX
            + rectJugador.width / 2f;

        float nuevoCentroY =
            rectJugador.y
            + desplazamientoY
            + rectJugador.height / 2f;

        float radio = rectJugador.width / 2f;

        return escenario.cabe(
            nuevoCentroX,
            nuevoCentroY,
            radio
        );
    }
}