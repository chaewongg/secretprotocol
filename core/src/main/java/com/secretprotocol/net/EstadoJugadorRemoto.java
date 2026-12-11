package com.secretprotocol.net;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class EstadoJugadorRemoto {

    public int idJugador = 0;
    public volatile boolean conectado = false;
    public volatile boolean inicializado = false;
    public volatile boolean listo = false;
    public volatile boolean listoEnLobby = false;
    public volatile String nickname = "Piloto";
    public volatile String nave = "KAIRAX";

    public final Vector2 posicionActual = new Vector2();
    public final Vector2 posicionObjetivo = new Vector2();

    public volatile float angulo = 0f;
    public volatile float anguloObjetivo = 0f;

    public volatile boolean moviendo = false;
    public volatile float vidaActual = 100f;
    public volatile float vidaMaxima = 100f;
    public volatile boolean caido = false;

    public volatile float desplazamientoY = 0f;
    public volatile float desplazamientoYObjetivo = 0f;
    public volatile float escala = 1f;
    public volatile float escalaObjetivo = 1f;
    public volatile float alpha = 1f;
    public volatile float alphaObjetivo = 1f;
    public volatile boolean visible = true;

    public volatile int modoShaderAegis = 0;
    public volatile float intensidadShaderAegis = 0f;
    public volatile boolean matrizAegisActiva = false;

    public volatile float tiempoDistorsionKairax = 0f;
    public volatile boolean preparandoRebobinadoKairax = false;
    public volatile boolean ocultoAEnemigos = false;
    public volatile boolean seraphSeneloActivo = false;
    public volatile float seraphSeneloX = 0f;
    public volatile float seraphSeneloY = 0f;

    public EstadoJugadorRemoto() {}

    public EstadoJugadorRemoto(int idJugador) {
        this.idJugador = idJugador;
    }

    public void actualizarRed(
            float x,
            float y,
            float angulo,
            boolean moviendo,
            float vidaActual,
            float vidaMaxima,
            String nave,
            float despY,
            float escala,
            float alpha,
            boolean visible,
            int modoShaderAegis,
            float intensidadShaderAegis,
            boolean matrizAegisActiva,
            float tiempoDistorsionKairax,
            boolean preparandoRebobinadoKairax,
            boolean ocultoAEnemigos,
            boolean seraphSeneloActivo,
            float seraphSeneloX,
            float seraphSeneloY) {

        this.posicionObjetivo.set(x, y);
        this.anguloObjetivo = angulo;
        this.moviendo = moviendo;
        this.vidaActual = vidaActual;
        this.vidaMaxima = vidaMaxima;
        if (nave != null && !nave.isEmpty()) {
            this.nave = nave;
        }

        this.desplazamientoYObjetivo = despY;
        this.escalaObjetivo = escala;
        this.alphaObjetivo = alpha;
        this.visible = visible;

        this.modoShaderAegis = modoShaderAegis;
        this.intensidadShaderAegis = intensidadShaderAegis;
        this.matrizAegisActiva = matrizAegisActiva;
        this.tiempoDistorsionKairax = tiempoDistorsionKairax;
        this.preparandoRebobinadoKairax = preparandoRebobinadoKairax;
        this.ocultoAEnemigos = ocultoAEnemigos;
        this.seraphSeneloActivo = seraphSeneloActivo;
        this.seraphSeneloX = seraphSeneloX;
        this.seraphSeneloY = seraphSeneloY;

        if (!inicializado) {
            this.posicionActual.set(x, y);
            this.angulo = angulo;
            this.desplazamientoY = despY;
            this.escala = escala;
            this.alpha = alpha;
            this.inicializado = true;
        }
    }

    public void interpolar(float delta) {
        if (!conectado || !inicializado) return;

        float factor = Math.min(1f, delta * 18f);
        posicionActual.lerp(posicionObjetivo, factor);
        angulo = MathUtils.lerpAngleDeg(angulo, anguloObjetivo, factor);
        desplazamientoY = MathUtils.lerp(desplazamientoY, desplazamientoYObjetivo, factor);
        escala = MathUtils.lerp(escala, escalaObjetivo, factor);
        alpha = MathUtils.lerp(alpha, alphaObjetivo, factor);

        if (tiempoDistorsionKairax > 0f) {
            tiempoDistorsionKairax = Math.max(0f, tiempoDistorsionKairax - delta);
        }
    }

    public void reiniciar() {
        conectado = false;
        inicializado = false;
        listo = false;
        listoEnLobby = false;
        moviendo = false;
        caido = false;
        vidaActual = 100f;
        vidaMaxima = 100f;
        desplazamientoY = 0f;
        desplazamientoYObjetivo = 0f;
        escala = 1f;
        escalaObjetivo = 1f;
        alpha = 1f;
        alphaObjetivo = 1f;
        visible = true;
        modoShaderAegis = 0;
        intensidadShaderAegis = 0f;
        matrizAegisActiva = false;
        tiempoDistorsionKairax = 0f;
        preparandoRebobinadoKairax = false;
        ocultoAEnemigos = false;
        seraphSeneloActivo = false;
        seraphSeneloX = 0f;
        seraphSeneloY = 0f;
        posicionActual.setZero();
        posicionObjetivo.setZero();
    }
}