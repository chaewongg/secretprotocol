package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.net.GestorRed;


import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Aplica el daño de las explosiones: a la nave del jugador,
 * a otros enemigos cercanos y a los proyectiles enemigos.
 */
public class SistemaExplosiones {

    private static final float TEMBLOR_EXPLOSION = 0.50f;

    private static final float VOLUMEN_EXPLOSION_ENEMIGO = 0.70f;
    private static final float VOLUMEN_EXPLOSION_PROYECTIL = 0.65f;

    private final Vector2 centro = new Vector2();

    public void resolver(
            Array<Enemigo> enemigos,
            Nave jugador,
            GestorProyectiles gestorProyectiles,
            Array<EfectoExplosion> efectosExplosion,
            CamaraJuego camaraJuego) {

        // Se repite mientras haya explosiones, porque una explosión
        // puede matar a otro explosivo y provocar una en cadena.
        boolean huboExplosion;

        do {
            huboExplosion = false;

            // 1. Explosiones de enemigos.
            for (int i = 0; i < enemigos.size; i++) {

                Enemigo enemigo = enemigos.get(i);

                if (!(enemigo instanceof Explosivo)) {
                    continue;
                }

                Explosivo explosivo = (Explosivo) enemigo;

                if (!explosivo.consumirExplosionPendiente()) {
                    continue;
                }

                aplicarExplosion(
                    enemigo,
                    explosivo,
                    enemigos,
                    jugador,
                    gestorProyectiles,
                    efectosExplosion,
                    camaraJuego
                );

                huboExplosion = true;
            }

            // 2. Explosiones de proyectiles aliados.
            Array<Proyectil> proyectiles =
                gestorProyectiles.getProyectiles();

            for (int i = 0; i < proyectiles.size; i++) {

                Proyectil proyectil = proyectiles.get(i);

                if (proyectil.isDestruido()
                        || !proyectil.isExplosivo()
                        || !proyectil.isDetonacionPendiente()) {
                    continue;
                }

                aplicarExplosionProyectil(
                    proyectil,
                    enemigos,
                    jugador,
                    gestorProyectiles,
                    efectosExplosion,
                    camaraJuego
                );

                proyectil.finalizarDetonacion();

                huboExplosion = true;
            }

        } while (huboExplosion);
    }

    private void aplicarExplosion(
            Enemigo origen,
            Explosivo explosivo,
            Array<Enemigo> enemigos,
            Nave jugador,
            GestorProyectiles gestorProyectiles,
            Array<EfectoExplosion> efectosExplosion,
            CamaraJuego camaraJuego) {

        centro.set(origen.getCentro());

        float radio = explosivo.getRadioExplosion();
        float radio2 = radio * radio;

        // Sonido y efecto visual
        GestorSonido.reproducirExplosion(VOLUMEN_EXPLOSION_ENEMIGO);
        efectosExplosion.add(new EfectoExplosion(centro));

        // Temblor de cámara
        camaraJuego.agregarTemblor(TEMBLOR_EXPLOSION);

        // 1. Jugador
        boolean jugadorOculto =
            jugador instanceof OcultableAEnemigos
            && ((OcultableAEnemigos) jugador).estaOcultaAEnemigos();

        if (!jugador.isDestruida()
                && !jugadorOculto
                && centro.dst2(jugador.getCentro()) <= radio2) {

            jugador.recibirDanio(
                Math.round(explosivo.getDanioExplosionJugador())
            );
        }

        // 2. Otros enemigos: en cooperativo solo el host aplica este daño.
        GestorRed red = GestorRed.obtener();
        boolean autoridadDanioEnemigos = !red.esSesionMultiplayer() || red.isEsHost();
        if (autoridadDanioEnemigos) for (int i = 0; i < enemigos.size; i++) {

            Enemigo otro = enemigos.get(i);

            if (otro == origen || !otro.estaActiva()) {
                continue;
            }

            if (centro.dst2(otro.getCentro()) <= radio2) {
                otro.recibirDanio(explosivo.getDanioExplosionEnemigos());
            }
        }

        // 3. Proyectiles enemigos
        Array<Proyectil> proyectiles = gestorProyectiles.getProyectiles();

        for (int i = 0; i < proyectiles.size; i++) {

            Proyectil proyectil = proyectiles.get(i);

            if (proyectil.isDestruido()
                    || proyectil.isDetonacionPendiente()
                    || !proyectil.isEsEnemigo()) {
                continue;
            }

            float px = proyectil.getPosicion().x + proyectil.getTamanio() / 2f;
            float py = proyectil.getPosicion().y + proyectil.getTamanio() / 2f;

            float dx = px - centro.x;
            float dy = py - centro.y;

            if (dx * dx + dy * dy <= radio2) {
                proyectil.destruir();
            }
        }
    }

    private void aplicarExplosionProyectil(
            Proyectil proyectilOrigen,
            Array<Enemigo> enemigos,
            Nave jugador,
            GestorProyectiles gestorProyectiles,
            Array<EfectoExplosion> efectosExplosion,
            CamaraJuego camaraJuego) {

        centro.set(proyectilOrigen.getPosicionDetonacion());

        float radio = proyectilOrigen.getRadioExplosion();
        float radio2 = radio * radio;
        float danio = proyectilOrigen.getDanioExplosion();

        // Sonido y efecto visual
        GestorSonido.reproducirExplosion(VOLUMEN_EXPLOSION_PROYECTIL);
        efectosExplosion.add(new EfectoExplosion(centro));

        // Temblor de cámara
        camaraJuego.agregarTemblor(TEMBLOR_EXPLOSION);

        // Los proyectiles explosivos enemigos dañan al jugador local en cada cliente.
        if (proyectilOrigen.isEsEnemigo() && jugador != null && !jugador.isDestruida()) {
            boolean oculto = jugador instanceof OcultableAEnemigos
                && ((OcultableAEnemigos) jugador).estaOcultaAEnemigos();
            if (!oculto && jugador.getCentro().dst2(centro) <= radio2) {
                jugador.recibirDanio(Math.max(1, Math.round(danio)));
            }
        }

        // 1. Daño de área a enemigos: solo autoridad host en cooperativo.
        GestorRed red = GestorRed.obtener();
        boolean autoridadDanioEnemigos = !red.esSesionMultiplayer() || red.isEsHost();
        if (autoridadDanioEnemigos) for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo == null || !enemigo.estaActiva()) {
                continue;
            }

            float minX = enemigo.getPosicion().x;
            float minY = enemigo.getPosicion().y;
            float maxX = minX + enemigo.getAncho();
            float maxY = minY + enemigo.getAlto();

            float puntoX = Math.max(minX, Math.min(centro.x, maxX));
            float puntoY = Math.max(minY, Math.min(centro.y, maxY));

            float dx = centro.x - puntoX;
            float dy = centro.y - puntoY;

            if (dx * dx + dy * dy <= radio2) {
                float vidaAntes = enemigo.getSalud().getVidaActual();

                enemigo.recibirDanio(danio);

                float danioReal = Math.max(
                    0f,
                    vidaAntes - enemigo.getSalud().getVidaActual()
                );

                if (jugador != null
                        && !proyectilOrigen.isEsEnemigo()
                        && danioReal > 0f) {
                    jugador.registrarDanioInfligido(danioReal);
                }
            }
        }

        // 2. Destrucción de proyectiles enemigos
        Array<Proyectil> proyectiles =
            gestorProyectiles.getProyectiles();

        for (int i = 0; i < proyectiles.size; i++) {

            Proyectil objetivo = proyectiles.get(i);

            if (objetivo.isDestruido()
                    || objetivo.isDetonacionPendiente()
                    || !objetivo.isEsEnemigo()) {
                continue;
            }

            float px = objetivo.getPosicion().x
                + objetivo.getTamanio() / 2f;

            float py = objetivo.getPosicion().y
                + objetivo.getTamanio() / 2f;

            float dx = px - centro.x;
            float dy = py - centro.y;

            if (dx * dx + dy * dy <= radio2) {
                objetivo.destruir();
            }
        }
    }
}