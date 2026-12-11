package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class CompositorEscena {

    private static final String VERTEX_SHADER =
            "attribute vec4 " + ShaderProgram.POSITION_ATTRIBUTE + ";\n" +
            "attribute vec4 " + ShaderProgram.COLOR_ATTRIBUTE + ";\n" +
            "attribute vec2 " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n" +
            "uniform mat4 u_projTrans;\n" +
            "varying vec4 v_color;\n" +
            "varying vec2 v_texCoords;\n" +
            "void main() {\n" +
            "   v_color = " + ShaderProgram.COLOR_ATTRIBUTE + ";\n" +
            "   v_texCoords = " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n" +
            "   gl_Position = u_projTrans * " + ShaderProgram.POSITION_ATTRIBUTE + ";\n" +
            "}";

    private static final String FRAGMENT_SHADER_GRIS =
            "#ifdef GL_ES\n" +
            "precision mediump float;\n" +
            "#endif\n" +
            "varying vec4 v_color;\n" +
            "varying vec2 v_texCoords;\n" +
            "uniform sampler2D u_texture;\n" +
            "uniform float u_gris;\n" +
            "void main() {\n" +
            "   vec4 texColor = texture2D(u_texture, v_texCoords) * v_color;\n" +
            "   float lum = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));\n" +
            "   gl_FragColor = vec4(mix(texColor.rgb, vec3(lum), u_gris), texColor.a);\n" +
            "}";

    private final OrthographicCamera camaraPantalla;
    private final ShaderProgram shaderGris;

    public CompositorEscena() {
        camaraPantalla = new OrthographicCamera();
        ShaderProgram.pedantic = false;
        shaderGris = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER_GRIS);
        if (!shaderGris.isCompiled()) {
            Gdx.app.error("CompositorEscena", "Error shader gris: " + shaderGris.getLog());
        }
    }

    public void componer(
            SpriteBatch batch,
            TextureRegion textura,
            EfectoDistorsionTemporal efecto,
            int ancho,
            int alto) {
        componer(batch, textura, efecto, 0f, ancho, alto);
    }

    public void componer(
            SpriteBatch batch,
            TextureRegion textura,
            EfectoDistorsionTemporal efecto,
            float intensidadGris,
            int ancho,
            int alto) {

        if (batch == null || textura == null || efecto == null) {
            throw new IllegalArgumentException("El SpriteBatch, la textura y el efecto son obligatorios.");
        }
        if (ancho <= 0 || alto <= 0) {
            return;
        }

        Gdx.gl.glViewport(0, 0, ancho, alto);
        camaraPantalla.setToOrtho(false, ancho, alto);
        camaraPantalla.update();
        batch.setProjectionMatrix(camaraPantalla.combined);

        // Si estamos muertos (intensidadGris > 0), aplicamos el filtro gris; si no, la distorsión normal
        if (intensidadGris > 0.001f && shaderGris.isCompiled()) {
            batch.setShader(shaderGris);
            batch.begin();
            shaderGris.setUniformf("u_gris", intensidadGris);
            batch.draw(textura, 0f, 0f, ancho, alto);
            batch.end();
        } else {
            batch.setShader(efecto.obtenerShader());
            batch.begin();
            efecto.configurarUniformes((float) ancho / alto);
            batch.draw(textura, 0f, 0f, ancho, alto);
            batch.end();
        }

        batch.setShader(null);
    }

    public void dispose() {
        if (shaderGris != null) {
            shaderGris.dispose();
        }
    }
}
