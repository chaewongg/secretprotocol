package com.secretprotocol.screens;

import com.badlogic.gdx.Gdx;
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

import com.secretprotocol.utilities.GestorSonido;

public class SecuenciaInicio {

    public static final float DURACION_CONTEO = 3.0f;
    private static final float DURACION_MENSAJE_FINAL = 1.15f;
    private static final float DURACION_FADE_OUT = 0.35f;

    private static final String TEXTO_ARRANQUE = "¡HAZLOS PEDAZOS!";
    private static final String FUENTE_CONTEO = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_CONTEO = 70;

    private static final float POS_INICIO_Y = 310f;
    private static final float ALTO_INICIO = 100f;

    private final Stage stageUI;
    private final Group grupoInicio;
    private final Label lblConteo;
    private final BitmapFont fuenteConteo;

    private boolean activa = true;
    private boolean faseMensajeFinal = false;
    private boolean eventoTemblorPendiente = false;

    private float tiempoRestante = DURACION_CONTEO;
    private float tiempoMensaje = 0f;
    private int ultimoNumero = -1;

    public SecuenciaInicio(Stage stageUI, BitmapFont fontRespaldo) {
        this.stageUI = stageUI;
        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();

        grupoInicio = new Group();
        grupoInicio.setSize(ancho, alto);
        grupoInicio.setTouchable(Touchable.disabled);

        fuenteConteo = cargarFuente(FUENTE_CONTEO, TAMANO_CONTEO, fontRespaldo);

        Label.LabelStyle estilo = new Label.LabelStyle(fuenteConteo, Color.WHITE);
        lblConteo = new Label("3", estilo);
        lblConteo.setAlignment(Align.center);
        lblConteo.setBounds(0f, POS_INICIO_Y, ancho, ALTO_INICIO);

        grupoInicio.addActor(lblConteo);
        stageUI.addActor(grupoInicio);

        actualizarTexto();
    }

    private void sincronizarTamanoViewport() {
        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();
        grupoInicio.setSize(ancho, alto);
        lblConteo.setBounds(0f, (alto - ALTO_INICIO) * 0.5f, ancho, ALTO_INICIO);
    }

    private BitmapFont cargarFuente(String ruta, int tamano, BitmapFont respaldo) {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(ruta));
            FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = tamano;
            param.borderWidth = 2f;
            param.borderColor = new Color(0.1f, 0.85f, 1f, 0.75f);
            param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿ÁÉÍÓÚáéíóúÑñ";
            BitmapFont generada = generator.generateFont(param);
            generator.dispose();
            return generada;
        } catch (Exception e) {
            return respaldo;
        }
    }

    public void actualizar(float delta) {
        if (!activa) {
            grupoInicio.setVisible(false);
            grupoInicio.setTouchable(Touchable.disabled);
            return;
        }

        sincronizarTamanoViewport();
        grupoInicio.setVisible(true);
        grupoInicio.toFront();
        grupoInicio.setTouchable(Touchable.disabled);

        if (!faseMensajeFinal) {
            tiempoRestante -= delta;

            if (tiempoRestante <= 0f) {
                faseMensajeFinal = true;
                tiempoMensaje = 0f;
                eventoTemblorPendiente = true;
                lblConteo.setText(TEXTO_ARRANQUE);
                lblConteo.setColor(1f, 0.88f, 0.25f, 1f);
                grupoInicio.getColor().a = 1f;
                return;
            }

            actualizarTexto();

            float fraccion = tiempoRestante - (float) Math.floor(tiempoRestante);
            grupoInicio.getColor().a = MathUtils.clamp(0.45f + fraccion * 0.55f, 0.45f, 1f);
        } else {
            tiempoMensaje += delta;

            if (tiempoMensaje >= DURACION_MENSAJE_FINAL) {
                activa = false;
                grupoInicio.setVisible(false);
                grupoInicio.getColor().a = 0f;
                return;
            }

            float inicioFade = DURACION_MENSAJE_FINAL - DURACION_FADE_OUT;
            if (tiempoMensaje > inicioFade) {
                float tOut = (tiempoMensaje - inicioFade) / DURACION_FADE_OUT;
                grupoInicio.getColor().a = 1f - Interpolation.smooth.apply(MathUtils.clamp(tOut, 0f, 1f));
            } else {
                grupoInicio.getColor().a = 1f;
            }
        }
    }

    private void actualizarTexto() {
        int numero = Math.max(1, (int) Math.ceil(tiempoRestante));
        if (numero != ultimoNumero) {
            ultimoNumero = numero;
            lblConteo.setText(String.valueOf(numero));

            float pitch = 1.0f + (3 - numero) * 0.05f;
            GestorSonido.reproducir(
                GestorSonido.SONIDO_HUD_CONTADOR_PANTALLAS,
                0.9f,
                pitch
            );
        }
    }

    public boolean estaBloqueandoJugador() {
        return activa && !faseMensajeFinal;
    }

    public boolean consumirEventoTemblor() {
        if (eventoTemblorPendiente) {
            eventoTemblorPendiente = false;
            return true;
        }
        return false;
    }

    public void dispose() {
        if (fuenteConteo != null) {
            fuenteConteo.dispose();
        }
    }
}