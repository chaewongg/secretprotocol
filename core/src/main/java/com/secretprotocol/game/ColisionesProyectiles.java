package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.aegis09.Aegis09;
import com.secretprotocol.naves.kairax.Kairax;
import com.secretprotocol.naves.seraphm12.HabilidadShiftSeraphm12;
import com.secretprotocol.naves.seraphm12.Seraphm12;
import com.secretprotocol.utilities.GestorSonido;


import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

/**
 * Administra las colisiones de los proyectiles.
 */
public class ColisionesProyectiles {

    private static final float VOLUMEN_HIT_ENEMIGO = 0.32f;

    private final Rectangle rectProyectil = new Rectangle();
    private final Rectangle rectObjetivo = new Rectangle();

    public void actualizar(
            Array<Proyectil> proyectiles,
            Array<Enemigo> enemigos,
            Nave jugador) {

        detectarImpactosProyectiles(
            proyectiles,
            enemigos,
            jugador
        );
    }

    private void detectarImpactosProyectiles(
            Array<Proyectil> proyectiles,
            Array<Enemigo> enemigos,
            Nave jugador) {

        final int numProyectiles = proyectiles.size;

        for (int i = numProyectiles - 1; i >= 0; i--) {

            Proyectil proyectil = proyectiles.get(i);

            if (proyectil.isDestruido()
                    || proyectil.isDetonacionPendiente()) {
                continue;
            }

            rectProyectil.set(
                proyectil.getPosicion().x,
                proyectil.getPosicion().y,
                proyectil.getTamanio(),
                proyectil.getTamanio()
            );

            boolean impacto = false;

            if (proyectil.isEsEnemigo()) {

                impacto = detectarImpactoSenuelo(
                    proyectil,
                    jugador
                );

                if (!impacto) {
                    impacto = detectarImpactoJugador(
                        proyectil,
                        jugador
                    );
                }

            } else {

                boolean interceptoProyectil = detectarIntercepcion(
                    proyectil,
                    proyectiles,
                    i,
                    jugador
                );

                // Si el proyectil atraviesa proyectiles enemigos, no se detiene
                // al destruirlos y continúa para impactar enemigos detrás.
                if (!interceptoProyectil || !proyectil.isAtraviesaProyectiles()) {
                    impacto = interceptoProyectil;
                }

                if (!impacto) {
                    impacto = detectarImpactoEnemigos(
                        proyectil,
                        enemigos,
                        jugador
                    );
                }
            }

            if (impacto) {
                // El efecto visual se registra antes de destruir
                // el proyectil o iniciar su detonación.
                proyectil.registrarImpactoVisual();

                if (proyectil.isExplosivo()) {
                    proyectil.solicitarDetonacion();
                } else {
                    proyectil.destruir();
                }
            }
        }
    }

    private boolean detectarImpactoSenuelo(
            Proyectil proyectil,
            Nave jugador) {

        if (!(jugador instanceof Seraphm12)) {
            return false;
        }

        HabilidadShiftSeraphm12 shift =
            ((Seraphm12) jugador).getHabilidadShift();

        if (shift == null || !shift.estaActivo()) {
            return false;
        }

        rectObjetivo.set(
            shift.getX(),
            shift.getY(),
            shift.getAncho(),
            shift.getAlto()
        );

        if (!rectProyectil.overlaps(rectObjetivo)) {
            return false;
        }

        shift.recibirDanio(Math.max(1f, proyectil.getDanio()));
        return true;
    }

    private boolean detectarImpactoJugador(
            Proyectil proyectil,
            Nave jugador) {

        if (jugador.isDestruida()) {
            return false;
        }

        float diferencia =
            (jugador.getTamanio() - jugador.getHitbox()) / 2f;

        rectObjetivo.set(
            jugador.getPosicion().x + diferencia,
            jugador.getPosicion().y + diferencia,
            jugador.getHitbox(),
            jugador.getHitbox()
        );

        if (!rectProyectil.overlaps(rectObjetivo)) {
            return false;
        }

        jugador.recibirDanio(
            Math.max(1, Math.round(proyectil.getDanio()))
        );

        return true;
    }

    private boolean detectarIntercepcion(
            Proyectil proyectil,
            Array<Proyectil> proyectiles,
            int indiceActual,
            Nave jugador) {

        boolean perforaProyectiles = proyectil.isAtraviesaProyectiles();
        boolean destruyoAlguno = false;

        for (int j = proyectiles.size - 1; j >= 0; j--) {

            if (indiceActual == j) {
                continue;
            }

            Proyectil objetivo = proyectiles.get(j);

            if (objetivo.isDestruido()
                    || objetivo.isDetonacionPendiente()
                    || !objetivo.isEsEnemigo()) {
                continue;
            }

            // Un proyectil normal solo destruye proyectiles enemigos marcados como destructibles;
            // un proyectil que atraviesa proyectiles destruye los que toca.
            if (!perforaProyectiles && !objetivo.isDestructiblePorJugador()) {
                continue;
            }

            rectObjetivo.set(
                objetivo.getPosicion().x,
                objetivo.getPosicion().y,
                objetivo.getTamanio(),
                objetivo.getTamanio()
            );

            if (rectProyectil.overlaps(rectObjetivo)) {

                // El efecto pertenece al proyectil aliado que impacta.
                proyectil.registrarImpactoVisual();

                objetivo.destruir();
                destruyoAlguno = true;

                jugador.registrarProyectilesInterceptados(1);

                if (!perforaProyectiles) {
                    return true;
                }
            }
        }

        return destruyoAlguno;
    }

    private boolean detectarImpactoEnemigos(
            Proyectil proyectil,
            Array<Enemigo> enemigos,
            Nave jugador) {

        final int numEnemigos = enemigos.size;

        for (int i = 0; i < numEnemigos; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (!enemigo.estaActiva()) {
                continue;
            }

            rectObjetivo.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (rectProyectil.overlaps(rectObjetivo)) {

                enemigo.recibirDanioDesdeProyectil(
                    proyectil.getDanio(),
                    proyectil.getDireccion()
                );

                // Solo proyectiles de Kairax o Aegis (y no explosivos) reproducen Hit1-Hit4
                if (!proyectil.isEsEnemigo()
                        && !proyectil.isExplosivo()
                        && (jugador instanceof Kairax || jugador instanceof Aegis09)) {
                    GestorSonido.reproducirHitEnemigoAleatorio(VOLUMEN_HIT_ENEMIGO);
                }

                return true;
            }
        }

        return false;
    }
}