package com.secretprotocol.screens;

import com.badlogic.gdx.Application;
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
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;

public class AjustesScreen implements Screen {

    private static final float ANCHO_VIRTUAL = 1280f;
    private static final float ALTO_VIRTUAL = 720f;

    // --- TITULO_AJUSTES ---
    private static final float POS_TITULO_AJUSTES_X = 63.0f;
    private static final float POS_TITULO_AJUSTES_Y = 583.0f;
    private static final float ANCHO_TITULO_AJUSTES = 345.0f;
    private static final float ALTO_TITULO_AJUSTES = 67.0f;
    private static final String TEXTO_TITULO_AJUSTES = "AJUSTES";
    private static final String FUENTE_TITULO_AJUSTES = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TITULO_AJUSTES = 60;

    // --- BTN_VOLUMEN ---
    private static final float POS_BTN_VOLUMEN_X = 105.0f;
    private static final float POS_BTN_VOLUMEN_Y = 455.0f;
    private static final float ANCHO_BTN_VOLUMEN = 339.0f;
    private static final float ALTO_BTN_VOLUMEN = 50.0f;
    private static final String FUENTE_BTN_VOLUMEN = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_BTN_VOLUMEN = 28;

    // --- BTN_VSYNC ---
    private static final float POS_BTN_VSYNC_X = 105.0f;
    private static final float POS_BTN_VSYNC_Y = 402.0f;
    private static final float ANCHO_BTN_VSYNC = 252.0f;
    private static final float ALTO_BTN_VSYNC = 52.0f;
    private static final String FUENTE_BTN_VSYNC = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_BTN_VSYNC = 28;

    // --- BTN_PANTALLA ---
    private static final float POS_BTN_PANTALLA_X = 106.0f;
    private static final float POS_BTN_PANTALLA_Y = 352.0f;
    private static final float ANCHO_BTN_PANTALLA = 219.0f;
    private static final float ALTO_BTN_PANTALLA = 49.0f;
    private static final String FUENTE_BTN_PANTALLA = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_BTN_PANTALLA = 28;

    // --- BTN_VOLVER ---
    private static final float POS_BTN_VOLVER_X = 30.0f;
    private static final float POS_BTN_VOLVER_Y = 32.0f;
    private static final float ANCHO_BTN_VOLVER = 200.0f;
    private static final float ALTO_BTN_VOLVER = 50.0f;
    private static final String TEXTO_BTN_VOLVER = "VOLVER";
    private static final String FUENTE_BTN_VOLVER = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_BTN_VOLVER = 28;

    private final Game game;
    private final Stage stage;
    private final Group rootUI;
    private final Array<BitmapFont> fuentesGeneradas = new Array<>();

    private Label lblTituloAjustes;
    private TextButton btnVolumen;
    private TextButton btnVsync;
    private TextButton btnPantalla;
    private TextButton btnVolver;

    public AjustesScreen(Game game) {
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

        Label.LabelStyle estiloTitulo = new Label.LabelStyle(
            crearFuente(FUENTE_TITULO_AJUSTES, TAMANO_FUENTE_TITULO_AJUSTES),
            Color.WHITE
        );

        lblTituloAjustes = new Label(TEXTO_TITULO_AJUSTES, estiloTitulo);
        lblTituloAjustes.setName("TITULO_AJUSTES");
        lblTituloAjustes.setAlignment(Align.left);
        lblTituloAjustes.setBounds(
            POS_TITULO_AJUSTES_X,
            POS_TITULO_AJUSTES_Y,
            ANCHO_TITULO_AJUSTES,
            ALTO_TITULO_AJUSTES
        );

        String volTexto = "VOLUMEN MUSICA: " + (int) (ConfiguracionJuego.volumenMusica * 100) + "%";
        String vsyncTexto = "VSYNC: " + (ConfiguracionJuego.vsync ? "ACTIVADO" : "DESACTIVADO");
        String pantallaTexto = "MODO: " + (ConfiguracionJuego.pantallaCompleta ? "PANTALLA COMPLETA" : "VENTANA");

        btnVolumen = crearBoton(
            volTexto,
            FUENTE_BTN_VOLUMEN,
            TAMANO_FUENTE_BTN_VOLUMEN,
            POS_BTN_VOLUMEN_X,
            POS_BTN_VOLUMEN_Y,
            ANCHO_BTN_VOLUMEN,
            ALTO_BTN_VOLUMEN,
            Align.left,
            false
        );
        btnVolumen.setName("BTN_VOLUMEN");

        btnVsync = crearBoton(
            vsyncTexto,
            FUENTE_BTN_VSYNC,
            TAMANO_FUENTE_BTN_VSYNC,
            POS_BTN_VSYNC_X,
            POS_BTN_VSYNC_Y,
            ANCHO_BTN_VSYNC,
            ALTO_BTN_VSYNC,
            Align.left,
            false
        );
        btnVsync.setName("BTN_VSYNC");

        btnPantalla = crearBoton(
            pantallaTexto,
            FUENTE_BTN_PANTALLA,
            TAMANO_FUENTE_BTN_PANTALLA,
            POS_BTN_PANTALLA_X,
            POS_BTN_PANTALLA_Y,
            ANCHO_BTN_PANTALLA,
            ALTO_BTN_PANTALLA,
            Align.left,
            false
        );
        btnPantalla.setName("BTN_PANTALLA");

        btnVolver = crearBoton(
            TEXTO_BTN_VOLVER,
            FUENTE_BTN_VOLVER,
            TAMANO_FUENTE_BTN_VOLVER,
            POS_BTN_VOLVER_X,
            POS_BTN_VOLVER_Y,
            ANCHO_BTN_VOLVER,
            ALTO_BTN_VOLVER,
            Align.center,
            true
        );
        btnVolver.setName("BTN_VOLVER");

        boolean esDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;
        btnPantalla.setVisible(esDesktop);

        rootUI.addActor(lblTituloAjustes);
        rootUI.addActor(btnVolumen);
        rootUI.addActor(btnVsync);
        if (esDesktop) {
            rootUI.addActor(btnPantalla);
        }
        rootUI.addActor(btnVolver);

        btnVolumen.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (ConfiguracionJuego.volumenMusica >= 1.0f) {
                    ConfiguracionJuego.volumenMusica = 0.5f;
                } else if (ConfiguracionJuego.volumenMusica > 0f) {
                    ConfiguracionJuego.volumenMusica = 0.0f;
                } else {
                    ConfiguracionJuego.volumenMusica = 1.0f;
                }

                GestorMusica.obtener().actualizarVolumen();
                actualizarTextosBotones();
            }
        });

        btnVsync.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ConfiguracionJuego.vsync = !ConfiguracionJuego.vsync;
                ConfiguracionJuego.aplicar();
                actualizarTextosBotones();
            }
        });

        btnPantalla.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ConfiguracionJuego.pantallaCompleta = !ConfiguracionJuego.pantallaCompleta;
                ConfiguracionJuego.aplicar();
                actualizarTextosBotones();
            }
        });

        btnVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                volverAlMenu();
            }
        });

        reubicarSegunViewport();
    }

    private TextButton crearBoton(
        String texto,
        String rutaFuente,
        int tamanoFuente,
        float x,
        float y,
        float ancho,
        float alto,
        int alineacion,
        boolean esVolver
    ) {
        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle();
        estilo.font = crearFuente(rutaFuente, tamanoFuente);
        estilo.fontColor = Color.WHITE;
        estilo.overFontColor = Color.CYAN;

        TextButton btn = new TextButton(texto, estilo);
        btn.getLabel().setAlignment(alineacion);
        btn.setBounds(x, y, ancho, alto);
        GestorSonido.conectarSonidosBoton(btn, esVolver);
        return btn;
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

    private void reubicarSegunViewport() {
        float w = stage.getViewport().getWorldWidth();
        float h = stage.getViewport().getWorldHeight();
        rootUI.setPosition((w - ANCHO_VIRTUAL) * 0.5f, (h - ALTO_VIRTUAL) * 0.5f);
    }

    private void volverAlMenu() {
        if (GestorTransiciones.obtener().estaEnTransicion()) {
            return;
        }

        GestorTransiciones.obtener().cambiarPantalla(
            game,
            AjustesScreen.this,
            new MenuPrincipalScreen(game)
        );
    }

    private void actualizarTextosBotones() {
        btnVolumen.setText("VOLUMEN MUSICA: " + (int) (ConfiguracionJuego.volumenMusica * 100) + "%");
        btnVsync.setText("VSYNC: " + (ConfiguracionJuego.vsync ? "ACTIVADO" : "DESACTIVADO"));
        btnPantalla.setText("MODO: " + (ConfiguracionJuego.pantallaCompleta ? "PANTALLA COMPLETA" : "VENTANA"));
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
                && !GestorTransiciones.obtener().estaEnTransicion()) {
            GestorSonido.reproducirMenuVolver();
            volverAlMenu();
        }

        GestorMusica.obtener().actualizar(delta);

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f));
        stage.draw();

        EditorLayoutF5.obtener().actualizarYDibujarEnStage("AjustesScreen", stage, delta);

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
        stage.dispose();
        for (BitmapFont f : fuentesGeneradas) {
            f.dispose();
        }
        fuentesGeneradas.clear();
    }
}
