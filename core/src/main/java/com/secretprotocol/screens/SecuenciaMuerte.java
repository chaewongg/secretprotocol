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

import com.secretprotocol.utilities.GestorMusica;

public class SecuenciaMuerte {

    private static final float DURACION_CUENTA = 6.0f;
    private static final float DURACION_FADE_GRIS = 1.2f;
    private static final float DURACION_FADE_MUSICA = 0.8f;

    private static final float POS_MUERTE_TITULO_Y = 395.0f;
    private static final float ALTO_MUERTE_TITULO = 80.0f;
    private static final String TEXTO_MUERTE_TITULO = "¡ERRADICADO!";
    private static final String FUENTE_MUERTE_TITULO = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_MUERTE_TITULO = 48;

    private static final float POS_MUERTE_CUENTA_Y = 342.0f;
    private static final float ALTO_MUERTE_CUENTA = 40.0f;
    private static final String TEXTO_MUERTE_CUENTA = "REAPARECIENDO EN 6 SEGUNDOS...";
    private static final String FUENTE_MUERTE_CUENTA = "HUD/HealthBar/unispace_bd.ttf";
    private static final int TAMANO_MUERTE_CUENTA = 26;

    private final Stage stageUI;
    private final GestorMusica gestorMusica;
    private final Group grupoMuerte;
    private final Label lblTitulo;
    private final Label lblCuenta;

    private final BitmapFont fuenteTitulo;
    private final BitmapFont fuenteCuenta;

    private boolean activa = false;
    private boolean reinicioDisparado = false;
    private float tiempoTranscurrido = 0f;
    private float intensidadGris = 0f;
    private int ultimoSegundoMostrado = -1;

    public SecuenciaMuerte(
            Stage stageUI,
            BitmapFont fontRespaldo,
            GestorMusica gestorMusica) {

        this.stageUI = stageUI;
        this.gestorMusica = gestorMusica;

        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();

        grupoMuerte = new Group();
        grupoMuerte.setSize(ancho, alto);
        grupoMuerte.getColor().a = 0f;
        grupoMuerte.setVisible(false);
        grupoMuerte.setTouchable(Touchable.disabled);

        fuenteTitulo = cargarFuente(FUENTE_MUERTE_TITULO, TAMANO_MUERTE_TITULO, fontRespaldo);
        fuenteCuenta = cargarFuente(FUENTE_MUERTE_CUENTA, TAMANO_MUERTE_CUENTA, fontRespaldo);

        Label.LabelStyle estiloTitulo = new Label.LabelStyle(fuenteTitulo, new Color(0.95f, 0.22f, 0.22f, 1f));
        lblTitulo = new Label(TEXTO_MUERTE_TITULO, estiloTitulo);
        lblTitulo.setAlignment(Align.center);
        lblTitulo.setBounds(0f, POS_MUERTE_TITULO_Y, ancho, ALTO_MUERTE_TITULO);

        Label.LabelStyle estiloCuenta = new Label.LabelStyle(fuenteCuenta, Color.WHITE);
        lblCuenta = new Label(TEXTO_MUERTE_CUENTA, estiloCuenta);
        lblCuenta.setAlignment(Align.center);
        lblCuenta.setBounds(0f, POS_MUERTE_CUENTA_Y, ancho, ALTO_MUERTE_CUENTA);

        grupoMuerte.addActor(lblTitulo);
        grupoMuerte.addActor(lblCuenta);
        stageUI.addActor(grupoMuerte);
    }

    private void sincronizarTamanoViewport() {
        float ancho = stageUI.getViewport().getWorldWidth();
        float alto = stageUI.getViewport().getWorldHeight();
        grupoMuerte.setSize(ancho, alto);
        lblTitulo.setBounds(0f, POS_MUERTE_TITULO_Y, ancho, ALTO_MUERTE_TITULO);
        lblCuenta.setBounds(0f, POS_MUERTE_CUENTA_Y, ancho, ALTO_MUERTE_CUENTA);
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

    public void iniciar() {
        if (activa) {
            return;
        }
        activa = true;
        reinicioDisparado = false;
        tiempoTranscurrido = 0f;
        intensidadGris = 0f;
        ultimoSegundoMostrado = -1;

        sincronizarTamanoViewport();
        grupoMuerte.setVisible(true);
        grupoMuerte.setTouchable(Touchable.disabled);
        grupoMuerte.toFront();

        if (gestorMusica != null) {
            gestorMusica.pausarConFade(DURACION_FADE_MUSICA);
        }
        actualizarTextoCuenta(DURACION_CUENTA);
    }

    public boolean actualizar(float delta) {
        if (!activa) {
            grupoMuerte.setVisible(false);
            grupoMuerte.setTouchable(Touchable.disabled);
            return false;
        }

        sincronizarTamanoViewport();
        grupoMuerte.setTouchable(Touchable.disabled);
        tiempoTranscurrido += delta;

        float progresoGris = MathUtils.clamp(tiempoTranscurrido / DURACION_FADE_GRIS, 0f, 1f);
        intensidadGris = Interpolation.smooth.apply(progresoGris);
        grupoMuerte.getColor().a = intensidadGris;

        float restante = Math.max(0f, DURACION_CUENTA - tiempoTranscurrido);
        actualizarTextoCuenta(restante);

        if (restante <= 0f && !reinicioDisparado) {
            reinicioDisparado = true;
            return true;
        }
        return false;
    }

    private void actualizarTextoCuenta(float restante) {
        int segundos = Math.max(0, (int) Math.ceil(restante));
        if (segundos != ultimoSegundoMostrado) {
            ultimoSegundoMostrado = segundos;
            String unidad = (segundos == 1) ? "SEGUNDO..." : "SEGUNDOS...";
            lblCuenta.setText("REAPARECIENDO EN " + segundos + " " + unidad);
        }
    }

    public boolean estaActiva() {
        return activa;
    }

    public float getIntensidadGris() {
        return intensidadGris;
    }

    public void dispose() {
        if (fuenteTitulo != null) fuenteTitulo.dispose();
        if (fuenteCuenta != null) fuenteCuenta.dispose();
    }
}