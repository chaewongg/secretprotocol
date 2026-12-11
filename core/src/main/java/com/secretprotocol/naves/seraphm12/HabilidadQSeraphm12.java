package com.secretprotocol.naves.seraphm12;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import com.secretprotocol.game.CargaDefinitiva;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.GestorProyectiles;

public class HabilidadQSeraphm12 {

    public static final float DURACION_TOTAL = 3.5f;
    private static final float INTERVALO_DISPARO = 0.10f; // ~10 proyectiles/seg
    private static final float DISPERSION_GRADOS = 15f;   // Apertura aleatoria en grados

    // Parametros del proyectil explosivo de la ultimate
    private static final float VELOCIDAD_PROYECTIL = 1250f;
    private static final float TAMANIO_PROYECTIL = 10f;
    private static final float DANIO_DIRECTO = 35f;
    private static final float ALCANCE_MAXIMO = 1600f;
    private static final float DANIO_EXPLOSION = 70f;
    private static final float RADIO_EXPLOSION = 95f;

    private boolean activa = false;
    private float tiempoRestante = 0f;
    private float acumuladorDisparo = 0f;

    private Seraphm12 naveActual;
    private GestorProyectiles gestorActual;
    private ControladorJugador controladorActual;

    private final Vector2 direccionDisparo = new Vector2();

    public boolean intentarActivar(
        Seraphm12 nave,
        CargaDefinitiva cargaDefinitiva,
        GestorProyectiles gestorProyectiles,
        ControladorJugador controlador
    ) {
        if (activa
            || nave == null
            || cargaDefinitiva == null
            || gestorProyectiles == null
            || controlador == null) {
            return false;
        }

        if (nave.isDestruida() || nave.estaMaterializando()) {
            return false;
        }

        if (!cargaDefinitiva.estaCompleta() || !cargaDefinitiva.consumir()) {
            return false;
        }

        this.activa = true;
        this.tiempoRestante = DURACION_TOTAL;
        this.acumuladorDisparo = 0f;

        this.naveActual = nave;
        this.gestorActual = gestorProyectiles;
        this.controladorActual = controlador;

        nave.getVelocidad().setZero();
        return true;
    }

    public void actualizar(float delta) {
        if (!activa) {
            return;
        }

        if (naveActual == null || naveActual.isDestruida() || naveActual.estaMaterializando()) {
            cancelar();
            return;
        }

        naveActual.getVelocidad().setZero();

        tiempoRestante -= delta;
        acumuladorDisparo += delta;

        while (acumuladorDisparo >= INTERVALO_DISPARO && tiempoRestante > 0f) {
            acumuladorDisparo -= INTERVALO_DISPARO;
            dispararProyectilAleatorio();
        }

        if (tiempoRestante <= 0f) {
            cancelar();
        }
    }

    private void dispararProyectilAleatorio() {
        if (gestorActual == null || controladorActual == null || naveActual == null) {
            return;
        }

        Vector2 centro = naveActual.getCentro();
        Vector2 mouseMundo = controladorActual.getPosicionApuntado();

        float anguloBase = MathUtils.atan2(
            mouseMundo.y - centro.y,
            mouseMundo.x - centro.x
        );

        float spreadRad = MathUtils.random(
            -DISPERSION_GRADOS * MathUtils.degRad,
            DISPERSION_GRADOS * MathUtils.degRad
        );

        float anguloFinal = anguloBase + spreadRad;
        direccionDisparo.set(MathUtils.cos(anguloFinal), MathUtils.sin(anguloFinal)).nor();

        float offsetSalida = naveActual.getTamanio() * 0.5f + 12f;
        float origenX = centro.x + direccionDisparo.x * offsetSalida - TAMANIO_PROYECTIL * 0.5f;
        float origenY = centro.y + direccionDisparo.y * offsetSalida - TAMANIO_PROYECTIL * 0.5f;

        gestorActual.dispararExplosivo(
            origenX,
            origenY,
            direccionDisparo,
            false,              // esEnemigo
            VELOCIDAD_PROYECTIL,
            TAMANIO_PROYECTIL,
            DANIO_DIRECTO,
            false,              // destructiblePorJugador
            ALCANCE_MAXIMO,
            false,              // atraviesaProyectiles
            DANIO_EXPLOSION,
            RADIO_EXPLOSION,
            false               // usarSpritesAliados
        );
    }

    public void cancelar() {
        activa = false;
        tiempoRestante = 0f;
        acumuladorDisparo = 0f;
        naveActual = null;
        gestorActual = null;
        controladorActual = null;
    }

    public boolean estaActiva() {
        return activa;
    }

    public float getTiempoRestante() {
        return tiempoRestante;
    }

    public float getProgresoRestante() {
        if (!activa) {
            return 0f;
        }
        return MathUtils.clamp(tiempoRestante / DURACION_TOTAL, 0f, 1f);
    }
}