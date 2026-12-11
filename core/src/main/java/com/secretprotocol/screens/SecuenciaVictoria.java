package com.secretprotocol.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;

public class SecuenciaVictoria {

    private static final float RETRASO_VICTORIA = 4f;

    private static final float POS_VICTORIA_TITULO_Y = 357.0f;
    private static final float ALTO_VICTORIA_TITULO = 80.0f;
    private static final String TEXTO_VICTORIA_TITULO = "¡NUCLEO DESTRUIDO!";
    private static final String TEXTO_VICTORIA_JEFE = "¡JEFE DERROTADO!";
    private static final String FUENTE_VICTORIA_TITULO = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_VICTORIA_TITULO = 48;

    private static final float POS_TEXTO_EXTRA_1_Y = 315.0f;
    private static final float ALTO_TEXTO_EXTRA_1 = 45.0f;
    private static final String TEXTO_TEXTO_EXTRA_1 = "MISIÓN CUMPLIDA";
    private static final String FUENTE_TEXTO_EXTRA_1 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_TEXTO_EXTRA_1 = 26;

    private final Game game;
    private final Screen pantallaActual;
    private final Stage stageUI;
    private final Group grupoVictoria;
    private final Label lblVictoria;
    private final Label lblSubtitulo;

    private final BitmapFont fuenteTitulo;
    private final BitmapFont fuenteSubtitulo;

    private boolean victoriaIniciada = false;
    private float tiempoVictoria = 0f;

    public SecuenciaVictoria(
            Game game,
            Screen pantallaActual,
            Stage stageUI,
            BitmapFont fontRespaldo) {

        this.game = game;
        this.pantallaActual = pantallaActual;
        this.stageUI = stageUI;

        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();

        grupoVictoria = new Group();
        grupoVictoria.setSize(ancho, alto);
        grupoVictoria.getColor().a = 0f;
        grupoVictoria.setVisible(false);
        grupoVictoria.setTouchable(Touchable.disabled);

        fuenteTitulo = cargarFuente(FUENTE_VICTORIA_TITULO, TAMANO_VICTORIA_TITULO, fontRespaldo);
        fuenteSubtitulo = cargarFuente(FUENTE_TEXTO_EXTRA_1, TAMANO_TEXTO_EXTRA_1, fontRespaldo);

        String tituloInicial = ConfiguracionJuego.getIndiceMapaActual() > 0
            ? TEXTO_VICTORIA_JEFE
            : TEXTO_VICTORIA_TITULO;

        Label.LabelStyle estiloTitulo = new Label.LabelStyle(fuenteTitulo, Color.CYAN);
        lblVictoria = new Label(tituloInicial, estiloTitulo);
        lblVictoria.setAlignment(Align.center);
        lblVictoria.setBounds(0f, POS_VICTORIA_TITULO_Y, ancho, ALTO_VICTORIA_TITULO);

        Label.LabelStyle estiloSubtitulo = new Label.LabelStyle(fuenteSubtitulo, Color.WHITE);
        lblSubtitulo = new Label(TEXTO_TEXTO_EXTRA_1, estiloSubtitulo);
        lblSubtitulo.setAlignment(Align.center);
        lblSubtitulo.setBounds(0f, POS_TEXTO_EXTRA_1_Y, ancho, ALTO_TEXTO_EXTRA_1);

        grupoVictoria.addActor(lblVictoria);
        grupoVictoria.addActor(lblSubtitulo);
        stageUI.addActor(grupoVictoria);
    }

    private void sincronizarTamanoViewport() {
        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();
        grupoVictoria.setSize(ancho, alto);
        lblVictoria.setBounds(0f, POS_VICTORIA_TITULO_Y, ancho, ALTO_VICTORIA_TITULO);
        lblSubtitulo.setBounds(0f, POS_TEXTO_EXTRA_1_Y, ancho, ALTO_TEXTO_EXTRA_1);
    }

    private BitmapFont cargarFuente(String ruta, int tamano, BitmapFont respaldo) {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(ruta));
            FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = tamano;
            param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿ÁÉÍÓÚáéíóúÑñ";
            BitmapFont generada = generator.generateFont(param);
            generator.dispose();
            return generada;
        } catch (Exception e) {
            return respaldo;
        }
    }

    public boolean actualizar(float delta, boolean nucleoDestruido) {
        return actualizar(delta, nucleoDestruido, false);
    }

    public boolean actualizar(
            float delta,
            boolean nucleoDestruido,
            boolean jefeDerrotado) {

        if (victoriaIniciada) {
            return true;
        }
        if (!nucleoDestruido) {
            grupoVictoria.setVisible(false);
            grupoVictoria.setTouchable(Touchable.disabled);
            return false;
        }

        sincronizarTamanoViewport();

        lblVictoria.setText(
            jefeDerrotado ? TEXTO_VICTORIA_JEFE : TEXTO_VICTORIA_TITULO
        );

        grupoVictoria.setVisible(true);
        grupoVictoria.toFront();
        grupoVictoria.setTouchable(Touchable.disabled);

        tiempoVictoria += delta;
        float alpha = Interpolation.smooth.apply(MathUtils.clamp(tiempoVictoria / 0.5f, 0f, 1f));
        grupoVictoria.getColor().a = alpha;

        if (tiempoVictoria >= RETRASO_VICTORIA && !GestorTransiciones.obtener().estaEnTransicion()) {
            victoriaIniciada = true;
            GestorSonido.detenerTodos();

            if (ConfiguracionJuego.avanzarAlSiguienteMapa()) {
                GestorTransiciones.obtener().cambiarPantalla(
                    game,
                    pantallaActual,
                    new JuegoScreen(game)
                );
            } else {
                GestorRed.obtener().cerrar();
                ConfiguracionJuego.mapaSeleccionado = ConfiguracionJuego.MAPA_POR_DEFECTO;
                GestorTransiciones.obtener().cambiarPantalla(
                    game,
                    pantallaActual,
                    new PantallaCreditos(game)
                );
            }
        }
        return true;
    }

    public boolean estaActiva() {
        return victoriaIniciada || tiempoVictoria > 0f;
    }

    public void dispose() {
        if (fuenteTitulo != null) fuenteTitulo.dispose();
        if (fuenteSubtitulo != null) fuenteSubtitulo.dispose();
    }
}