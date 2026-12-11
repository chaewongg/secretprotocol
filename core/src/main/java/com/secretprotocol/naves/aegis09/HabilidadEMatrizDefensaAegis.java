package com.secretprotocol.naves.aegis09;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;

import com.secretprotocol.game.Armadura;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.game.Proyectil;
import com.secretprotocol.game.Salud;
import com.secretprotocol.utilities.GestorSonido;

public class HabilidadEMatrizDefensaAegis {

    private static final float VOLUMEN_SONIDO_HUM = 0.65f;
    private static final float VOLUMEN_SONIDO_ABSORB = 0.72f;

    private static final float DURACION_MATRIZ = 3.0f;
    private static final float RECARGA_MATRIZ = 6.0f;
    private static final float VELOCIDAD_RECARGA_PASIVA = 0.75f;

    // Cono compacto y zona muerta pegada al casco
    private static final float RADIO_MINIMO_CONO = 48f;
    private static final float ALCANCE_CONO_MAXIMO = 165f;
    private static final float ANGULO_APERTURA_GRADOS = 48f;
    private static final float PORCENTAJE_RECUPERACION_DANIO = 0.35f;

    // Deteccion instantanea al tocar el borde del cono
    private static final float MARGEN_CONTACTO_INSTANTANEO = 6f;
    private static final float PASO_DETECCION_PROYECTIL = 4f;

    // Interpolacion suave tipo barra de vida al desplegar / replegar
    private static final float VELOCIDAD_DESPLIEGUE = 13.5f;
    private static final float VELOCIDAD_REPLIEGUE = 18f;
    private static final int SEGMENTOS_ARCO = 28;

    private boolean activa = false;
    private boolean enCooldown = false;
    private float energiaActual = DURACION_MATRIZ;
    private float tiempoRecarga = 0f;
    private float progresoDespliegue = 0f;
    private long idSonidoHumActivo = -1L;

    private float vidaRecuperadaEnUso = 0f;
    private float armaduraRecuperadaEnUso = 0f;
    private int proyectilesAbsorbidosEnUso = 0;

    private final Vector2 origenCono = new Vector2();
    private final Vector2 direccionApuntado = new Vector2(1f, 0f);
    private final Vector2 vectorAProyectil = new Vector2();

    // Registro de posicion previa para evitar tunneling de proyectiles rapidos
    private final ObjectMap<Proyectil, Vector2> posicionesPrevias = new ObjectMap<>();
    private final Array<Proyectil> proyectilesAEliminarRegistro = new Array<>();

    public void actualizar(float delta, Aegis09 nave, ControladorJugador controlador) {
        if (nave != null && (nave.isDestruida() || nave.estaMaterializando())) {
            desactivar();
            progresoDespliegue = 0f;
            return;
        }

        if (enCooldown) {
            if (activa) {
                activa = false;
                detenerSonidoHum();
            }
            posicionesPrevias.clear();
            actualizarDespliegue(delta, false);
            tiempoRecarga = Math.max(0f, tiempoRecarga - delta);
            if (tiempoRecarga <= 0f) {
                enCooldown = false;
                energiaActual = DURACION_MATRIZ;
            }
            actualizarDireccionYOrigen(nave);
            return;
        }

        boolean bloqueoControl = (nave != null && nave.estaBloqueandoControl());
        boolean manteniendoBoton = (controlador != null && controlador.estaManteniendoE())
            || Gdx.input.isKeyPressed(Input.Keys.E);
        boolean teclaEPresionada = !bloqueoControl && manteniendoBoton;

        if (teclaEPresionada) {
            if (!activa && energiaActual > 0.08f) {
                activa = true;
                vidaRecuperadaEnUso = 0f;
                armaduraRecuperadaEnUso = 0f;
                proyectilesAbsorbidosEnUso = 0;
                posicionesPrevias.clear();
                iniciarSonidoHum();
            }
        } else {
            if (activa) {
                activa = false;
                posicionesPrevias.clear();
                detenerSonidoHum();
            }
        }

        if (activa) {
            energiaActual = Math.max(0f, energiaActual - delta);
            if (energiaActual <= 0f) {
                activa = false;
                enCooldown = true;
                tiempoRecarga = RECARGA_MATRIZ;
                posicionesPrevias.clear();
                detenerSonidoHum();
            }
        } else if (energiaActual < DURACION_MATRIZ) {
            energiaActual = Math.min(DURACION_MATRIZ, energiaActual + VELOCIDAD_RECARGA_PASIVA * delta);
        }

        actualizarDespliegue(delta, activa);
        actualizarDireccionYOrigen(nave);
    }

    private void actualizarDespliegue(float delta, boolean objetivoActivo) {
        float objetivo = objetivoActivo ? 1f : 0f;
        float velocidad = objetivoActivo ? VELOCIDAD_DESPLIEGUE : VELOCIDAD_REPLIEGUE;
        float factor = Math.min(1f, velocidad * delta);

        progresoDespliegue = MathUtils.lerp(progresoDespliegue, objetivo, factor);

        if (Math.abs(progresoDespliegue - objetivo) < 0.005f) {
            progresoDespliegue = objetivo;
        }
    }

    private float getAlcanceActual() {
        return MathUtils.lerp(RADIO_MINIMO_CONO, ALCANCE_CONO_MAXIMO, progresoDespliegue);
    }

    private float getAperturaActual() {
        return ANGULO_APERTURA_GRADOS * MathUtils.lerp(0.35f, 1f, progresoDespliegue);
    }

    private void iniciarSonidoHum() {
        detenerSonidoHum();
        idSonidoHumActivo = GestorSonido.iniciarLoop(
            GestorSonido.SONIDO_AEGIS_E_HUM,
            VOLUMEN_SONIDO_HUM,
            1.0f
        );
    }

    private void detenerSonidoHum() {
        if (idSonidoHumActivo >= 0L) {
            GestorSonido.detenerInstancia(
                GestorSonido.SONIDO_AEGIS_E_HUM,
                idSonidoHumActivo
            );
            idSonidoHumActivo = -1L;
        }
    }

    public void detenerSonidos() {
        detenerSonidoHum();
    }

    public boolean activar(Aegis09 nave) {
        return activa;
    }

    public void desactivar() {
        activa = false;
        posicionesPrevias.clear();
        detenerSonidoHum();
    }

    public void absorberProyectiles(Aegis09 nave, GestorProyectiles gestorProyectiles) {
        if (!activa || progresoDespliegue <= 0.01f || gestorProyectiles == null) {
            return;
        }

        actualizarDireccionYOrigen(nave);

        Array<Proyectil> proyectiles = gestorProyectiles.getProyectiles();
        float alcanceActual = getAlcanceActual();
        float mitadAngulo = getAperturaActual() * 0.5f;
        int absorbidosEsteFrame = 0;

        for (int i = proyectiles.size - 1; i >= 0; i--) {
            Proyectil p = proyectiles.get(i);
            if (p == null || p.isDestruido() || !p.isEsEnemigo()) {
                posicionesPrevias.remove(p);
                continue;
            }

            float radioProyectil = p.getTamanio() * 0.5f;
            float cx = p.getPosicion().x + radioProyectil;
            float cy = p.getPosicion().y + radioProyectil;

            boolean interceptado = puntoDentroDelCono(
                cx,
                cy,
                radioProyectil,
                alcanceActual,
                mitadAngulo
            );

            Vector2 prev = posicionesPrevias.get(p);
            if (!interceptado && prev != null) {
                interceptado = segmentoTocaCono(
                    prev.x,
                    prev.y,
                    cx,
                    cy,
                    radioProyectil,
                    alcanceActual,
                    mitadAngulo
                );
            }

            if (!interceptado) {
                if (prev == null) {
                    posicionesPrevias.put(p, new Vector2(cx, cy));
                } else {
                    prev.set(cx, cy);
                }
                continue;
            }

            posicionesPrevias.remove(p);
            float danioProyectil = Math.max(0f, p.getDanio());
            p.destruir();
            aplicarRecuperacionPorDanio(nave, danioProyectil);
            absorbidosEsteFrame++;
        }

        if (posicionesPrevias.size > 0) {
            proyectilesAEliminarRegistro.clear();
            for (Proyectil registrado : posicionesPrevias.keys()) {
                if (registrado == null || registrado.isDestruido()) {
                    proyectilesAEliminarRegistro.add(registrado);
                }
            }
            for (int i = 0; i < proyectilesAEliminarRegistro.size; i++) {
                posicionesPrevias.remove(proyectilesAEliminarRegistro.get(i));
            }
        }

        if (absorbidosEsteFrame > 0) {
            proyectilesAbsorbidosEnUso += absorbidosEsteFrame;
            GestorSonido.reproducirAegisAbsorcionAleatoria(VOLUMEN_SONIDO_ABSORB);
            if (nave != null) {
                nave.registrarProyectilesInterceptados(absorbidosEsteFrame);
            }
        }
    }

    private boolean segmentoTocaCono(
        float x1,
        float y1,
        float x2,
        float y2,
        float radioProyectil,
        float alcanceActual,
        float mitadAngulo
    ) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float distanciaSegmento = (float) Math.sqrt(dx * dx + dy * dy);
        int pasos = Math.max(1, MathUtils.ceil(distanciaSegmento / PASO_DETECCION_PROYECTIL));

        for (int s = 0; s < pasos; s++) {
            float t = (float) s / pasos;
            float px = x1 + dx * t;
            float py = y1 + dy * t;
            if (puntoDentroDelCono(px, py, radioProyectil, alcanceActual, mitadAngulo)) {
                return true;
            }
        }
        return false;
    }

    private boolean puntoDentroDelCono(
        float px,
        float py,
        float radioProyectil,
        float alcanceActual,
        float mitadAngulo
    ) {
        vectorAProyectil.set(px - origenCono.x, py - origenCono.y);
        float distancia = vectorAProyectil.len();
        float radioEfectivo = radioProyectil + MARGEN_CONTACTO_INSTANTANEO;

        if (distancia < RADIO_MINIMO_CONO - radioEfectivo) {
            return false;
        }

        if (distancia > alcanceActual + radioEfectivo) {
            return false;
        }

        float anguloRelativo = Math.abs(direccionApuntado.angleDeg(vectorAProyectil));
        float margenAngularBorde = (float) Math.toDegrees(Math.atan2(radioEfectivo, Math.max(1f, distancia)));

        return anguloRelativo <= (mitadAngulo + margenAngularBorde);
    }

    private void aplicarRecuperacionPorDanio(Aegis09 nave, float danioProyectil) {
        if (nave == null || nave.isDestruida() || danioProyectil <= 0f) {
            return;
        }

        float energiaRecuperable = danioProyectil * PORCENTAJE_RECUPERACION_DANIO;
        float energiaRestante = energiaRecuperable;

        Salud salud = nave.getSalud();
        Armadura armadura = nave.getArmadura();

        if (salud != null && energiaRestante > 0f) {
            float vidaAntes = salud.getVidaActual();
            salud.curar(energiaRestante);
            float curadoReal = Math.max(0f, salud.getVidaActual() - vidaAntes);
            vidaRecuperadaEnUso += curadoReal;
            energiaRestante = Math.max(0f, energiaRestante - curadoReal);
        }

        if (armadura != null && energiaRestante > 0f) {
            float armaduraAntes = armadura.getArmaduraBaseActual();
            armadura.repararArmaduraBase(energiaRestante);
            float reparadoReal = Math.max(0f, armadura.getArmaduraBaseActual() - armaduraAntes);
            armaduraRecuperadaEnUso += reparadoReal;
        }
    }

    private void actualizarDireccionYOrigen(Aegis09 nave) {
        if (nave == null) {
            return;
        }

        origenCono.set(nave.getCentro());

        Vector2 dir = nave.getDireccion();
        if (dir != null && !dir.isZero(0.001f)) {
            direccionApuntado.set(dir).nor();
        }
    }

    public void dibujar(ShapeRenderer renderer, Aegis09 nave) {
        if (progresoDespliegue <= 0.01f || nave == null) {
            return;
        }

        actualizarDireccionYOrigen(nave);

        float alcanceActual = getAlcanceActual();
        float aperturaActual = getAperturaActual();
        float porcentajeRestante = getPorcentajeRecurso();
        float fadeSalida = Math.min(1f, porcentajeRestante / 0.15f) * progresoDespliegue;
        float anguloCentro = direccionApuntado.angleDeg();
        float anguloInicio = anguloCentro - aperturaActual * 0.5f;

        ShapeRenderer.ShapeType tipoAnterior = renderer.getCurrentType();
        boolean estabaActivo = renderer.isDrawing();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        if (estabaActivo) {
            renderer.end();
        }

        renderer.begin(ShapeRenderer.ShapeType.Filled);
        renderer.setColor(0.28f, 0.85f, 1f, 0.24f * fadeSalida);
        dibujarSectorAnularRelleno(
            renderer,
            origenCono.x,
            origenCono.y,
            RADIO_MINIMO_CONO,
            alcanceActual,
            anguloInicio,
            aperturaActual,
            SEGMENTOS_ARCO
        );
        renderer.end();

        renderer.begin(ShapeRenderer.ShapeType.Line);
        renderer.setColor(0.55f, 0.95f, 1f, 0.88f * fadeSalida);
        renderer.arc(
            origenCono.x,
            origenCono.y,
            alcanceActual,
            anguloInicio,
            aperturaActual,
            SEGMENTOS_ARCO
        );

        renderer.setColor(0.45f, 0.90f, 1f, 0.55f * fadeSalida);
        renderer.arc(
            origenCono.x,
            origenCono.y,
            RADIO_MINIMO_CONO,
            anguloInicio,
            aperturaActual,
            SEGMENTOS_ARCO
        );

        double radInicio = Math.toRadians(anguloInicio);
        double radFin = Math.toRadians(anguloInicio + aperturaActual);

        float cosInicio = (float) Math.cos(radInicio);
        float sinInicio = (float) Math.sin(radInicio);
        float cosFin = (float) Math.cos(radFin);
        float sinFin = (float) Math.sin(radFin);

        renderer.setColor(0.55f, 0.95f, 1f, 0.88f * fadeSalida);
        renderer.line(
            origenCono.x + cosInicio * RADIO_MINIMO_CONO,
            origenCono.y + sinInicio * RADIO_MINIMO_CONO,
            origenCono.x + cosInicio * alcanceActual,
            origenCono.y + sinInicio * alcanceActual
        );
        renderer.line(
            origenCono.x + cosFin * RADIO_MINIMO_CONO,
            origenCono.y + sinFin * RADIO_MINIMO_CONO,
            origenCono.x + cosFin * alcanceActual,
            origenCono.y + sinFin * alcanceActual
        );
        renderer.end();

        if (estabaActivo && tipoAnterior != null) {
            renderer.begin(tipoAnterior);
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
        int segmentos
    ) {
        if (radioExterno <= radioInterno || segmentos <= 0) {
            return;
        }

        float paso = aperturaGrados / segmentos;

        for (int i = 0; i < segmentos; i++) {
            double a1 = Math.toRadians(anguloInicioGrados + i * paso);
            double a2 = Math.toRadians(anguloInicioGrados + (i + 1) * paso);

            float cos1 = (float) Math.cos(a1);
            float sin1 = (float) Math.sin(a1);
            float cos2 = (float) Math.cos(a2);
            float sin2 = (float) Math.sin(a2);

            float x1In = cx + cos1 * radioInterno;
            float y1In = cy + sin1 * radioInterno;
            float x1Out = cx + cos1 * radioExterno;
            float y1Out = cy + sin1 * radioExterno;

            float x2In = cx + cos2 * radioInterno;
            float y2In = cy + sin2 * radioInterno;
            float x2Out = cx + cos2 * radioExterno;
            float y2Out = cy + sin2 * radioExterno;

            renderer.triangle(x1In, y1In, x1Out, y1Out, x2Out, y2Out);
            renderer.triangle(x1In, y1In, x2Out, y2Out, x2In, y2In);
        }
    }

    public Vector2 getOrigenCono() {
        return origenCono;
    }

    public boolean estaActiva() {
        return activa;
    }

    public boolean estaEnCooldown() {
        return enCooldown;
    }

    public boolean bloqueaDisparo() {
        return activa;
    }

    public float getPorcentajeRecurso() {
        return Math.max(0f, Math.min(1f, energiaActual / DURACION_MATRIZ));
    }

    public float getPorcentajeRecarga() {
        if (enCooldown) {
            return Math.max(0f, Math.min(1f, 1f - (tiempoRecarga / RECARGA_MATRIZ)));
        }
        return getPorcentajeRecurso();
    }

    public float getTiempoRecarga() {
        return enCooldown ? tiempoRecarga : 0f;
    }

    public float getProgresoActiva() {
        if (!activa) {
            return 0f;
        }
        return 1f - getPorcentajeRecurso();
    }

    public float getVidaRecuperadaEnUso() {
        return vidaRecuperadaEnUso;
    }

    public float getArmaduraRecuperadaEnUso() {
        return armaduraRecuperadaEnUso;
    }

    public int getProyectilesAbsorbidosEnUso() {
        return proyectilesAbsorbidosEnUso;
    }
}