package com.secretprotocol.game;
import com.secretprotocol.naves.kairax.Kairax;


import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class EfectoDistorsionTemporal {

    private static final float DURACION_DISTORSION = 5f;
    private static final float DURACION_ONDA = 0.9f;
    private static final float DURACION_ENTRADA = 0.25f;
    private static final float DURACION_SALIDA = 0.7f;

    public static final int ALTO_INTERNO = 360;

    private ShaderProgram shader;

    private float tiempoTotal;
    private float tiempoActivo;
    private float tiempoOnda = DURACION_ONDA;

    private float intensidad;
    private boolean estabaActiva;

    // ------------------------------------------------ Destello

    private float origenX = -1f;
    private float origenY = -1f;
    private float destinoX = -1f;
    private float destinoY = -1f;
    private float progresoDestello;
    private float intensidadDestello;

    // ------------------------------------------------ Rebobinado: preparación

    private float centroPreparacionX = -1f;
    private float centroPreparacionY = -1f;
    private float progresoPreparacion;
    private float intensidadPreparacion;

    // ------------------------------------------------ Rebobinado: ejecución

    private float origenRebobinadoX = -1f;
    private float origenRebobinadoY = -1f;

    private float destinoRebobinadoX = -1f;
    private float destinoRebobinadoY = -1f;

    private float progresoOndaOrigen;
    private float intensidadOndaOrigen;

    private float progresoOndaDestino;
    private float intensidadOndaDestino;

    // ------------------------------------------------ Shader

    private static final String VERTEX_SHADER =
        "attribute vec4 a_position;\n" +
        "attribute vec4 a_color;\n" +
        "attribute vec2 a_texCoord0;\n" +
        "uniform mat4 u_projTrans;\n" +
        "varying vec4 v_color;\n" +
        "varying vec2 v_texCoords;\n" +
        "void main() {\n" +
        "    v_color = a_color;\n" +
        "    v_texCoords = a_texCoord0;\n" +
        "    gl_Position = u_projTrans * a_position;\n" +
        "}\n";

    private static final String FRAGMENT_SHADER =
        "#ifdef GL_ES\n" +
        "precision mediump float;\n" +
        "#endif\n" +

        "uniform sampler2D u_texture;\n" +
        "uniform float u_time;\n" +
        "uniform float u_intensity;\n" +
        "uniform float u_waveProgress;\n" +
        "uniform float u_waveActive;\n" +
        "uniform float u_aspect;\n" +

        // Destello
        "uniform vec2 u_flashOrigin;\n" +
        "uniform vec2 u_flashDestination;\n" +
        "uniform float u_flashProgress;\n" +
        "uniform float u_flashIntensity;\n" +

        // Preparación del Rebobinado
        "uniform vec2 u_rewindPreparationCenter;\n" +
        "uniform float u_rewindPreparationProgress;\n" +
        "uniform float u_rewindPreparationIntensity;\n" +

        // Ondas del Rebobinado
        "uniform vec2 u_rewindOrigin;\n" +
        "uniform vec2 u_rewindDestination;\n" +
        "uniform float u_rewindOriginProgress;\n" +
        "uniform float u_rewindOriginIntensity;\n" +
        "uniform float u_rewindDestinationProgress;\n" +
        "uniform float u_rewindDestinationIntensity;\n" +

        "varying vec2 v_texCoords;\n" +

        // --------------------------------------------------------
        // Distorsión localizada de Destello.
        // --------------------------------------------------------

        "vec2 distorsionLocal(vec2 uv, vec2 centro, float progreso, float signo) {\n" +
        "    vec2 diferencia = uv - centro;\n" +
        "    vec2 radial = vec2(diferencia.x * u_aspect, diferencia.y);\n" +
        "    float distancia = length(radial);\n" +
        "    vec2 direccion = normalize(radial + vec2(0.00001));\n" +
        "    vec2 direccionUV = vec2(direccion.x / u_aspect, direccion.y);\n" +
        "    float radio = mix(0.015, 0.19, progreso);\n" +
        "    float diferenciaOnda = abs(distancia - radio);\n" +
        "    float onda = 1.0 - smoothstep(0.0, 0.018, diferenciaOnda);\n" +
        "    float centroActivo = 1.0 - smoothstep(0.0, 0.13, distancia);\n" +
        "    float envolvente = 1.0 - smoothstep(0.16, 0.34, distancia);\n" +
        "    float fuerzaCentro = centroActivo * (1.0 - progreso) * 0.035;\n" +
        "    float fuerzaOnda = onda * (1.0 - progreso) * 0.012;\n" +
        "    float fuerza = (fuerzaCentro + fuerzaOnda) * signo * envolvente;\n" +
        "    return direccionUV * fuerza;\n" +
        "}\n" +

        // --------------------------------------------------------
        // Preparación: el espacio se contrae hacia Kairax.
        // --------------------------------------------------------

        "vec2 distorsionPreparacion(vec2 uv) {\n" +
        "    vec2 diferencia = uv - u_rewindPreparationCenter;\n" +
        "    vec2 radial = vec2(diferencia.x * u_aspect, diferencia.y);\n" +
        "    float distancia = length(radial);\n" +
        "    vec2 direccion = normalize(radial + vec2(0.00001));\n" +
        "    vec2 direccionUV = vec2(direccion.x / u_aspect, direccion.y);\n" +
        "    float envolvente = 1.0 - smoothstep(0.0, 0.43, distancia);\n" +
        "    float centro = 1.0 - smoothstep(0.0, 0.16, distancia);\n" +
        "    float ondulacion = 0.5 + 0.5 * sin(distancia * 58.0 - u_rewindPreparationProgress * 19.0);\n" +
        "    float fuerza = (0.018 + ondulacion * 0.025) * envolvente;\n" +
        "    fuerza += centro * 0.018;\n" +
        "    fuerza *= u_rewindPreparationProgress * u_rewindPreparationIntensity;\n" +
        "    return -direccionUV * fuerza;\n" +
        "}\n" +

        "vec2 separacionPreparacion(vec2 uv) {\n" +
        "    vec2 diferencia = uv - u_rewindPreparationCenter;\n" +
        "    vec2 radial = vec2(diferencia.x * u_aspect, diferencia.y);\n" +
        "    float distancia = length(radial);\n" +
        "    vec2 direccion = normalize(radial + vec2(0.00001));\n" +
        "    vec2 direccionUV = vec2(direccion.x / u_aspect, direccion.y);\n" +
        "    float envolvente = 1.0 - smoothstep(0.0, 0.43, distancia);\n" +
        "    float ondulacion = 0.5 + 0.5 * sin(distancia * 58.0 - u_rewindPreparationProgress * 19.0);\n" +
        "    float fuerza = (0.004 + ondulacion * 0.006) * envolvente;\n" +
        "    fuerza *= u_rewindPreparationProgress * u_rewindPreparationIntensity;\n" +
        "    return direccionUV * fuerza;\n" +
        "}\n" +

        // --------------------------------------------------------
        // Onda radial de ruptura y llegada.
        // --------------------------------------------------------

        "vec2 distorsionOndaRebobinado(vec2 uv, vec2 centro, float progreso, float fuerza, float signo) {\n" +
        "    if (fuerza <= 0.0) return vec2(0.0);\n" +
        "    vec2 diferencia = uv - centro;\n" +
        "    vec2 radial = vec2(diferencia.x * u_aspect, diferencia.y);\n" +
        "    float distancia = length(radial);\n" +
        "    vec2 direccion = normalize(radial + vec2(0.00001));\n" +
        "    vec2 direccionUV = vec2(direccion.x / u_aspect, direccion.y);\n" +
        "    float radio = mix(0.012, 0.48, progreso);\n" +
        "    float anillo = 1.0 - smoothstep(0.0, 0.035, abs(distancia - radio));\n" +
        "    float centroActivo = 1.0 - smoothstep(0.0, 0.16, distancia);\n" +
        "    float envolvente = 1.0 - smoothstep(0.35, 0.60, distancia);\n" +
        "    float desplazamiento = (anillo * 0.052 + centroActivo * (1.0 - progreso) * 0.026);\n" +
        "    desplazamiento *= fuerza * envolvente * signo;\n" +
        "    return direccionUV * desplazamiento;\n" +
        "}\n" +

        "vec2 separacionOndaRebobinado(vec2 uv, vec2 centro, float progreso, float fuerza) {\n" +
        "    if (fuerza <= 0.0) return vec2(0.0);\n" +
        "    vec2 diferencia = uv - centro;\n" +
        "    vec2 radial = vec2(diferencia.x * u_aspect, diferencia.y);\n" +
        "    float distancia = length(radial);\n" +
        "    vec2 direccion = normalize(radial + vec2(0.00001));\n" +
        "    vec2 direccionUV = vec2(direccion.x / u_aspect, direccion.y);\n" +
        "    float radio = mix(0.012, 0.48, progreso);\n" +
        "    float anillo = 1.0 - smoothstep(0.0, 0.035, abs(distancia - radio));\n" +
        "    float centroActivo = 1.0 - smoothstep(0.0, 0.16, distancia);\n" +
        "    float envolvente = 1.0 - smoothstep(0.35, 0.60, distancia);\n" +
        "    float desplazamiento = anillo * 0.014;\n" +
        "    desplazamiento += centroActivo * (1.0 - progreso) * 0.008;\n" +
        "    desplazamiento *= fuerza * envolvente;\n" +
        "    return direccionUV * desplazamiento;\n" +
        "}\n" +

        // --------------------------------------------------------
        // Composición.
        // --------------------------------------------------------

        "void main() {\n" +
        "    vec2 uv = v_texCoords;\n" +
        "    vec2 centro = uv - vec2(0.5);\n" +

        // Distorsión temporal de Q.
        "    vec2 radial = vec2(centro.x * u_aspect, centro.y);\n" +
        "    float distancia = length(radial);\n" +
        "    vec2 direccion = normalize(radial + vec2(0.00001));\n" +
        "    vec2 direccionUV = vec2(direccion.x / u_aspect, direccion.y);\n" +

        "    float radioOnda = u_waveProgress * 1.25;\n" +
        "    float diferenciaOnda = abs(distancia - radioOnda);\n" +
        "    float onda = (1.0 - smoothstep(0.0, 0.035, diferenciaOnda)) * u_waveActive;\n" +
        "    float ondulacion = sin(distancia * 32.0 - u_time * 6.0);\n" +
        "    float desplazamiento = ondulacion * 0.0018 * u_intensity;\n" +
        "    desplazamiento += onda * 0.008;\n" +
        "    vec2 distorsionQ = direccionUV * desplazamiento;\n" +
        "    float separacionColorQ = 0.0025 * u_intensity;\n" +
        "    separacionColorQ += onda * 0.004;\n" +
        "    vec2 separacionQ = direccionUV * separacionColorQ;\n" +

        // Destello.
        "    vec2 distorsionOrigen = vec2(0.0);\n" +
        "    vec2 distorsionDestino = vec2(0.0);\n" +

        "    if (u_flashIntensity > 0.0) {\n" +
        "        distorsionOrigen = distorsionLocal(uv, u_flashOrigin, u_flashProgress, -1.0);\n" +
        "        distorsionDestino = distorsionLocal(uv, u_flashDestination, u_flashProgress, 1.0);\n" +
        "    }\n" +

        "    vec2 distorsionDestello = (distorsionOrigen + distorsionDestino) * u_flashIntensity;\n" +
        "    float separacionDestello = u_flashIntensity * 0.004;\n" +

        "    vec2 direccionOrigen = normalize((uv - u_flashOrigin) * vec2(u_aspect, 1.0) + vec2(0.00001));\n" +
        "    vec2 direccionDestino = normalize((uv - u_flashDestination) * vec2(u_aspect, 1.0) + vec2(0.00001));\n" +

        "    vec2 separacionDestelloUV = vec2(direccionOrigen.x + direccionDestino.x, direccionOrigen.y + direccionDestino.y);\n" +
        "    separacionDestelloUV.x /= u_aspect;\n" +
        "    separacionDestelloUV *= separacionDestello;\n" +

        // Preparación del Rebobinado.
        "    vec2 distorsionPreparacionTotal = vec2(0.0);\n" +
        "    vec2 separacionPreparacionTotal = vec2(0.0);\n" +

        "    if (u_rewindPreparationIntensity > 0.0) {\n" +
        "        distorsionPreparacionTotal = distorsionPreparacion(uv);\n" +
        "        separacionPreparacionTotal = separacionPreparacion(uv);\n" +
        "    }\n" +

        // Onda de origen y onda de llegada.
        "    vec2 distorsionOrigenRebobinado = distorsionOndaRebobinado(\n" +
        "        uv, u_rewindOrigin, u_rewindOriginProgress, u_rewindOriginIntensity, -1.0\n" +
        "    );\n" +

        "    vec2 distorsionDestinoRebobinado = distorsionOndaRebobinado(\n" +
        "        uv, u_rewindDestination, u_rewindDestinationProgress, u_rewindDestinationIntensity, 1.0\n" +
        "    );\n" +

        "    vec2 separacionOrigenRebobinado = separacionOndaRebobinado(\n" +
        "        uv, u_rewindOrigin, u_rewindOriginProgress, u_rewindOriginIntensity\n" +
        "    );\n" +

        "    vec2 separacionDestinoRebobinado = separacionOndaRebobinado(\n" +
        "        uv, u_rewindDestination, u_rewindDestinationProgress, u_rewindDestinationIntensity\n" +
        "    );\n" +

        // Suma de todos los efectos.
        "    vec2 distorsionTotal = distorsionQ + distorsionDestello\n" +
        "        + distorsionPreparacionTotal\n" +
        "        + distorsionOrigenRebobinado\n" +
        "        + distorsionDestinoRebobinado;\n" +

        "    vec2 separacionTotal = separacionQ + separacionDestelloUV\n" +
        "        + separacionPreparacionTotal\n" +
        "        + separacionOrigenRebobinado\n" +
        "        + separacionDestinoRebobinado;\n" +

        "    float rojo = texture2D(u_texture, uv + distorsionTotal + separacionTotal).r;\n" +
        "    float verde = texture2D(u_texture, uv + distorsionTotal).g;\n" +
        "    float azul = texture2D(u_texture, uv + distorsionTotal - separacionTotal).b;\n" +

        "    vec4 original = texture2D(u_texture, uv);\n" +
        "    gl_FragColor = vec4(rojo, verde, azul, original.a);\n" +
        "}\n";

    public EfectoDistorsionTemporal() {

        ShaderProgram.pedantic = false;

        shader = new ShaderProgram(
            VERTEX_SHADER,
            FRAGMENT_SHADER
        );

        if (!shader.isCompiled()) {
            throw new IllegalStateException(
                "Error al compilar el shader de distorsion temporal:\n"
                + shader.getLog()
            );
        }
    }

    // ------------------------------------------------ Actualización de Q

    public void actualizar(float delta, float tiempoRestante) {

        tiempoTotal += delta;

        boolean activa = tiempoRestante > 0f;

        if (activa && !estabaActiva) {
            tiempoActivo = 0f;
            tiempoOnda = 0f;
        }

        if (activa) {
            tiempoActivo += delta;
        }

        if (tiempoOnda < DURACION_ONDA) {
            tiempoOnda += delta;
        }

        estabaActiva = activa;

        if (activa) {

            float entrada = Math.min(
                1f,
                tiempoActivo / DURACION_ENTRADA
            );

            float salida = Math.min(
                1f,
                tiempoRestante / DURACION_SALIDA
            );

            intensidad = Math.min(entrada, salida);

        } else {

            intensidad = 0f;
        }
    }

    // ------------------------------------------------ Destello

    public void configurarDestellos(
        float nuevoOrigenX,
        float nuevoOrigenY,
        float nuevoDestinoX,
        float nuevoDestinoY,
        float progreso,
        float fuerza
    ) {

        origenX = nuevoOrigenX;
        origenY = nuevoOrigenY;

        destinoX = nuevoDestinoX;
        destinoY = nuevoDestinoY;

        progresoDestello = Math.max(
            0f,
            Math.min(1f, progreso)
        );

        intensidadDestello = Math.max(
            0f,
            Math.min(1f, fuerza)
        );
    }

    public void limpiarDestellos() {

        intensidadDestello = 0f;
        progresoDestello = 0f;

        origenX = -1f;
        origenY = -1f;

        destinoX = -1f;
        destinoY = -1f;
    }

    // ------------------------------------------------ Preparación del Rebobinado

    public void configurarPreparacionRebobinado(
        float x,
        float y,
        float progreso,
        float fuerza
    ) {

        centroPreparacionX = x;
        centroPreparacionY = y;

        progresoPreparacion = Math.max(
            0f,
            Math.min(1f, progreso)
        );

        intensidadPreparacion = Math.max(
            0f,
            Math.min(1f, fuerza)
        );
    }

    public void limpiarPreparacionRebobinado() {

        centroPreparacionX = -1f;
        centroPreparacionY = -1f;

        progresoPreparacion = 0f;
        intensidadPreparacion = 0f;
    }

    // ------------------------------------------------ Ejecución del Rebobinado

    public void configurarEjecucionRebobinado(
        float origenX,
        float origenY,
        float destinoX,
        float destinoY,
        float progresoOrigen,
        float fuerzaOrigen,
        float progresoDestino,
        float fuerzaDestino
    ) {

        origenRebobinadoX = origenX;
        origenRebobinadoY = origenY;

        destinoRebobinadoX = destinoX;
        destinoRebobinadoY = destinoY;

        progresoOndaOrigen = Math.max(
            0f,
            Math.min(1f, progresoOrigen)
        );

        intensidadOndaOrigen = Math.max(
            0f,
            Math.min(1f, fuerzaOrigen)
        );

        progresoOndaDestino = Math.max(
            0f,
            Math.min(1f, progresoDestino)
        );

        intensidadOndaDestino = Math.max(
            0f,
            Math.min(1f, fuerzaDestino)
        );
    }

    public void limpiarEjecucionRebobinado() {

        origenRebobinadoX = -1f;
        origenRebobinadoY = -1f;

        destinoRebobinadoX = -1f;
        destinoRebobinadoY = -1f;

        progresoOndaOrigen = 0f;
        intensidadOndaOrigen = 0f;

        progresoOndaDestino = 0f;
        intensidadOndaDestino = 0f;
    }

    public void limpiarRebobinado() {

        limpiarPreparacionRebobinado();
        limpiarEjecucionRebobinado();
    }

    // ------------------------------------------------ Accesos

    public ShaderProgram obtenerShader() {
        return shader;
    }

    public void configurarUniformes(float aspecto) {

        float progresoOnda = Math.min(
            1f,
            tiempoOnda / DURACION_ONDA
        );

        float ondaActiva =
            tiempoOnda < DURACION_ONDA ? 1f : 0f;

        shader.setUniformf("u_time", tiempoTotal);
        shader.setUniformf("u_intensity", intensidad);
        shader.setUniformf("u_waveProgress", progresoOnda);
        shader.setUniformf("u_waveActive", ondaActiva);
        shader.setUniformf("u_aspect", aspecto);

        shader.setUniformf(
            "u_flashOrigin",
            origenX,
            origenY
        );

        shader.setUniformf(
            "u_flashDestination",
            destinoX,
            destinoY
        );

        shader.setUniformf(
            "u_flashProgress",
            progresoDestello
        );

        shader.setUniformf(
            "u_flashIntensity",
            intensidadDestello
        );

        shader.setUniformf(
            "u_rewindPreparationCenter",
            centroPreparacionX,
            centroPreparacionY
        );

        shader.setUniformf(
            "u_rewindPreparationProgress",
            progresoPreparacion
        );

        shader.setUniformf(
            "u_rewindPreparationIntensity",
            intensidadPreparacion
        );

        shader.setUniformf(
            "u_rewindOrigin",
            origenRebobinadoX,
            origenRebobinadoY
        );

        shader.setUniformf(
            "u_rewindDestination",
            destinoRebobinadoX,
            destinoRebobinadoY
        );

        shader.setUniformf(
            "u_rewindOriginProgress",
            progresoOndaOrigen
        );

        shader.setUniformf(
            "u_rewindOriginIntensity",
            intensidadOndaOrigen
        );

        shader.setUniformf(
            "u_rewindDestinationProgress",
            progresoOndaDestino
        );

        shader.setUniformf(
            "u_rewindDestinationIntensity",
            intensidadOndaDestino
        );
    }

    public boolean estaVisible() {
        return estabaActiva || tiempoOnda < DURACION_ONDA;
    }

    public void dispose() {
        if (shader != null) {
            shader.dispose();
        }
    }
}


