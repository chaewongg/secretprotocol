package com.secretprotocol;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.secretprotocol.screens.MenuPrincipalScreen;

public class Main extends Game {

    public static boolean mostrarCursorPropio = true;

    private SpriteBatch batchCursor;
    private Texture texturaCursor;
    private Cursor cursorInvisible;
    private boolean esEscritorio;

    @Override
    public void create() {
        esEscritorio = Gdx.app.getType() == ApplicationType.Desktop;

        if (esEscritorio) {
            crearCursorPropio();
            ocultarCursorDelSistema();
        }

        this.setScreen(new MenuPrincipalScreen(this));
    }

    private void crearCursorPropio() {
        Pixmap pm = new Pixmap(32, 32, Pixmap.Format.RGBA8888);

        // Borde negro
        pm.setColor(0f, 0f, 0f, 1f);
        pm.fillTriangle(0, 0, 0, 22, 14, 15);

        // Relleno blanco
        pm.setColor(1f, 1f, 1f, 1f);
        pm.fillTriangle(2, 5, 2, 17, 10, 13);

        texturaCursor = new Texture(pm);
        texturaCursor.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();

        batchCursor = new SpriteBatch();
    }

    private void ocultarCursorDelSistema() {
        Pixmap vacio = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        vacio.setColor(0f, 0f, 0f, 0f);
        vacio.fill();

        cursorInvisible = Gdx.graphics.newCursor(vacio, 0, 0);
        Gdx.graphics.setCursor(cursorInvisible);
        vacio.dispose();
    }

    @Override
    public void render() {
        super.render();

        if (!esEscritorio) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            alternarPantallaCompleta();
        }

        dibujarCursorPropio();
    }

    private void dibujarCursorPropio() {
        if (!mostrarCursorPropio || batchCursor == null || texturaCursor == null) return;

        Gdx.gl.glViewport(
            0, 0,
            Gdx.graphics.getBackBufferWidth(),
            Gdx.graphics.getBackBufferHeight()
        );
        Gdx.gl.glEnable(GL20.GL_BLEND);

        float x = Gdx.input.getX();
        float y = Gdx.graphics.getHeight() - Gdx.input.getY();

        batchCursor.getProjectionMatrix().setToOrtho2D(
            0f, 0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        batchCursor.begin();
        batchCursor.draw(texturaCursor, x, y - texturaCursor.getHeight());
        batchCursor.end();
    }

    private void alternarPantallaCompleta() {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(1280, 720);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }

        if (cursorInvisible != null) {
            Gdx.graphics.setCursor(cursorInvisible);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        if (batchCursor != null) batchCursor.dispose();
        if (texturaCursor != null) texturaCursor.dispose();
        if (cursorInvisible != null) cursorInvisible.dispose();
    }
}