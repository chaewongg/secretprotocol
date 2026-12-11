package com.secretprotocol.hud;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ShaderRadial {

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
        "uniform float u_progreso;\n" +
        "const float PI = 3.14159265359;\n" +
        "void main() {\n" +
        "   if (u_progreso <= 0.0) {\n" +
        "       discard;\n" +
        "   }\n" +
        "   if (u_progreso < 1.0) {\n" +
        "       vec2 dir = vec2(v_texCoords.x - 0.5, 0.5 - v_texCoords.y);\n" +
        "       float angulo = atan(dir.x, dir.y);\n" +
        "       if (angulo < 0.0) angulo += 2.0 * PI;\n" +
        "       float normalizado = angulo / (2.0 * PI);\n" +
        "       if (normalizado > u_progreso) {\n" +
        "           discard;\n" +
        "       }\n" +
        "   }\n" +
        "   gl_FragColor = v_color * texture2D(u_texture, v_texCoords);\n" +
        "}";

    public ShaderRadial() {
        ShaderProgram.pedantic = false;
        this.shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
    }

    public ShaderProgram preparar(float progreso) {
        shader.bind();
        shader.setUniformf("u_progreso", Math.max(0f, Math.min(1f, progreso)));
        return shader;
    }

    public void dispose() {
        if (shader != null) shader.dispose();
    }
}