package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;


import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Administra las colisiones del ataque cuerpo a cuerpo.
 */
public class ColisionesMelee {

    private final Rectangle rectProyectil = new Rectangle();
    private final Rectangle rectEnemigo = new Rectangle();

    // Enemigos que ya recibieron daño durante esta activación.
    private final Array<Enemigo> enemigosGolpeados =
        new Array<>(false, 16);

    private boolean meleeEstabaActivo;

    public void actualizar(
            Array<Proyectil> proyectiles,
            Array<Enemigo> enemigos,
            Nave jugador) {

        detectarMelee(
            proyectiles,
            enemigos,
            jugador
        );
    }

    private void detectarMelee(
            Array<Proyectil> proyectiles,
            Array<Enemigo> enemigos,
            Nave jugador) {

        Melee melee = jugador.getMelee();

        if (jugador.isDestruida() || !melee.estaActivo()) {

            meleeEstabaActivo = false;
            enemigosGolpeados.clear();

            return;
        }

        // Detecta el inicio de una nueva activación.
        if (!meleeEstabaActivo) {
            enemigosGolpeados.clear();
            meleeEstabaActivo = true;
        }

        Vector2 centro = jugador.getCentro();
        float alcance = melee.getAlcance();

        destruirProyectilesEnemigos(
            proyectiles,
            centro,
            alcance
        );

        dañarEnemigos(
            enemigos,
            centro,
            alcance,
            melee
        );
    }

    // ------------------------------------------ Proyectiles enemigos

    private void destruirProyectilesEnemigos(
            Array<Proyectil> proyectiles,
            Vector2 centro,
            float alcance) {

        final int numProyectiles = proyectiles.size;

        for (int i = numProyectiles - 1; i >= 0; i--) {

            Proyectil proyectil = proyectiles.get(i);

            if (proyectil.isDestruido()
                    || !proyectil.isEsEnemigo()) {
                continue;
            }

            rectProyectil.set(
                proyectil.getPosicion().x,
                proyectil.getPosicion().y,
                proyectil.getTamanio(),
                proyectil.getTamanio()
            );

            if (intersectaAreaCircular(
                    centro,
                    alcance,
                    rectProyectil)) {

                proyectil.destruir();
            }
        }
    }

    // ---------------------------------------------------- Enemigos

    private void dañarEnemigos(
            Array<Enemigo> enemigos,
            Vector2 centro,
            float alcance,
            Melee melee) {

        final int numEnemigos = enemigos.size;

        for (int i = 0; i < numEnemigos; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (!enemigo.estaActiva()
                    || enemigosGolpeados.contains(enemigo, true)) {
                continue;
            }

            rectEnemigo.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (intersectaAreaCircular(
                    centro,
                    alcance,
                    rectEnemigo)) {

                enemigo.recibirDanio(melee.getDanio());

                enemigosGolpeados.add(enemigo);
            }
        }
    }

    // --------------------------------------------- Detección geométrica

    private boolean intersectaAreaCircular(
            Vector2 centro,
            float radio,
            Rectangle rectangulo) {

        float puntoX = Math.max(
            rectangulo.x,
            Math.min(centro.x, rectangulo.x + rectangulo.width)
        );

        float puntoY = Math.max(
            rectangulo.y,
            Math.min(centro.y, rectangulo.y + rectangulo.height)
        );

        float distanciaX = centro.x - puntoX;
        float distanciaY = centro.y - puntoY;

        return distanciaX * distanciaX
            + distanciaY * distanciaY <= radio * radio;
    }
}
