package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;

public class CapturadorEscena {

    public static final int ALTO_INTERNO = 360;

    private static final float COLOR_FONDO_R = 0.05f;
    private static final float COLOR_FONDO_G = 0.05f;
    private static final float COLOR_FONDO_B = 0.1f;
    private static final float COLOR_FONDO_A = 1f;

    private FrameBuffer frameBuffer;
    private TextureRegion texturaCapturada;

    private int anchoBuffer;
    private int altoBuffer;

    private int anchoPantalla;
    private int altoPantalla;

    private boolean capturando;

    public CapturadorEscena() {
        recrear();
    }

    public void comenzarCaptura() {

        if (frameBuffer == null) {
            throw new IllegalStateException(
                "El FrameBuffer no esta disponible."
            );
        }

        if (capturando) {
            throw new IllegalStateException(
                "Ya existe una captura en curso."
            );
        }

        frameBuffer.begin();
        capturando = true;

        Gdx.gl.glViewport(
            0, 0,
            anchoBuffer,
            altoBuffer
        );

        Gdx.gl.glClearColor(
            COLOR_FONDO_R,
            COLOR_FONDO_G,
            COLOR_FONDO_B,
            COLOR_FONDO_A
        );

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    public void finalizarCaptura() {

        if (!capturando) {
            throw new IllegalStateException(
                "No existe una captura en curso."
            );
        }

        frameBuffer.end();
        capturando = false;

        restaurarViewportPrincipal();
    }

    public TextureRegion obtenerTexturaCapturada() {

        if (texturaCapturada == null) {
            throw new IllegalStateException(
                "La textura capturada no esta disponible."
            );
        }

        if (capturando) {
            throw new IllegalStateException(
                "No se puede obtener la textura durante la captura."
            );
        }

        return texturaCapturada;
    }

    public void redimensionar() {

        int nuevoAncho = Gdx.graphics.getBackBufferWidth();
        int nuevoAlto = Gdx.graphics.getBackBufferHeight();

        if (nuevoAncho <= 0 || nuevoAlto <= 0) {
            return;
        }

        if (nuevoAncho == anchoPantalla
            && nuevoAlto == altoPantalla) {
            return;
        }

        recrear();
    }

    /**
     * Reconstruye completamente el FrameBuffer.
     * Se utiliza también al recuperar el foco de la aplicación.
     */
    public void recrear() {

        if (capturando) {
            throw new IllegalStateException(
                "No se puede recrear el FrameBuffer durante una captura."
            );
        }

        int nuevoAnchoPantalla =
            Gdx.graphics.getBackBufferWidth();

        int nuevoAltoPantalla =
            Gdx.graphics.getBackBufferHeight();

        if (nuevoAnchoPantalla <= 0
            || nuevoAltoPantalla <= 0) {
            return;
        }

        liberarFrameBuffer();

        anchoPantalla = nuevoAnchoPantalla;
        altoPantalla = nuevoAltoPantalla;

        float aspecto =
            (float) anchoPantalla / (float) altoPantalla;

        anchoBuffer = Math.max(
            1,
            Math.round(ALTO_INTERNO * aspecto)
        );

        altoBuffer = ALTO_INTERNO;

        frameBuffer = new FrameBuffer(
            Pixmap.Format.RGBA8888,
            anchoBuffer,
            altoBuffer,
            false
        );

        Texture textura =
            frameBuffer.getColorBufferTexture();

        textura.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        textura.setWrap(
            Texture.TextureWrap.ClampToEdge,
            Texture.TextureWrap.ClampToEdge
        );

        texturaCapturada = new TextureRegion(textura);
        texturaCapturada.flip(false, true);

        restaurarViewportPrincipal();
    }

    private void restaurarViewportPrincipal() {

        int ancho = Gdx.graphics.getBackBufferWidth();
        int alto = Gdx.graphics.getBackBufferHeight();

        if (ancho <= 0 || alto <= 0) {
            return;
        }

        Gdx.gl.glViewport(0, 0, ancho, alto);
    }

    private void liberarFrameBuffer() {

        if (frameBuffer != null) {
            frameBuffer.dispose();
            frameBuffer = null;
        }

        texturaCapturada = null;
    }

    public boolean estaCapturando() {
        return capturando;
    }

    public int obtenerAnchoBuffer() {
        return anchoBuffer;
    }

    public int obtenerAltoBuffer() {
        return altoBuffer;
    }

    public void dispose() {

        if (capturando && frameBuffer != null) {
            frameBuffer.end();
            capturando = false;
        }

        liberarFrameBuffer();
    }
}
