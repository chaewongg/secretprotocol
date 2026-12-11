package com.secretprotocol.naves.aegis09;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.game.Proyectil;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.net.ProtocoloRed;

public class HabilidadQCaidaAegis {

    private static final float VOLUMEN_SONIDO_DEPLOY = 0.85f;
    private static final float VOLUMEN_SONIDO_IMPACT = 0.95f;
    private static final float VOLUMEN_SONIDO_IMPACTO_ENEMIGO = 0.85f;

    private static final float DURACION_ELEVACION = 4.0f;
    private static final float ALCANCE_MAXIMO_CAIDA = 500f;

    private static final float DURACION_IMPULSO = 0.32f;
    private static final float ALTURA_VISUAL_IMPULSO = 280f;
    private static final float ESCALA_IMPULSO = 1.8f;

    private static final float DURACION_CAIDA = 0.28f;
    private static final float ALTURA_VISUAL_CAIDA = 420f;
    private static final float ESCALA_CAIDA_INICIAL = 1.7f;

    private static final float RADIO_ONDA_IMPACTO = 320f;
    private static final float VELOCIDAD_REPULSION_PROYECTILES = 2600f;

    private static final float PORCENTAJE_AUTODANIO = 0.60f;

    private float tiempoElevacion = 0f;
    private float tiempoImpulso = 0f;
    private float tiempoCaida = 0f;

    private boolean elevando = false;
    private boolean impulsando = false;
    private boolean cayendo = false;
    private boolean objetivoValido = false;
    private boolean ondaImpactoAplicada = false;
    private boolean recienActivadaEsteFrame = false;

    private float desplazamientoVisualY = 0f;
    private float escalaVisual = 1f;
    private float alphaVisual = 1f;

    private boolean bloqueoControlEsteFrame = false;

    // Eventos consumibles por JuegoScreen.
    private boolean eventoImpulsoPendiente = false;
    private boolean eventoImpactoPendiente = false;

    private final Vector2 objetivoCaida = new Vector2();
    private final Vector2 objetivoIndicador = new Vector2();
    private final Vector2 direccionObjetivo = new Vector2();
    private final Vector2 posicionInicioCaida = new Vector2();

    private final Vector2 direccionEmpujeOnda = new Vector2();
    private final Rectangle rectObjetivoImpacto = new Rectangle();

    private final AegisQVisual efectosQ = new AegisQVisual();

    public void activar(Aegis09 nave, Escenario escenario) {

        if (elevando) {

            if (!recienActivadaEsteFrame && objetivoValido) {
                iniciarCaida(nave);
            }

            return;
        }

        if (cayendo) {
            return;
        }

        if (!nave.getCargaDefinitiva().consumir()) {
            return;
        }

        elevando = true;
        impulsando = true;
        recienActivadaEsteFrame = true;

        tiempoElevacion = DURACION_ELEVACION;
        tiempoImpulso = 0f;

        ondaImpactoAplicada = false;
        efectosQ.limpiarImpacto();

        eventoImpulsoPendiente = true;
        eventoImpactoPendiente = false;

        desplazamientoVisualY = 0f;
        escalaVisual = 1f;
        alphaVisual = 1f;

        objetivoCaida.set(nave.getCentro());
        objetivoIndicador.set(objetivoCaida);

        objetivoValido = escenario != null
            && escenario.cabe(
                objetivoCaida.x,
                objetivoCaida.y,
                nave.getHitbox() / 2f
            );

        GestorSonido.reproducir(
            GestorSonido.SONIDO_AEGIS_Q_DEPLOY,
            VOLUMEN_SONIDO_DEPLOY,
            1.0f
        );
    }

    public void actualizar(float delta, Aegis09 nave) {

        efectosQ.actualizar(delta);

        if (impulsando) {

            tiempoImpulso = Math.min(
                DURACION_IMPULSO,
                tiempoImpulso + delta
            );

            float progreso = tiempoImpulso / DURACION_IMPULSO;
            float progresoSuave = progreso * progreso;

            desplazamientoVisualY =
                ALTURA_VISUAL_IMPULSO * progresoSuave;

            escalaVisual =
                1f + (ESCALA_IMPULSO - 1f) * progresoSuave;

            alphaVisual = 1f - progreso;

            if (tiempoImpulso >= DURACION_IMPULSO) {

                impulsando = false;

                desplazamientoVisualY = ALTURA_VISUAL_IMPULSO;
                escalaVisual = ESCALA_IMPULSO;
                alphaVisual = 0f;
            }
        }

        if (cayendo) {
            actualizarCaida(delta, nave);
        }

        if (elevando) {

            tiempoElevacion = Math.max(
                0f,
                tiempoElevacion - delta
            );

            if (tiempoElevacion <= 0f) {
                iniciarCaida(nave);
            }
        }
    }

    public void actualizarSeleccionYConfirmacion(
        Aegis09 nave,
        Escenario escenario,
        ControladorJugador controlador
    ) {

        if (!elevando) {
            recienActivadaEsteFrame = false;
            return;
        }

        if (recienActivadaEsteFrame) {
            recienActivadaEsteFrame = false;
            controlador.limpiarDestinoMundoTactil();
            return;
        }

        if (controlador.esModoTactil()) {
            // Si el jugador tocó directamente un punto en la pantalla, colocar mira ahí y lanzar caída
            if (controlador.consumirToqueDestinoMundo(objetivoIndicador)) {
                actualizarObjetivoCaida(nave, objetivoIndicador, escenario);
                if (objetivoValido) {
                    iniciarCaida(nave);
                }
                return;
            }

            // Si vuelve a presionar Q sin tocar pantalla, cae en su posición actual
            if (controlador.solicitaHabilidadQ() && objetivoValido) {
                iniciarCaida(nave);
            }
            return;
        }

        actualizarObjetivoCaida(
            nave,
            controlador.getPosicionApuntado(),
            escenario
        );

        boolean confirmarConMouse =
            Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);

        boolean confirmarConQ =
            controlador.solicitaHabilidadQ();

        if (confirmarConMouse || confirmarConQ) {
            if (objetivoValido) {
                iniciarCaida(nave);
            }
        }
    }

    private void actualizarObjetivoCaidaTactil(
        Aegis09 nave,
        ControladorJugador controlador,
        Escenario escenario
    ) {
        Vector2 centro = nave.getCentro();

        // En Android, la distancia y dirección del indicador se controlan proporcionalmente
        // con la inclinación del joystick izquierdo (0% a 100% del radio de 500f)
        Vector2 stickMov = controlador.getDireccionMovimiento();
        float magnitud = Math.min(1f, stickMov.len());

        if (magnitud > 0.05f) {
            direccionObjetivo.set(stickMov).nor().scl(ALCANCE_MAXIMO_CAIDA * magnitud);
        } else {
            // Si no se inclina el joystick, apunta justo frente a la nave (alcance medio)
            direccionObjetivo.set(nave.getDireccion()).nor().scl(ALCANCE_MAXIMO_CAIDA * 0.45f);
        }

        objetivoIndicador.set(centro).add(direccionObjetivo);

        boolean posicionTransitable =
            escenario != null
            && escenario.cabe(
                objetivoIndicador.x,
                objetivoIndicador.y,
                nave.getHitbox() / 2f
            );

        objetivoValido = posicionTransitable;

        if (objetivoValido) {
            objetivoCaida.set(objetivoIndicador);
        }
    }

    public void procesarImpactoPendiente(
        Aegis09 nave,
        Array<Enemigo> enemigos,
        GestorProyectiles gestorProyectiles
    ) {

        if (eventoImpactoPendiente && !ondaImpactoAplicada) {
            aplicarOndaImpacto(nave, enemigos, gestorProyectiles);
        }
    }

    public void limpiarBloqueoFrame() {
        bloqueoControlEsteFrame = false;
    }

    private void actualizarObjetivoCaida(
        Aegis09 nave,
        Vector2 posicionMouse,
        Escenario escenario
    ) {

        Vector2 centro = nave.getCentro();

        direccionObjetivo.set(posicionMouse).sub(centro);

        boolean dentroAlcance =
            direccionObjetivo.len2()
                <= ALCANCE_MAXIMO_CAIDA * ALCANCE_MAXIMO_CAIDA;

        if (!dentroAlcance) {
            direccionObjetivo.setLength(ALCANCE_MAXIMO_CAIDA);
        }

        objetivoIndicador.set(centro).add(direccionObjetivo);

        boolean posicionTransitable =
            escenario != null
            && escenario.cabe(
                objetivoIndicador.x,
                objetivoIndicador.y,
                nave.getHitbox() / 2f
            );

        objetivoValido = dentroAlcance && posicionTransitable;

        if (objetivoValido) {
            objetivoCaida.set(objetivoIndicador);
        }
    }

    private void iniciarCaida(Aegis09 nave) {

        if (!elevando || cayendo) {
            return;
        }

        posicionInicioCaida.set(nave.getCentro());

        nave.getVelocidad().setZero();

        elevando = false;
        impulsando = false;
        cayendo = true;
        recienActivadaEsteFrame = false;

        tiempoElevacion = 0f;
        tiempoImpulso = 0f;
        tiempoCaida = 0f;

        desplazamientoVisualY = ALTURA_VISUAL_CAIDA;
        escalaVisual = ESCALA_CAIDA_INICIAL;
        alphaVisual = 0.55f;
    }

    private void actualizarCaida(float delta, Aegis09 nave) {

        tiempoCaida = Math.min(
            DURACION_CAIDA,
            tiempoCaida + delta
        );

        float progreso = tiempoCaida / DURACION_CAIDA;
        float progresoMovimiento = progreso * progreso;

        float x = posicionInicioCaida.x
            + (objetivoCaida.x - posicionInicioCaida.x) * progresoMovimiento;

        float y = posicionInicioCaida.y
            + (objetivoCaida.y - posicionInicioCaida.y) * progresoMovimiento;

        float medio = nave.getTamanio() / 2f;

        nave.getPosicion().set(
            x - medio,
            y - medio
        );

        float restante = 1f - progresoMovimiento;

        desplazamientoVisualY =
            ALTURA_VISUAL_CAIDA * restante;

        escalaVisual =
            ESCALA_CAIDA_INICIAL
            + (1f - ESCALA_CAIDA_INICIAL) * progresoMovimiento;

        alphaVisual = 0.55f + 0.45f * progresoMovimiento;

        if (progreso >= 1f) {

            nave.getPosicion().set(
                objetivoCaida.x - medio,
                objetivoCaida.y - medio
            );

            desplazamientoVisualY = 0f;
            escalaVisual = 1f;
            alphaVisual = 1f;

            cayendo = false;
            tiempoCaida = 0f;

            bloqueoControlEsteFrame = true;

            efectosQ.iniciarImpacto(objetivoCaida);

            GestorSonido.reproducir(
                GestorSonido.SONIDO_AEGIS_Q_IMPACT,
                VOLUMEN_SONIDO_IMPACT,
                1.0f
            );

            ondaImpactoAplicada = false;
            eventoImpactoPendiente = true;
        }
    }

    private void aplicarOndaImpacto(
        Aegis09 nave,
        Array<Enemigo> enemigos,
        GestorProyectiles gestorProyectiles
    ) {

        if (ondaImpactoAplicada) {
            return;
        }

        ondaImpactoAplicada = true;

        int danioPropio = Math.round(
            nave.getSalud().getVidaMaxima() * PORCENTAJE_AUTODANIO
        );

        nave.recibirDanio(danioPropio);

        if (nave.isDestruida()) {
            return;
        }

        Vector2 centroOndaImpacto = efectosQ.getCentroImpacto();

        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer()) {
            red.enviar(ProtocoloRed.habilidad(
                "AEGIS09", "Q_IMPACTO",
                centroOndaImpacto.x, centroOndaImpacto.y, 0f, 0f
            ));
        }

        if (gestorProyectiles != null) {

            Array<Proyectil> proyectiles =
                gestorProyectiles.getProyectiles();

            for (int i = proyectiles.size - 1; i >= 0; i--) {

                Proyectil proyectil = proyectiles.get(i);

                if (proyectil.isDestruido()
                        || !proyectil.isEsEnemigo()) {
                    continue;
                }

                rectObjetivoImpacto.set(
                    proyectil.getPosicion().x,
                    proyectil.getPosicion().y,
                    proyectil.getTamanio(),
                    proyectil.getTamanio()
                );

                if (intersectaRadio(
                    centroOndaImpacto,
                    rectObjetivoImpacto,
                    RADIO_ONDA_IMPACTO
                )) {

                    proyectil.repeler(
                        centroOndaImpacto,
                        VELOCIDAD_REPULSION_PROYECTILES
                    );
                }
            }
        }

        if (enemigos == null) {
            return;
        }

        boolean impactoAlgunEnemigo = false;

        for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo == null || !enemigo.estaActiva()) {
                continue;
            }

            rectObjetivoImpacto.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (!intersectaRadio(
                centroOndaImpacto,
                rectObjetivoImpacto,
                RADIO_ONDA_IMPACTO
            )) {
                continue;
            }

            direccionEmpujeOnda.set(
                enemigo.getPosicion().x + enemigo.getAncho() / 2f,
                enemigo.getPosicion().y + enemigo.getAlto() / 2f
            ).sub(centroOndaImpacto);

            if (direccionEmpujeOnda.isZero()) {
                direccionEmpujeOnda.set(1f, 0f);
            }

            direccionEmpujeOnda.nor();

            enemigo.recibirEmpujeAegisSinRed(direccionEmpujeOnda);
            impactoAlgunEnemigo = true;
        }

        if (impactoAlgunEnemigo) {
            GestorSonido.reproducir(
                GestorSonido.SONIDO_AEGIS_IMPACTO_ENEMIGO,
                VOLUMEN_SONIDO_IMPACTO_ENEMIGO,
                MathUtils.random(0.94f, 1.05f)
            );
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

    public void dibujar(ShapeRenderer renderer, Aegis09 nave) {

        efectosQ.dibujar(renderer);

        if (!elevando) {
            return;
        }

        Vector2 centro = nave.getCentro();

        renderer.setColor(0.15f, 0.75f, 1f, 0.65f);

        renderer.circle(
            centro.x,
            centro.y,
            ALCANCE_MAXIMO_CAIDA,
            96
        );

        renderer.setColor(
            objetivoValido ? 0.25f : 1f,
            objetivoValido ? 1f : 0.15f,
            objetivoValido ? 0.35f : 0.15f,
            0.8f
        );

        renderer.line(
            centro.x,
            centro.y,
            objetivoIndicador.x,
            objetivoIndicador.y
        );

        renderer.circle(
            objetivoIndicador.x,
            objetivoIndicador.y,
            25f,
            32
        );

        renderer.circle(
            objetivoIndicador.x,
            objetivoIndicador.y,
            9f,
            24
        );

        renderer.line(
            objetivoIndicador.x - 35f,
            objetivoIndicador.y,
            objetivoIndicador.x - 15f,
            objetivoIndicador.y
        );

        renderer.line(
            objetivoIndicador.x + 15f,
            objetivoIndicador.y,
            objetivoIndicador.x + 35f,
            objetivoIndicador.y
        );

        renderer.line(
            objetivoIndicador.x,
            objetivoIndicador.y - 35f,
            objetivoIndicador.x,
            objetivoIndicador.y - 15f
        );

        renderer.line(
            objetivoIndicador.x,
            objetivoIndicador.y + 15f,
            objetivoIndicador.x,
            objetivoIndicador.y + 35f
        );

        float progreso = tiempoElevacion / DURACION_ELEVACION;

        renderer.setColor(1f, 0.8f, 0.2f, 0.95f);

        renderer.arc(
            centro.x,
            centro.y,
            58f,
            90f,
            360f * progreso,
            48
        );

        renderer.setColor(1f, 1f, 1f, 1f);
    }

    public boolean consumirEventoImpulso() {

        boolean pendiente = eventoImpulsoPendiente;
        eventoImpulsoPendiente = false;

        return pendiente;
    }

    public boolean consumirEventoImpacto() {

        boolean pendiente = eventoImpactoPendiente;
        eventoImpactoPendiente = false;

        return pendiente;
    }

    public boolean estaOcultaAEnemigos() {
        return elevando || cayendo;
    }

    public boolean esInvulnerable() {
        return elevando || cayendo;
    }

    public boolean bloqueaControl() {
        return elevando || cayendo || bloqueoControlEsteFrame;
    }

    public boolean debeDibujarNave() {
        return !elevando || impulsando;
    }

    public float getDesplazamientoVisualY() {
        return desplazamientoVisualY;
    }

    public float getEscalaVisual() {
        return escalaVisual;
    }

    public float getAlphaVisual() {
        return alphaVisual;
    }
}