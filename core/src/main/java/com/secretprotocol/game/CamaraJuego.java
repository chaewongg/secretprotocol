package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class CamaraJuego {

    // ---- Seguimiento (ajusta a gusto)
    private static final float SUAVIZADO = 9f;            // mayor = más pegada al jugador
    private static final float ADELANTO_APUNTADO = 0.12f; // fracción de la distancia al mouse
    private static final float ADELANTO_MAXIMO = 110f;    // unidades del mundo

    // ---- Temblor (ajusta a gusto)
    private static final float TEMBLOR_MAXIMO = 28f;      // unidades del mundo con trauma = 1
    private static final float TEMBLOR_DECAIMIENTO = 3.2f; // trauma que se pierde por segundo

    // Cámara del mundo: puede temblar. Cámara de interfaz: nunca tiembla.
    private final OrthographicCamera camaraMundo = new OrthographicCamera();
    private final OrthographicCamera camaraUI = new OrthographicCamera();
    private final Viewport viewport;

    private final float vistaAnchoBase;
    private final float vistaAltoBase;
    private float vistaAnchoActual;
    private float vistaAltoActual;
    private final float tamanioPixel;

    private final Vector2 base = new Vector2();     // posición suavizada, sin temblor
    private final Vector2 objetivo = new Vector2();
    private final Vector2 adelanto = new Vector2();
    private final Vector2 ultimoApuntadoValido = new Vector2();

    private boolean inicializada = false;
    private float trauma = 0f;

    private boolean tieneLimites = false;
    private float limiteAncho;
    private float limiteAlto;

    public CamaraJuego(float vistaAncho, float vistaAlto, int altoInterno) {

        this.vistaAnchoBase = vistaAncho;
        this.vistaAltoBase = vistaAlto;
        this.vistaAnchoActual = vistaAncho;
        this.vistaAltoActual = vistaAlto;

        // Tamaño de un pixel del juego en unidades del mundo.
        this.tamanioPixel = vistaAlto / altoInterno;

        viewport = new ExtendViewport(vistaAncho, vistaAlto, camaraMundo);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        this.vistaAnchoActual = viewport.getWorldWidth();
        this.vistaAltoActual = viewport.getWorldHeight();

        camaraUI.setToOrtho(false, vistaAnchoBase, vistaAltoBase);
    }

    // ------------------------------------------------ Configuración

    public void setLimites(float anchoMapa, float altoMapa) {
        limiteAncho = anchoMapa;
        limiteAlto = altoMapa;
        tieneLimites = true;
    }

    public void redimensionar(int ancho, int alto) {
        if (ancho <= 0 || alto <= 0) {
            return;
        }
        viewport.update(ancho, alto, true);
        vistaAnchoActual = viewport.getWorldWidth();
        vistaAltoActual = viewport.getWorldHeight();
    }

    // ------------------------------------------------ Actualización

    /**
     * @param jugador  centro del jugador (mundo)
     * @param apuntado posición del mouse en el mundo
     */
    public void seguir(Vector2 jugador, Vector2 apuntado, float delta) {
        if (jugador == null || !esVectorValido(jugador)) {
            return;
        }

        if (apuntado != null && esVectorValido(apuntado)) {
            adelanto.set(apuntado)
                .sub(camaraMundo.position.x, camaraMundo.position.y)
                .scl(ADELANTO_APUNTADO);

            if (adelanto.len() > ADELANTO_MAXIMO) {
                adelanto.setLength(ADELANTO_MAXIMO);
            }
        } else {
            adelanto.setZero();
        }

        objetivo.set(jugador).add(adelanto);

        // Si base se corrompió o es el primer frame/teletransporte, reenganchar directo al jugador.
        if (!inicializada
            || !esVectorValido(base)
            || base.dst2(objetivo) > vistaAnchoActual * vistaAnchoActual) {

            base.set(objetivo);
            inicializada = true;

        } else {

            float t = 1f - (float) Math.exp(-SUAVIZADO * delta);
            base.lerp(objetivo, t);
        }

        limitarAlMapa();

        // Temblor con curva cuadrática para impacto más seco al inicio
        trauma = Math.max(0f, trauma - TEMBLOR_DECAIMIENTO * delta);
        float sacudida = trauma * trauma;
        float temblor = sacudida * TEMBLOR_MAXIMO;

        float x = base.x + MathUtils.random(-1f, 1f) * temblor;
        float y = base.y + MathUtils.random(-1f, 1f) * temblor;

        // Ajuste a la cuadrícula de píxeles del juego.
        camaraMundo.position.set(ajustar(x), ajustar(y), 0f);
        camaraMundo.update();

        camaraUI.position.set(ajustar(base.x), ajustar(base.y), 0f);
        camaraUI.update();
    }

    public void centrarEn(Vector2 posicion) {
        if (posicion == null || !esVectorValido(posicion)) {
            return;
        }
        base.set(posicion);
        inicializada = true;
        limitarAlMapa();
        camaraMundo.position.set(ajustar(base.x), ajustar(base.y), 0f);
        camaraMundo.update();
        camaraUI.position.set(ajustar(base.x), ajustar(base.y), 0f);
        camaraUI.update();
    }

    /** Valor entre 0 y 1. Se acumula si llegan varios golpes seguidos. */
    public void agregarTemblor(float cantidad) {
        trauma = Math.min(1f, trauma + cantidad);
    }

    private void limitarAlMapa() {

        if (!tieneLimites) {
            return;
        }

        float mitadAncho = vistaAnchoActual / 2f;
        float mitadAlto = vistaAltoActual / 2f;

        base.x = limiteAncho > vistaAnchoActual
            ? MathUtils.clamp(base.x, mitadAncho, limiteAncho - mitadAncho)
            : limiteAncho / 2f;

        base.y = limiteAlto > vistaAltoActual
            ? MathUtils.clamp(base.y, mitadAlto, limiteAlto - mitadAlto)
            : limiteAlto / 2f;
    }

    private float ajustar(float valor) {
        return Math.round(valor / tamanioPixel) * tamanioPixel;
    }

    private boolean esVectorValido(Vector2 v) {
        return !Float.isNaN(v.x) && !Float.isInfinite(v.x)
            && !Float.isNaN(v.y) && !Float.isInfinite(v.y);
    }

    // ------------------------------------------------ Mouse

    public Vector2 convertirPantallaAMundo(Vector2 salida) {
        int screenW = viewport.getScreenWidth();
        int screenH = viewport.getScreenHeight();

        if (screenW <= 0 || screenH <= 0
                || Gdx.graphics.getWidth() <= 0
                || Gdx.graphics.getHeight() <= 0) {
            if (esVectorValido(ultimoApuntadoValido)) {
                return salida.set(ultimoApuntadoValido);
            }
            return salida.set(camaraMundo.position.x, camaraMundo.position.y);
        }

        salida.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(salida);

        if (esVectorValido(salida)) {
            ultimoApuntadoValido.set(salida);
        } else if (esVectorValido(ultimoApuntadoValido)) {
            salida.set(ultimoApuntadoValido);
        } else {
            salida.set(camaraMundo.position.x, camaraMundo.position.y);
        }

        return salida;
    }

    // ------------------------------------------------ Accesos

    public OrthographicCamera getCamara() {
        return camaraMundo;
    }

    public OrthographicCamera getCamaraUI() {
        return camaraUI;
    }

    public Viewport getViewport() {
        return viewport;
    }
}