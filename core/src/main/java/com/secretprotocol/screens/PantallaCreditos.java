package com.secretprotocol.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;
import com.secretprotocol.utilities.VisorMediaAnimado;

public class PantallaCreditos implements Screen {

    private static final float ANCHO_VIRTUAL = 1920f;
    private static final float ALTO_VIRTUAL = 1080f;

    // =========================================================
    // LOGO
    // =========================================================

    private static final float POS_LOGO_CREDITOS_X = 515.0f;
    private static final float POS_LOGO_CREDITOS_Y = 809.0f;
    private static final float ANCHO_LOGO_CREDITOS = 825.0f;
    private static final float ALTO_LOGO_CREDITOS = 175.0f;
    private static final String RUTA_LOGO = "Identity/SP_Logo.png";

    // =========================================================
    // LAYOUT CALIBRADO
    // =========================================================

    private static final float POS_BTN_VOLVER_X = 30.0f;
    private static final float POS_BTN_VOLVER_Y = 32.0f;
    private static final float ANCHO_BTN_VOLVER = 200.0f;
    private static final float ALTO_BTN_VOLVER = 50.0f;
    private static final String TEXTO_BTN_VOLVER = "VOLVER";
    private static final String FUENTE_BTN_VOLVER = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_BTN_VOLVER = 28;

    private static final float POS_TEXTO_EXTRA_3_X = 767.0f;
    private static final float POS_TEXTO_EXTRA_3_Y = 149.0f;
    private static final float ANCHO_TEXTO_EXTRA_3 = 371.0f;
    private static final float ALTO_TEXTO_EXTRA_3 = 64.0f;
    private static final String TEXTO_TEXTO_EXTRA_3 = "¡GRACIAS POR JUGAR!";
    private static final String FUENTE_TEXTO_EXTRA_3 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_3 = 28;

    private static final float POS_TEXTO_EXTRA_5_X = 844.0f;
    private static final float POS_TEXTO_EXTRA_5_Y = 626.0f;
    private static final float ANCHO_TEXTO_EXTRA_5 = 217.0f;
    private static final float ALTO_TEXTO_EXTRA_5 = 46.0f;
    private static final String TEXTO_TEXTO_EXTRA_5 = "Desarrollado por:";
    private static final String FUENTE_TEXTO_EXTRA_5 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_5 = 28;

    private static final float POS_TEXTO_EXTRA_6_X = 874.0f;
    private static final float POS_TEXTO_EXTRA_6_Y = 397.0f;
    private static final float ANCHO_TEXTO_EXTRA_6 = 158.0f;
    private static final float ALTO_TEXTO_EXTRA_6 = 46.0f;
    private static final String TEXTO_TEXTO_EXTRA_6 = "Axel Estevez";
    private static final String FUENTE_TEXTO_EXTRA_6 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_6 = 28;

    private static final float POS_TEXTO_EXTRA_7_X = 859.0f;
    private static final float POS_TEXTO_EXTRA_7_Y = 541.0f;
    private static final float ANCHO_TEXTO_EXTRA_7 = 184.0f;
    private static final float ALTO_TEXTO_EXTRA_7 = 45.0f;
    private static final String TEXTO_TEXTO_EXTRA_7 = "Alan Haro Rizo";
    private static final String FUENTE_TEXTO_EXTRA_7 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_7 = 28;

    private static final float POS_TEXTO_EXTRA_8_X = 875.0f;
    private static final float POS_TEXTO_EXTRA_8_Y = 356.0f;
    private static final float ANCHO_TEXTO_EXTRA_8 = 155.0f;
    private static final float ALTO_TEXTO_EXTRA_8 = 41.0f;
    private static final String TEXTO_TEXTO_EXTRA_8 = "Johan Flores";
    private static final String FUENTE_TEXTO_EXTRA_8 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_8 = 28;

    private static final float POS_TEXTO_EXTRA_9_X = 862.0f;
    private static final float POS_TEXTO_EXTRA_9_Y = 316.0f;
    private static final float ANCHO_TEXTO_EXTRA_9 = 180.0f;
    private static final float ALTO_TEXTO_EXTRA_9 = 41.0f;
    private static final String TEXTO_TEXTO_EXTRA_9 = "Nirvana Mercado";
    private static final String FUENTE_TEXTO_EXTRA_9 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_9 = 28;

    private static final float POS_TEXTO_EXTRA_10_X = 862.0f;
    private static final float POS_TEXTO_EXTRA_10_Y = 443.0f;
    private static final float ANCHO_TEXTO_EXTRA_10 = 183.0f;
    private static final float ALTO_TEXTO_EXTRA_10 = 46.0f;
    private static final String TEXTO_TEXTO_EXTRA_10 = "Armando Correa";
    private static final String FUENTE_TEXTO_EXTRA_10 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_10 = 28;

    private static final float POS_TEXTO_EXTRA_11_X = 880.0f;
    private static final float POS_TEXTO_EXTRA_11_Y = 492.0f;
    private static final float ANCHO_TEXTO_EXTRA_11 = 143.0f;
    private static final float ALTO_TEXTO_EXTRA_11 = 48.0f;
    private static final String TEXTO_TEXTO_EXTRA_11 = "Angel Muñoz";
    private static final String FUENTE_TEXTO_EXTRA_11 = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TEXTO_EXTRA_11 = 28;

    private static final float POS_TEXTO_EXTRA_12_X = 857.0f;
    private static final float POS_TEXTO_EXTRA_12_Y = 128.0f;
    private static final float ANCHO_TEXTO_EXTRA_12 = 180.0f;
    private static final float ALTO_TEXTO_EXTRA_12 = 49.0f;
    private static final String TEXTO_TEXTO_EXTRA_12 = "";

    private static final float POS_TEXTO_EXTRA_13_X = 554.0f;
    private static final float POS_TEXTO_EXTRA_13_Y = 68.0f;
    private static final float ANCHO_TEXTO_EXTRA_13 = 820.0f;
    private static final float ALTO_TEXTO_EXTRA_13 = 56.0f;
    private static final String TEXTO_TEXTO_EXTRA_13 = "";

    // =========================================================
    // RECURSOS Y REFERENCIAS
    // =========================================================

    private final Game game;
    private final Stage stage;
    private final Group rootUI;
    private final Array<BitmapFont> fuentesGeneradas = new Array<>();

    private TextButton btnVolver;
    private VisorMediaAnimado logoPrincipal;

    private Label lblGracias;
    private Label lblDesarrolladoPor;
    private Label lblAxel;
    private Label lblAlan;
    private Label lblJohan;
    private Label lblNirvana;
    private Label lblArmando;
    private Label lblAngel;
    private Label lblGanasDeMas;
    private Label lblProximoContenido;

    public PantallaCreditos(Game game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL));
        this.rootUI = new Group();
        this.rootUI.setSize(ANCHO_VIRTUAL, ALTO_VIRTUAL);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        GestorSonido.cargarRecursos();

        stage.addActor(rootUI);

        logoPrincipal = new VisorMediaAnimado(
            RUTA_LOGO,
            POS_LOGO_CREDITOS_X,
            POS_LOGO_CREDITOS_Y,
            ANCHO_LOGO_CREDITOS,
            ALTO_LOGO_CREDITOS
        );
        logoPrincipal.setName("LOGO_CREDITOS");

        btnVolver = crearBoton(
            TEXTO_BTN_VOLVER,
            FUENTE_BTN_VOLVER,
            TAMANO_FUENTE_BTN_VOLVER,
            POS_BTN_VOLVER_X,
            POS_BTN_VOLVER_Y,
            ANCHO_BTN_VOLVER,
            ALTO_BTN_VOLVER,
            true
        );
        btnVolver.setName("BTN_VOLVER");

        btnVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                volverAlMenu();
            }
        });

        lblGracias = crearEtiqueta(TEXTO_TEXTO_EXTRA_3, FUENTE_TEXTO_EXTRA_3, TAMANO_FUENTE_TEXTO_EXTRA_3, Color.CYAN, POS_TEXTO_EXTRA_3_X, POS_TEXTO_EXTRA_3_Y, ANCHO_TEXTO_EXTRA_3, ALTO_TEXTO_EXTRA_3);
        lblGracias.setName("TEXTO_EXTRA_3");
        lblDesarrolladoPor = crearEtiqueta(TEXTO_TEXTO_EXTRA_5, FUENTE_TEXTO_EXTRA_5, TAMANO_FUENTE_TEXTO_EXTRA_5, Color.LIGHT_GRAY, POS_TEXTO_EXTRA_5_X, POS_TEXTO_EXTRA_5_Y, ANCHO_TEXTO_EXTRA_5, ALTO_TEXTO_EXTRA_5);
        lblDesarrolladoPor.setName("TEXTO_EXTRA_5");
        lblAlan = crearEtiqueta(TEXTO_TEXTO_EXTRA_7, FUENTE_TEXTO_EXTRA_7, TAMANO_FUENTE_TEXTO_EXTRA_7, Color.WHITE, POS_TEXTO_EXTRA_7_X, POS_TEXTO_EXTRA_7_Y, ANCHO_TEXTO_EXTRA_7, ALTO_TEXTO_EXTRA_7);
        lblAlan.setName("TEXTO_EXTRA_7");
        lblAngel = crearEtiqueta(TEXTO_TEXTO_EXTRA_11, FUENTE_TEXTO_EXTRA_11, TAMANO_FUENTE_TEXTO_EXTRA_11, Color.WHITE, POS_TEXTO_EXTRA_11_X, POS_TEXTO_EXTRA_11_Y, ANCHO_TEXTO_EXTRA_11, ALTO_TEXTO_EXTRA_11);
        lblAngel.setName("TEXTO_EXTRA_11");
        lblArmando = crearEtiqueta(TEXTO_TEXTO_EXTRA_10, FUENTE_TEXTO_EXTRA_10, TAMANO_FUENTE_TEXTO_EXTRA_10, Color.WHITE, POS_TEXTO_EXTRA_10_X, POS_TEXTO_EXTRA_10_Y, ANCHO_TEXTO_EXTRA_10, ALTO_TEXTO_EXTRA_10);
        lblArmando.setName("TEXTO_EXTRA_10");
        lblAxel = crearEtiqueta(TEXTO_TEXTO_EXTRA_6, FUENTE_TEXTO_EXTRA_6, TAMANO_FUENTE_TEXTO_EXTRA_6, Color.WHITE, POS_TEXTO_EXTRA_6_X, POS_TEXTO_EXTRA_6_Y, ANCHO_TEXTO_EXTRA_6, ALTO_TEXTO_EXTRA_6);
        lblAxel.setName("TEXTO_EXTRA_6");
        lblJohan = crearEtiqueta(TEXTO_TEXTO_EXTRA_8, FUENTE_TEXTO_EXTRA_8, TAMANO_FUENTE_TEXTO_EXTRA_8, Color.WHITE, POS_TEXTO_EXTRA_8_X, POS_TEXTO_EXTRA_8_Y, ANCHO_TEXTO_EXTRA_8, ALTO_TEXTO_EXTRA_8);
        lblJohan.setName("TEXTO_EXTRA_8");
        lblNirvana = crearEtiqueta(TEXTO_TEXTO_EXTRA_9, FUENTE_TEXTO_EXTRA_9, TAMANO_FUENTE_TEXTO_EXTRA_9, Color.WHITE, POS_TEXTO_EXTRA_9_X, POS_TEXTO_EXTRA_9_Y, ANCHO_TEXTO_EXTRA_9, ALTO_TEXTO_EXTRA_9);
        lblNirvana.setName("TEXTO_EXTRA_9");
        lblGanasDeMas = crearEtiqueta(TEXTO_TEXTO_EXTRA_12, FUENTE_BTN_VOLVER, 28, Color.CYAN, POS_TEXTO_EXTRA_12_X, POS_TEXTO_EXTRA_12_Y, ANCHO_TEXTO_EXTRA_12, ALTO_TEXTO_EXTRA_12);
        lblGanasDeMas.setName("TEXTO_EXTRA_12");
        lblProximoContenido = crearEtiqueta(TEXTO_TEXTO_EXTRA_13, FUENTE_BTN_VOLVER, 28, Color.LIGHT_GRAY, POS_TEXTO_EXTRA_13_X, POS_TEXTO_EXTRA_13_Y, ANCHO_TEXTO_EXTRA_13, ALTO_TEXTO_EXTRA_13);
        lblProximoContenido.setName("TEXTO_EXTRA_13");

        rootUI.addActor(logoPrincipal);
        rootUI.addActor(btnVolver);
        rootUI.addActor(lblGracias);
        rootUI.addActor(lblDesarrolladoPor);
        rootUI.addActor(lblAlan);
        rootUI.addActor(lblAngel);
        rootUI.addActor(lblArmando);
        rootUI.addActor(lblAxel);
        rootUI.addActor(lblJohan);
        rootUI.addActor(lblNirvana);
        rootUI.addActor(lblGanasDeMas);
        rootUI.addActor(lblProximoContenido);

        reubicarSegunViewport();
    }

    private void reubicarSegunViewport() {
        float w = stage.getViewport().getWorldWidth();
        float h = stage.getViewport().getWorldHeight();
        rootUI.setPosition((w - ANCHO_VIRTUAL) * 0.5f, (h - ALTO_VIRTUAL) * 0.5f);
    }

    private void volverAlMenu() {
        if (GestorTransiciones.obtener().estaEnTransicion()) return;

        GestorTransiciones.obtener().cambiarPantalla(
            game,
            PantallaCreditos.this,
            new MenuPrincipalScreen(game)
        );
    }

    private TextButton crearBoton(String texto, String rutaFuente, int tamanoFuente, float x, float y, float ancho, float alto, boolean esVolver) {
        TextButtonStyle estilo = new TextButtonStyle();
        estilo.font = crearFuente(rutaFuente, tamanoFuente);
        estilo.fontColor = Color.WHITE;
        estilo.overFontColor = Color.CYAN;

        TextButton boton = new TextButton(texto, estilo);
        boton.setBounds(x, y, ancho, alto);
        GestorSonido.conectarSonidosBoton(boton, esVolver);
        return boton;
    }

    private Label crearEtiqueta(String texto, String rutaFuente, int tamanoFuente, Color color, float x, float y, float ancho, float alto) {
        LabelStyle estilo = new LabelStyle(crearFuente(rutaFuente, tamanoFuente), color);
        Label etiqueta = new Label(texto, estilo);
        etiqueta.setAlignment(Align.center);
        etiqueta.setBounds(x, y, ancho, alto);
        return etiqueta;
    }

    private BitmapFont crearFuente(String ruta, int tamano) {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(ruta));
            FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = tamano;
            param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿ÁÉÍÓÚáéíóúÑñ";
            BitmapFont font = generator.generateFont(param);
            generator.dispose();
            fuentesGeneradas.add(font);
            return font;
        } catch (Exception e) {
            BitmapFont fallback = new BitmapFont();
            fuentesGeneradas.add(fallback);
            return fallback;
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (!GestorTransiciones.obtener().estaEnTransicion()) {
                GestorSonido.reproducirMenuVolver();
                volverAlMenu();
            }
        }

        GestorMusica.obtener().actualizar(delta);

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.05f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();
        stage.act(Math.min(delta, 1f / 30f));
        stage.draw();

        EditorLayoutF5.obtener().actualizarYDibujarEnStage("PantallaCreditos", stage, delta);

        GestorTransiciones.obtener().actualizarYDibujar(delta);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        reubicarSegunViewport();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (logoPrincipal != null) {
            logoPrincipal.liberarRecursos();
        }
        if (stage != null) {
            stage.dispose();
        }
        for (BitmapFont f : fuentesGeneradas) {
            f.dispose();
        }
        fuentesGeneradas.clear();
    }
}