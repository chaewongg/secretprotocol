package com.secretprotocol.hud;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.aegis09.Aegis09;
import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.EditorLayoutF5.DatosElemento;

public class NuevoHUD {

    // --- HUD_BARRA_SALUD ---
    private static final float POS_HUD_BARRA_SALUD_X = 24.0f;
    private static final float POS_HUD_BARRA_SALUD_Y = 605.0f;
    private static final float ANCHO_HUD_BARRA_SALUD = 331.5f;
    private static final float ALTO_HUD_BARRA_SALUD = 58.0f;

    // --- HUD_BARRA_COMBUSTIBLE_AEGIS ---
    private static final float POS_HUD_BARRA_COMBUSTIBLE_AEGIS_X = 195.0f;
    private static final float POS_HUD_BARRA_COMBUSTIBLE_AEGIS_Y = 606.0f;
    private static final float ANCHO_HUD_BARRA_COMBUSTIBLE_AEGIS = 240.0f;
    private static final float ALTO_HUD_BARRA_COMBUSTIBLE_AEGIS = 52.0f;

    // --- HUD_MODULO_HABILIDADES ---
    private static final float POS_HUD_MODULO_HABILIDADES_X = 882.0f;
    private static final float POS_HUD_MODULO_HABILIDADES_Y = 75.0f;
    private static final float ANCHO_HUD_MODULO_HABILIDADES = 372.0f;
    private static final float ALTO_HUD_MODULO_HABILIDADES = 111.0f;

    private Nave jugador;
    private final BitmapFont fuente;
    private final ModuloSaludHUD moduloSalud;
    private final ModuloHabilidadesHUD moduloHabilidades;

    public NuevoHUD(Nave jugador, BitmapFont fuente) {
        this.jugador = jugador;
        this.fuente = fuente;
        this.moduloSalud = new ModuloSaludHUD();
        this.moduloHabilidades = new ModuloHabilidadesHUD();
    }

    public void setJugador(Nave jugador) {
        this.jugador = jugador;
    }

    public void dibujar(SpriteBatch batch, OrthographicCamera camaraUI) {
        if (jugador == null) return;

        EditorLayoutF5 editor = EditorLayoutF5.obtener();

        float origenX = camaraUI.position.x - (camaraUI.viewportWidth * 0.5f);
        float origenY = camaraUI.position.y - (camaraUI.viewportHeight * 0.5f);

        // 1. Barra de salud arriba a la izquierda (editable con F5)
        DatosElemento hudSalud = editor.obtenerElementoHUD(
            "HUD_BARRA_SALUD",
            origenX + POS_HUD_BARRA_SALUD_X,
            origenY + POS_HUD_BARRA_SALUD_Y,
            ANCHO_HUD_BARRA_SALUD,
            ALTO_HUD_BARRA_SALUD
        );
        moduloSalud.dibujar(
            batch,
            jugador,
            fuente,
            hudSalud.x,
            hudSalud.y
        );

        // 2. Barra de combustible de Aegis-09 junto a la barra de salud (editable con F5)
        if (jugador instanceof Aegis09) {
            DatosElemento hudFuel = editor.obtenerElementoHUD(
                "HUD_BARRA_COMBUSTIBLE_AEGIS",
                origenX + POS_HUD_BARRA_COMBUSTIBLE_AEGIS_X,
                origenY + POS_HUD_BARRA_COMBUSTIBLE_AEGIS_Y,
                ANCHO_HUD_BARRA_COMBUSTIBLE_AEGIS,
                ALTO_HUD_BARRA_COMBUSTIBLE_AEGIS
            );

            moduloHabilidades.dibujarFuelBarAegis(
                batch,
                (Aegis09) jugador,
                hudFuel.x,
                hudFuel.y
            );
        }

        // 3. Módulo de botones de habilidades abajo a la derecha (editable con F5)
        boolean esTactil = (Gdx.app.getType() == Application.ApplicationType.Android)
            || ControlesTactilesHUD.FORZAR_EN_ESCRITORIO;

        if (!esTactil) {
            DatosElemento hudHab = editor.obtenerElementoHUD(
                "HUD_MODULO_HABILIDADES",
                origenX + POS_HUD_MODULO_HABILIDADES_X,
                origenY + POS_HUD_MODULO_HABILIDADES_Y,
                ANCHO_HUD_MODULO_HABILIDADES,
                ALTO_HUD_MODULO_HABILIDADES
            );

            moduloHabilidades.dibujar(
                batch,
                jugador,
                hudHab.x,
                hudHab.y
            );
        }
    }

    public void dispose() {
        if (moduloSalud != null) moduloSalud.dispose();
        if (moduloHabilidades != null) moduloHabilidades.dispose();
    }
}