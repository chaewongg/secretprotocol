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
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;
import com.secretprotocol.utilities.VisorMediaAnimado;

public class SeleccionNaveScreen implements Screen {

    private static final float ANCHO_VIRTUAL = 1920f;
    private static final float ALTO_VIRTUAL = 1080f;

    // --- TITULO ---
    private static final float POS_TITULO_X = 80.0f;
    private static final float POS_TITULO_Y = 917.0f;
    private static final float ANCHO_TITULO = 650.0f;
    private static final float ALTO_TITULO = 90.0f;
    private static final String TEXTO_TITULO = "ELIGE TU NAVE";
    private static final String FUENTE_TITULO = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_TITULO = 60;

    // --- KAIRAX ---
    private static final float POS_KAIRAX_X = 82.0f;
    private static final float POS_KAIRAX_Y = 756.0f;
    private static final float ANCHO_KAIRAX = 217.0f;
    private static final float ALTO_KAIRAX = 50.0f;
    private static final String TEXTO_KAIRAX = "KAIRAX";
    private static final String FUENTE_KAIRAX = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_KAIRAX = 60;

    private static final float POS_KAIRAX_Q_X = 82.0f;
    private static final float POS_KAIRAX_Q_Y = 696.0f;
    private static final float ANCHO_KAIRAX_Q = 480.0f;
    private static final float ALTO_KAIRAX_Q = 43.0f;
    private static final String TEXTO_KAIRAX_Q = "Q: Distorsión temporal";
    private static final String FUENTE_KAIRAX_Q = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_KAIRAX_Q = 30;

    private static final float POS_KAIRAX_SHIFT_X = 82.0f;
    private static final float POS_KAIRAX_SHIFT_Y = 656.0f;
    private static final float ANCHO_KAIRAX_SHIFT = 279.0f;
    private static final float ALTO_KAIRAX_SHIFT = 38.0f;
    private static final String TEXTO_KAIRAX_SHIFT = "Shift: Destello";
    private static final String FUENTE_KAIRAX_SHIFT = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_KAIRAX_SHIFT = 30;

    private static final float POS_KAIRAX_E_X = 83.0f;
    private static final float POS_KAIRAX_E_Y = 616.0f;
    private static final float ANCHO_KAIRAX_E = 260.0f;
    private static final float ALTO_KAIRAX_E = 40.0f;
    private static final String TEXTO_KAIRAX_E = "E: Rebobinado";
    private static final String FUENTE_KAIRAX_E = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_KAIRAX_E = 30;

    // --- AEGIS-09 ---
    private static final float POS_AEGIS_X = 83.0f;
    private static final float POS_AEGIS_Y = 537.0f;
    private static final float ANCHO_AEGIS = 290.0f;
    private static final float ALTO_AEGIS = 46.0f;
    private static final String TEXTO_AEGIS = "AEGIS-09";
    private static final String FUENTE_AEGIS = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_AEGIS = 60;

    private static final float POS_AEGIS_Q_X = 83.0f;
    private static final float POS_AEGIS_Q_Y = 478.0f;
    private static final float ANCHO_AEGIS_Q = 260.0f;
    private static final float ALTO_AEGIS_Q = 40.0f;
    private static final String TEXTO_AEGIS_Q = "Q: Impacto de Asedio";
    private static final String FUENTE_AEGIS_Q = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_AEGIS_Q = 30;

    private static final float POS_AEGIS_SHIFT_X = 83.0f;
    private static final float POS_AEGIS_SHIFT_Y = 437.0f;
    private static final float ANCHO_AEGIS_SHIFT = 260.0f;
    private static final float ALTO_AEGIS_SHIFT = 40.0f;
    private static final String TEXTO_AEGIS_SHIFT = "Shift: Sobrecarga";
    private static final String FUENTE_AEGIS_SHIFT = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_AEGIS_SHIFT = 30;

    private static final float POS_AEGIS_E_X = 83.0f;
    private static final float POS_AEGIS_E_Y = 397.0f;
    private static final float ANCHO_AEGIS_E = 260.0f;
    private static final float ALTO_AEGIS_E = 40.0f;
    private static final String TEXTO_AEGIS_E = "E: Matriz de Defensa";
    private static final String FUENTE_AEGIS_E = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_AEGIS_E = 30;

    // --- SERAPH-M12 ---
    private static final float POS_SERAPH_X = 83.0f;
    private static final float POS_SERAPH_Y = 328.0f;
    private static final float ANCHO_SERAPH = 361.0f;
    private static final float ALTO_SERAPH = 49.0f;
    private static final String TEXTO_SERAPH = "SERAPHM-12";
    private static final String FUENTE_SERAPH = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_SERAPH = 60;

    private static final float POS_SERAPH_Q_X = 83.0f;
    private static final float POS_SERAPH_Q_Y = 273.0f;
    private static final float ANCHO_SERAPH_Q = 340.0f;
    private static final float ALTO_SERAPH_Q = 40.0f;
    private static final String TEXTO_SERAPH_Q = "Q: Armageddon";
    private static final String FUENTE_SERAPH_Q = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_SERAPH_Q = 30;

    private static final float POS_SERAPH_SHIFT_X = 83.0f;
    private static final float POS_SERAPH_SHIFT_Y = 232.0f;
    private static final float ANCHO_SERAPH_SHIFT = 340.0f;
    private static final float ALTO_SERAPH_SHIFT = 40.0f;
    private static final String TEXTO_SERAPH_SHIFT = "Shift: Proyección pirómana";
    private static final String FUENTE_SERAPH_SHIFT = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_SERAPH_SHIFT = 30;

    private static final float POS_SERAPH_E_X = 83.0f;
    private static final float POS_SERAPH_E_Y = 191.0f;
    private static final float ANCHO_SERAPH_E = 340.0f;
    private static final float ALTO_SERAPH_E = 40.0f;
    private static final String TEXTO_SERAPH_E = "E: Rafaga letal";
    private static final String FUENTE_SERAPH_E = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_SERAPH_E = 30;

    // --- NAVEGACION ---
    private static final float POS_INICIAR_X = 1408.0f;
    private static final float POS_INICIAR_Y = 50.0f;
    private static final float ANCHO_INICIAR = 456.0f;
    private static final float ALTO_INICIAR = 179.0f;
    private static final String TEXTO_INICIAR = "DESPLEGAR";
    private static final String FUENTE_INICIAR = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_INICIAR = 74;

    private static final float POS_VOLVER_X = 72.0f;
    private static final float POS_VOLVER_Y = 49.0f;
    private static final float ANCHO_VOLVER = 200.0f;
    private static final float ALTO_VOLVER = 50.0f;
    private static final String TEXTO_VOLVER = "VOLVER";
    private static final String FUENTE_VOLVER = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_VOLVER = 60;

    // --- VISOR DE DEMOSTRACION ---
    private static final float POS_VISOR_DEMO_X = 1262.0f;
    private static final float POS_VISOR_DEMO_Y = 414.0f;
    private static final float ANCHO_VISOR_DEMO = 478.0f;
    private static final float ALTO_VISOR_DEMO = 478.0f;

    private static final String RUTA_DEMO_KAIRAX_Q = "textures/Kairax/Kairax4.gif";
    private static final String RUTA_DEMO_KAIRAX_SHIFT = "textures/Kairax/Kairax4.gif";
    private static final String RUTA_DEMO_KAIRAX_E = "textures/Kairax/Kairax4.gif";

    private static final String RUTA_DEMO_AEGIS_Q = "textures/Aegis09/Aegis09.gif";
    private static final String RUTA_DEMO_AEGIS_SHIFT = "textures/Aegis09/Aegis09.gif";
    private static final String RUTA_DEMO_AEGIS_E = "textures/Aegis09/Aegis09.gif";

    private static final String RUTA_DEMO_SERAPH_Q = "textures/Seraphm12/Seraphm12.gif";
    private static final String RUTA_DEMO_SERAPH_SHIFT = "textures/Seraphm12/Seraphm12.gif";
    private static final String RUTA_DEMO_SERAPH_E = "textures/Seraphm12/Seraphm12.gif";

    private final Game game;
    private final Stage stage;
    private final Group rootUI;
    private final Array<BitmapFont> fuentesGeneradas = new Array<>();

    private Label lblTitulo;

    private TextButton btnKairax;
    private TextButton btnAegis;
    private TextButton btnSeraph;
    private TextButton btnIniciarMision;
    private TextButton btnVolver;

    private Label lblKairaxQ;
    private Label lblKairaxShift;
    private Label lblKairaxE;

    private Label lblAegisQ;
    private Label lblAegisShift;
    private Label lblAegisE;

    private Label lblSeraphQ;
    private Label lblSeraphShift;
    private Label lblSeraphE;

    private VisorMediaAnimado visorDemoHabilidad;

    public SeleccionNaveScreen(Game game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL));
        this.rootUI = new Group();
        this.rootUI.setSize(ANCHO_VIRTUAL, ALTO_VIRTUAL);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        GestorSonido.cargarRecursos();

        GestorMusica.obtener().reproducirMusicaMapa("music/ship_sel.ogg");

        stage.addActor(rootUI);

        lblTitulo = crearEtiqueta(
            TEXTO_TITULO,
            FUENTE_TITULO,
            TAMANO_FUENTE_TITULO,
            Color.WHITE,
            POS_TITULO_X,
            POS_TITULO_Y,
            ANCHO_TITULO,
            ALTO_TITULO,
            Align.left
        );
        lblTitulo.setName("TITULO");

        // Kairax
        btnKairax = crearBoton(
            TEXTO_KAIRAX,
            FUENTE_KAIRAX,
            TAMANO_FUENTE_KAIRAX,
            POS_KAIRAX_X,
            POS_KAIRAX_Y,
            ANCHO_KAIRAX,
            ALTO_KAIRAX,
            Align.left,
            false
        );
        btnKairax.setName("KAIRAX");

        lblKairaxQ = crearEtiqueta(
            TEXTO_KAIRAX_Q,
            FUENTE_KAIRAX_Q,
            TAMANO_FUENTE_KAIRAX_Q,
            Color.LIGHT_GRAY,
            POS_KAIRAX_Q_X,
            POS_KAIRAX_Q_Y,
            ANCHO_KAIRAX_Q,
            ALTO_KAIRAX_Q,
            Align.left
        );
        lblKairaxQ.setName("KAIRAX_Q");

        lblKairaxShift = crearEtiqueta(
            TEXTO_KAIRAX_SHIFT,
            FUENTE_KAIRAX_SHIFT,
            TAMANO_FUENTE_KAIRAX_SHIFT,
            Color.LIGHT_GRAY,
            POS_KAIRAX_SHIFT_X,
            POS_KAIRAX_SHIFT_Y,
            ANCHO_KAIRAX_SHIFT,
            ALTO_KAIRAX_SHIFT,
            Align.left
        );
        lblKairaxShift.setName("KAIRAX_SHIFT");

        lblKairaxE = crearEtiqueta(
            TEXTO_KAIRAX_E,
            FUENTE_KAIRAX_E,
            TAMANO_FUENTE_KAIRAX_E,
            Color.LIGHT_GRAY,
            POS_KAIRAX_E_X,
            POS_KAIRAX_E_Y,
            ANCHO_KAIRAX_E,
            ALTO_KAIRAX_E,
            Align.left
        );
        lblKairaxE.setName("KAIRAX_E");

        // Aegis-09
        btnAegis = crearBoton(
            TEXTO_AEGIS,
            FUENTE_AEGIS,
            TAMANO_FUENTE_AEGIS,
            POS_AEGIS_X,
            POS_AEGIS_Y,
            ANCHO_AEGIS,
            ALTO_AEGIS,
            Align.left,
            false
        );
        btnAegis.setName("AEGIS");

        lblAegisQ = crearEtiqueta(
            TEXTO_AEGIS_Q,
            FUENTE_AEGIS_Q,
            TAMANO_FUENTE_AEGIS_Q,
            Color.LIGHT_GRAY,
            POS_AEGIS_Q_X,
            POS_AEGIS_Q_Y,
            ANCHO_AEGIS_Q,
            ALTO_AEGIS_Q,
            Align.left
        );
        lblAegisQ.setName("AEGIS_Q");

        lblAegisShift = crearEtiqueta(
            TEXTO_AEGIS_SHIFT,
            FUENTE_AEGIS_SHIFT,
            TAMANO_FUENTE_AEGIS_SHIFT,
            Color.LIGHT_GRAY,
            POS_AEGIS_SHIFT_X,
            POS_AEGIS_SHIFT_Y,
            ANCHO_AEGIS_SHIFT,
            ALTO_AEGIS_SHIFT,
            Align.left
        );
        lblAegisShift.setName("AEGIS_SHIFT");

        lblAegisE = crearEtiqueta(
            TEXTO_AEGIS_E,
            FUENTE_AEGIS_E,
            TAMANO_FUENTE_AEGIS_E,
            Color.LIGHT_GRAY,
            POS_AEGIS_E_X,
            POS_AEGIS_E_Y,
            ANCHO_AEGIS_E,
            ALTO_AEGIS_E,
            Align.left
        );
        lblAegisE.setName("AEGIS_E");

        // Seraph-M12
        btnSeraph = crearBoton(
            TEXTO_SERAPH,
            FUENTE_SERAPH,
            TAMANO_FUENTE_SERAPH,
            POS_SERAPH_X,
            POS_SERAPH_Y,
            ANCHO_SERAPH,
            ALTO_SERAPH,
            Align.left,
            false
        );
        btnSeraph.setName("SERAPH");

        lblSeraphQ = crearEtiqueta(
            TEXTO_SERAPH_Q,
            FUENTE_SERAPH_Q,
            TAMANO_FUENTE_SERAPH_Q,
            Color.LIGHT_GRAY,
            POS_SERAPH_Q_X,
            POS_SERAPH_Q_Y,
            ANCHO_SERAPH_Q,
            ALTO_SERAPH_Q,
            Align.left
        );
        lblSeraphQ.setName("SERAPH_Q");

        lblSeraphShift = crearEtiqueta(
            TEXTO_SERAPH_SHIFT,
            FUENTE_SERAPH_SHIFT,
            TAMANO_FUENTE_SERAPH_SHIFT,
            Color.LIGHT_GRAY,
            POS_SERAPH_SHIFT_X,
            POS_SERAPH_SHIFT_Y,
            ANCHO_SERAPH_SHIFT,
            ALTO_SERAPH_SHIFT,
            Align.left
        );
        lblSeraphShift.setName("SERAPH_SHIFT");

        lblSeraphE = crearEtiqueta(
            TEXTO_SERAPH_E,
            FUENTE_SERAPH_E,
            TAMANO_FUENTE_SERAPH_E,
            Color.LIGHT_GRAY,
            POS_SERAPH_E_X,
            POS_SERAPH_E_Y,
            ANCHO_SERAPH_E,
            ALTO_SERAPH_E,
            Align.left
        );
        lblSeraphE.setName("SERAPH_E");

        // Navegacion
        btnIniciarMision = crearBoton(
            TEXTO_INICIAR,
            FUENTE_INICIAR,
            TAMANO_FUENTE_INICIAR,
            POS_INICIAR_X,
            POS_INICIAR_Y,
            ANCHO_INICIAR,
            ALTO_INICIAR,
            Align.center,
            false
        );
        btnIniciarMision.setName("INICIAR");

        btnVolver = crearBoton(
            TEXTO_VOLVER,
            FUENTE_VOLVER,
            TAMANO_FUENTE_VOLVER,
            POS_VOLVER_X,
            POS_VOLVER_Y,
            ANCHO_VOLVER,
            ALTO_VOLVER,
            Align.left,
            true
        );
        btnVolver.setName("VOLVER");

        visorDemoHabilidad = new VisorMediaAnimado(
            null,
            POS_VISOR_DEMO_X,
            POS_VISOR_DEMO_Y,
            ANCHO_VISOR_DEMO,
            ALTO_VISOR_DEMO
        );
        visorDemoHabilidad.setName("VISOR_DEMO");

        btnKairax.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ConfiguracionJuego.naveSeleccionada = "KAIRAX";
                actualizarSeleccionVisual(lblKairaxQ, RUTA_DEMO_KAIRAX_Q);
            }
        });

        btnAegis.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ConfiguracionJuego.naveSeleccionada = "AEGIS09";
                actualizarSeleccionVisual(lblAegisQ, RUTA_DEMO_AEGIS_Q);
            }
        });

        btnSeraph.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ConfiguracionJuego.naveSeleccionada = "SERAPHM12";
                actualizarSeleccionVisual(lblSeraphQ, RUTA_DEMO_SERAPH_Q);
            }
        });

        conectarPreviewHabilidad(lblKairaxQ, "KAIRAX", RUTA_DEMO_KAIRAX_Q);
        conectarPreviewHabilidad(lblKairaxShift, "KAIRAX", RUTA_DEMO_KAIRAX_SHIFT);
        conectarPreviewHabilidad(lblKairaxE, "KAIRAX", RUTA_DEMO_KAIRAX_E);

        conectarPreviewHabilidad(lblAegisQ, "AEGIS09", RUTA_DEMO_AEGIS_Q);
        conectarPreviewHabilidad(lblAegisShift, "AEGIS09", RUTA_DEMO_AEGIS_SHIFT);
        conectarPreviewHabilidad(lblAegisE, "AEGIS09", RUTA_DEMO_AEGIS_E);

        conectarPreviewHabilidad(lblSeraphQ, "SERAPHM12", RUTA_DEMO_SERAPH_Q);
        conectarPreviewHabilidad(lblSeraphShift, "SERAPHM12", RUTA_DEMO_SERAPH_SHIFT);
        conectarPreviewHabilidad(lblSeraphE, "SERAPHM12", RUTA_DEMO_SERAPH_E);

        btnIniciarMision.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (GestorTransiciones.obtener().estaEnTransicion()) return;

                GestorMusica.obtener().pausarConFade(0.35f);

                GestorTransiciones.obtener().cambiarPantalla(
                    game,
                    SeleccionNaveScreen.this,
                    new JuegoScreen(game),
                    0.40f
                );
            }
        });

        btnVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                volverAlMenu();
            }
        });

        rootUI.addActor(lblTitulo);

        rootUI.addActor(btnKairax);
        rootUI.addActor(lblKairaxQ);
        rootUI.addActor(lblKairaxShift);
        rootUI.addActor(lblKairaxE);

        rootUI.addActor(btnAegis);
        rootUI.addActor(lblAegisQ);
        rootUI.addActor(lblAegisShift);
        rootUI.addActor(lblAegisE);

        rootUI.addActor(btnSeraph);
        rootUI.addActor(lblSeraphQ);
        rootUI.addActor(lblSeraphShift);
        rootUI.addActor(lblSeraphE);

        rootUI.addActor(btnIniciarMision);
        rootUI.addActor(btnVolver);
        rootUI.addActor(visorDemoHabilidad);

        if ("AEGIS09".equals(ConfiguracionJuego.naveSeleccionada)) {
            actualizarSeleccionVisual(lblAegisQ, RUTA_DEMO_AEGIS_Q);
        } else if ("SERAPHM12".equals(ConfiguracionJuego.naveSeleccionada)) {
            actualizarSeleccionVisual(lblSeraphQ, RUTA_DEMO_SERAPH_Q);
        } else {
            ConfiguracionJuego.naveSeleccionada = "KAIRAX";
            actualizarSeleccionVisual(lblKairaxQ, RUTA_DEMO_KAIRAX_Q);
        }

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
            SeleccionNaveScreen.this,
            new MenuPrincipalScreen(game, true)
        );
    }

    private void conectarPreviewHabilidad(final Label etiqueta, final String naveAsociada, final String rutaDemo) {
        etiqueta.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                super.enter(event, x, y, pointer, fromActor);
                if (pointer == -1 && (fromActor == null || !fromActor.isDescendantOf(etiqueta))) {
                    GestorSonido.reproducirMenuHover();
                }
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                GestorSonido.reproducirMenuClick();
                ConfiguracionJuego.naveSeleccionada = naveAsociada;
                actualizarSeleccionVisual(etiqueta, rutaDemo);
            }
        });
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
        TextButtonStyle estilo = new TextButtonStyle();
        estilo.font = crearFuente(rutaFuente, tamanoFuente);
        estilo.fontColor = Color.WHITE;
        estilo.overFontColor = Color.CYAN;

        TextButton btn = new TextButton(texto, estilo);
        btn.getLabel().setAlignment(alineacion);
        btn.setBounds(x, y, ancho, alto);
        GestorSonido.conectarSonidosBoton(btn, esVolver);
        return btn;
    }

    private Label crearEtiqueta(
        String texto,
        String rutaFuente,
        int tamanoFuente,
        Color color,
        float x,
        float y,
        float ancho,
        float alto,
        int alineacion
    ) {
        Label.LabelStyle estilo = new Label.LabelStyle(crearFuente(rutaFuente, tamanoFuente), color);
        Label lbl = new Label(texto, estilo);
        lbl.setAlignment(alineacion);
        lbl.setBounds(x, y, ancho, alto);
        return lbl;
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

    private void actualizarSeleccionVisual(Label habilidadActiva, String rutaDemo) {
        boolean esKairax = "KAIRAX".equals(ConfiguracionJuego.naveSeleccionada);
        boolean esAegis = "AEGIS09".equals(ConfiguracionJuego.naveSeleccionada);
        boolean esSeraph = "SERAPHM12".equals(ConfiguracionJuego.naveSeleccionada);

        btnKairax.getStyle().fontColor = esKairax ? Color.GREEN : Color.WHITE;
        lblKairaxQ.getStyle().fontColor = esKairax ? Color.WHITE : Color.GRAY;
        lblKairaxShift.getStyle().fontColor = esKairax ? Color.WHITE : Color.GRAY;
        lblKairaxE.getStyle().fontColor = esKairax ? Color.WHITE : Color.GRAY;

        btnAegis.getStyle().fontColor = esAegis ? Color.GREEN : Color.WHITE;
        lblAegisQ.getStyle().fontColor = esAegis ? Color.WHITE : Color.GRAY;
        lblAegisShift.getStyle().fontColor = esAegis ? Color.WHITE : Color.GRAY;
        lblAegisE.getStyle().fontColor = esAegis ? Color.WHITE : Color.GRAY;

        btnSeraph.getStyle().fontColor = esSeraph ? Color.GREEN : Color.WHITE;
        lblSeraphQ.getStyle().fontColor = esSeraph ? Color.WHITE : Color.GRAY;
        lblSeraphShift.getStyle().fontColor = esSeraph ? Color.WHITE : Color.GRAY;
        lblSeraphE.getStyle().fontColor = esSeraph ? Color.WHITE : Color.GRAY;

        if (habilidadActiva != null) {
            habilidadActiva.getStyle().fontColor = Color.CYAN;
        }

        visorDemoHabilidad.cargarArchivo(rutaDemo);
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

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

        EditorLayoutF5.obtener().actualizarYDibujarEnStage("SeleccionNaveScreen", stage, delta);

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
        if (visorDemoHabilidad != null) {
            visorDemoHabilidad.liberarRecursos();
        }
        stage.dispose();
        for (BitmapFont f : fuentesGeneradas) {
            f.dispose();
        }
        fuentesGeneradas.clear();
    }
}