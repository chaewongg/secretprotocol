package com.secretprotocol.hud;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderBarraSalud {

    private final ShaderProgram shader;

    private static final String VERTEX_SHADER =
        "attribute vec4 a_position;\n" +
        "attribute vec4 a_color;\n" +
        "attribute vec2 a_texCoord0;\n" +
        "uniform mat4 u_projTrans;\n" +
        "varying vec4 v_color;\n" +
        "varying vec2 v_texCoords;\n" +
        "void main() {\n" +
        "   v_color = a_color;\n" +
        "   v_texCoords = a_texCoord0;\n" +
        "   gl_Position = u_projTrans * a_position;\n" +
        "}";

    private static final String FRAGMENT_SHADER =
        "#ifdef GL_ES\n" +
        "precision mediump float;\n" +
        "#endif\n" +
        "varying vec4 v_color;\n" +
        "varying vec2 v_texCoords;\n" +
        "uniform sampler2D u_texture;\n" +
        "uniform float u_inicio;\n" +
        "uniform float u_progreso;\n" +
        "uniform float u_inclinacion;\n" +
        "void main() {\n" +
        "   float bordeDiagonal = v_texCoords.x - ((1.0 - v_texCoords.y) * u_inclinacion);\n" +
        "   if (bordeDiagonal < u_inicio || bordeDiagonal > u_progreso) {\n" +
        "       discard;\n" +
        "   }\n" +
        "   gl_FragColor = v_color * texture2D(u_texture, v_texCoords);\n" +
        "}";

    public ShaderBarraSalud() {
        ShaderProgram.pedantic = false;
        this.shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
    }

    public ShaderProgram preparar(float inicio, float progreso, float inclinacion) {
        shader.bind();
        shader.setUniformf("u_inicio", inicio);
        shader.setUniformf("u_progreso", progreso);
        shader.setUniformf("u_inclinacion", inclinacion);
        return shader;
    }

    public void dispose() {
        if (shader != null) shader.dispose();
    }
}