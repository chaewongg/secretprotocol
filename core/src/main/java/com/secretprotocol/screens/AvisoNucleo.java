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

public class AvisoNucleo {

    private static final float DURACION_FADE_IN = 0.25f;
    private static final float DURACION_VISIBLE = 2.20f;
    private static final float DURACION_FADE_OUT = 0.55f;
    private static final float DURACION_TOTAL =
        DURACION_FADE_IN + DURACION_VISIBLE + DURACION_FADE_OUT;

    private static final String TEXTO_AVISO = "¡DESTRUYE EL NUCLEO!";
    private static final String FUENTE_AVISO = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_AVISO = 70;

    private static final float ALTO_AVISO = 100f;

    private final Stage stageUI;
    private final Group grupoAviso;
    private final Label lblAviso;
    private final BitmapFont fuenteAviso;

    private boolean yaMostrado = false;
    private boolean activo = false;
    private boolean eventoTemblorPendiente = false;
    private float tiempo = 0f;

    public AvisoNucleo(Stage stageUI, BitmapFont fontRespaldo) {
        this.stageUI = stageUI;
        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();

        grupoAviso = new Group();
        grupoAviso.setSize(ancho, alto);
        grupoAviso.getColor().a = 0f;
        grupoAviso.setVisible(false);
        grupoAviso.setTouchable(Touchable.disabled);

        fuenteAviso = cargarFuente(FUENTE_AVISO, TAMANO_AVISO, fontRespaldo);

        Label.LabelStyle estilo = new Label.LabelStyle(fuenteAviso, new Color(1f, 0.28f, 0.25f, 1f));
        lblAviso = new Label(TEXTO_AVISO, estilo);
        lblAviso.setAlignment(Align.center);
        lblAviso.setBounds(0f, (alto - ALTO_AVISO) * 0.5f, ancho, ALTO_AVISO);

        grupoAviso.addActor(lblAviso);
        stageUI.addActor(grupoAviso);
    }

    private void sincronizarTamanoViewport() {
        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();
        grupoAviso.setSize(ancho, alto);
        lblAviso.setBounds(0f, (alto - ALTO_AVISO) * 0.5f, ancho, ALTO_AVISO);
    }

    private BitmapFont cargarFuente(String ruta, int tamano, BitmapFont respaldo) {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(ruta));
            FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = tamano;
            param.borderWidth = 2f;
            param.borderColor = new Color(0f, 0f, 0f, 0.8f);
            param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿ÁÉÍÓÚáéíóúÑñ";
            BitmapFont generada = generator.generateFont(param);
            generator.dispose();
            return generada;
        } catch (Exception e) {
            return respaldo;
        }
    }

    public void actualizar(float delta, boolean encuentroNucleoActivado) {
        if (encuentroNucleoActivado && !yaMostrado) {
            yaMostrado = true;
            activo = true;
            eventoTemblorPendiente = true;
            tiempo = 0f;
            sincronizarTamanoViewport();
            grupoAviso.setVisible(true);
            grupoAviso.toFront();
        }

        if (!activo) {
            grupoAviso.setVisible(false);
            grupoAviso.setTouchable(Touchable.disabled);
            return;
        }

        sincronizarTamanoViewport();
        grupoAviso.setVisible(true);
        grupoAviso.toFront();
        grupoAviso.setTouchable(Touchable.disabled);
        tiempo += delta;

        if (tiempo >= DURACION_TOTAL) {
            activo = false;
            grupoAviso.setVisible(false);
            grupoAviso.getColor().a = 0f;
            return;
        }

        float alpha;
        if (tiempo < DURACION_FADE_IN) {
            alpha = Interpolation.smooth.apply(MathUtils.clamp(tiempo / DURACION_FADE_IN, 0f, 1f));
        } else if (tiempo < DURACION_FADE_IN + DURACION_VISIBLE) {
            alpha = 1f;
        } else {
            float tOut = (tiempo - DURACION_FADE_IN - DURACION_VISIBLE) / DURACION_FADE_OUT;
            alpha = 1f - Interpolation.smooth.apply(MathUtils.clamp(tOut, 0f, 1f));
        }

        grupoAviso.getColor().a = alpha;
    }

    public boolean consumirEventoTemblor() {
        if (eventoTemblorPendiente) {
            eventoTemblorPendiente = false;
            return true;
        }
        return false;
    }

    public void dispose() {
        if (fuenteAviso != null) {
            fuenteAviso.dispose();
        }
    }
}