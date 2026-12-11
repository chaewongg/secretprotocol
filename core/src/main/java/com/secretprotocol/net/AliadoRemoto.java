package com.secretprotocol.net;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.secretprotocol.naves.aegis09.AegisQVisual;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.game.AudioMotorNave;
import com.secretprotocol.utilities.GifAnimation;

public class AliadoRemoto {

    private static final String RUTA_GIF_EXPLOSION = "textures/Nave/ExplocionNave.gif";
    private static final float VELOCIDAD_ANIMACION_EXPLOSION = 4.5f;
    private static final float ESCALA_EXPLOSION_NAVE = 1.85f;

    private static final float SOMBRA_X = -7f;
    private static final float SOMBRA_Y = -9f;
    private static final float SOMBRA_ALPHA = 0.35f;

    private static final String VERTEX_SHADER_AEGIS =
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

    private static final String FRAGMENT_SHADER_AEGIS =
        "#ifdef GL_ES\n"
        + "precision mediump float;\n"
        + "#endif\n"
        + "varying vec4 v_color;\n"
        + "varying vec2 v_texCoords;\n"
        + "uniform sampler2D u_texture;\n"
        + "uniform float u_time;\n"
        + "uniform float u_intensidad;\n"
        + "uniform float u_modo;\n"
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

    private String naveCargada = "";
    private GifAnimation animacionReposo;
    private GifAnimation animacionMovimiento;
    private float tamanio = 41f;

    private final GifAnimation animacionExplosion;
    private boolean explotandoMuerte = false;
    private boolean estabaVivoAnterior = true;
    private final Vector2 posicionExplosion = new Vector2();

    // Efectos reales de Aegis-09
    private final AegisQVisual efectosQAegis = new AegisQVisual();
    private float progresoMatrizAegis = 0f;
    private ShaderProgram shaderSobrecargaAegis;
    private float tiempoShader = 0f;

    // Preparación de rebobinado de Kairax
    private float tiempoPrepRebobinado = 0f;

    private final Texture pixelBlanco;
    private final GlyphLayout layoutTexto = new GlyphLayout();
    private final Vector2 centro = new Vector2();
    private final Vector2 dirApuntadoTemp = new Vector2(1f, 0f);
    private final AudioMotorNave audioMotorRemoto = new AudioMotorNave();
    private final Vector2 posicionAnteriorAudio = new Vector2();
    private final Vector2 velocidadAudioRemota = new Vector2();
    private final Vector2 entradaAudioRemota = new Vector2();
    private boolean posicionAudioInicializada;

    public AliadoRemoto(String idNave) {
        cargarSpritesNave(idNave);

        this.animacionExplosion = Gdx.files.internal(RUTA_GIF_EXPLOSION).exists()
            ? new GifAnimation(RUTA_GIF_EXPLOSION, false)
            : null;

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        this.pixelBlanco = new Texture(pm);
        pm.dispose();

        ShaderProgram.pedantic = false;
        this.shaderSobrecargaAegis = new ShaderProgram(VERTEX_SHADER_AEGIS, FRAGMENT_SHADER_AEGIS);
    }

    private void cargarSpritesNave(String idNave) {
        String id = (idNave == null || idNave.isEmpty()) ? "KAIRAX" : idNave;
        if (id.equals(naveCargada) && animacionReposo != null) {
            return;
        }
        this.naveCargada = id;

        String rutaReposo;
        String rutaMovimiento;

        if ("AEGIS09".equals(id)) {
            rutaReposo = "textures/Aegis09/Aegis09sin fuego1.gif";
            rutaMovimiento = "textures/Aegis09/Aegis09.gif";
            this.tamanio = 58f;
        } else if ("SERAPHM12".equals(id)) {
            rutaReposo = "textures/Seraphm12/Seraphm12sinfuego.gif";
            rutaMovimiento = "textures/Seraphm12/Seraphm12.gif";
            this.tamanio = 53f;
        } else {
            rutaReposo = "textures/Kairax/Kairaxsin fuego1.gif";
            rutaMovimiento = "textures/Kairax/Kairax4.gif";
            this.tamanio = 41f;
        }

        this.animacionReposo = new GifAnimation(rutaReposo);
        this.animacionMovimiento = new GifAnimation(rutaMovimiento);
    }

    public void iniciarImpactoQAegis(float impactoX, float impactoY) {
        efectosQAegis.iniciarImpacto(new Vector2(impactoX, impactoY));
    }

    public void actualizar(float delta, EstadoJugadorRemoto estado) {
        if (estado == null || !estado.conectado) return;

        cargarSpritesNave(estado.nave);
        if (!posicionAudioInicializada) {
            posicionAnteriorAudio.set(estado.posicionActual);
            posicionAudioInicializada = true;
        }
        estado.interpolar(delta);
        tiempoShader += delta;

        efectosQAegis.actualizar(delta);

        // Interpolación suave de la Matriz de Defensa de Aegis-09 (E)
        float objetivoMatriz = ("AEGIS09".equals(estado.nave) && estado.matrizAegisActiva) ? 1f : 0f;
        float velMatriz = objetivoMatriz > 0.5f ? 13.5f : 18f;
        progresoMatrizAegis = MathUtils.lerp(progresoMatrizAegis, objetivoMatriz, Math.min(1f, velMatriz * delta));
        if (Math.abs(progresoMatrizAegis - objetivoMatriz) < 0.005f) {
            progresoMatrizAegis = objetivoMatriz;
        }

        // Preparación de rebobinado de Kairax (E)
        if ("KAIRAX".equals(estado.nave) && estado.preparandoRebobinadoKairax) {
            tiempoPrepRebobinado += delta;
        } else {
            tiempoPrepRebobinado = 0f;
        }

        boolean vivoAhora = estado.inicializado && estado.vidaActual > 0f && !estado.caido;
        if (delta > 0f) {
            velocidadAudioRemota.set(estado.posicionActual)
                .sub(posicionAnteriorAudio)
                .scl(1f / delta);
            entradaAudioRemota.set(estado.moviendo ? velocidadAudioRemota : Vector2.Zero);
            audioMotorRemoto.actualizar(
                delta, vivoAhora, false, velocidadAudioRemota,
                1500f, entradaAudioRemota
            );
            posicionAnteriorAudio.set(estado.posicionActual);
        }

        if (estabaVivoAnterior && !vivoAhora && estado.inicializado) {
            explotandoMuerte = true;
            posicionExplosion.set(
                estado.posicionActual.x + tamanio / 2f,
                estado.posicionActual.y + tamanio / 2f
            );
            if (animacionExplosion != null) {
                animacionExplosion.reiniciar();
            }
            GestorSonido.reproducir(GestorSonido.SONIDO_EXPLOSION, 0.9f, 1.0f);
        }
        estabaVivoAnterior = vivoAhora;

        if (explotandoMuerte) {
            if (animacionExplosion != null) {
                animacionExplosion.actualizar(delta * VELOCIDAD_ANIMACION_EXPLOSION);
                if (animacionExplosion.estaTerminado()) {
                    explotandoMuerte = false;
                }
            } else {
                explotandoMuerte = false;
            }
        }

        if (vivoAhora) {
            if (estado.moviendo) {
                animacionMovimiento.actualizar(delta);
            } else {
                animacionReposo.actualizar(delta);
            }
        }
    }

    public void dibujar(SpriteBatch batch, EstadoJugadorRemoto estado, BitmapFont font) {
        if (estado == null || !estado.conectado || !estado.inicializado) return;

        if (explotandoMuerte && animacionExplosion != null) {
            Texture frameExp = animacionExplosion.obtenerFotogramaActual();
            float tamExp = tamanio * ESCALA_EXPLOSION_NAVE;
            batch.setColor(Color.WHITE);
            batch.draw(
                frameExp,
                posicionExplosion.x - tamExp / 2f,
                posicionExplosion.y - tamExp / 2f,
                tamExp,
                tamExp
            );
        }

        if (estado.vidaActual <= 0f || estado.caido || !estado.visible) return;

        Texture texturaActual = estado.moviendo
            ? animacionMovimiento.obtenerFotogramaActual()
            : animacionReposo.obtenerFotogramaActual();

        float x = estado.posicionActual.x;
        float y = estado.posicionActual.y;
        float angulo = estado.angulo;
        float escalaVisual = Math.max(0.5f, estado.escala);
        float alphaVisual = MathUtils.clamp(estado.alpha, 0f, 1f);
        float despY = estado.desplazamientoY;

        // 1. Sombra proyectada en el suelo (no se eleva, igual que Nave.dibujar)
        batch.setColor(0f, 0f, 0f, SOMBRA_ALPHA * alphaVisual);
        dibujarTextura(batch, texturaActual, x + SOMBRA_X, y + SOMBRA_Y, angulo, 1f);

        // 2. Aplicar shader de sobrecarga si es Aegis-09 con Shift activo/cargando/cooldown
        ShaderProgram shaderPrevio = batch.getShader();
        boolean usandoShaderAegis = false;
        if ("AEGIS09".equals(estado.nave)
                && estado.modoShaderAegis > 0
                && shaderSobrecargaAegis != null
                && shaderSobrecargaAegis.isCompiled()) {

            float rad = (angulo + 90f) * MathUtils.degreesToRadians;
            batch.setShader(shaderSobrecargaAegis);
            shaderSobrecargaAegis.setUniformf("u_time", tiempoShader);
            shaderSobrecargaAegis.setUniformf("u_intensidad", estado.intensidadShaderAegis);
            shaderSobrecargaAegis.setUniformf("u_modo", (float) estado.modoShaderAegis);
            shaderSobrecargaAegis.setUniformf("u_dir", MathUtils.cos(rad), MathUtils.sin(rad));
            usandoShaderAegis = true;
        }

        // 3. Nave aliada con elevación (despY), escala y alpha exactos
        batch.setColor(1f, 1f, 1f, alphaVisual);
        dibujarTextura(batch, texturaActual, x, y + despY, angulo, escalaVisual);

        if (usandoShaderAegis) {
            batch.setShader(shaderPrevio);
        }

        // 4. Barra de salud y nickname
        if (alphaVisual > 0.15f) {
            float centroX = x + tamanio / 2f;
            float barraY = y + despY + tamanio + 8f;
            float anchoBarra = 54f;
            float altoBarra = 5f;
            float porcentajeVida = estado.vidaMaxima > 0f
                ? MathUtils.clamp(estado.vidaActual / estado.vidaMaxima, 0f, 1f)
                : 0f;

            batch.setColor(0.05f, 0.08f, 0.12f, 0.85f * alphaVisual);
            batch.draw(pixelBlanco, centroX - anchoBarra / 2f - 1f, barraY - 1f, anchoBarra + 2f, altoBarra + 2f);

            batch.setColor(0.20f, 0.95f, 0.65f, 0.95f * alphaVisual);
            batch.draw(pixelBlanco, centroX - anchoBarra / 2f, barraY, anchoBarra * porcentajeVida, altoBarra);

            if (font != null && estado.nickname != null && !estado.nickname.isEmpty()) {
                float escalaOriginalX = font.getData().scaleX;
                float escalaOriginalY = font.getData().scaleY;
                font.getData().setScale(0.75f);

                layoutTexto.setText(font, estado.nickname);
                font.setColor(0.75f, 1f, 0.9f, 0.95f * alphaVisual);
                font.draw(batch, layoutTexto, centroX - layoutTexto.width / 2f, barraY + altoBarra + layoutTexto.height + 4f);

                font.setColor(Color.WHITE);
                font.getData().setScale(escalaOriginalX, escalaOriginalY);
            }
        }

        batch.setColor(Color.WHITE);
    }

    public void dibujarEfectosFilled(ShapeRenderer renderer, EstadoJugadorRemoto estado) {
        if (estado == null || !estado.conectado || !estado.inicializado) return;
        if (progresoMatrizAegis <= 0.01f) return;

        float cx = estado.posicionActual.x + tamanio / 2f;
        float cy = estado.posicionActual.y + tamanio / 2f;
        float alcanceActual = MathUtils.lerp(48f, 165f, progresoMatrizAegis);
        float aperturaActual = 48f * MathUtils.lerp(0.35f, 1f, progresoMatrizAegis);
        float anguloCentro = estado.angulo + 90f;
        float anguloInicio = anguloCentro - aperturaActual * 0.5f;

        renderer.setColor(0.28f, 0.85f, 1f, 0.24f * progresoMatrizAegis);
        dibujarSectorAnularRelleno(renderer, cx, cy, 48f, alcanceActual, anguloInicio, aperturaActual, 28);
    }

    public void dibujarEfectosLine(ShapeRenderer renderer, EstadoJugadorRemoto estado) {
        // 1. Ondas, grietas y partículas reales de la caída Q de Aegis-09
        efectosQAegis.dibujar(renderer);

        if (estado == null || !estado.conectado || !estado.inicializado) return;

        float cx = estado.posicionActual.x + tamanio / 2f;
        float cy = estado.posicionActual.y + tamanio / 2f;

        // 2. Contorno del cono de Matriz de Defensa de Aegis-09 (E)
        if (progresoMatrizAegis > 0.01f) {
            float alcanceActual = MathUtils.lerp(48f, 165f, progresoMatrizAegis);
            float aperturaActual = 48f * MathUtils.lerp(0.35f, 1f, progresoMatrizAegis);
            float anguloCentro = estado.angulo + 90f;
            float anguloInicio = anguloCentro - aperturaActual * 0.5f;

            renderer.setColor(0.55f, 0.95f, 1f, 0.88f * progresoMatrizAegis);
            renderer.arc(cx, cy, alcanceActual, anguloInicio, aperturaActual, 28);

            renderer.setColor(0.45f, 0.90f, 1f, 0.55f * progresoMatrizAegis);
            renderer.arc(cx, cy, 48f, anguloInicio, aperturaActual, 28);

            double radInicio = Math.toRadians(anguloInicio);
            double radFin = Math.toRadians(anguloInicio + aperturaActual);
            renderer.setColor(0.55f, 0.95f, 1f, 0.88f * progresoMatrizAegis);
            renderer.line(
                cx + (float) Math.cos(radInicio) * 48f,
                cy + (float) Math.sin(radInicio) * 48f,
                cx + (float) Math.cos(radInicio) * alcanceActual,
                cy + (float) Math.sin(radInicio) * alcanceActual
            );
            renderer.line(
                cx + (float) Math.cos(radFin) * 48f,
                cy + (float) Math.sin(radFin) * 48f,
                cx + (float) Math.cos(radFin) * alcanceActual,
                cy + (float) Math.sin(radFin) * alcanceActual
            );
        }

        // 3. Preparación de Rebobinado de Kairax (E)
        if (tiempoPrepRebobinado > 0f) {
            float progreso = Math.min(1f, tiempoPrepRebobinado / 0.4f);
            float pulso = (float) Math.sin(tiempoPrepRebobinado * 28f);
            float radioExterior = 65f - progreso * 25f;
            float radioInterior = 28f + progreso * 12f;

            renderer.setColor(0.12f, 0.65f, 1f, 0.65f + pulso * 0.2f);
            renderer.circle(cx, cy, radioExterior, 48);

            renderer.setColor(0.35f, 0.9f, 1f, 0.85f);
            renderer.circle(cx, cy, radioInterior, 40);

            float rotacion = tiempoPrepRebobinado * 260f;
            renderer.setColor(0.55f, 0.95f, 1f, 1f);
            renderer.arc(cx, cy, radioExterior + 7f, rotacion, 100f, 24);
            renderer.arc(cx, cy, radioExterior + 7f, rotacion + 180f, 100f, 24);
        }
    }

    private void dibujarSectorAnularRelleno(
            ShapeRenderer renderer,
            float cx,
            float cy,
            float radioInterno,
            float radioExterno,
            float anguloInicioGrados,
            float aperturaGrados,
            int segmentos) {

        float paso = aperturaGrados / segmentos;
        for (int i = 0; i < segmentos; i++) {
            double a1 = Math.toRadians(anguloInicioGrados + i * paso);
            double a2 = Math.toRadians(anguloInicioGrados + (i + 1) * paso);

            float x1In = cx + (float) Math.cos(a1) * radioInterno;
            float y1In = cy + (float) Math.sin(a1) * radioInterno;
            float x1Out = cx + (float) Math.cos(a1) * radioExterno;
            float y1Out = cy + (float) Math.sin(a1) * radioExterno;

            float x2In = cx + (float) Math.cos(a2) * radioInterno;
            float y2In = cy + (float) Math.sin(a2) * radioInterno;
            float x2Out = cx + (float) Math.cos(a2) * radioExterno;
            float y2Out = cy + (float) Math.sin(a2) * radioExterno;

            renderer.triangle(x1In, y1In, x1Out, y1Out, x2Out, y2Out);
            renderer.triangle(x1In, y1In, x2Out, y2Out, x2In, y2In);
        }
    }

    private void dibujarTextura(SpriteBatch batch, Texture textura, float x, float y, float angulo, float escala) {
        float tamanioEscalado = tamanio * escala;
        batch.draw(
            textura,
            x + (tamanio - tamanioEscalado) / 2f,
            y + (tamanio - tamanioEscalado) / 2f,
            tamanioEscalado / 2f,
            tamanioEscalado / 2f,
            tamanioEscalado,
            tamanioEscalado,
            1f,
            1f,
            angulo,
            0,
            0,
            textura.getWidth(),
            textura.getHeight(),
            false,
            false
        );
    }

    public Vector2 getCentro(EstadoJugadorRemoto estado) {
        if (estado == null) return centro.setZero();
        return centro.set(
            estado.posicionActual.x + tamanio / 2f,
            estado.posicionActual.y + tamanio / 2f
        );
    }

    public void dispose() {
        audioMotorRemoto.detenerTodo();
        if (pixelBlanco != null) {
            pixelBlanco.dispose();
        }
        if (shaderSobrecargaAegis != null) {
            shaderSobrecargaAegis.dispose();
        }
    }
}