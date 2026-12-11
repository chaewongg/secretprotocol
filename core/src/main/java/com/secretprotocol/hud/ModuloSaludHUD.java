package com.secretprotocol.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

import com.secretprotocol.game.Armadura;
import com.secretprotocol.naves.Nave;

public class ModuloSaludHUD {

    private final Texture texturaRellenoSalud;
    private final Texture texturaArmadura;
    private final ShaderBarraSalud shader;
    private BitmapFont fuenteNumeros;
    private boolean fuentePropiaCargada = false;

    private static final String RUTA_TEXTURA_SALUD = "HUD/HealthBar/Barra.png";
    private static final String RUTA_TEXTURA_ARMADURA = "HUD/HealthBar/Barra_Armadura.png";
    private static final String RUTA_FUENTE = "HUD/HealthBar/unispace_bd.ttf";

    private static final float ESCALA_HUD = 0.75f;
    private static final float INCLINACION_DIAGONAL = 0.065f;
    private static final float SEPARACION_DIAGONAL = 0.012f;
    private static final float OPACIDAD_NUMEROS = 0.70f;
    private static final int TAMANO_FUENTE = 22;

    private static final float LIMITE_IZQUIERDO = 0.03f;
    private static final float LIMITE_DERECHO = 0.92f;

    private static final float OFFSET_TEXTO_X = 45f;
    private static final float OFFSET_TEXTO_Y = 30f;

    public ModuloSaludHUD() {
        this.texturaRellenoSalud = new Texture(RUTA_TEXTURA_SALUD);
        this.shader = new ShaderBarraSalud();

        if (Gdx.files.internal(RUTA_TEXTURA_ARMADURA).exists()) {
            this.texturaArmadura = new Texture(RUTA_TEXTURA_ARMADURA);
        } else {
            this.texturaArmadura = null;
        }

        FileHandle archivoFuente = Gdx.files.internal(RUTA_FUENTE);
        if (archivoFuente.exists()) {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(archivoFuente);
            FreeTypeFontParameter parameter = new FreeTypeFontParameter();
            parameter.size = TAMANO_FUENTE;
            parameter.color = new Color(1f, 1f, 1f, OPACIDAD_NUMEROS);
            parameter.magFilter = Texture.TextureFilter.Linear;
            parameter.minFilter = Texture.TextureFilter.Linear;

            this.fuenteNumeros = generator.generateFont(parameter);
            this.fuentePropiaCargada = true;
            generator.dispose();
        }
    }

    public float getAnchoTotal() {
        return texturaRellenoSalud != null ? texturaRellenoSalud.getWidth() * ESCALA_HUD : 320f;
    }

    private float mapearAPosicionVisible(float porcentaje) {
        return LIMITE_IZQUIERDO + (porcentaje * (LIMITE_DERECHO - LIMITE_IZQUIERDO));
    }

    public void dibujar(SpriteBatch batch, Nave nave, BitmapFont fuentePorDefecto, float x, float y) {
        float vidaActual = Math.max(0f, nave.getSalud().getVidaActual());
        float vidaMaxima = Math.max(0f, nave.getSalud().getVidaMaxima());

        Armadura armadura = nave.getArmadura();
        float armaduraActual = Math.max(0f, armadura.getArmaduraActual());
        float armaduraMaxima = Math.max(0f, armadura.getArmaduraBaseMaxima() + armadura.getArmaduraAdicionalMaxima());

        float resistenciaMaxima = vidaMaxima + armaduraMaxima;
        float porcentajeVida = resistenciaMaxima > 0f ? Math.min(1f, vidaActual / resistenciaMaxima) : 0f;
        float porcentajeTotal = resistenciaMaxima > 0f ? Math.min(1f, (vidaActual + armaduraActual) / resistenciaMaxima) : 0f;

        float anchoBarra = texturaRellenoSalud.getWidth() * ESCALA_HUD;
        float altoBarra = texturaRellenoSalud.getHeight() * ESCALA_HUD;

        batch.setColor(0.15f, 0.15f, 0.18f, 0.55f);
        batch.draw(texturaRellenoSalud, x, y, anchoBarra, altoBarra);
        batch.setColor(Color.WHITE);

        float corteVida = 0f;
        if (vidaActual > 0f) {
            corteVida = (porcentajeVida >= 1f) ? 1.15f : mapearAPosicionVisible(porcentajeVida);
            batch.setShader(shader.preparar(-0.20f, corteVida, INCLINACION_DIAGONAL));
            batch.draw(texturaRellenoSalud, x, y, anchoBarra, altoBarra);
            batch.setShader(null);
        }

        if (armaduraActual > 0f) {
            Texture texArm = (texturaArmadura != null) ? texturaArmadura : texturaRellenoSalud;
            float inicioArmadura = (vidaActual > 0f) ? (corteVida + SEPARACION_DIAGONAL) : -0.20f;
            float finArmadura = (porcentajeTotal >= 1f) ? 1.15f : mapearAPosicionVisible(porcentajeTotal);

            if (finArmadura > inicioArmadura) {
                batch.setColor(Color.WHITE);
                batch.setShader(shader.preparar(inicioArmadura, finArmadura, INCLINACION_DIAGONAL));
                batch.draw(texArm, x, y, anchoBarra, altoBarra);
                batch.setShader(null);
            }
        }

        int resActualRedondeada = Math.round(vidaActual + armaduraActual);
        int resMaximaRedondeada = Math.round(resistenciaMaxima);
        String textoSalud = resActualRedondeada + " / " + resMaximaRedondeada;

        BitmapFont fuenteAUsar = fuentePropiaCargada ? fuenteNumeros : fuentePorDefecto;
        fuenteAUsar.setColor(1f, 1f, 1f, OPACIDAD_NUMEROS);
        fuenteAUsar.draw(batch, textoSalud, x + OFFSET_TEXTO_X, y + altoBarra + OFFSET_TEXTO_Y);
        fuenteAUsar.setColor(Color.WHITE);
    }

    public void dispose() {
        if (texturaRellenoSalud != null) texturaRellenoSalud.dispose();
        if (texturaArmadura != null) texturaArmadura.dispose();
        if (shader != null) shader.dispose();
        if (fuentePropiaCargada && fuenteNumeros != null) {
            fuenteNumeros.dispose();
        }
    }
}