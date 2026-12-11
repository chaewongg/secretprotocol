package com.secretprotocol.screens;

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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.secretprotocol.net.EstadoJugadorRemoto;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.net.ProtocoloRed;
import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class LobbyMultiplayerScreen implements Screen {

    private static final float ANCHO_VIRTUAL = 1920f;
    private static final float ALTO_VIRTUAL = 1080f;

    private final Game game;
    private final Stage stage;
    private final Group rootUI;
    private Image fondoPantalla;
    private final Array<Texture> texturasGeneradas = new Array<>();
    private final Array<BitmapFont> fuentesGeneradas = new Array<>();

    private TextField campoNickname;
    private TextField campoCodigoOIp;
    private Label lblCampoDestino;
    private Label lblEstadoRed;
    private Label lblNaveLocal;
    private final Label[] lblAliados = new Label[3];
    private TextButton btnModoRed;
    private TextButton btnListo;
    private TextButton btnDesplegar;

    private Table tablaMensajesChat;
    private ScrollPane scrollChat;
    private TextField campoChatLobby;
    private BitmapFont fontChat;

    private boolean modoEnLinea = true;
    private boolean listoLocal = false;
    private int cantidadJugadoresAnterior = 1;

    public LobbyMultiplayerScreen(Game game) {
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

        fondoPantalla = new Image(crearTextura(new Color(0.04f, 0.06f, 0.11f, 1f)));
        fondoPantalla.setName("FONDO_LOBBY");
        stage.addActor(fondoPantalla);
        stage.addActor(rootUI);

        stage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                Actor target = event.getTarget();
                if (!(target instanceof TextField)) {
                    cerrarTecladoVirtual();
                }
                return false;
            }
        });

        BitmapFont fontTitulo = crearFuente(52);
        BitmapFont fontNormal = crearFuente(28);
        BitmapFont fontPequena = crearFuente(22);
        fontChat = crearFuente(21);

        Label lblTitulo = crearLabel("SALA COOPERATIVA (MAX. 4 JUGADORES)", fontTitulo, Color.CYAN, 100f, 950f, 880f, 70f, Align.left);
        lblTitulo.setName("TITULO_LOBBY");
        rootUI.addActor(lblTitulo);

        btnModoRed = crearBoton("MODO: EN LÍNEA (INTERNET)", fontNormal, 1120f, 955f, 700f, 60f, false);
        btnModoRed.setName("BTN_MODO_RED");
        rootUI.addActor(btnModoRed);

        rootUI.addActor(crearLabel("PILOTO:", fontPequena, Color.LIGHT_GRAY, 100f, 855f, 300f, 35f, Align.left));
        campoNickname = crearCampoTexto(ConfiguracionJuego.nicknameJugador, fontNormal, 100f, 790f, 420f, 56f);
        campoNickname.setName("CAMPO_NICKNAME");
        rootUI.addActor(campoNickname);

        lblCampoDestino = crearLabel("CÓDIGO DE SALA:", fontPequena, Color.LIGHT_GRAY, 550f, 855f, 450f, 35f, Align.left);
        rootUI.addActor(lblCampoDestino);

        campoCodigoOIp = crearCampoTexto("", fontNormal, 550f, 790f, 420f, 56f);
        campoCodigoOIp.setName("CAMPO_CODIGO_SALA");
        campoCodigoOIp.setMessageText("Ej. K7M9P");
        rootUI.addActor(campoCodigoOIp);

        TextButton btnCrearSala = crearBoton("CREAR SALA", fontNormal, 100f, 700f, 420f, 64f, false);
        btnCrearSala.setName("BTN_CREAR_SALA");
        TextButton btnUnirse = crearBoton("UNIRSE A SALA", fontNormal, 550f, 700f, 420f, 64f, false);
        btnUnirse.setName("BTN_UNIRSE_SALA");
        rootUI.addActor(btnCrearSala);
        rootUI.addActor(btnUnirse);

        lblEstadoRed = crearLabel("Listo para crear o unirte a una sala en línea", fontPequena, Color.GOLD, 100f, 635f, 920f, 45f, Align.left);
        lblEstadoRed.setName("LBL_ESTADO_RED");
        rootUI.addActor(lblEstadoRed);

        rootUI.addActor(crearLabel("TU NAVE:", fontPequena, Color.LIGHT_GRAY, 100f, 540f, 400f, 35f, Align.left));
        TextButton btnKairax = crearBoton("KAIRAX", fontNormal, 100f, 465f, 250f, 60f, false);
        TextButton btnAegis = crearBoton("AEGIS-09", fontNormal, 370f, 465f, 270f, 60f, false);
        TextButton btnSeraph = crearBoton("SERAPH-M12", fontNormal, 660f, 465f, 310f, 60f, false);
        rootUI.addActor(btnKairax);
        rootUI.addActor(btnAegis);
        rootUI.addActor(btnSeraph);

        lblNaveLocal = crearLabel("Seleccionada: " + ConfiguracionJuego.naveSeleccionada, fontNormal, Color.WHITE, 100f, 395f, 700f, 45f, Align.left);
        lblNaveLocal.setName("LBL_NAVE_LOCAL");
        rootUI.addActor(lblNaveLocal);

        Color colorEsperando = new Color(0.25f, 0.95f, 0.65f, 0.75f);
        for (int i = 0; i < lblAliados.length; i++) {
            float posY = 320f - (i * 55f);
            lblAliados[i] = crearLabel(
                "ALIADO " + (i + 1) + ": Esperando conexión...",
                fontNormal,
                colorEsperando,
                100f,
                posY,
                920f,
                45f,
                Align.left
            );
            lblAliados[i].setName("LBL_ALIADO_" + (i + 1));
            rootUI.addActor(lblAliados[i]);
        }

        construirPanelChatLobby(fontPequena, fontNormal);

        TextButton btnVolver = crearBoton("VOLVER", fontNormal, 100f, 75f, 240f, 65f, true);
        btnVolver.setName("BTN_VOLVER");
        btnListo = crearBoton("MARCAR LISTO", fontNormal, 1040f, 75f, 360f, 65f, false);
        btnListo.setName("BTN_LISTO");
        btnDesplegar = crearBoton("DESPLEGAR", fontNormal, 1430f, 75f, 390f, 65f, false);
        btnDesplegar.setName("BTN_DESPLEGAR");
        btnDesplegar.setVisible(false);

        rootUI.addActor(btnVolver);
        rootUI.addActor(btnListo);
        rootUI.addActor(btnDesplegar);

        btnModoRed.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                GestorRed.obtener().cerrar();
                modoEnLinea = !modoEnLinea;
                listoLocal = false;
                cantidadJugadoresAnterior = 1;
                btnListo.setText("MARCAR LISTO");

                if (modoEnLinea) {
                    btnModoRed.setText("MODO: EN LÍNEA (INTERNET)");
                    lblCampoDestino.setText("CÓDIGO DE SALA:");
                    campoCodigoOIp.setText("");
                    campoCodigoOIp.setMessageText("Ej. K7M9P");
                } else {
                    btnModoRed.setText("MODO: RED LOCAL (LAN)");
                    lblCampoDestino.setText("IP DEL ANFITRIÓN:");
                    campoCodigoOIp.setText("127.0.0.1");
                    campoCodigoOIp.setMessageText("192.168.1.X");
                }
            }
        });

        campoNickname.setTextFieldListener((textField, c) -> {
            actualizarNickname();
            if (GestorRed.obtener().isConectado()) {
                enviarPresentacionCompleta();
            }
            if (c == '\r' || c == '\n') {
                cerrarTecladoVirtual();
            }
        });

        campoCodigoOIp.setTextFieldListener((textField, c) -> {
            if (c == '\r' || c == '\n') {
                cerrarTecladoVirtual();
            }
        });

        btnCrearSala.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                actualizarNickname();
                listoLocal = false;
                cantidadJugadoresAnterior = 1;
                btnListo.setText("MARCAR LISTO");
                agregarMensajeSistema("Creando sala...");

                if (modoEnLinea) {
                    GestorRed.obtener().crearSalaOnline(
                        GestorRed.SERVIDOR_RELAY_DEFECTO,
                        GestorRed.PUERTO_RELAY_DEFECTO
                    );
                } else {
                    GestorRed.obtener().iniciarHost(ProtocoloRed.PUERTO_DEFECTO);
                }
            }
        });

        btnUnirse.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                actualizarNickname();
                listoLocal = false;
                cantidadJugadoresAnterior = 1;
                btnListo.setText("MARCAR LISTO");
                agregarMensajeSistema("Conectando a la sala...");

                if (modoEnLinea) {
                    GestorRed.obtener().unirseSalaOnline(
                        GestorRed.SERVIDOR_RELAY_DEFECTO,
                        GestorRed.PUERTO_RELAY_DEFECTO,
                        campoCodigoOIp.getText()
                    );
                } else {
                    GestorRed.obtener().conectarACliente(
                        campoCodigoOIp.getText(),
                        ProtocoloRed.PUERTO_DEFECTO
                    );
                }
            }
        });

        btnKairax.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                seleccionarNave("KAIRAX");
            }
        });

        btnAegis.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                seleccionarNave("AEGIS09");
            }
        });

        btnSeraph.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                seleccionarNave("SERAPHM12");
            }
        });

        btnListo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                actualizarNickname();
                listoLocal = !listoLocal;
                btnListo.setText(listoLocal ? "LISTO [OK]" : "MARCAR LISTO");
                enviarPresentacionCompleta();
            }
        });

        btnDesplegar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                GestorRed red = GestorRed.obtener();
                if (red.isEsHost() && red.isConectado()) {
                    actualizarNickname();
                    enviarPresentacionCompleta();
                    ConfiguracionJuego.seleccionarModoAventura();
                    String mapa = ConfiguracionJuego.obtenerMapaActual();
                    red.enviar(ProtocoloRed.inicio(mapa));
                    iniciarPartidaCooperativa();
                }
            }
        });

        btnVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarTecladoVirtual();
                volverAlMenu();
            }
        });

        reubicarSegunViewport();
    }

    private void cerrarTecladoVirtual() {
        stage.setKeyboardFocus(null);
        Gdx.input.setOnscreenKeyboardVisible(false);
    }

    private void reubicarSegunViewport() {
        float w = stage.getViewport().getWorldWidth();
        float h = stage.getViewport().getWorldHeight();
        if (fondoPantalla != null) {
            fondoPantalla.setBounds(0f, 0f, w, h);
        }
        rootUI.setPosition((w - ANCHO_VIRTUAL) * 0.5f, (h - ALTO_VIRTUAL) * 0.5f);
    }

    private void construirPanelChatLobby(BitmapFont fontPequena, BitmapFont fontNormal) {
        float chatX = 1040f;
        float chatY = 185f;
        float chatW = 780f;
        float chatH = 665f;

        rootUI.addActor(crearLabel("CANAL DE COMUNICACIÓN DEL ESCUADRÓN:", fontPequena, Color.CYAN, chatX, chatY + chatH + 10f, chatW, 35f, Align.left));

        Table contenedorChat = new Table();
        contenedorChat.setName("PANEL_CHAT_LOBBY");
        contenedorChat.setBounds(chatX, chatY + 72f, chatW, chatH - 72f);
        contenedorChat.setBackground(new TextureRegionDrawable(crearTextura(new Color(0.07f, 0.10f, 0.17f, 0.92f))));

        tablaMensajesChat = new Table();
        tablaMensajesChat.top().left();
        tablaMensajesChat.pad(14f);

        scrollChat = new ScrollPane(tablaMensajesChat);
        scrollChat.setFadeScrollBars(false);
        scrollChat.setScrollingDisabled(true, false);

        contenedorChat.add(scrollChat).expand().fill();
        rootUI.addActor(contenedorChat);

        campoChatLobby = crearCampoTexto("", fontChat, chatX, chatY, chatW - 185f, 58f);
        campoChatLobby.setName("CAMPO_CHAT_LOBBY");
        campoChatLobby.setMessageText("Escribe un mensaje al equipo...");
        rootUI.addActor(campoChatLobby);

        TextButton btnEnviarChat = crearBoton("ENVIAR", fontNormal, chatX + chatW - 170f, chatY, 170f, 58f, false);
        btnEnviarChat.setName("BTN_ENVIAR_CHAT");
        rootUI.addActor(btnEnviarChat);

        Runnable enviarAccion = () -> {
            String texto = campoChatLobby.getText();
            if (texto != null && !texto.trim().isEmpty()) {
                actualizarNickname();
                GestorRed.obtener().enviarChat(texto);
                campoChatLobby.setText("");
            }
            cerrarTecladoVirtual();
        };

        btnEnviarChat.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                enviarAccion.run();
            }
        });

        campoChatLobby.setTextFieldListener((textField, c) -> {
            if (c == '\r' || c == '\n') {
                enviarAccion.run();
            }
        });

        agregarMensajeSistema("Canal táctico listo. Únete o crea una sala para chatear.");
    }

    private void agregarMensajeSistema(String texto) {
        if (tablaMensajesChat == null) return;
        Label lbl = new Label("[SISTEMA]: " + texto, new Label.LabelStyle(fontChat, Color.GRAY));
        lbl.setWrap(true);
        tablaMensajesChat.add(lbl).width(730f).left().padBottom(8f).row();
        scrollChat.layout();
        scrollChat.setScrollPercentY(1f);
    }

    private void agregarLineaChat(GestorRed.MensajeChat msg) {
        if (tablaMensajesChat == null || msg == null) return;
        Color colorNombre = msg.esPropio ? Color.CYAN : new Color(0.35f, 0.95f, 0.65f, 1f);
        String encabezado = "[" + msg.nickname + " - " + msg.nave + "]: " + msg.texto;
        Label lbl = new Label(encabezado, new Label.LabelStyle(fontChat, colorNombre));
        lbl.setWrap(true);
        tablaMensajesChat.add(lbl).width(730f).left().padBottom(8f).row();
        scrollChat.layout();
        scrollChat.setScrollPercentY(1f);
    }

    private void actualizarNickname() {
        String limpio = campoNickname.getText() != null ? campoNickname.getText().trim() : "";
        if (limpio.isEmpty()) {
            ConfiguracionJuego.nicknameJugador = "PILOTO " + GestorRed.obtener().getMiIdJugador();
        } else {
            ConfiguracionJuego.nicknameJugador = limpio;
        }
    }

    private void enviarPresentacionCompleta() {
        GestorRed red = GestorRed.obtener();
        if (!red.isConectado()) return;
        red.enviar(ProtocoloRed.hola(ConfiguracionJuego.nicknameJugador, ConfiguracionJuego.naveSeleccionada));
        red.enviar(ProtocoloRed.nave(ConfiguracionJuego.naveSeleccionada));
        red.enviar(ProtocoloRed.listo(listoLocal));
    }

    private void seleccionarNave(String idNave) {
        ConfiguracionJuego.naveSeleccionada = idNave;
        lblNaveLocal.setText("Seleccionada: " + idNave);
        GestorRed.obtener().enviar(ProtocoloRed.nave(idNave));
    }

    private void procesarMensajesRed() {
        GestorRed red = GestorRed.obtener();
        Map<Integer, EstadoJugadorRemoto> mapaRemotos = red.getMapaRemotos();

        GestorRed.MensajeChat msgChat;
        while ((msgChat = red.siguienteMensajeChat()) != null) {
            agregarLineaChat(msgChat);
        }

        int cantidadActual = red.getCantidadJugadores();
        if (cantidadActual > cantidadJugadoresAnterior) {
            actualizarNickname();
            enviarPresentacionCompleta();
        }
        cantidadJugadoresAnterior = cantidadActual;

        String msg;
        while ((msg = red.siguienteMensaje()) != null) {
            int idOrigen = ProtocoloRed.extraerIdOrigen(msg);
            String[] p = ProtocoloRed.dividir(msg);
            if (p.length == 0) continue;

            EstadoJugadorRemoto remoto = idOrigen > 0 ? mapaRemotos.get(idOrigen) : null;
            if (remoto == null && idOrigen > 0 && !ProtocoloRed.SALIR.equals(p[0])) {
                remoto = new EstadoJugadorRemoto(idOrigen);
                remoto.conectado = true;
                mapaRemotos.put(idOrigen, remoto);
            }

            switch (p[0]) {
                case ProtocoloRed.HOLA:
                    if (remoto != null) {
                        remoto.idJugador = idOrigen;
                        remoto.conectado = true;
                        if (p.length >= 2 && !p[1].isEmpty()) {
                            remoto.nickname = p[1];
                        }
                        if (p.length >= 3 && !p[2].isEmpty()) {
                            remoto.nave = p[2];
                        }
                    }
                    break;
                case ProtocoloRed.NAVE:
                    if (remoto != null && p.length >= 2) {
                        remoto.nave = p[1];
                    }
                    break;
                case ProtocoloRed.LISTO:
                    if (remoto != null && p.length >= 2) {
                        remoto.listo = "1".equals(p[1]);
                    }
                    break;
                case ProtocoloRed.INICIO:
                    if (p.length >= 2) {
                        ConfiguracionJuego.mapaSeleccionado = p[1];
                    }
                    iniciarPartidaCooperativa();
                    return;
                default:
                    break;
            }
        }

        if (modoEnLinea) {
            lblEstadoRed.setText("Estado: " + red.getEstadoConexion());
        } else {
            lblEstadoRed.setText("Estado: " + red.getEstadoConexion() + "  |  Tu IP LAN: " + GestorRed.obtenerIpLocal());
        }

        List<Integer> idsOrdenados = new ArrayList<>(mapaRemotos.keySet());
        Collections.sort(idsOrdenados);

        boolean todosAliadosListos = !idsOrdenados.isEmpty();
        Color colorConectado = new Color(0.25f, 0.95f, 0.65f, 1f);
        Color colorEsperando = new Color(0.25f, 0.95f, 0.65f, 0.55f);

        for (int i = 0; i < lblAliados.length; i++) {
            if (i < idsOrdenados.size()) {
                int idPiloto = idsOrdenados.get(i);
                EstadoJugadorRemoto r = mapaRemotos.get(idPiloto);
                String nombrePiloto = (r.nickname != null && !r.nickname.isEmpty())
                    ? r.nickname
                    : ("PILOTO " + idPiloto);

                lblAliados[i].setColor(colorConectado);
                lblAliados[i].setText(
                    "ALIADO " + (i + 1) + " [P" + idPiloto + "]: " + nombrePiloto
                    + "  |  Nave: " + r.nave
                    + "  |  " + (r.listo ? "LISTO" : "Preparándose...")
                );

                if (!r.listo) {
                    todosAliadosListos = false;
                }
            } else {
                lblAliados[i].setColor(colorEsperando);
                lblAliados[i].setText("ALIADO " + (i + 1) + ": Esperando conexión...");
            }
        }

        btnDesplegar.setVisible(red.isEsHost() && red.isConectado() && listoLocal && todosAliadosListos);
    }

    private void iniciarPartidaCooperativa() {
        if (GestorTransiciones.obtener().estaEnTransicion()) return;
        cerrarTecladoVirtual();
        GestorTransiciones.obtener().cambiarPantalla(
            game,
            this,
            new JuegoScreen(game, null)
        );
    }

    private void volverAlMenu() {
        if (GestorTransiciones.obtener().estaEnTransicion()) return;
        cerrarTecladoVirtual();
        GestorRed.obtener().cerrar();
        GestorTransiciones.obtener().cambiarPantalla(
            game,
            this,
            new MenuPrincipalScreen(game, true)
        );
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            volverAlMenu();
            return;
        }

        procesarMensajesRed();

        Gdx.gl.glClearColor(0.04f, 0.06f, 0.11f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();

        EditorLayoutF5.obtener().actualizarYDibujarEnStage("LobbyMultiplayerScreen", stage, delta);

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
        for (Texture t : texturasGeneradas) t.dispose();
        for (BitmapFont f : fuentesGeneradas) f.dispose();
    }

    private BitmapFont crearFuente(int tamano) {
        try {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(
                Gdx.files.internal("HUD/HealthBar/unispace_bd.ttf")
            );
            FreeTypeFontGenerator.FreeTypeFontParameter param =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = tamano;
            param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿ÁÉÍÓÚáéíóúÑñ";
            BitmapFont font = gen.generateFont(param);
            gen.dispose();
            fuentesGeneradas.add(font);
            return font;
        } catch (Exception e) {
            BitmapFont fallback = new BitmapFont();
            fuentesGeneradas.add(fallback);
            return fallback;
        }
    }

    private Label crearLabel(String texto, BitmapFont font, Color color, float x, float y, float w, float h, int align) {
        Label lbl = new Label(texto, new Label.LabelStyle(font, color));
        lbl.setAlignment(align);
        lbl.setBounds(x, y, w, h);
        return lbl;
    }

    private TextButton crearBoton(String texto, BitmapFont font, float x, float y, float w, float h, boolean esVolver) {
        TextButtonStyle style = new TextButtonStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.overFontColor = Color.CYAN;
        TextButton btn = new TextButton(texto, style);
        btn.setBounds(x, y, w, h);
        GestorSonido.conectarSonidosBoton(btn, esVolver);
        return btn;
    }

    private TextField crearCampoTexto(String inicial, BitmapFont font, float x, float y, float w, float h) {
        TextFieldStyle style = new TextFieldStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.background = new TextureRegionDrawable(crearTextura(new Color(0.10f, 0.14f, 0.22f, 0.95f)));
        style.cursor = new TextureRegionDrawable(crearTextura(Color.CYAN));
        style.selection = new TextureRegionDrawable(crearTextura(new Color(0f, 0.7f, 0.9f, 0.4f)));

        TextField field = new TextField(inicial, style);
        field.setBounds(x, y, w, h);
        return field;
    }

    private Texture crearTextura(Color c) {
        Pixmap pm = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pm.setColor(c);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        texturasGeneradas.add(tex);
        return tex;
    }
}