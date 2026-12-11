package com.secretprotocol.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.ConfiguracionJuego.ModoJuego;
import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;
import com.secretprotocol.utilities.VisorMediaAnimado;

public class MenuPrincipalScreen implements Screen {

    private static final float ANCHO_VIRTUAL = 1920f;
    private static final float ALTO_VIRTUAL = 1080f;

    private static final float SALTO_HOVER_Y = 7f;
    private static final float DURACION_SALTO = 0.10f;
    private static final float DURACION_TRANSICION_MODO = 0.20f;
    private static final float DESPLAZAMIENTO_MENU_X = 36f;
    private static final float DESPLAZAMIENTO_TARJETA_Y = 28f;

    private static boolean primeraApertura = true;

    // --- FONDO_MENU ---
    private static final float POS_FONDO_MENU_X = 0.0f;
    private static final float POS_FONDO_MENU_Y = 0.0f;
    private static final float ANCHO_FONDO_MENU = 2007.0f;
    private static final float ALTO_FONDO_MENU = 1132.0f;
    private static final String RUTA_FONDO_MENU = "Identity/menu.gif";

    // --- LOGO_MENU ---
    private static final float POS_LOGO_MENU_X = 126.0f;
    private static final float POS_LOGO_MENU_Y = 865.0f;
    private static final float ANCHO_LOGO_MENU = 539.0f;
    private static final float ALTO_LOGO_MENU = 114.0f;
    private static final String RUTA_LOGO_MENU = "Identity/SP_Logo.png";

    // --- JUGAR ---
    private static final float POS_JUGAR_X = 159.0f;
    private static final float POS_JUGAR_Y = 658.0f;
    private static final float ANCHO_JUGAR = 208.0f;
    private static final float ALTO_JUGAR = 63.0f;
    private static final String TEXTO_JUGAR = "JUGAR";
    private static final String FUENTE_JUGAR = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_JUGAR = 70;

    // --- AJUSTES ---
    private static final float POS_AJUSTES_X = 160.0f;
    private static final float POS_AJUSTES_Y = 582.0f;
    private static final float ANCHO_AJUSTES = 310.0f;
    private static final float ALTO_AJUSTES = 59.0f;
    private static final String TEXTO_AJUSTES = "CONFIGURACIÓN";
    private static final String FUENTE_AJUSTES = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_AJUSTES = 40;

    // --- CREDITOS ---
    private static final float POS_CREDITOS_X = 161.0f;
    private static final float POS_CREDITOS_Y = 527.0f;
    private static final float ANCHO_CREDITOS = 188.0f;
    private static final float ALTO_CREDITOS = 38.0f;
    private static final String TEXTO_CREDITOS = "CREDITOS";
    private static final String FUENTE_CREDITOS = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_CREDITOS = 40;

    // --- SALIR ---
    private static final float POS_SALIR_X = 160.0f;
    private static final float POS_SALIR_Y = 452.0f;
    private static final float ANCHO_SALIR = 455.0f;
    private static final float ALTO_SALIR = 58.0f;
    private static final String TEXTO_SALIR = "SALIR AL ESCRITORIO";
    private static final String FUENTE_SALIR = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_SALIR = 40;

    // --- BUILD ---
    private static final float POS_BUILD_X = 857.0f;
    private static final float POS_BUILD_Y = 3.0f;
    private static final float ANCHO_BUILD = 221.0f;
    private static final float ALTO_BUILD = 42.0f;
    private static final String TEXTO_BUILD = "pre-Alpha 0.9";
    private static final String FUENTE_BUILD = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_BUILD = 14;

    private static final String MUSICA_PANTALLA = "music/menu_prelude.ogg";

    // --- SELECCIÓN DE MODO INTEGRADA ---
    private static final float TARJETA_ANCHO = 480f;
    private static final float TARJETA_ALTO = 530f;
    private static final float POS_TARJETA_Y = 305f;
    private static final float POS_TARJETA_AVENTURA_X = 430.0f;
    private static final float POS_TARJETA_MULTIPLAYER_X = 1010.0f;

    private static final float POS_VOLVER_MODO_X = 117.0f;
    private static final float POS_VOLVER_MODO_Y = 107.0f;
    private static final float ANCHO_VOLVER_MODO = 160.0f;
    private static final float ALTO_VOLVER_MODO = 52.0f;
    private static final String TEXTO_VOLVER_MODO = "VOLVER";

    private static class TarjetaModoUI {
        final Group raiz;
        final Group contenido;
        final Image borde;

        TarjetaModoUI(Group raiz, Group contenido, Image borde) {
            this.raiz = raiz;
            this.contenido = contenido;
            this.borde = borde;
        }

        void resetearVisualHover() {
            contenido.clearActions();
            contenido.setPosition(0f, 0f);
            borde.getColor().a = 0.45f;
        }
    }

    private final Game game;
    private final Stage stage;
    private final Group rootUI;
    private final boolean iniciarEnSeleccionModo;

    private BitmapFont fontBase;
    private final Array<Texture> texturasGeneradas = new Array<>();
    private final Array<BitmapFont> fuentesGeneradas = new Array<>();

    private TextButton btnJugar;
    private TextButton btnAjustes;
    private TextButton btnCreditos;
    private TextButton btnSalir;
    private TextButton btnVolverModo;

    private Label lblBuild;

    private VisorMediaAnimado fondoMenu;
    private VisorMediaAnimado logoPrincipal;

    private TarjetaModoUI tarjetaAventuraUI;
    private TarjetaModoUI tarjetaMultiplayerUI;
    private Group modalExplicacion;
    private Image veloModal;

    private Label lblModalTitulo;
    private Label lblModalDescripcion;
    private ModoJuego modoPreseleccionado = ModoJuego.AVENTURA;

    private boolean enSeleccionModo = false;

    public MenuPrincipalScreen(Game game) {
        this(game, false);
    }

    public MenuPrincipalScreen(Game game, boolean iniciarEnSeleccionModo) {
        this.game = game;
        this.iniciarEnSeleccionModo = iniciarEnSeleccionModo;

        this.stage = new Stage(
            new ExtendViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL)
        );
        this.rootUI = new Group();
        this.rootUI.setSize(ANCHO_VIRTUAL, ALTO_VIRTUAL);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        GestorSonido.cargarRecursos();

        if (primeraApertura) {
            primeraApertura = false;
            GestorTransiciones.obtener().iniciarFadeIn(0.65f);
        }

        GestorMusica.obtener().reproducirMusicaMapa(MUSICA_PANTALLA);

        fontBase = crearFuente(28);

        fondoMenu = new VisorMediaAnimado(
            RUTA_FONDO_MENU,
            POS_FONDO_MENU_X,
            POS_FONDO_MENU_Y,
            ANCHO_FONDO_MENU,
            ALTO_FONDO_MENU
        );
        fondoMenu.setName("FONDO_MENU");

        logoPrincipal = new VisorMediaAnimado(
            RUTA_LOGO_MENU,
            POS_LOGO_MENU_X,
            POS_LOGO_MENU_Y,
            ANCHO_LOGO_MENU,
            ALTO_LOGO_MENU
        );
        logoPrincipal.setName("LOGO_MENU");

        btnJugar = crearBotonConFuente(
            TEXTO_JUGAR,
            crearFuente(FUENTE_JUGAR, TAMANO_FUENTE_JUGAR),
            POS_JUGAR_X,
            POS_JUGAR_Y,
            ANCHO_JUGAR,
            ALTO_JUGAR,
            false,
            true,
            Align.left
        );
        btnJugar.setName("JUGAR");

        btnAjustes = crearBotonConFuente(
            TEXTO_AJUSTES,
            crearFuente(FUENTE_AJUSTES, TAMANO_FUENTE_AJUSTES),
            POS_AJUSTES_X,
            POS_AJUSTES_Y,
            ANCHO_AJUSTES,
            ALTO_AJUSTES,
            false,
            true,
            Align.left
        );
        btnAjustes.setName("AJUSTES");

        btnCreditos = crearBotonConFuente(
            TEXTO_CREDITOS,
            crearFuente(FUENTE_CREDITOS, TAMANO_FUENTE_CREDITOS),
            POS_CREDITOS_X,
            POS_CREDITOS_Y,
            ANCHO_CREDITOS,
            ALTO_CREDITOS,
            false,
            true,
            Align.left
        );
        btnCreditos.setName("CREDITOS");

        boolean esDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;
        btnSalir = crearBotonConFuente(
            TEXTO_SALIR,
            crearFuente(FUENTE_SALIR, TAMANO_FUENTE_SALIR),
            POS_SALIR_X,
            POS_SALIR_Y,
            ANCHO_SALIR,
            ALTO_SALIR,
            true,
            true,
            Align.left
        );
        btnSalir.setName("SALIR");
        btnSalir.setVisible(esDesktop);

        btnVolverModo = crearBotonConFuente(
            TEXTO_VOLVER_MODO,
            fontBase,
            POS_VOLVER_MODO_X,
            POS_VOLVER_MODO_Y,
            ANCHO_VOLVER_MODO,
            ALTO_VOLVER_MODO,
            true,
            false,
            Align.center
        );
        btnVolverModo.setName("VOLVER_MODO");

        lblBuild = crearEtiquetaConFuente(
            TEXTO_BUILD,
            crearFuente(FUENTE_BUILD, TAMANO_FUENTE_BUILD),
            Color.GRAY,
            POS_BUILD_X,
            POS_BUILD_Y,
            ANCHO_BUILD,
            ALTO_BUILD,
            Align.center
        );
        lblBuild.setName("BUILD");

        BitmapFont fontCardTitulo = crearFuente(46);
        BitmapFont fontCardSub = crearFuente(20);
        BitmapFont fontCardCuerpo = crearFuente(20);
        BitmapFont fontModalBoton = crearFuente(28);

        tarjetaAventuraUI = crearTarjetaModo(
            "MODO AVENTURA",
            "CAMPAÑA ESTÁNDAR",
            "Explora la estación, abriendote paso frente a hordas de enemigos.",
            new Color(0.08f, 0.25f, 0.42f, 0.94f),
            new Color(0.20f, 0.85f, 1.0f, 1.0f),
            POS_TARJETA_AVENTURA_X,
            POS_TARJETA_Y,
            ModoJuego.AVENTURA,
            fontCardTitulo,
            fontCardSub,
            fontCardCuerpo
        );

        tarjetaMultiplayerUI = crearTarjetaModo(
            "MODO MULTIPLAYER",
            "COOPERATIVO CROSSPLAY",
            "Únete a una sala con otros pilotos entre PC, Android o iOS y exploren la estación juntos.",
            new Color(0.11f, 0.28f, 0.22f, 0.94f),
            new Color(0.25f, 0.95f, 0.65f, 1.0f),
            POS_TARJETA_MULTIPLAYER_X,
            POS_TARJETA_Y,
            ModoJuego.COMPETITIVO,
            fontCardTitulo,
            fontCardSub,
            fontCardCuerpo
        );

        construirModalExplicacion(fontCardTitulo, fontCardCuerpo, fontModalBoton);

        btnJugar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                mostrarSeleccionModo();
            }
        });

        btnAjustes.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (GestorTransiciones.obtener().estaEnTransicion()) return;

                GestorTransiciones.obtener().cambiarPantalla(
                    game,
                    MenuPrincipalScreen.this,
                    new AjustesScreen(game)
                );
            }
        });

        btnCreditos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (GestorTransiciones.obtener().estaEnTransicion()) return;

                GestorTransiciones.obtener().cambiarPantalla(
                    game,
                    MenuPrincipalScreen.this,
                    new PantallaCreditos(game)
                );
            }
        });

        btnSalir.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                VisorMediaAnimado.limpiarCacheGlobal();
                GestorMusica.obtener().dispose();
                GestorSonido.dispose();
                Gdx.app.exit();
            }
        });

        btnVolverModo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ocultarSeleccionModo();
            }
        });

        stage.addActor(rootUI);

        rootUI.addActor(fondoMenu);
        rootUI.addActor(logoPrincipal);

        rootUI.addActor(lblBuild);

        rootUI.addActor(btnJugar);
        rootUI.addActor(btnAjustes);
        rootUI.addActor(btnCreditos);
        if (esDesktop) {
            rootUI.addActor(btnSalir);
        }

        rootUI.addActor(tarjetaAventuraUI.raiz);
        rootUI.addActor(tarjetaMultiplayerUI.raiz);
        rootUI.addActor(btnVolverModo);
        rootUI.addActor(modalExplicacion);

        aplicarEstadoInicial(iniciarEnSeleccionModo);
        reubicarSegunViewport();
    }

    private void reubicarSegunViewport() {
        float w = stage.getViewport().getWorldWidth();
        float h = stage.getViewport().getWorldHeight();

        float offsetX = (w - ANCHO_VIRTUAL) * 0.5f;
        float offsetY = (h - ALTO_VIRTUAL) * 0.5f;
        rootUI.setPosition(offsetX, offsetY);

        if (fondoMenu != null) {
            if (w > ANCHO_FONDO_MENU || h > ALTO_FONDO_MENU) {
                float escala = Math.max(w / ANCHO_FONDO_MENU, h / ALTO_FONDO_MENU);
                float fw = ANCHO_FONDO_MENU * escala;
                float fh = ALTO_FONDO_MENU * escala;
                fondoMenu.setBounds(-offsetX + (w - fw) * 0.5f, -offsetY + (h - fh) * 0.5f, fw, fh);
            } else {
                fondoMenu.setBounds(POS_FONDO_MENU_X, POS_FONDO_MENU_Y, ANCHO_FONDO_MENU, ALTO_FONDO_MENU);
            }
        }

        if (veloModal != null) {
            veloModal.setBounds(-offsetX, -offsetY, w, h);
        }
    }

    private void aplicarEstadoInicial(boolean abrirModos) {
        enSeleccionModo = abrirModos;
        boolean esDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;

        TextButton[] botonesMenu = {
            btnJugar, btnAjustes, btnCreditos, btnSalir
        };
        float[] posXMenu = {
            POS_JUGAR_X, POS_AJUSTES_X, POS_CREDITOS_X, POS_SALIR_X
        };
        float[] posYMenu = {
            POS_JUGAR_Y, POS_AJUSTES_Y, POS_CREDITOS_Y, POS_SALIR_Y
        };

        for (int i = 0; i < botonesMenu.length; i++) {
            if (botonesMenu[i] == btnSalir && !esDesktop) continue;
            botonesMenu[i].clearActions();
            botonesMenu[i].setPosition(posXMenu[i], posYMenu[i]);
            botonesMenu[i].getColor().a = abrirModos ? 0f : 1f;
            botonesMenu[i].setVisible(!abrirModos);
            botonesMenu[i].setTouchable(abrirModos ? Touchable.disabled : Touchable.enabled);
        }

        Actor[] decoracionMenu = {
            logoPrincipal, lblBuild
        };
        for (Actor actor : decoracionMenu) {
            actor.clearActions();
            actor.getColor().a = abrirModos ? 0f : 1f;
            actor.setVisible(!abrirModos);
        }

        tarjetaAventuraUI.resetearVisualHover();
        tarjetaAventuraUI.raiz.clearActions();
        tarjetaAventuraUI.raiz.setPosition(POS_TARJETA_AVENTURA_X, POS_TARJETA_Y);
        tarjetaAventuraUI.raiz.getColor().a = abrirModos ? 1f : 0f;
        tarjetaAventuraUI.raiz.setVisible(abrirModos);
        tarjetaAventuraUI.raiz.setTouchable(abrirModos ? Touchable.enabled : Touchable.disabled);

        tarjetaMultiplayerUI.resetearVisualHover();
        tarjetaMultiplayerUI.raiz.clearActions();
        tarjetaMultiplayerUI.raiz.setPosition(POS_TARJETA_MULTIPLAYER_X, POS_TARJETA_Y);
        tarjetaMultiplayerUI.raiz.getColor().a = abrirModos ? 1f : 0f;
        tarjetaMultiplayerUI.raiz.setVisible(abrirModos);
        tarjetaMultiplayerUI.raiz.setTouchable(abrirModos ? Touchable.enabled : Touchable.disabled);

        btnVolverModo.clearActions();
        btnVolverModo.setPosition(POS_VOLVER_MODO_X, POS_VOLVER_MODO_Y);
        btnVolverModo.getColor().a = abrirModos ? 1f : 0f;
        btnVolverModo.setVisible(abrirModos);
        btnVolverModo.setTouchable(abrirModos ? Touchable.enabled : Touchable.disabled);
    }

    private void mostrarSeleccionModo() {
        if (enSeleccionModo) return;
        enSeleccionModo = true;
        boolean esDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;

        TextButton[] botonesMenu = {
            btnJugar, btnAjustes, btnCreditos, btnSalir
        };
        float[] posXMenu = {
            POS_JUGAR_X, POS_AJUSTES_X, POS_CREDITOS_X, POS_SALIR_X
        };
        float[] posYMenu = {
            POS_JUGAR_Y, POS_AJUSTES_Y, POS_CREDITOS_Y, POS_SALIR_Y
        };

        for (int i = 0; i < botonesMenu.length; i++) {
            if (botonesMenu[i] == btnSalir && !esDesktop) continue;
            TextButton btn = botonesMenu[i];
            btn.setTouchable(Touchable.disabled);
            btn.clearActions();
            btn.addAction(
                Actions.sequence(
                    Actions.parallel(
                        Actions.fadeOut(DURACION_TRANSICION_MODO * 0.85f, Interpolation.pow2In),
                        Actions.moveTo(
                            posXMenu[i] - DESPLAZAMIENTO_MENU_X,
                            posYMenu[i],
                            DURACION_TRANSICION_MODO * 0.85f,
                            Interpolation.pow2In
                        )
                    ),
                    Actions.visible(false)
                )
            );
        }

        Actor[] decoracionMenu = {
            logoPrincipal, lblBuild
        };
        for (Actor actor : decoracionMenu) {
            actor.clearActions();
            actor.addAction(
                Actions.sequence(
                    Actions.fadeOut(DURACION_TRANSICION_MODO * 0.85f, Interpolation.pow2In),
                    Actions.visible(false)
                )
            );
        }

        animarEntradaTarjeta(tarjetaAventuraUI, POS_TARJETA_AVENTURA_X, POS_TARJETA_Y, 0.03f);
        animarEntradaTarjeta(tarjetaMultiplayerUI, POS_TARJETA_MULTIPLAYER_X, POS_TARJETA_Y, 0.08f);

        btnVolverModo.clearActions();
        btnVolverModo.setPosition(POS_VOLVER_MODO_X - 24f, POS_VOLVER_MODO_Y);
        btnVolverModo.getColor().a = 0f;
        btnVolverModo.setVisible(true);
        btnVolverModo.setTouchable(Touchable.enabled);
        btnVolverModo.addAction(
            Actions.sequence(
                Actions.delay(0.05f),
                Actions.parallel(
                    Actions.fadeIn(DURACION_TRANSICION_MODO, Interpolation.pow2Out),
                    Actions.moveTo(
                        POS_VOLVER_MODO_X,
                        POS_VOLVER_MODO_Y,
                        DURACION_TRANSICION_MODO,
                        Interpolation.pow2Out
                    )
                )
            )
        );
    }

    private void animarEntradaTarjeta(TarjetaModoUI tarjetaUI, float destinoX, float destinoY, float retraso) {
        tarjetaUI.resetearVisualHover();
        Group raiz = tarjetaUI.raiz;
        raiz.clearActions();
        raiz.setPosition(destinoX, destinoY - DESPLAZAMIENTO_TARJETA_Y);
        raiz.getColor().a = 0f;
        raiz.setVisible(true);
        raiz.setTouchable(Touchable.enabled);
        raiz.addAction(
            Actions.sequence(
                Actions.delay(retraso),
                Actions.parallel(
                    Actions.fadeIn(DURACION_TRANSICION_MODO, Interpolation.pow2Out),
                    Actions.moveTo(
                        destinoX,
                        destinoY,
                        DURACION_TRANSICION_MODO,
                        Interpolation.pow2Out
                    )
                )
            )
        );
    }

    private void ocultarSeleccionModo() {
        if (!enSeleccionModo) return;
        enSeleccionModo = false;
        modalExplicacion.setVisible(false);
        boolean esDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;

        TarjetaModoUI[] tarjetas = { tarjetaAventuraUI, tarjetaMultiplayerUI };
        for (TarjetaModoUI tarjetaUI : tarjetas) {
            tarjetaUI.resetearVisualHover();
            Group raiz = tarjetaUI.raiz;
            raiz.setTouchable(Touchable.disabled);
            raiz.clearActions();
            raiz.addAction(
                Actions.sequence(
                    Actions.parallel(
                        Actions.fadeOut(DURACION_TRANSICION_MODO * 0.8f, Interpolation.pow2In),
                        Actions.moveBy(0f, -18f, DURACION_TRANSICION_MODO * 0.8f, Interpolation.pow2In)
                    ),
                    Actions.visible(false)
                )
            );
        }

        btnVolverModo.setTouchable(Touchable.disabled);
        btnVolverModo.clearActions();
        btnVolverModo.addAction(
            Actions.sequence(
                Actions.fadeOut(DURACION_TRANSICION_MODO * 0.8f),
                Actions.visible(false)
            )
        );

        Actor[] decoracionMenu = {
            logoPrincipal, lblBuild
        };
        for (Actor actor : decoracionMenu) {
            actor.clearActions();
            actor.getColor().a = 0f;
            actor.setVisible(true);
            actor.addAction(
                Actions.sequence(
                    Actions.delay(0.05f),
                    Actions.fadeIn(DURACION_TRANSICION_MODO, Interpolation.pow2Out)
                )
            );
        }

        TextButton[] botonesMenu = {
            btnJugar, btnAjustes, btnCreditos, btnSalir
        };
        float[] posXMenu = {
            POS_JUGAR_X, POS_AJUSTES_X, POS_CREDITOS_X, POS_SALIR_X
        };
        float[] posYMenu = {
            POS_JUGAR_Y, POS_AJUSTES_Y, POS_CREDITOS_Y, POS_SALIR_Y
        };

        for (int i = 0; i < botonesMenu.length; i++) {
            if (botonesMenu[i] == btnSalir && !esDesktop) continue;
            TextButton btn = botonesMenu[i];
            btn.clearActions();
            btn.setPosition(posXMenu[i] - DESPLAZAMIENTO_MENU_X, posYMenu[i]);
            btn.getColor().a = 0f;
            btn.setVisible(true);
            btn.setTouchable(Touchable.enabled);
            btn.addAction(
                Actions.sequence(
                    Actions.delay(0.05f + i * 0.02f),
                    Actions.parallel(
                        Actions.fadeIn(DURACION_TRANSICION_MODO, Interpolation.pow2Out),
                        Actions.moveTo(
                            posXMenu[i],
                            posYMenu[i],
                            DURACION_TRANSICION_MODO,
                            Interpolation.pow2Out
                        )
                    )
                )
            );
        }
    }

    private TarjetaModoUI crearTarjetaModo(
        String titulo,
        String subtitulo,
        String resumen,
        Color colorFondo,
        Color colorAcento,
        float baseX,
        float baseY,
        final ModoJuego modo,
        BitmapFont fontTitulo,
        BitmapFont fontSubtitulo,
        BitmapFont fontCuerpo
    ) {
        final Group raiz = new Group();
        raiz.setBounds(baseX, baseY, TARJETA_ANCHO, TARJETA_ALTO);
        raiz.setTouchable(Touchable.enabled);

        final Group contenido = new Group();
        contenido.setBounds(0f, 0f, TARJETA_ANCHO, TARJETA_ALTO);

        final Image borde = new Image(crearTexturaSolida(colorAcento));
        borde.setBounds(0f, 0f, TARJETA_ANCHO, TARJETA_ALTO);
        borde.getColor().a = 0.45f;

        Image fondo = new Image(crearTexturaSolida(colorFondo));
        fondo.setBounds(4f, 4f, TARJETA_ANCHO - 8f, TARJETA_ALTO - 8f);

        Image barraSuperior = new Image(crearTexturaSolida(colorAcento));
        barraSuperior.setBounds(4f, TARJETA_ALTO - 18f, TARJETA_ANCHO - 8f, 14f);

        Label lblSub = crearEtiquetaConFuente(
            subtitulo,
            fontSubtitulo,
            colorAcento,
            24f, TARJETA_ALTO - 80f, TARJETA_ANCHO - 48f, 36f,
            Align.center
        );

        Label lblTit = crearEtiquetaConFuente(
            titulo,
            fontTitulo,
            Color.WHITE,
            24f, TARJETA_ALTO - 175f, TARJETA_ANCHO - 48f, 80f,
            Align.center
        );
        lblTit.setWrap(true);

        Label lblDesc = crearEtiquetaConFuente(
            resumen,
            fontCuerpo,
            Color.LIGHT_GRAY,
            36f, 120f, TARJETA_ANCHO - 72f, 200f,
            Align.center
        );
        lblDesc.setWrap(true);

        Label lblSeleccionar = crearEtiquetaConFuente(
            "[ MÁS INFORMACIÓN ]",
            fontSubtitulo,
            Color.WHITE,
            24f, 36f, TARJETA_ANCHO - 48f, 40f,
            Align.center
        );

        contenido.addActor(borde);
        contenido.addActor(fondo);
        contenido.addActor(barraSuperior);
        contenido.addActor(lblSub);
        contenido.addActor(lblTit);
        contenido.addActor(lblDesc);
        contenido.addActor(lblSeleccionar);

        raiz.addActor(contenido);

        raiz.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (!enSeleccionModo || modalExplicacion.isVisible()) return;
                if (pointer == -1 && (fromActor == null || !fromActor.isDescendantOf(raiz))) {
                    GestorSonido.reproducirMenuHover();
                    borde.getColor().a = 1.0f;
                    contenido.clearActions();
                    contenido.addAction(
                        Actions.moveTo(
                            0f,
                            14f,
                            0.12f,
                            Interpolation.pow2Out
                        )
                    );
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (!enSeleccionModo) return;
                if (pointer == -1 && (toActor == null || !toActor.isDescendantOf(raiz))) {
                    borde.getColor().a = 0.45f;
                    contenido.clearActions();
                    contenido.addAction(
                        Actions.moveTo(
                            0f,
                            0f,
                            0.12f,
                            Interpolation.pow2Out
                        )
                    );
                }
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (!enSeleccionModo || modalExplicacion.isVisible()) return false;
                GestorSonido.reproducirMenuClick();
                abrirModalModo(modo);
                return true;
            }
        });

        return new TarjetaModoUI(raiz, contenido, borde);
    }

    private void construirModalExplicacion(
        BitmapFont fontTitulo,
        BitmapFont fontCuerpo,
        BitmapFont fontBoton
    ) {
        modalExplicacion = new Group();
        modalExplicacion.setBounds(0f, 0f, ANCHO_VIRTUAL, ALTO_VIRTUAL);
        modalExplicacion.setVisible(false);
        modalExplicacion.setTouchable(Touchable.enabled);

        veloModal = new Image(crearTexturaSolida(new Color(0f, 0f, 0f, 0.82f)));
        veloModal.setBounds(0f, 0f, ANCHO_VIRTUAL, ALTO_VIRTUAL);

        float panelAncho = 1040f;
        float panelAlto = 560f;
        float panelX = (ANCHO_VIRTUAL - panelAncho) / 2f;
        float panelY = (ALTO_VIRTUAL - panelAlto) / 2f;

        Image panelBorde = new Image(crearTexturaSolida(Color.CYAN));
        panelBorde.setBounds(panelX - 3f, panelY - 3f, panelAncho + 6f, panelAlto + 6f);

        Image panelFondo = new Image(crearTexturaSolida(new Color(0.06f, 0.08f, 0.13f, 0.98f)));
        panelFondo.setBounds(panelX, panelY, panelAncho, panelAlto);

        lblModalTitulo = crearEtiquetaConFuente(
            "",
            fontTitulo,
            Color.CYAN,
            panelX + 40f, panelY + panelAlto - 105f, panelAncho - 80f, 70f,
            Align.center
        );

        lblModalDescripcion = crearEtiquetaConFuente(
            "",
            fontCuerpo,
            Color.WHITE,
            panelX + 65f, panelY + 145f, panelAncho - 130f, 290f,
            Align.left
        );
        lblModalDescripcion.setWrap(true);

        TextButton btnCancelar = crearBotonConFuente(
            "VOLVER",
            fontBoton,
            panelX + 90f, panelY + 45f, 240f, 65f,
            true,
            false,
            Align.center
        );
        btnCancelar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                modalExplicacion.setVisible(false);
            }
        });

        TextButton btnContinuar = crearBotonConFuente(
            "CONTINUAR",
            fontBoton,
            panelX + panelAncho - 350f, panelY + 45f, 260f, 65f,
            false,
            false,
            Align.center
        );
        btnContinuar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                confirmarModoSeleccionado();
            }
        });

        modalExplicacion.addActor(veloModal);
        modalExplicacion.addActor(panelBorde);
        modalExplicacion.addActor(panelFondo);
        modalExplicacion.addActor(lblModalTitulo);
        modalExplicacion.addActor(lblModalDescripcion);
        modalExplicacion.addActor(btnCancelar);
        modalExplicacion.addActor(btnContinuar);
    }

    private void abrirModalModo(ModoJuego modo) {
        this.modoPreseleccionado = modo;
        modalExplicacion.toFront();

        if (modo == ModoJuego.AVENTURA) {
            lblModalTitulo.setText("CAMPAÑA INDIVIDUAL");
            lblModalTitulo.setColor(Color.CYAN);
            lblModalDescripcion.setText(
                "- Abrete paso por la estación espacial.\n\n"
                + "- Los checkpoints guardan tu progreso automáticamente.\n\n"
                + "- Si tu nave es destruida, reaparecerás en el último punto de control."
            );
        } else {
            lblModalTitulo.setText("MODO COOP");
            lblModalTitulo.setColor(new Color(0.25f, 0.95f, 0.65f, 1.0f));
            lblModalDescripcion.setText(
                "- Juega la campaña en cooperativo. Crossplay entre PC, Mac y Android.\n\n"
                + "- Cada piloto elige su propia nave y combina habilidades para limpiar cada sector.\n\n"
                + "- Sala en línea activa para hasta 4 jugadores."
            );
        }

        modalExplicacion.setVisible(true);
    }

    private void confirmarModoSeleccionado() {
        if (GestorTransiciones.obtener().estaEnTransicion()) return;

        if (modoPreseleccionado == ModoJuego.AVENTURA) {
            ConfiguracionJuego.seleccionarModoAventura();
            GestorTransiciones.obtener().cambiarPantalla(
                game,
                this,
                new SeleccionNaveScreen(game)
            );
        } else {
            GestorTransiciones.obtener().cambiarPantalla(
                game,
                this,
                new LobbyMultiplayerScreen(game)
            );
        }
    }

    private BitmapFont crearFuente(int tamano) {
        return crearFuente("HUD/HealthBar/unispace_bd.ttf", tamano);
    }

    private BitmapFont crearFuente(String ruta, int tamano) {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal(ruta)
            );
            FreeTypeFontGenerator.FreeTypeFontParameter param =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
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

    private Texture crearTexturaSolida(Color color) {
        Pixmap pm = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pm.setColor(color);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        texturasGeneradas.add(tex);
        return tex;
    }

    private TextButton crearBotonConFuente(
        String texto,
        BitmapFont font,
        float x,
        float y,
        float ancho,
        float alto,
        boolean esVolver,
        boolean perteneceAlMenuPrincipal,
        int alineacion
    ) {
        TextButtonStyle estilo = new TextButtonStyle();
        estilo.font = font;
        estilo.fontColor = Color.WHITE;
        estilo.overFontColor = Color.CYAN;

        TextButton btn = new TextButton(texto, estilo);
        btn.getLabel().setAlignment(alineacion);
        btn.setBounds(x, y, ancho, alto);
        GestorSonido.conectarSonidosBoton(btn, esVolver);
        conectarEfectoSalto(btn, perteneceAlMenuPrincipal);

        return btn;
    }

    private void conectarEfectoSalto(final TextButton btn, final boolean perteneceAlMenuPrincipal) {
        final float[] posBase = new float[] { btn.getX(), btn.getY() };

        btn.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (perteneceAlMenuPrincipal && enSeleccionModo) return;
                if (!perteneceAlMenuPrincipal && btn == btnVolverModo && !enSeleccionModo) return;

                if (pointer == -1 && (fromActor == null || !fromActor.isDescendantOf(btn))) {
                    if (!btn.hasActions()) {
                        posBase[0] = btn.getX();
                        posBase[1] = btn.getY();
                    }
                    btn.clearActions();
                    btn.addAction(
                        Actions.moveTo(
                            posBase[0],
                            posBase[1] + SALTO_HOVER_Y,
                            DURACION_SALTO,
                            Interpolation.pow2Out
                        )
                    );
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (perteneceAlMenuPrincipal && enSeleccionModo) return;
                if (!perteneceAlMenuPrincipal && btn == btnVolverModo && !enSeleccionModo) return;

                if (pointer == -1 && (toActor == null || !toActor.isDescendantOf(btn))) {
                    btn.clearActions();
                    btn.addAction(
                        Actions.moveTo(
                            posBase[0],
                            posBase[1],
                            DURACION_SALTO,
                            Interpolation.pow2Out
                        )
                    );
                }
            }
        });
    }

    private Label crearEtiquetaConFuente(
        String texto,
        BitmapFont font,
        Color color,
        float x,
        float y,
        float ancho,
        float alto,
        int alineacion
    ) {
        Label.LabelStyle estilo = new Label.LabelStyle(font, color);

        Label lbl = new Label(texto, estilo);
        lbl.setAlignment(alineacion);
        lbl.setBounds(x, y, ancho, alto);

        return lbl;
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (modalExplicacion.isVisible()) {
                GestorSonido.reproducirMenuVolver();
                modalExplicacion.setVisible(false);
            } else if (enSeleccionModo) {
                GestorSonido.reproducirMenuVolver();
                ocultarSeleccionModo();
            }
        }

        GestorMusica.obtener().actualizar(delta);

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();

        EditorLayoutF5.obtener().actualizarYDibujarEnStage("MenuPrincipalScreen", stage, delta);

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
        if (fondoMenu != null) {
            fondoMenu.liberarRecursos();
        }

        if (logoPrincipal != null) {
            logoPrincipal.liberarRecursos();
        }

        stage.dispose();

        if (fontBase != null) {
            fontBase.dispose();
        }

        for (BitmapFont f : fuentesGeneradas) {
            f.dispose();
        }
        fuentesGeneradas.clear();

        for (Texture t : texturasGeneradas) {
            t.dispose();
        }
        texturasGeneradas.clear();
    }
}
