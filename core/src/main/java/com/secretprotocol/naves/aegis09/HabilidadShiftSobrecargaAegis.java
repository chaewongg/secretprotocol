package com.secretprotocol.naves.aegis09;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectFloatMap;

import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.utilities.GestorSonido;

public class HabilidadShiftSobrecargaAegis {

    // Audio
    private static final float VOLUMEN_SONIDO_CARGA = 0.72f;
    private static final float VOLUMEN_SONIDO_DROP_MIN = 0.70f;
    private static final float VOLUMEN_SONIDO_DROP_MAX = 0.95f;
    private static final float VOLUMEN_SONIDO_IMPACTO_ENEMIGO = 0.85f;

    // Combustible y recarga
    private static final float COMBUSTIBLE_MAXIMO = 100f;
    private static final float CONSUMO_CARGA_POR_SEGUNDO = 45f;
    private static final float REGENERACION_POR_SEGUNDO = 22f;
    private static final float DURACION_COOLDOWN_AGOTADO = 3.0f;

    // Escala de carga (0.0 a 1.0)
    private static final float CARGA_MINIMA_PARA_IMPULSO = 0.12f;
    private static final float EXPONENTE_CURVA_DANIO = 1.55f;
    private static final float UMBRAL_CARGA_MAXIMA = 0.92f;
    private static final float BONUS_DANIO_CARGA_MAXIMA = 12f;

    // Impulso y velocidad al soltar
    private static final float DURACION_IMPULSO_MIN = 0.14f;
    private static final float DURACION_IMPULSO_MAX = 0.34f;
    private static final float VELOCIDAD_IMPULSO_MIN = 1150f;
    private static final float VELOCIDAD_IMPULSO_MAX = 2100f;
    private static final float MULTIPLICADOR_VELOCIDAD_IMPULSO = 2.2f;

    // Vibracion de camara al impactar enemigos (trauma 0..1)
    private static final float VIBRACION_IMPACTO_MIN = 0.20f;
    private static final float VIBRACION_IMPACTO_MAX = 0.72f;

    // Reduccion de dano firme mientras canaliza o impulsa
    private static final float REDUCCION_DANIO_CANALIZANDO = 0.35f;
    private static final float REDUCCION_DANIO_IMPULSANDO = 0.35f;

    // Empuje y dano a enemigos durante el impulso
    private static final float RADIO_EMPUJE = 84f;
    private static final float DANIO_MIN = 10f;
    private static final float DANIO_MAX = 75f;
    private static final float COOLDOWN_GOLPE_POR_ENEMIGO = 0.25f;

    // Retroalimentacion visual propia de Aegis-09 (estilo blindaje + propulsores)
    private static final float RADIO_ANILLO_BLINDAJE = 54f;
    private static final float APERTURA_ARCO_ARIETE = 76f;

    private float combustible = COMBUSTIBLE_MAXIMO;
    private float cargaAcumulada = 0f; // 0f a 1f
    private float cargaEjecutada = 0f;
    private float duracionImpulsoActual = 0f;

    private boolean cargando = false;
    private boolean impulsando = false;
    private float tiempoImpulsoRestante = 0f;

    private boolean enCooldown = false;
    private float tiempoCooldown = 0f;

    private long idSonidoCargaActivo = -1L;

    private boolean teclaShiftEstabaSostenida = false;
    private boolean eventoActivacionPendiente = false;
    private float vibracionImpactoPendiente = 0f;

    private final Vector2 direccionMouse = new Vector2(1f, 0f);
    private final Vector2 direccionImpulso = new Vector2(1f, 0f);
    private final Vector2 direccionEmpuje = new Vector2();
    private final Rectangle rectEnemigo = new Rectangle();
    private final ObjectFloatMap<Enemigo> enfriamientoEnemigos =
        new ObjectFloatMap<Enemigo>();

    public void actualizar(
        float delta,
        Aegis09 nave,
        ControladorJugador controlador,
        Array<Enemigo> enemigos
    ) {
        limpiarEnfriamientos(delta);
        actualizarDireccionMouse(nave);

        boolean disponible = nave != null
            && !nave.isDestruida()
            && !nave.estaMaterializando();

        if (!disponible) {
            detenerSonidoCarga();
        }

        boolean shiftSostenido = disponible
            && controlador != null
            && controlador.estaManteniendoShift();

        if (enCooldown) {
            detenerSonidoCarga();
            cargando = false;
            cargaAcumulada = 0f;
            tiempoCooldown = Math.max(0f, tiempoCooldown - delta);

            if (tiempoCooldown <= 0f) {
                enCooldown = false;
                combustible = COMBUSTIBLE_MAXIMO;
            }
        } else if (shiftSostenido && combustible > 0f && !impulsando) {
            if (!cargando) {
                iniciarSonidoCarga();
            }

            cargando = true;

            float combustibleGastado = Math.min(
                combustible,
                CONSUMO_CARGA_POR_SEGUNDO * delta
            );

            combustible -= combustibleGastado;
            float incrementoCarga = combustibleGastado / COMBUSTIBLE_MAXIMO;
            cargaAcumulada = Math.min(1f, cargaAcumulada + incrementoCarga);

            actualizarSonidoCarga();

            // Frenar ligeramente al cargar para dar sensacion de tension antes de lanzar
            if (nave != null) {
                nave.getVelocidad().lerp(Vector2.Zero, Math.min(1f, 10f * delta));
            }

            if (combustible <= 0f) {
                liberarImpulso(nave);
                enCooldown = true;
                tiempoCooldown = DURACION_COOLDOWN_AGOTADO;
            }
        } else {
            if (cargando) {
                if (cargaAcumulada >= CARGA_MINIMA_PARA_IMPULSO) {
                    liberarImpulso(nave);
                } else {
                    detenerSonidoCarga();
                    combustible = Math.min(
                        COMBUSTIBLE_MAXIMO,
                        combustible + (cargaAcumulada * COMBUSTIBLE_MAXIMO)
                    );
                    cargando = false;
                    cargaAcumulada = 0f;
                }
            }

            if (!impulsando && !cargando) {
                combustible = Math.min(
                    COMBUSTIBLE_MAXIMO,
                    combustible + REGENERACION_POR_SEGUNDO * delta
                );
            }
        }

        if (impulsando) {
            actualizarImpulso(delta, nave, enemigos);
        }

        teclaShiftEstabaSostenida = shiftSostenido;
    }

    private void iniciarSonidoCarga() {
        detenerSonidoCarga();
        idSonidoCargaActivo = GestorSonido.reproducir(
            GestorSonido.SONIDO_AEGIS_SHIFT_CARGA,
            VOLUMEN_SONIDO_CARGA,
            0.88f
        );
    }

    private void actualizarSonidoCarga() {
        if (idSonidoCargaActivo < 0L) {
            return;
        }
        float pitchDinamico = MathUtils.lerp(0.88f, 1.30f, cargaAcumulada);
        GestorSonido.actualizarInstancia(
            GestorSonido.SONIDO_AEGIS_SHIFT_CARGA,
            idSonidoCargaActivo,
            VOLUMEN_SONIDO_CARGA,
            pitchDinamico
        );
    }

    private void detenerSonidoCarga() {
        if (idSonidoCargaActivo >= 0L) {
            GestorSonido.detenerInstancia(
                GestorSonido.SONIDO_AEGIS_SHIFT_CARGA,
                idSonidoCargaActivo
            );
            idSonidoCargaActivo = -1L;
        }
    }

    public void detenerSonidos() {
        detenerSonidoCarga();
    }

    private void liberarImpulso(Aegis09 nave) {
        detenerSonidoCarga();

        cargando = false;
        cargaEjecutada = MathUtils.clamp(cargaAcumulada, 0f, 1f);
        cargaAcumulada = 0f;

        if (cargaEjecutada <= 0f) {
            return;
        }

        float pitchDrop = MathUtils.lerp(0.90f, 1.30f, cargaEjecutada);
        float volumenDrop = MathUtils.lerp(
            VOLUMEN_SONIDO_DROP_MIN,
            VOLUMEN_SONIDO_DROP_MAX,
            cargaEjecutada
        );
        GestorSonido.reproducir(
            GestorSonido.SONIDO_AEGIS_SHIFT_DROP,
            volumenDrop,
            pitchDrop
        );

        impulsando = true;
        duracionImpulsoActual = MathUtils.lerp(
            DURACION_IMPULSO_MIN,
            DURACION_IMPULSO_MAX,
            cargaEjecutada
        );
        tiempoImpulsoRestante = duracionImpulsoActual;

        if (direccionMouse.isZero()) {
            direccionImpulso.set(1f, 0f);
        } else {
            direccionImpulso.set(direccionMouse).nor();
        }

        float velocidadSalida = MathUtils.lerp(
            VELOCIDAD_IMPULSO_MIN,
            VELOCIDAD_IMPULSO_MAX,
            cargaEjecutada
        );

        if (nave != null) {
            nave.getVelocidad().set(direccionImpulso).scl(velocidadSalida);
        }

        enfriamientoEnemigos.clear();
        eventoActivacionPendiente = true;
    }

    private void actualizarImpulso(
        float delta,
        Aegis09 nave,
        Array<Enemigo> enemigos
    ) {
        tiempoImpulsoRestante -= delta;

        if (nave != null) {
            float velocidadObjetivo = MathUtils.lerp(
                VELOCIDAD_IMPULSO_MIN,
                VELOCIDAD_IMPULSO_MAX,
                cargaEjecutada
            );
            nave.getVelocidad().set(direccionImpulso).scl(velocidadObjetivo);
        }

        aplicarEmpujeYDanioEnemigos(nave, enemigos);

        if (tiempoImpulsoRestante <= 0f) {
            impulsando = false;
            tiempoImpulsoRestante = 0f;
            duracionImpulsoActual = 0f;
            cargaEjecutada = 0f;
        }
    }

    private void actualizarDireccionMouse(Aegis09 nave) {
        if (nave == null) {
            return;
        }

        Vector2 dir = nave.getDireccion();
        if (dir == null || dir.isZero()) {
            direccionMouse.set(1f, 0f);
        } else {
            direccionMouse.set(dir).nor();
        }
    }

    private float calcularDanioEscalado() {
        float factorCurva = (float) Math.pow(
            MathUtils.clamp(cargaEjecutada, 0f, 1f),
            EXPONENTE_CURVA_DANIO
        );
        float danio = MathUtils.lerp(DANIO_MIN, DANIO_MAX, factorCurva);

        if (cargaEjecutada >= UMBRAL_CARGA_MAXIMA) {
            float extraMaxima = (cargaEjecutada - UMBRAL_CARGA_MAXIMA)
                / (1f - UMBRAL_CARGA_MAXIMA);
            danio += BONUS_DANIO_CARGA_MAXIMA * MathUtils.clamp(extraMaxima, 0f, 1f);
        }

        return danio;
    }

    private void aplicarEmpujeYDanioEnemigos(
        Aegis09 nave,
        Array<Enemigo> enemigos
    ) {
        if (!impulsando || nave == null || enemigos == null) {
            return;
        }

        Vector2 centroNave = nave.getCentro();
        float danioEscalado = calcularDanioEscalado();
        float vibracionImpacto = MathUtils.lerp(
            VIBRACION_IMPACTO_MIN,
            VIBRACION_IMPACTO_MAX,
            cargaEjecutada
        );
        boolean impactoAlgunEnemigo = false;

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);

            if (enemigo == null || !enemigo.estaActiva()) {
                continue;
            }

            float restante = enfriamientoEnemigos.get(enemigo, 0f);
            if (restante > 0f) {
                continue;
            }

            rectEnemigo.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (!intersectaRadio(centroNave, rectEnemigo, RADIO_EMPUJE)) {
                continue;
            }

            direccionEmpuje.set(
                enemigo.getPosicion().x + enemigo.getAncho() / 2f,
                enemigo.getPosicion().y + enemigo.getAlto() / 2f
            ).sub(centroNave);

            if (direccionEmpuje.isZero()) {
                direccionEmpuje.set(direccionImpulso);
            }

            if (direccionEmpuje.isZero()) {
                direccionEmpuje.set(1f, 0f);
            }

            direccionEmpuje.nor();

            enemigo.recibirDanio(danioEscalado);
            if (enemigo.estaActiva()) {
                enemigo.recibirEmpujeAegis(direccionEmpuje);
            }

            impactoAlgunEnemigo = true;

            vibracionImpactoPendiente = Math.max(
                vibracionImpactoPendiente,
                vibracionImpacto
            );

            enfriamientoEnemigos.put(enemigo, COOLDOWN_GOLPE_POR_ENEMIGO);
        }

        if (impactoAlgunEnemigo) {
            float pitchImpacto = MathUtils.lerp(0.92f, 1.08f, cargaEjecutada);
            GestorSonido.reproducir(
                GestorSonido.SONIDO_AEGIS_IMPACTO_ENEMIGO,
                VOLUMEN_SONIDO_IMPACTO_ENEMIGO,
                pitchImpacto
            );
        }
    }

    private void limpiarEnfriamientos(float delta) {
        if (enfriamientoEnemigos.size == 0) {
            return;
        }

        ObjectFloatMap.Keys<Enemigo> keys = enfriamientoEnemigos.keys();
        while (keys.hasNext) {
            Enemigo e = keys.next();
            float valor = enfriamientoEnemigos.get(e, 0f) - delta;
            if (valor <= 0f) {
                keys.remove();
            } else {
                enfriamientoEnemigos.put(e, valor);
            }
        }
    }

    private boolean intersectaRadio(
        Vector2 centro,
        Rectangle objetivo,
        float radio
    ) {
        float px = Math.max(
            objetivo.x,
            Math.min(centro.x, objetivo.x + objetivo.width)
        );
        float py = Math.max(
            objetivo.y,
            Math.min(centro.y, objetivo.y + objetivo.height)
        );

        float dx = centro.x - px;
        float dy = centro.y - py;

        return dx * dx + dy * dy <= radio * radio;
    }

    public float consumirVibracionImpacto() {
        float vibracion = vibracionImpactoPendiente;
        vibracionImpactoPendiente = 0f;
        return vibracion;
    }

    public void dibujar(ShapeRenderer renderer, Aegis09 nave) {
        if (renderer == null || nave == null) {
            return;
        }

        if (!cargando && !impulsando && !enCooldown) {
            return;
        }

        Vector2 centro = nave.getCentro();
        ShapeType tipoAnterior = renderer.getCurrentType();
        boolean estabaActivo = renderer.isDrawing();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        if (cargando) {
            dibujarCanalizacionAegis(renderer, centro, tipoAnterior, estabaActivo);
        } else if (impulsando) {
            dibujarImpulsoAegis(renderer, centro, tipoAnterior, estabaActivo);
        } else if (enCooldown) {
            dibujarEnfriamientoAegis(renderer, centro, tipoAnterior, estabaActivo);
        }

        renderer.setColor(1f, 1f, 1f, 1f);
    }

    private void dibujarCanalizacionAegis(
        ShapeRenderer renderer,
        Vector2 centro,
        ShapeType tipoAnterior,
        boolean estabaActivo
    ) {
        float r = MathUtils.lerp(0.95f, 1.0f, cargaAcumulada);
        float g = MathUtils.lerp(0.65f, 0.35f, cargaAcumulada);
        float b = MathUtils.lerp(0.20f, 0.08f, cargaAcumulada);

        float anguloCentro = direccionMouse.angleDeg();
        float anguloInicio = anguloCentro - (APERTURA_ARCO_ARIETE * 0.5f);
        float longitudGuia = 55f + (95f * cargaAcumulada);
        float radioDinamico = RADIO_ANILLO_BLINDAJE + (18f * cargaAcumulada);

        if (!estabaActivo) {
            renderer.begin(ShapeType.Filled);
        } else if (tipoAnterior != ShapeType.Filled) {
            renderer.end();
            renderer.begin(ShapeType.Filled);
        }

        renderer.setColor(r, g, b, 0.14f + 0.16f * cargaAcumulada);
        renderer.arc(
            centro.x,
            centro.y,
            longitudGuia,
            anguloInicio,
            APERTURA_ARCO_ARIETE,
            24
        );

        renderer.end();
        renderer.begin(ShapeType.Line);

        renderer.setColor(r, g, b, 0.75f);
        renderer.circle(centro.x, centro.y, radioDinamico, 32);

        renderer.setColor(1.0f, 0.85f, 0.35f, 0.92f);
        renderer.arc(
            centro.x,
            centro.y,
            longitudGuia,
            anguloInicio,
            APERTURA_ARCO_ARIETE,
            24
        );

        float perpX = -direccionMouse.y;
        float perpY = direccionMouse.x;
        float separacionRiel = 16f + 8f * cargaAcumulada;

        renderer.line(
            centro.x + perpX * separacionRiel,
            centro.y + perpY * separacionRiel,
            centro.x + perpX * separacionRiel + direccionMouse.x * longitudGuia,
            centro.y + perpY * separacionRiel + direccionMouse.y * longitudGuia
        );
        renderer.line(
            centro.x - perpX * separacionRiel,
            centro.y - perpY * separacionRiel,
            centro.x - perpX * separacionRiel + direccionMouse.x * longitudGuia,
            centro.y - perpY * separacionRiel + direccionMouse.y * longitudGuia
        );

        renderer.end();

        if (estabaActivo && tipoAnterior != null) {
            renderer.begin(tipoAnterior);
        }
    }

    private void dibujarImpulsoAegis(
        ShapeRenderer renderer,
        Vector2 centro,
        ShapeType tipoAnterior,
        boolean estabaActivo
    ) {
        float factorRestante = duracionImpulsoActual > 0f
            ? MathUtils.clamp(tiempoImpulsoRestante / duracionImpulsoActual, 0f, 1f)
            : 0f;

        float anguloFrente = direccionImpulso.angleDeg();
        float anguloInicio = anguloFrente - (APERTURA_ARCO_ARIETE * 0.6f);

        float atrasX = -direccionImpulso.x;
        float atrasY = -direccionImpulso.y;
        float perpX = -direccionImpulso.y;
        float perpY = direccionImpulso.x;

        if (!estabaActivo) {
            renderer.begin(ShapeType.Line);
        } else if (tipoAnterior != ShapeType.Line) {
            renderer.end();
            renderer.begin(ShapeType.Line);
        }

        renderer.setColor(1.0f, 0.72f, 0.2f, 0.9f * factorRestante);
        renderer.arc(
            centro.x,
            centro.y,
            RADIO_EMPUJE * 0.75f,
            anguloInicio,
            APERTURA_ARCO_ARIETE * 1.2f,
            28
        );

        float largoEstela = 45f + 55f * cargaEjecutada;
        float[] offsetsPerp = {-22f, 0f, 22f};

        for (int i = 0; i < offsetsPerp.length; i++) {
            float off = offsetsPerp[i];
            float origenX = centro.x + atrasX * 36f + perpX * off;
            float origenY = centro.y + atrasY * 36f + perpY * off;

            renderer.setColor(0.35f, 0.85f, 1.0f, 0.8f * factorRestante);
            renderer.line(
                origenX,
                origenY,
                origenX + atrasX * largoEstela,
                origenY + atrasY * largoEstela
            );
        }

        renderer.end();

        if (estabaActivo && tipoAnterior != null) {
            renderer.begin(tipoAnterior);
        }
    }

    private void dibujarEnfriamientoAegis(
        ShapeRenderer renderer,
        Vector2 centro,
        ShapeType tipoAnterior,
        boolean estabaActivo
    ) {
        float progreso = getPorcentajeCooldown();

        if (!estabaActivo) {
            renderer.begin(ShapeType.Line);
        } else if (tipoAnterior != ShapeType.Line) {
            renderer.end();
            renderer.begin(ShapeType.Line);
        }

        renderer.setColor(0.95f, 0.28f, 0.22f, 0.45f);
        renderer.arc(
            centro.x,
            centro.y,
            RADIO_ANILLO_BLINDAJE * 0.85f,
            90f,
            360f * progreso,
            28
        );

        renderer.end();

        if (estabaActivo && tipoAnterior != null) {
            renderer.begin(tipoAnterior);
        }
    }

    public boolean consumirEventoActivacion() {
        boolean evento = eventoActivacionPendiente;
        eventoActivacionPendiente = false;
        return evento;
    }

    public boolean estaActiva() {
        return cargando || impulsando;
    }

    public boolean estaCargando() {
        return cargando;
    }

    public boolean estaImpulsando() {
        return impulsando;
    }

    public float getCargaAcumulada() {
        return cargaAcumulada;
    }

    public boolean estaEnCooldown() {
        return enCooldown;
    }

    public boolean bloqueaDisparo() {
        return cargando || impulsando || teclaShiftEstabaSostenida;
    }

    public boolean bloqueaRetroceso() {
        return impulsando || cargando;
    }

    public float getMultiplicadorVelocidad() {
        return impulsando ? MULTIPLICADOR_VELOCIDAD_IMPULSO : 1f;
    }

    public float getReduccionDanioExtra() {
        if (impulsando) {
            return REDUCCION_DANIO_IMPULSANDO;
        }
        if (cargando) {
            return REDUCCION_DANIO_CANALIZANDO;
        }
        return 0f;
    }

    public float getCombustibleActual() {
        return combustible;
    }

    public float getCombustibleMaximo() {
        return COMBUSTIBLE_MAXIMO;
    }

    public float getPorcentajeCombustible() {
        return Math.max(0f, Math.min(1f, combustible / COMBUSTIBLE_MAXIMO));
    }

    public float getTiempoCooldown() {
        return tiempoCooldown;
    }

    public float getPorcentajeCooldown() {
        if (!enCooldown) {
            return 1f;
        }
        float progreso = 1f - (tiempoCooldown / DURACION_COOLDOWN_AGOTADO);
        return Math.max(0f, Math.min(1f, progreso));
    }
}