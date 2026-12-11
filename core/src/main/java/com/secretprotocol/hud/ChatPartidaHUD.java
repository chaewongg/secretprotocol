package com.secretprotocol.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.utilities.ConfiguracionJuego;

public class ChatPartidaHUD {

    private static final int MAX_LINEAS = 5;
    private static final float TIEMPO_VISIBLE = 7.5f;

    private static class EntradaChat {
        final String texto;
        final Color color;
        float tiempoRestante;

        EntradaChat(String texto, Color color) {
            this.texto = texto;
            this.color = color;
            this.tiempoRestante = TIEMPO_VISIBLE;
        }
    }

    private final Stage stage;
    private final BitmapFont fuente;
    private final Array<EntradaChat> mensajes = new Array<>();
    private final Array<Label> etiquetas = new Array<>();

    private Table panelMensajes;
    private Table barraEntrada;
    private TextField campoTexto;
    private TextButton btnToggleChat;
    private Label lblDebugOverlay;

    private Texture texFondoOscuro;
    private Texture texCursor;
    private boolean abierto = false;

    public ChatPartidaHUD(Stage stage, BitmapFont fuente) {
        this.stage = stage;
        this.fuente = fuente;

        texFondoOscuro = crearTextura(new Color(0.05f, 0.08f, 0.14f, 0.78f));
        texCursor = crearTextura(Color.CYAN);

        construirUI();
    }

    private void construirUI() {
        panelMensajes = new Table();
        panelMensajes.setBounds(40f, 455f, 470f, 145f);
        panelMensajes.bottom().left();

        for (int i = 0; i < MAX_LINEAS; i++) {
            Label lbl = new Label("", new Label.LabelStyle(fuente, Color.WHITE));
            lbl.setWrap(true);
            etiquetas.add(lbl);
            panelMensajes.add(lbl).width(460f).left().padBottom(4f).row();
        }
        stage.addActor(panelMensajes);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = fuente;
        btnStyle.fontColor = Color.CYAN;
        btnStyle.up = new TextureRegionDrawable(texFondoOscuro);

        btnToggleChat = new TextButton("CHAT", btnStyle);
        btnToggleChat.setBounds(1120f, 645f, 74f, 54f);
        btnToggleChat.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                alternarChat();
            }
        });
        stage.addActor(btnToggleChat);

        barraEntrada = new Table();
        barraEntrada.setBounds(40f, 405f, 470f, 42f);
        barraEntrada.setBackground(new TextureRegionDrawable(texFondoOscuro));
        barraEntrada.setVisible(false);

        TextField.TextFieldStyle tfStyle = new TextField.TextFieldStyle();
        tfStyle.font = fuente;
        tfStyle.fontColor = Color.WHITE;
        tfStyle.cursor = new TextureRegionDrawable(texCursor);

        campoTexto = new TextField("", tfStyle);
        campoTexto.setMessageText("Mensaje o /debug...");

        TextButton btnEnviar = new TextButton("OK", btnStyle);

        barraEntrada.add(campoTexto).expandX().fill().padLeft(8f);
        barraEntrada.add(btnEnviar).width(60f).fillY();
        stage.addActor(barraEntrada);

        lblDebugOverlay = new Label("", new Label.LabelStyle(fuente, Color.YELLOW));
        lblDebugOverlay.setBounds(40f, 20f, 720f, 65f);
        lblDebugOverlay.setVisible(false);
        stage.addActor(lblDebugOverlay);

        Runnable enviar = () -> {
            String txt = campoTexto.getText();
            if (txt != null && !txt.trim().isEmpty()) {
                String limpio = txt.trim();
                if ("/debug".equalsIgnoreCase(limpio)) {
                    ConfiguracionJuego.alternarModoDebug();
                    mensajes.add(new EntradaChat(
                        "[SISTEMA]: Modo Debug " + (ConfiguracionJuego.modoDebug ? "ACTIVADO" : "DESACTIVADO"),
                        Color.YELLOW
                    ));
                } else {
                    GestorRed.obtener().enviarChat(limpio);
                }
                campoTexto.setText("");
            }
            cerrarChat();
        };

        btnEnviar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                enviar.run();
            }
        });

        campoTexto.setTextFieldListener((tf, c) -> {
            if (c == '\r' || c == '\n') {
                enviar.run();
            }
        });
    }

    public void alternarChat() {
        if (abierto) {
            cerrarChat();
        } else {
            abrirChat();
        }
    }

    public void abrirChat() {
        abierto = true;
        barraEntrada.setVisible(true);
        stage.setKeyboardFocus(campoTexto);
        Gdx.input.setOnscreenKeyboardVisible(true);
    }

    public void cerrarChat() {
        abierto = false;
        barraEntrada.setVisible(false);
        stage.setKeyboardFocus(null);
        Gdx.input.setOnscreenKeyboardVisible(false);
    }

    public boolean estaEscribiendo() {
        return abierto;
    }

    public void actualizar(float delta) {
        if (!abierto && (Gdx.input.isKeyJustPressed(Input.Keys.T) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER))) {
            abrirChat();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            ConfiguracionJuego.alternarModoDebug();
        }

        GestorRed.MensajeChat nuevo;
        while ((nuevo = GestorRed.obtener().siguienteMensajeChat()) != null) {
            Color c = nuevo.esPropio ? Color.CYAN : new Color(0.35f, 0.95f, 0.65f, 1f);
            mensajes.add(new EntradaChat("[" + nuevo.nickname + "]: " + nuevo.texto, c));
            if (mensajes.size > MAX_LINEAS) {
                mensajes.removeIndex(0);
            }
        }

        for (int i = mensajes.size - 1; i >= 0; i--) {
            EntradaChat e = mensajes.get(i);
            e.tiempoRestante -= delta;
            if (e.tiempoRestante <= 0f && !abierto) {
                mensajes.removeIndex(i);
            }
        }

        for (int i = 0; i < MAX_LINEAS; i++) {
            Label lbl = etiquetas.get(i);
            int idxMsg = mensajes.size - MAX_LINEAS + i;
            if (idxMsg >= 0 && idxMsg < mensajes.size) {
                EntradaChat e = mensajes.get(idxMsg);
                float alpha = abierto ? 1f : Math.min(1f, Math.max(0f, e.tiempoRestante / 1.5f));
                lbl.setText(e.texto);
                lbl.setColor(e.color.r, e.color.g, e.color.b, alpha);
            } else {
                lbl.setText("");
            }
        }

        lblDebugOverlay.setVisible(ConfiguracionJuego.modoDebug);
        if (ConfiguracionJuego.modoDebug) {
            GestorRed red = GestorRed.obtener();
            lblDebugOverlay.setText(
                "DEBUG | FPS: " + Gdx.graphics.getFramesPerSecond()
                + " | Red: " + red.getEstadoConexion()
                + " | Jugadores: " + red.getCantidadJugadores()
                + " | Mapa: " + ConfiguracionJuego.getNombreMapaCorto()
            );
        }
    }

    private Texture crearTextura(Color c) {
        Pixmap pm = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pm.setColor(c);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    public void dispose() {
        if (texFondoOscuro != null) texFondoOscuro.dispose();
        if (texCursor != null) texCursor.dispose();
    }
}