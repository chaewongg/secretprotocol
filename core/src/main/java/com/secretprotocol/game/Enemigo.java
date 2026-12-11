package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.naves.Nave;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.net.ProtocoloRed;
import com.secretprotocol.naves.seraphm12.HabilidadShiftSeraphm12;
import com.secretprotocol.naves.seraphm12.Seraphm12;
import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.GestorSonido;

public abstract class Enemigo extends Entidad {

    private static final float DURACION_DESTELLO = 0.2f;
    private static final float FUERZA_EMPUJE = 190f;
    private static final float EMPUJE_MAXIMO = 320f;

    private static final float FUERZA_EMPUJE_DESTELLO = 850f;
    private static final float FRICCION_EMPUJE = 3f;

    private static final float PASO_DESPEJE_DESTELLO = 2f;
    private static final float DESPEJE_MAXIMO_DESTELLO = 180f;

    private static final float FUERZA_EMPUJE_AEGIS = 2400f;
    private static final float FRICCION_EMPUJE_AEGIS = 1f;
    private static final float DANIO_CHOQUE_AEGIS = 350f;
    private static final float RADIO_EXPLOSION_CHOQUE_AEGIS = 175f;
    private static final float DANIO_EXPLOSION_CHOQUE_AEGIS = 140f;

    // Multiplicadores de dificultad en Modo Competitivo
    private static final float MULT_VIDA_COMPETITIVO = 1.45f;
    private static final float MULT_DANIO_CONTACTO_COMPETITIVO = 1.35f;
    private static final float MULT_VELOCIDAD_COMPETITIVO = 1.22f;
    private static final float MULT_CADENCIA_COMPETITIVO = 1.30f;

    // Escalado dinámico por jugadores adicionales en partida cooperativa/multiplayer
    private static final float ESCALADO_VIDA_POR_JUGADOR = 0.50f;
    private static final float ESCALADO_DANIO_POR_JUGADOR = 0.20f;
    private static final float ESCALADO_CADENCIA_POR_JUGADOR = 0.12f;

    // Sombra proyectada
    private static final float SOMBRA_X = -7f;
    private static final float SOMBRA_Y = -9f;
    private static final float SOMBRA_ALPHA = 0.35f;

    protected final Salud salud;
    protected final MovimientoEnemigo movimiento;
    protected final AtaqueEnemigo ataque;
    protected final float danioContacto;
    protected Texture textura;

    // Identificador estable asignado por el host para sincronización cooperativa.
    private String idRed;

    protected Texture texturaDestello;

    private final PercepcionEnemigo percepcion = new PercepcionEnemigo();

    private float tiempoDestello;
    private boolean impactoPendiente;
    private float danioPendienteRed;
    private boolean empujeDestelloActivo;

    private boolean empujeAegisActivo;
    private boolean colisionAegisProcesada;
    private boolean explosionChoqueAegisPendiente;

    private final Vector2 empuje = new Vector2();
    private final Vector2 direccionTemporal = new Vector2();
    private final Vector2 posicionExplosionChoqueAegis = new Vector2();
    private final Rectangle rectExplosionChoque = new Rectangle();

    public Enemigo(
            float x,
            float y,
            float ancho,
            float alto,
            float vidaMaxima,
            float danioContacto,
            MovimientoEnemigo movimiento,
            AtaqueEnemigo ataque) {

        super(x, y, ancho, alto);

        boolean competitivo = ConfiguracionJuego.esCompetitivo();
        GestorRed red = GestorRed.obtener();
        int jugadoresExtra = red.esSesionMultiplayer()
            ? Math.max(0, red.getCantidadJugadores() - 1)
            : 0;

        float factorVida = (competitivo ? MULT_VIDA_COMPETITIVO : 1.0f)
            * (1f + jugadoresExtra * ESCALADO_VIDA_POR_JUGADOR);
        float factorDanio = (competitivo ? MULT_DANIO_CONTACTO_COMPETITIVO : 1.0f)
            * (1f + jugadoresExtra * ESCALADO_DANIO_POR_JUGADOR);

        this.salud = new Salud(vidaMaxima * factorVida);
        this.danioContacto = danioContacto * factorDanio;
        this.movimiento = movimiento;
        this.ataque = ataque;
    }

    public Enemigo(
            float x,
            float y,
            float ancho,
            float alto,
            float vidaMaxima,
            float danioContacto,
            MovimientoEnemigo movimiento,
            AtaqueEnemigo ataque,
            String rutaTextura) {

        this(
            x,
            y,
            ancho,
            alto,
            vidaMaxima,
            danioContacto,
            movimiento,
            ataque
        );

        if (rutaTextura != null && !rutaTextura.trim().isEmpty()) {
            String rutaLimpia = rutaTextura.startsWith("/")
                ? rutaTextura.substring(1)
                : rutaTextura;

            Pixmap original = new Pixmap(Gdx.files.internal(rutaLimpia));

            this.textura = new Texture(original);
            this.texturaDestello = crearSilueta(original);

            original.dispose();
        }
    }

    public void actualizar(
            float delta,
            ObjetivoEnemigo objetivo,
            GestorProyectiles gestorProyectiles,
            Escenario escenario) {

        if (tiempoDestello > 0f) {
            tiempoDestello -= delta;
        }

        if (!activa || !salud.estaVivo()) {
            destruir();
            return;
        }

        percepcion.actualizar(this, objetivo, escenario);

        boolean competitivo = ConfiguracionJuego.esCompetitivo();
        GestorRed red = GestorRed.obtener();
        int jugadoresExtra = red.esSesionMultiplayer()
            ? Math.max(0, red.getCantidadJugadores() - 1)
            : 0;

        float factorVelocidad = competitivo ? MULT_VELOCIDAD_COMPETITIVO : 1.0f;
        float factorCadencia = (competitivo ? MULT_CADENCIA_COMPETITIVO : 1.0f)
            * (1f + jugadoresExtra * ESCALADO_CADENCIA_POR_JUGADOR);

        if (movimiento != null
                && puedeMoverse()
                && !empujeDestelloActivo
                && !empujeAegisActivo) {

            movimiento.actualizar(
                this,
                delta * factorVelocidad,
                objetivo,
                escenario
            );
        }

        aplicarEmpuje(delta, escenario);

        if (ataque != null && activa) {
            ataque.actualizar(
                this,
                delta * factorCadencia,
                objetivo,
                gestorProyectiles,
                escenario
            );
        }
    }

    /**
     * Actualización visual de un cliente cooperativo. La IA, el movimiento y
     * los ataques se ejecutan únicamente en el host; el cliente recibe la
     * posición autoritativa por red.
     */
    public void actualizarVisualRemoto(float delta) {
        if (tiempoDestello > 0f) {
            tiempoDestello = Math.max(0f, tiempoDestello - delta);
        }
    }

    /** Interpola hacia la posición más reciente recibida del host. */
    public void interpolarPosicionRemota(float x, float y, float alpha) {
        float factor = Math.max(0f, Math.min(1f, alpha));
        float dx = x - posicion.x;
        float dy = y - posicion.y;

        if (dx * dx + dy * dy > 300f * 300f) {
            posicion.set(x, y);
            return;
        }

        posicion.x += dx * factor;
        posicion.y += dy * factor;
    }

    public boolean puedeVerObjetivo() {
        return percepcion.puedeVerObjetivo();
    }

    protected boolean puedeMoverse() {
        return true;
    }

    protected Texture getTexturaActual() {
        return textura;
    }

    protected Texture getTexturaDestelloActual() {
        return texturaDestello;
    }

    protected static Texture crearSilueta(Pixmap original) {

        Pixmap blanco = new Pixmap(
            original.getWidth(),
            original.getHeight(),
            Pixmap.Format.RGBA8888
        );
        blanco.setBlending(Pixmap.Blending.None);

        for (int x = 0; x < original.getWidth(); x++) {
            for (int y = 0; y < original.getHeight(); y++) {
                int alfa = original.getPixel(x, y) & 0xff;
                blanco.drawPixel(x, y, 0xffffff00 | alfa);
            }
        }

        Texture silueta = new Texture(blanco);
        blanco.dispose();
        return silueta;
    }

    /**
     * Dibuja la sombra de un enemigo que utiliza ShapeRenderer.
     * Debe llamarse antes de dibujar el cuerpo del enemigo.
     */
    public void dibujarSombra(ShapeRenderer shapeRenderer) {

        if (!activa || usaSprite()) {
            return;
        }

        shapeRenderer.setColor(
            0f,
            0f,
            0f,
            SOMBRA_ALPHA
        );

        shapeRenderer.rect(
            posicion.x + SOMBRA_X,
            posicion.y + SOMBRA_Y,
            ancho,
            alto
        );
    }

    private void aplicarEmpuje(float delta, Escenario escenario) {

        if (empuje.len2() < 25f) {
            empuje.setZero();
            empujeDestelloActivo = false;
            empujeAegisActivo = false;
            return;
        }

        float dx = empuje.x * delta;
        float dy = empuje.y * delta;

        int pasos = Math.max(
            1,
            (int) Math.ceil(
                Math.max(Math.abs(dx), Math.abs(dy)) / 4f
            )
        );

        float pasoX = dx / pasos;
        float pasoY = dy / pasos;
        float radio = Math.max(ancho, alto) / 2f;

        for (int i = 0; i < pasos; i++) {

            float centroX = posicion.x + ancho / 2f;
            float centroY = posicion.y + alto / 2f;

            if (empuje.x != 0f) {

                if (escenario.cabe(
                        centroX + pasoX,
                        centroY,
                        radio)) {

                    posicion.x += pasoX;

                } else {

                    if (registrarChoqueAegis()) {
                        break;
                    }

                    empuje.x = 0f;
                }
            }

            centroX = posicion.x + ancho / 2f;
            centroY = posicion.y + alto / 2f;

            if (empuje.y != 0f) {

                if (escenario.cabe(
                        centroX,
                        centroY + pasoY,
                        radio)) {

                    posicion.y += pasoY;

                } else {

                    if (registrarChoqueAegis()) {
                        break;
                    }

                    empuje.y = 0f;
                }
            }

            if (!activa) {
                break;
            }
        }

        float friccionActual = empujeAegisActivo
            ? FRICCION_EMPUJE_AEGIS
            : FRICCION_EMPUJE;

        empuje.scl((float) Math.exp(-friccionActual * delta));

        if (empuje.len2() < 25f) {
            empuje.setZero();
            empujeDestelloActivo = false;
            empujeAegisActivo = false;
        }
    }

    private boolean registrarChoqueAegis() {

        if (!empujeAegisActivo || colisionAegisProcesada) {
            return false;
        }

        colisionAegisProcesada = true;

        empuje.setZero();
        empujeAegisActivo = false;
        empujeDestelloActivo = false;

        posicionExplosionChoqueAegis.set(
            posicion.x + ancho / 2f,
            posicion.y + alto / 2f
        );
        explosionChoqueAegisPendiente = true;

        GestorSonido.reproducirExplosion(1.0f);

        recibirDanio(DANIO_CHOQUE_AEGIS);

        return true;
    }

    /**
     * Aplica el daño en área de la explosión contra la pared a los enemigos cercanos.
     * Llamar desde MundoJuego / JuegoScreen cuando {@link #consumirExplosionChoqueAegis()} devuelva true.
     */
    public void aplicarExplosionChoqueAegis(Array<Enemigo> enemigos) {

        if (enemigos == null) {
            return;
        }

        float radioCuadrado =
            RADIO_EXPLOSION_CHOQUE_AEGIS * RADIO_EXPLOSION_CHOQUE_AEGIS;

        for (int i = 0; i < enemigos.size; i++) {

            Enemigo otro = enemigos.get(i);

            if (otro == null || otro == this || !otro.estaActiva()) {
                continue;
            }

            rectExplosionChoque.set(
                otro.getPosicion().x,
                otro.getPosicion().y,
                otro.getAncho(),
                otro.getAlto()
            );

            float puntoX = Math.max(
                rectExplosionChoque.x,
                Math.min(
                    posicionExplosionChoqueAegis.x,
                    rectExplosionChoque.x + rectExplosionChoque.width
                )
            );

            float puntoY = Math.max(
                rectExplosionChoque.y,
                Math.min(
                    posicionExplosionChoqueAegis.y,
                    rectExplosionChoque.y + rectExplosionChoque.height
                )
            );

            float dx = posicionExplosionChoqueAegis.x - puntoX;
            float dy = posicionExplosionChoqueAegis.y - puntoY;

            if (dx * dx + dy * dy > radioCuadrado) {
                continue;
            }

            direccionTemporal.set(
                otro.getPosicion().x + otro.getAncho() / 2f,
                otro.getPosicion().y + otro.getAlto() / 2f
            ).sub(posicionExplosionChoqueAegis);

            if (direccionTemporal.isZero()) {
                direccionTemporal.set(1f, 0f);
            }

            otro.recibirDanio(DANIO_EXPLOSION_CHOQUE_AEGIS, direccionTemporal);
        }
    }

    public boolean consumirExplosionChoqueAegis() {
        boolean pendiente = explosionChoqueAegisPendiente;
        explosionChoqueAegisPendiente = false;
        return pendiente;
    }

    public Vector2 getPosicionExplosionChoqueAegis() {
        return posicionExplosionChoqueAegis;
    }

    public float getRadioExplosionChoqueAegis() {
        return RADIO_EXPLOSION_CHOQUE_AEGIS;
    }

    public void recibirDanio(float cantidad) {
        recibirDanioInterno(cantidad, true);
    }

    /** Daño predicho por un proyectil replicado: el host resolverá su colisión. */
    public void recibirDanioDesdeProyectil(float cantidad, Vector2 direccionImpacto) {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer() || red.isEsHost()) {
            recibirDanio(cantidad, direccionImpacto);
            return;
        }

        recibirDanioInterno(cantidad, false);
        if (!activa || direccionImpacto == null || direccionImpacto.isZero() || empujeAegisActivo) {
            return;
        }
        direccionTemporal.set(direccionImpacto).nor().scl(FUERZA_EMPUJE);
        empuje.add(direccionTemporal);
        if (empuje.len2() > EMPUJE_MAXIMO * EMPUJE_MAXIMO) {
            empuje.setLength(EMPUJE_MAXIMO);
        }
    }

    private void recibirDanioInterno(float cantidad, boolean solicitarRed) {
        if (!activa || cantidad <= 0f) return;

        GestorRed red = GestorRed.obtener();
        boolean clienteCoop = red.esSesionMultiplayer() && !red.isEsHost();
        float vidaAntes = salud.getVidaActual();

        if (clienteCoop) {
            if (solicitarRed && idRed != null && !idRed.isEmpty()) {
                danioPendienteRed = Math.min(100000f, danioPendienteRed + cantidad);
                impactoPendiente = true;
            }
            float danioPredicho = Math.min(cantidad, Math.max(0f, vidaAntes - 1f));
            if (danioPredicho > 0f) {
                salud.recibirDanio(danioPredicho);
            }
        } else {
            salud.recibirDanio(cantidad);
        }

        float danioReal = vidaAntes - salud.getVidaActual();

        if (danioReal > 0f) {

            tiempoDestello = DURACION_DESTELLO;
            impactoPendiente = true;

            GestorSonido.reproducirHitEnemigoAleatorio(0.6f);
        }

        if (!salud.estaVivo()) {

            destruir();

            GestorSonido.reproducirExplosion(0.85f);
        }
    }

    public void recibirDanio(float cantidad, Vector2 direccionImpacto) {
        GestorRed red = GestorRed.obtener();
        boolean clienteCoop = red.esSesionMultiplayer() && !red.isEsHost();
        if (clienteCoop && idRed != null && direccionImpacto != null) {
            red.enviar(ProtocoloRed.enemigoDanioSolicitado(
                idRed, cantidad, direccionImpacto.x, direccionImpacto.y
            ));
            recibirDanioInterno(cantidad, false);
        } else {
            recibirDanio(cantidad);
        }

        if (!activa || direccionImpacto == null
                || direccionImpacto.isZero() || empujeAegisActivo) return;
        direccionTemporal.set(direccionImpacto).nor().scl(FUERZA_EMPUJE);
        empuje.add(direccionTemporal);
        if (empuje.len2() > EMPUJE_MAXIMO * EMPUJE_MAXIMO) empuje.setLength(EMPUJE_MAXIMO);
    }

    public void recibirEmpujeAegis(Vector2 direccion) {
        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer() && !red.isEsHost()
                && idRed != null && direccion != null && !direccion.isZero()) {
            red.enviar(ProtocoloRed.enemigoEmpujeSolicitado(idRed, direccion.x, direccion.y));
        }
        recibirEmpujeAegisSinRed(direccion);
    }

    /** Aplica empuje cuando ya se recibió un evento de habilidad autoritativo. */
    public void recibirEmpujeAegisSinRed(Vector2 direccion) {
        if (!activa || direccion == null || direccion.isZero()) return;
        empuje.set(direccion).nor().scl(FUERZA_EMPUJE_AEGIS);
        empujeDestelloActivo = false;
        empujeAegisActivo = true;
        colisionAegisProcesada = false;
    }

    public void recibirEmpujeDestello(
            Vector2 direccion,
            Vector2 centroJugadorDestino,
            float radioJugador,
            Escenario escenario) {

        if (!activa
                || direccion == null
                || direccion.isZero()
                || centroJugadorDestino == null
                || escenario == null) {
            return;
        }

        Vector2 direccionNormalizada = new Vector2(direccion).nor();

        despejarDestinoDestello(
            centroJugadorDestino,
            radioJugador,
            direccionNormalizada,
            escenario
        );

        empuje.set(direccionNormalizada)
            .scl(FUERZA_EMPUJE_DESTELLO);

        empujeDestelloActivo = true;
        empujeAegisActivo = false;
        colisionAegisProcesada = false;
    }

    private void despejarDestinoDestello(
            Vector2 centroJugador,
            float radioJugador,
            Vector2 direccionDash,
            Escenario escenario) {

        float centroX = posicion.x + ancho / 2f;
        float centroY = posicion.y + alto / 2f;
        float radioEnemigo = Math.max(ancho, alto) / 2f;

        if (!haySuperposicion(
                centroX,
                centroY,
                radioEnemigo,
                centroJugador.x,
                centroJugador.y,
                radioJugador)) {

            return;
        }

        Vector2 perpendicular = new Vector2(
            -direccionDash.y,
            direccionDash.x
        );

        Vector2[] direcciones = {
            direccionDash,
            perpendicular,
            new Vector2(perpendicular).scl(-1f),
            new Vector2(direccionDash).scl(-1f)
        };

        float mejorDistancia = Float.MAX_VALUE;
        Vector2 mejorDesplazamiento = null;

        for (Vector2 direccion : direcciones) {

            for (float distancia = PASO_DESPEJE_DESTELLO;
                    distancia <= DESPEJE_MAXIMO_DESTELLO;
                    distancia += PASO_DESPEJE_DESTELLO) {

                float candidatoX = centroX + direccion.x * distancia;
                float candidatoY = centroY + direccion.y * distancia;

                if (!escenario.cabe(
                        candidatoX,
                        candidatoY,
                        radioEnemigo)) {

                    break;
                }

                if (!haySuperposicion(
                        candidatoX,
                        candidatoY,
                        radioEnemigo,
                        centroJugador.x,
                        centroJugador.y,
                        radioJugador)) {

                    if (distancia < mejorDistancia) {

                        mejorDistancia = distancia;

                        mejorDesplazamiento =
                            new Vector2(direccion).scl(distancia);
                    }

                    break;
                }
            }
        }

        if (mejorDesplazamiento != null) {
            posicion.add(mejorDesplazamiento);
        }
    }

    private boolean haySuperposicion(
            float centroAX,
            float centroAY,
            float radioA,
            float centroBX,
            float centroBY,
            float radioB) {

        return Math.abs(centroAX - centroBX) < radioA + radioB
            && Math.abs(centroAY - centroBY) < radioA + radioB;
    }

    public boolean estaSiendoEmpujadoPorDestello() {
        return empujeDestelloActivo;
    }

    public boolean estaSiendoEmpujadoPorAegis() {
        return empujeAegisActivo;
    }

    public boolean estaDestellando() {
        return tiempoDestello > 0f;
    }

    public boolean usaSprite() {
        return textura != null;
    }

    public boolean consumirImpacto() {
        boolean hubo = impactoPendiente;
        impactoPendiente = false;
        return hubo;
    }

    public Vector2 getCentro() {
        return new Vector2(
            posicion.x + ancho / 2f,
            posicion.y + alto / 2f
        );
    }

    public static Vector2 obtenerCentroObjetivo(ObjetivoEnemigo objetivo) {
        if (objetivo == null) {
            return new Vector2();
        }

        if (objetivo instanceof Seraphm12) {
            HabilidadShiftSeraphm12 shift =
                ((Seraphm12) objetivo).getHabilidadShift();

            if (shift != null && shift.estaActivo()) {
                return shift.getPosicionCentro();
            }
        }

        return objetivo.getCentro();
    }

    public float getDanioContacto() {
        return danioContacto;
    }

    public Salud getSalud() {
        return salud;
    }

    public float consumirDanioPendienteRed() {
        float danio = danioPendienteRed;
        danioPendienteRed = 0f;
        return danio;
    }

    /** Aplica un estado absoluto confirmado por el host, sin generar otra solicitud de daño. */
    public void sincronizarEstadoRed(float vida, boolean activaRemota) {
        salud.restaurarVida(vida);
        if (!activaRemota || vida <= 0f) {
            destruir();
        }
    }

    public String getIdRed() {
        return idRed;
    }

    public void setIdRed(String idRed) {
        this.idRed = idRed;
    }

    public void dibujar(SpriteBatch batch) {

        Texture actual = getTexturaActual();

        if (actual == null) {
            return;
        }

        // Sombra proyectada sobre el suelo.
        batch.setColor(
            0f,
            0f,
            0f,
            SOMBRA_ALPHA
        );

        batch.draw(
            actual,
            posicion.x + SOMBRA_X,
            posicion.y + SOMBRA_Y,
            ancho,
            alto
        );

        // Sprite original.
        batch.setColor(1f, 1f, 1f, 1f);

        batch.draw(
            actual,
            posicion.x,
            posicion.y,
            ancho,
            alto
        );

        // Silueta blanca del destello de impacto.
        Texture silueta = getTexturaDestelloActual();

        if (silueta != null && tiempoDestello > 0f) {

            float intensidad = tiempoDestello / DURACION_DESTELLO;

            batch.setColor(1f, 1f, 1f, intensidad);

            batch.draw(
                silueta,
                posicion.x,
                posicion.y,
                ancho,
                alto
            );

            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    public void disposeTextura() {
        if (textura != null) {
            textura.dispose();
            textura = null;
        }
        if (texturaDestello != null) {
            texturaDestello.dispose();
            texturaDestello = null;
        }
    }

    public abstract void dibujar(ShapeRenderer shapeRenderer);
}