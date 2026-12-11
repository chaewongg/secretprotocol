package com.secretprotocol.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;
import com.secretprotocol.utilities.VisorMediaAnimado;

public class OverlayPausa {

    private static final float VISTA_ANCHO = 1280f;
    private static final float VISTA_ALTO = 720f;

    private static final float DURACION_FADE_PAUSA = 0.22f;
    private static final float DURACION_FADE_OUT_HUD = 0.16f;
    private static final float DURACION_FADE_IN_HUD = 0.38f;

    // --- PAUSA_REANUDAR ---
    private static final float POS_PAUSA_REANUDAR_X = 126.0f;
    private static final float POS_PAUSA_REANUDAR_Y = 409.0f;
    private static final float ANCHO_PAUSA_REANUDAR = 445.0f;
    private static final float ALTO_PAUSA_REANUDAR = 76.0f;
    private static final String TEXTO_PAUSA_REANUDAR = "REANUDAR PARTIDA";
    private static final String FUENTE_PAUSA_REANUDAR = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_REANUDAR = 46;

    // --- PAUSA_REINICIAR_CHECKPOINT ---
    private static final float POS_PAUSA_REINICIAR_CHECKPOINT_X = 194.0f;
    private static final float POS_PAUSA_REINICIAR_CHECKPOINT_Y = 378.0f;
    private static final float ANCHO_PAUSA_REINICIAR_CHECKPOINT = 320.0f;
    private static final float ALTO_PAUSA_REINICIAR_CHECKPOINT = 28.0f;
    private static final String TEXTO_PAUSA_REINICIAR_CHECKPOINT = "VOLVER AL ÚLTIMO CHECKPOINT";
    private static final String FUENTE_PAUSA_REINICIAR_CHECKPOINT = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_REINICIAR_CHECKPOINT = 28;

    // --- PAUSA_REINICIAR_NIVEL ---
    private static final float POS_PAUSA_REINICIAR_NIVEL_X = 127.0f;
    private static final float POS_PAUSA_REINICIAR_NIVEL_Y = 338.0f;
    private static final float ANCHO_PAUSA_REINICIAR_NIVEL = 252.0f;
    private static final float ALTO_PAUSA_REINICIAR_NIVEL = 27.0f;
    private static final String TEXTO_PAUSA_REINICIAR_NIVEL = "REINICIAR NIVEL";
    private static final String FUENTE_PAUSA_REINICIAR_NIVEL = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_REINICIAR_NIVEL = 28;

    // --- PAUSA_AJUSTES ---
    private static final float POS_PAUSA_AJUSTES_X = 127.0f;
    private static final float POS_PAUSA_AJUSTES_Y = 291.0f;
    private static final float ANCHO_PAUSA_AJUSTES = 116.0f;
    private static final float ALTO_PAUSA_AJUSTES = 28.0f;
    private static final String TEXTO_PAUSA_AJUSTES = "AJUSTES";
    private static final String FUENTE_PAUSA_AJUSTES = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_AJUSTES = 28;

    // --- PAUSA_MENU ---
    private static final float POS_PAUSA_MENU_X = 126.0f;
    private static final float POS_PAUSA_MENU_Y = 244.0f;
    private static final float ANCHO_PAUSA_MENU = 403.0f;
    private static final float ALTO_PAUSA_MENU = 25.0f;
    private static final String TEXTO_PAUSA_MENU = "VOLVER AL MENU PRINCIPAL";
    private static final String FUENTE_PAUSA_MENU = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_MENU = 28;

    // --- PAUSA_SALIR ---
    private static final float POS_PAUSA_SALIR_X = 126.0f;
    private static final float POS_PAUSA_SALIR_Y = 196.0f;
    private static final float ANCHO_PAUSA_SALIR = 320.0f;
    private static final float ALTO_PAUSA_SALIR = 28.0f;
    private static final String TEXTO_PAUSA_SALIR = "SALIR AL ESCRITORIO";
    private static final String FUENTE_PAUSA_SALIR = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_SALIR = 28;

    // --- LOGO_PAUSA ---
    private static final float POS_LOGO_PAUSA_X = 57.0f;
    private static final float POS_LOGO_PAUSA_Y = 577.0f;
    private static final float ANCHO_LOGO_PAUSA = 507.0f;
    private static final float ALTO_LOGO_PAUSA = 107.0f;
    private static final String RUTA_LOGO_PAUSA = "Identity/SP_Logo.png";

    // --- PAUSA_VOLUMEN ---
    private static final float POS_PAUSA_VOLUMEN_X = 475.0f;
    private static final float POS_PAUSA_VOLUMEN_Y = 440.0f;
    private static final float ANCHO_PAUSA_VOLUMEN = 340.0f;
    private static final float ALTO_PAUSA_VOLUMEN = 50.0f;
    private static final String FUENTE_PAUSA_VOLUMEN = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_VOLUMEN = 28;

    // --- PAUSA_VSYNC ---
    private static final float POS_PAUSA_VSYNC_X = 475.0f;
    private static final float POS_PAUSA_VSYNC_Y = 370.0f;
    private static final float ANCHO_PAUSA_VSYNC = 340.0f;
    private static final float ALTO_PAUSA_VSYNC = 50.0f;
    private static final String FUENTE_PAUSA_VSYNC = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_VSYNC = 28;

    // --- PAUSA_PANTALLA ---
    private static final float POS_PAUSA_PANTALLA_X = 475.0f;
    private static final float POS_PAUSA_PANTALLA_Y = 300.0f;
    private static final float ANCHO_PAUSA_PANTALLA = 340.0f;
    private static final float ALTO_PAUSA_PANTALLA = 50.0f;
    private static final String FUENTE_PAUSA_PANTALLA = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_PANTALLA = 28;

    // --- PAUSA_VOLVER ---
    private static final float POS_PAUSA_VOLVER_X = 55.0f;
    private static final float POS_PAUSA_VOLVER_Y = 49.0f;
    private static final float ANCHO_PAUSA_VOLVER = 200.0f;
    private static final float ALTO_PAUSA_VOLVER = 50.0f;
    private static final String TEXTO_PAUSA_VOLVER = "REGRESAR";
    private static final String FUENTE_PAUSA_VOLVER = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_FUENTE_PAUSA_VOLVER = 28;

    private final Game game;
    private final JuegoScreen pantallaJuego;
    private final Stage stageUI;
    private final BitmapFont fontUI;
    private final GestorMusica gestorMusica;
    private final Array<BitmapFont> fuentesGeneradas = new Array<>();

    private Texture backgroundTexture;
    private Image fondoPausa;
    private Image fondoAjustes;
    private VisorMediaAnimado logoPausa;
    private Group grupoPausaMenu;
    private Group grupoAjustesPausa;
    private TextButton btnReiniciarCheckpoint;
    private TextButton btnPausaVolumen;
    private TextButton btnPausaVsync;
    private TextButton btnPausaPantalla;

    private boolean enPausa = false;
    private boolean enSubmenuAjustes = false;
    private float progresoPausa = 0f;
    private float progresoHUD = 1f;

    public OverlayPausa(
            Game game,
            JuegoScreen pantallaJuego,
            Stage stageUI,
            BitmapFont fontUI,
            GestorMusica gestorMusica) {

        this.game = game;
        this.pantallaJuego = pantallaJuego;
        this.stageUI = stageUI;
        this.fontUI = fontUI;
        this.gestorMusica = gestorMusica;

        construirUI();
    }

    private void construirUI() {
        boolean esDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0f, 0f, 0f, 0.65f);
        pixmap.fill();
        backgroundTexture = new Texture(pixmap);
        pixmap.dispose();

        // --- MENÚ PRINCIPAL DE PAUSA ---
        grupoPausaMenu = new Group();
        grupoPausaMenu.setSize(VISTA_ANCHO, VISTA_ALTO);
        grupoPausaMenu.getColor().a = 0f;
        grupoPausaMenu.setVisible(false);
        grupoPausaMenu.setTouchable(Touchable.disabled);

        fondoPausa = new Image(backgroundTexture);
        fondoPausa.setName("FONDO_PAUSA");
        fondoPausa.setSize(VISTA_ANCHO, VISTA_ALTO);
        fondoPausa.setTouchable(Touchable.disabled);
        grupoPausaMenu.addActor(fondoPausa);

        logoPausa = new VisorMediaAnimado(
            RUTA_LOGO_PAUSA,
            POS_LOGO_PAUSA_X,
            POS_LOGO_PAUSA_Y,
            ANCHO_LOGO_PAUSA,
            ALTO_LOGO_PAUSA
        );
        logoPausa.setName("LOGO_PAUSA");
        grupoPausaMenu.addActor(logoPausa);

        TextButton btnReanudar = crearBoton(
            TEXTO_PAUSA_REANUDAR,
            FUENTE_PAUSA_REANUDAR,
            TAMANO_FUENTE_PAUSA_REANUDAR,
            POS_PAUSA_REANUDAR_X,
            POS_PAUSA_REANUDAR_Y,
            ANCHO_PAUSA_REANUDAR,
            ALTO_PAUSA_REANUDAR,
            Align.left,
            false
        );
        btnReanudar.setName("PAUSA_REANUDAR");

        btnReiniciarCheckpoint = crearBoton(
            TEXTO_PAUSA_REINICIAR_CHECKPOINT,
            FUENTE_PAUSA_REINICIAR_CHECKPOINT,
            TAMANO_FUENTE_PAUSA_REINICIAR_CHECKPOINT,
            POS_PAUSA_REINICIAR_CHECKPOINT_X,
            POS_PAUSA_REINICIAR_CHECKPOINT_Y,
            ANCHO_PAUSA_REINICIAR_CHECKPOINT,
            ALTO_PAUSA_REINICIAR_CHECKPOINT,
            Align.left,
            true
        );
        btnReiniciarCheckpoint.setName("PAUSA_REINICIAR_CHECKPOINT");

        TextButton btnReiniciarNivel = crearBoton(
            TEXTO_PAUSA_REINICIAR_NIVEL,
            FUENTE_PAUSA_REINICIAR_NIVEL,
            TAMANO_FUENTE_PAUSA_REINICIAR_NIVEL,
            POS_PAUSA_REINICIAR_NIVEL_X,
            POS_PAUSA_REINICIAR_NIVEL_Y,
            ANCHO_PAUSA_REINICIAR_NIVEL,
            ALTO_PAUSA_REINICIAR_NIVEL,
            Align.left,
            true
        );
        btnReiniciarNivel.setName("PAUSA_REINICIAR_NIVEL");

        TextButton btnAjustesPausa = crearBoton(
            TEXTO_PAUSA_AJUSTES,
            FUENTE_PAUSA_AJUSTES,
            TAMANO_FUENTE_PAUSA_AJUSTES,
            POS_PAUSA_AJUSTES_X,
            POS_PAUSA_AJUSTES_Y,
            ANCHO_PAUSA_AJUSTES,
            ALTO_PAUSA_AJUSTES,
            Align.left,
            false
        );
        btnAjustesPausa.setName("PAUSA_AJUSTES");

        TextButton btnMenuPrincipal = crearBoton(
            TEXTO_PAUSA_MENU,
            FUENTE_PAUSA_MENU,
            TAMANO_FUENTE_PAUSA_MENU,
            POS_PAUSA_MENU_X,
            POS_PAUSA_MENU_Y,
            ANCHO_PAUSA_MENU,
            ALTO_PAUSA_MENU,
            Align.left,
            true
        );
        btnMenuPrincipal.setName("PAUSA_MENU");

        TextButton btnSalirEscritorio = crearBoton(
            TEXTO_PAUSA_SALIR,
            FUENTE_PAUSA_SALIR,
            TAMANO_FUENTE_PAUSA_SALIR,
            POS_PAUSA_SALIR_X,
            POS_PAUSA_SALIR_Y,
            ANCHO_PAUSA_SALIR,
            ALTO_PAUSA_SALIR,
            Align.left,
            true
        );
        btnSalirEscritorio.setName("PAUSA_SALIR");

        btnReanudar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (enPausa) {
                    alternarPausa();
                }
            }
        });

        btnReiniciarCheckpoint.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                pantallaJuego.reiniciarDesdeCheckpoint();
            }
        });

        btnReiniciarNivel.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                pantallaJuego.reiniciarNivel();
            }
        });

        btnAjustesPausa.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                enSubmenuAjustes = true;
                grupoPausaMenu.setVisible(false);
                grupoAjustesPausa.setVisible(true);
                grupoAjustesPausa.toFront();
            }
        });

        btnMenuPrincipal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                if (GestorTransiciones.obtener().estaEnTransicion()) return;
                GestorRed.obtener().cerrar();
                GestorSonido.detenerTodos();
                GestorTransiciones.obtener().cambiarPantalla(
                    game,
                    pantallaJuego,
                    new MenuPrincipalScreen(game)
                );
            }
        });

        btnSalirEscritorio.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                GestorRed.obtener().cerrar();
                GestorSonido.detenerTodos();
                GestorMusica.obtener().dispose();
                Gdx.app.exit();
            }
        });

        grupoPausaMenu.addActor(btnReanudar);
        grupoPausaMenu.addActor(btnReiniciarCheckpoint);
        grupoPausaMenu.addActor(btnReiniciarNivel);
        grupoPausaMenu.addActor(btnAjustesPausa);
        grupoPausaMenu.addActor(btnMenuPrincipal);
        if (esDesktop) {
            grupoPausaMenu.addActor(btnSalirEscritorio);
        }
        stageUI.addActor(grupoPausaMenu);

        // --- SUBMENÚ DE AJUSTES EN PAUSA ---
        grupoAjustesPausa = new Group();
        grupoAjustesPausa.setSize(VISTA_ANCHO, VISTA_ALTO);
        grupoAjustesPausa.getColor().a = 0f;
        grupoAjustesPausa.setVisible(false);
        grupoAjustesPausa.setTouchable(Touchable.disabled);

        fondoAjustes = new Image(backgroundTexture);
        fondoAjustes.setName("FONDO_AJUSTES_PAUSA");
        fondoAjustes.setSize(VISTA_ANCHO, VISTA_ALTO);
        fondoAjustes.setTouchable(Touchable.disabled);
        grupoAjustesPausa.addActor(fondoAjustes);

        String volTexto = "VOLUMEN MUSICA: " + (int) (ConfiguracionJuego.volumenMusica * 100) + "%";
        String vsyncTexto = "VSYNC: " + (ConfiguracionJuego.vsync ? "ACTIVADO" : "DESACTIVADO");
        String pantallaTexto = "MODO: " + (ConfiguracionJuego.pantallaCompleta ? "PANTALLA COMPLETA" : "VENTANA");

        btnPausaVolumen = crearBoton(
            volTexto,
            FUENTE_PAUSA_VOLUMEN,
            TAMANO_FUENTE_PAUSA_VOLUMEN,
            POS_PAUSA_VOLUMEN_X,
            POS_PAUSA_VOLUMEN_Y,
            ANCHO_PAUSA_VOLUMEN,
            ALTO_PAUSA_VOLUMEN,
            Align.left,
            false
        );
        btnPausaVolumen.setName("PAUSA_VOLUMEN");

        btnPausaVsync = crearBoton(
            vsyncTexto,
            FUENTE_PAUSA_VSYNC,
            TAMANO_FUENTE_PAUSA_VSYNC,
            POS_PAUSA_VSYNC_X,
            POS_PAUSA_VSYNC_Y,
            ANCHO_PAUSA_VSYNC,
            ALTO_PAUSA_VSYNC,
            Align.left,
            false
        );
        btnPausaVsync.setName("PAUSA_VSYNC");

        btnPausaPantalla = crearBoton(
            pantallaTexto,
            FUENTE_PAUSA_PANTALLA,
            TAMANO_FUENTE_PAUSA_PANTALLA,
            POS_PAUSA_PANTALLA_X,
            POS_PAUSA_PANTALLA_Y,
            ANCHO_PAUSA_PANTALLA,
            ALTO_PAUSA_PANTALLA,
            Align.left,
            false
        );
        btnPausaPantalla.setName("PAUSA_PANTALLA");

        TextButton btnVolverPausa = crearBoton(
            TEXTO_PAUSA_VOLVER,
            FUENTE_PAUSA_VOLVER,
            TAMANO_FUENTE_PAUSA_VOLVER,
            POS_PAUSA_VOLVER_X,
            POS_PAUSA_VOLVER_Y,
            ANCHO_PAUSA_VOLVER,
            ALTO_PAUSA_VOLVER,
            Align.left,
            true
        );
        btnVolverPausa.setName("PAUSA_VOLVER");

        btnVolverPausa.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                enSubmenuAjustes = false;
                grupoAjustesPausa.setVisible(false);
                grupoPausaMenu.setVisible(true);
                grupoPausaMenu.toFront();
            }
        });

        btnPausaVolumen.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;

                if (ConfiguracionJuego.volumenMusica >= 1.0f) {
                    ConfiguracionJuego.volumenMusica = 0.5f;
                } else if (ConfiguracionJuego.volumenMusica > 0f) {
                    ConfiguracionJuego.volumenMusica = 0.0f;
                } else {
                    ConfiguracionJuego.volumenMusica = 1.0f;
                }

                GestorMusica.obtener().actualizarVolumen();
                actualizarTextosAjustesPausa();
            }
        });

        btnPausaVsync.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                ConfiguracionJuego.vsync = !ConfiguracionJuego.vsync;
                ConfiguracionJuego.aplicar();
                actualizarTextosAjustesPausa();
            }
        });

        btnPausaPantalla.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!enPausa) return;
                ConfiguracionJuego.pantallaCompleta = !ConfiguracionJuego.pantallaCompleta;
                ConfiguracionJuego.aplicar();
                actualizarTextosAjustesPausa();
            }
        });

        grupoAjustesPausa.addActor(btnPausaVolumen);
        grupoAjustesPausa.addActor(btnPausaVsync);
        if (esDesktop) {
            grupoAjustesPausa.addActor(btnPausaPantalla);
        }
        grupoAjustesPausa.addActor(btnVolverPausa);
        stageUI.addActor(grupoAjustesPausa);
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
        estilo.disabledFontColor = Color.GRAY;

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
            return fontUI != null ? fontUI : new BitmapFont();
        }
    }

    private void actualizarDimensionesViewport() {
        float w = stageUI.getViewport().getWorldWidth();
        float h = stageUI.getViewport().getWorldHeight();
        float offsetX = (w - VISTA_ANCHO) * 0.5f;
        float offsetY = (h - VISTA_ALTO) * 0.5f;

        grupoPausaMenu.setPosition(offsetX, offsetY);
        grupoAjustesPausa.setPosition(offsetX, offsetY);

        if (fondoPausa != null) {
            fondoPausa.setBounds(-offsetX, -offsetY, w, h);
        }
        if (fondoAjustes != null) {
            fondoAjustes.setBounds(-offsetX, -offsetY, w, h);
        }
    }

    private void actualizarTextosAjustesPausa() {
        btnPausaVolumen.setText("VOLUMEN MUSICA: " + (int) (ConfiguracionJuego.volumenMusica * 100) + "%");
        btnPausaVsync.setText("VSYNC: " + (ConfiguracionJuego.vsync ? "ACTIVADO" : "DESACTIVADO"));
        btnPausaPantalla.setText("MODO: " + (ConfiguracionJuego.pantallaCompleta ? "PANTALLA COMPLETA" : "VENTANA"));
    }

    public void manejarEntrada() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (enPausa && enSubmenuAjustes) {
                GestorSonido.reproducirMenuVolver();
                enSubmenuAjustes = false;
                grupoAjustesPausa.setVisible(false);
                grupoPausaMenu.setVisible(true);
                grupoPausaMenu.toFront();
            } else {
                alternarPausa();
            }
        }
    }

    public void alternarPausa() {
        enPausa = !enPausa;
        Gdx.input.setOnscreenKeyboardVisible(false);
        stageUI.setKeyboardFocus(null);

        if (enPausa) {
            enSubmenuAjustes = false;
            actualizarDimensionesViewport();
            grupoPausaMenu.setVisible(true);
            grupoPausaMenu.setTouchable(Touchable.enabled);
            grupoPausaMenu.toFront();
            grupoAjustesPausa.setVisible(false);
            grupoAjustesPausa.setTouchable(Touchable.disabled);

            GestorSonido.pausarTodos();

            if (gestorMusica != null) {
                gestorMusica.pausarConFade(DURACION_FADE_PAUSA);
            }
        } else {
            grupoPausaMenu.setTouchable(Touchable.disabled);
            grupoAjustesPausa.setTouchable(Touchable.disabled);
            GestorSonido.reanudarTodos();

            if (gestorMusica != null) {
                gestorMusica.reanudarConFade(DURACION_FADE_IN_HUD);
            }
        }
    }

    public void actualizar(float delta) {
        actualizarDimensionesViewport();

        if (enPausa) {
            progresoPausa = Math.min(1f, progresoPausa + delta / DURACION_FADE_PAUSA);
            progresoHUD = Math.max(0f, progresoHUD - delta / DURACION_FADE_OUT_HUD);
        } else {
            progresoPausa = Math.max(0f, progresoPausa - delta / DURACION_FADE_PAUSA);
            progresoHUD = Math.min(1f, progresoHUD + delta / DURACION_FADE_IN_HUD);
        }

        float alphaPausaSuave = Interpolation.smooth.apply(progresoPausa);

        if (alphaPausaSuave <= 0.005f && !enPausa) {
            grupoPausaMenu.setVisible(false);
            grupoAjustesPausa.setVisible(false);
            grupoPausaMenu.setTouchable(Touchable.disabled);
            grupoAjustesPausa.setTouchable(Touchable.disabled);
            enSubmenuAjustes = false;
        } else {
            grupoPausaMenu.setVisible(!enSubmenuAjustes);
            grupoAjustesPausa.setVisible(enSubmenuAjustes);

            Touchable estadoInteraccion = enPausa ? Touchable.enabled : Touchable.disabled;

            grupoPausaMenu.setTouchable(!enSubmenuAjustes ? estadoInteraccion : Touchable.disabled);
            grupoAjustesPausa.setTouchable(enSubmenuAjustes ? estadoInteraccion : Touchable.disabled);
        }

        grupoPausaMenu.getColor().a = alphaPausaSuave;
        grupoAjustesPausa.getColor().a = alphaPausaSuave;
    }

    public boolean estaEnPausa() {
        return enPausa;
    }

    public float getAlphaHUD() {
        return Interpolation.smooth.apply(MathUtils.clamp(progresoHUD, 0f, 1f));
    }

    public void dispose() {
        GestorSonido.detenerTodos();
        if (logoPausa != null) {
            logoPausa.liberarRecursos();
        }
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
        for (BitmapFont f : fuentesGeneradas) {
            f.dispose();
        }
        fuentesGeneradas.clear();
    }
}
