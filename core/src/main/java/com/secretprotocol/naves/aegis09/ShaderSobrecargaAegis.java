package com.secretprotocol.naves.aegis09;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector2;

public class ShaderSobrecargaAegis {

    private static final String VERTEX_SHADER =
        "attribute vec4 " + ShaderProgram.POSITION_ATTRIBUTE + ";\n"
        + "attribute vec4 " + ShaderProgram.COLOR_ATTRIBUTE + ";\n"
        + "attribute vec2 " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n"
        + "uniform mat4 u_projTrans;\n"
        + "varying vec4 v_color;\n"
        + "varying vec2 v_texCoords;\n"
        + "void main() {\n"
        + "   v_color = " + ShaderProgram.COLOR_ATTRIBUTE + ";\n"
        + "   v_texCoords = " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n"
        + "   gl_Position = u_projTrans * " + ShaderProgram.POSITION_ATTRIBUTE + ";\n"
        + "}\n";

    private static final String FRAGMENT_SHADER =
        "#ifdef GL_ES\n"
        + "precision mediump float;\n"
        + "#endif\n"
        + "varying vec4 v_color;\n"
        + "varying vec2 v_texCoords;\n"
        + "uniform sampler2D u_texture;\n"
        + "uniform float u_time;\n"
        + "uniform float u_intensidad;\n"
        + "uniform float u_modo;\n" // 0 = normal, 1 = cargando, 2 = impulsando, 3 = cooldown
        + "uniform vec2 u_dir;\n"
        + "void main() {\n"
        + "   vec2 uv = v_texCoords;\n"
        + "   if (u_modo > 1.5 && u_modo < 2.5) {\n"
        + "       float onda = sin(uv.y * 28.0 - u_time * 26.0) * 0.006 * u_intensidad;\n"
        + "       uv -= normalize(u_dir + vec2(0.0001)) * onda;\n"
        + "   }\n"
        + "   vec4 texColor = texture2D(u_texture, uv) * v_color;\n"
        + "   if (texColor.a <= 0.01) {\n"
        + "       gl_FragColor = texColor;\n"
        + "       return;\n"
        + "   }\n"
        + "   float pulso = 0.5 + 0.5 * sin(u_time * (8.0 + u_intensidad * 14.0));\n"
        + "   vec3 tintColor = vec3(1.0, 0.72, 0.22);\n"
        + "   float mezcla = 0.0;\n"
        + "   if (u_modo > 0.5 && u_modo < 1.5) {\n"
        + "       tintColor = mix(vec3(1.0, 0.78, 0.25), vec3(1.0, 0.32, 0.08), u_intensidad);\n"
        + "       mezcla = (0.22 + 0.22 * pulso) * (0.35 + 0.65 * u_intensidad);\n"
        + "   } else if (u_modo > 1.5 && u_modo < 2.5) {\n"
        + "       tintColor = mix(vec3(1.0, 0.55, 0.15), vec3(0.35, 0.92, 1.0), 0.35);\n"
        + "       mezcla = 0.35 + 0.20 * pulso;\n"
        + "   } else if (u_modo > 2.5) {\n"
        + "       tintColor = vec3(0.95, 0.22, 0.20);\n"
        + "       mezcla = 0.25 + 0.12 * pulso;\n"
        + "   }\n"
        + "   vec3 finalRgb = mix(texColor.rgb, tintColor, clamp(mezcla, 0.0, 0.65));\n"
        + "   gl_FragColor = vec4(finalRgb, texColor.a);\n"
        + "}\n";

    private ShaderProgram shader;
    private float tiempo = 0f;
    private boolean valido = false;

    public ShaderSobrecargaAegis() {
        ShaderProgram.pedantic = false;
        this.shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        this.valido = shader.isCompiled();

        if (!valido) {
            Gdx.app.error(
                "ShaderSobrecargaAegis",
                "Error compilando shader: " + shader.getLog()
            );
        }
    }

    public void actualizar(float delta) {
        this.tiempo += delta;
    }

    public ShaderProgram obtenerYConfigurar(
        HabilidadShiftSobrecargaAegis shift,
        Vector2 direccion
    ) {
        if (!valido || shader == null || shift == null) {
            return null;
        }

        float modo = 0f;
        float intensidad = 0f;

        if (shift.estaImpulsando()) {
            modo = 2f;
            intensidad = 1f;
        } else if (shift.estaCargando()) {
            modo = 1f;
            intensidad = shift.getCargaAcumulada();
        } else if (shift.estaEnCooldown()) {
            modo = 3f;
            intensidad = 1f - shift.getPorcentajeCooldown();
        } else {
            return null;
        }

        float dirX = (direccion != null && !direccion.isZero()) ? direccion.x : 1f;
        float dirY = (direccion != null && !direccion.isZero()) ? direccion.y : 0f;

        shader.bind();
        shader.setUniformf("u_time", tiempo);
        shader.setUniformf("u_intensidad", intensidad);
        shader.setUniformf("u_modo", modo);
        shader.setUniformf("u_dir", dirX, dirY);

        return shader;
    }

    public void dispose() {
        if (shader != null) {
            shader.dispose();
            shader = null;
        }
    }
}