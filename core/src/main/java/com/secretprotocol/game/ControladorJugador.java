package com.secretprotocol.game;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.secretprotocol.hud.ControlesTactilesHUD;

public class ControladorJugador {

    private final Vector2 direccionMovimiento = new Vector2();
    private final Vector2 posicionApuntado = new Vector2();

    // Estado táctil (Android / Simulación táctil)
    private final Vector2 stickIzquierdo = new Vector2();
    private final Vector2 stickDerecho = new Vector2();
    private final Vector2 ultimaDireccionVista = new Vector2(0, 1);
    private boolean stickDerechoActivo = false;

    // Arrastre direccional desde los botones E / SHIFT
    private final Vector2 direccionArrastreHabilidad = new Vector2();
    private boolean arrastreHabilidadActivo = false;

    // Toque directo en pantalla para habilidades de área (Q de Aegis-09)
    private boolean toqueDestinoPendiente = false;
    private boolean arrastreDestinoActivo = false;
    private float toquePantallaX = 0f;
    private float toquePantallaY = 0f;
    private final Vector2 destinoMundoTactil = new Vector2();
    private boolean tieneDestinoMundoTactil = false;

    // Pulsos táctiles de un solo frame
    private boolean pulsoQ = false;
    private boolean pulsoE = false;
    private boolean pulsoShift = false;
    private boolean pulsoMelee = false;
    private boolean pulsoPerk = false;
    private boolean pulsoPausa = false;

    // Estado continuo mientras se mantiene presionado el botón táctil
    private boolean manteniendoQ = false;
    private boolean manteniendoE = false;
    private boolean manteniendoShift = false;
    private boolean manteniendoMelee = false;

    private boolean disparando;
    private boolean ataqueMelee;

    private boolean habilidadQ;
    private boolean habilidadE;
    private boolean eSostenido;
    private boolean habilidadShift;
    private boolean shiftSostenido;

    private boolean dashAdelante;
    private boolean dashAtras;

    private boolean usarPerk;
    private boolean pausar;

    public boolean esModoTactil() {
        return Gdx.app.getType() == Application.ApplicationType.Android
            || ControlesTactilesHUD.FORZAR_EN_ESCRITORIO;
    }

    public void actualizar(Viewport viewport) {
        actualizar(viewport, Vector2.Zero);
    }

    public void actualizar(Viewport viewport, Vector2 centroNaveMundo) {
        if (esModoTactil()) {
            actualizarTactil(viewport, centroNaveMundo);
        } else {
            actualizarEscritorio(viewport);
        }
    }

    private void actualizarTactil(Viewport viewport, Vector2 centroNaveMundo) {
        // 1. Movimiento (Joystick Izquierdo)
        direccionMovimiento.set(stickIzquierdo);
        if (direccionMovimiento.len2() > 1f) {
            direccionMovimiento.nor();
        }

        // 2. Direccionamiento:
        // Prioridad 1: Arrastre directo sobre el botón E o SHIFT
        // Prioridad 2: Joystick derecho (disparo)
        // Prioridad 3: Joystick izquierdo (movimiento)
        if (arrastreHabilidadActivo && direccionArrastreHabilidad.len2() > 0.04f) {
            ultimaDireccionVista.set(direccionArrastreHabilidad).nor();
            tieneDestinoMundoTactil = false;
            toqueDestinoPendiente = false;
            disparando = false;
        } else if (stickDerechoActivo && stickDerecho.len2() > 0.04f) {
            ultimaDireccionVista.set(stickDerecho).nor();
            tieneDestinoMundoTactil = false;
            toqueDestinoPendiente = false;
            disparando = true;
        } else {
            disparando = false;
            if (direccionMovimiento.len2() > 0.04f) {
                ultimaDireccionVista.set(direccionMovimiento).nor();
                tieneDestinoMundoTactil = false;
                toqueDestinoPendiente = false;
            }
        }

        // Proyectar toque directo en pantalla al mundo solo si está activo
        if ((toqueDestinoPendiente || arrastreDestinoActivo) && viewport != null) {
            destinoMundoTactil.set(toquePantallaX, toquePantallaY);
            viewport.unproject(destinoMundoTactil);
            tieneDestinoMundoTactil = true;
        }

        if (tieneDestinoMundoTactil) {
            posicionApuntado.set(destinoMundoTactil);
        } else {
            posicionApuntado.set(centroNaveMundo).mulAdd(ultimaDireccionVista, 350f);
        }

        // 3. Pulsos y estados sostenidos de botones HUD
        habilidadQ = pulsoQ;
        habilidadE = pulsoE;
        eSostenido = manteniendoE || pulsoE;

        shiftSostenido = manteniendoShift || pulsoShift;
        habilidadShift = pulsoShift || (shiftSostenido && (arrastreHabilidadActivo || direccionMovimiento.len2() > 0.04f));

        ataqueMelee = pulsoMelee || manteniendoMelee;
        usarPerk = pulsoPerk;
        pausar = pulsoPausa;

        dashAdelante = shiftSostenido && (arrastreHabilidadActivo || (direccionMovimiento.len2() > 0.04f && direccionMovimiento.y >= -0.35f));
        dashAtras = shiftSostenido && !arrastreHabilidadActivo && direccionMovimiento.y < -0.35f;

        // Limpiar pulsos de un solo frame
        pulsoQ = false;
        pulsoE = false;
        pulsoShift = false;
        pulsoMelee = false;
        pulsoPerk = false;
        arrastreDestinoActivo = false;
    }

    private void actualizarEscritorio(Viewport viewport) {
        direccionMovimiento.setZero();

        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            direccionMovimiento.y += 1;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            direccionMovimiento.y -= 1;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            direccionMovimiento.x -= 1;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            direccionMovimiento.x += 1;
        }

        if (direccionMovimiento.len2() > 1) {
            direccionMovimiento.nor();
        }

        posicionApuntado.set(
            Gdx.input.getX(),
            Gdx.input.getY()
        );

        viewport.unproject(posicionApuntado);

        disparando = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        ataqueMelee = Gdx.input.isButtonPressed(Input.Buttons.RIGHT);

        habilidadQ = Gdx.input.isKeyJustPressed(Input.Keys.Q);
        habilidadE = Gdx.input.isKeyJustPressed(Input.Keys.E);
        eSostenido = Gdx.input.isKeyPressed(Input.Keys.E);

        boolean shiftPresionado = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
        boolean shiftNuevo = Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_LEFT);
        boolean wNuevo = Gdx.input.isKeyJustPressed(Input.Keys.W);
        boolean sNuevo = Gdx.input.isKeyJustPressed(Input.Keys.S);
        boolean aNuevo = Gdx.input.isKeyJustPressed(Input.Keys.A);
        boolean dNuevo = Gdx.input.isKeyJustPressed(Input.Keys.D);

        shiftSostenido = shiftPresionado;

        dashAdelante = shiftPresionado && Gdx.input.isKeyPressed(Input.Keys.W);
        dashAtras = shiftPresionado && Gdx.input.isKeyPressed(Input.Keys.S);

        habilidadShift = shiftNuevo
            || (shiftPresionado && (
                wNuevo || sNuevo || aNuevo || dNuevo
            ));

        usarPerk = Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
        pausar = Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }

    // --- Métodos llamados por el HUD Táctil ---

    public void setStickIzquierdo(float x, float y) {
        this.stickIzquierdo.set(x, y);
    }

    public void setStickDerecho(float x, float y, boolean tocando) {
        this.stickDerecho.set(x, y);
        this.stickDerechoActivo = tocando;
    }

    public void setDireccionHabilidadTactil(float x, float y, boolean activo) {
        this.direccionArrastreHabilidad.set(x, y);
        this.arrastreHabilidadActivo = activo;
    }

    public boolean tieneDireccionHabilidadTactil() {
        return arrastreHabilidadActivo && direccionArrastreHabilidad.len2() > 0.04f;
    }

    public Vector2 getDireccionHabilidadTactil() {
        return direccionArrastreHabilidad;
    }

    public void solicitarToqueDestinoMundo(float screenX, float screenY) {
        this.toquePantallaX = screenX;
        this.toquePantallaY = screenY;
        this.toqueDestinoPendiente = true;
        this.arrastreDestinoActivo = true;
    }

    public void actualizarArrastreDestinoMundo(float screenX, float screenY) {
        this.toquePantallaX = screenX;
        this.toquePantallaY = screenY;
        this.arrastreDestinoActivo = true;
    }

    public boolean consumirToqueDestinoMundo(Vector2 salidaMundo) {
        if (!toqueDestinoPendiente || !tieneDestinoMundoTactil) {
            return false;
        }
        salidaMundo.set(destinoMundoTactil);
        toqueDestinoPendiente = false;
        tieneDestinoMundoTactil = false;
        return true;
    }

    public void limpiarDestinoMundoTactil() {
        toqueDestinoPendiente = false;
        tieneDestinoMundoTactil = false;
    }

    public void dispararPulsoQ() { this.pulsoQ = true; }
    public void dispararPulsoE() { this.pulsoE = true; }
    public void dispararPulsoShift() { this.pulsoShift = true; }
    public void dispararPulsoMelee() { this.pulsoMelee = true; }
    public void dispararPulsoPerk() { this.pulsoPerk = true; }
    public void dispararPulsoPausa() { this.pulsoPausa = true; }

    public boolean consumirPulsoPausaTactil() {
        if (pulsoPausa) {
            pulsoPausa = false;
            pausar = false;
            return true;
        }
        return false;
    }

    public void setManteniendoQ(boolean manteniendo) { this.manteniendoQ = manteniendo; }
    public void setManteniendoE(boolean manteniendo) { this.manteniendoE = manteniendo; }
    public void setManteniendoShift(boolean manteniendo) { this.manteniendoShift = manteniendo; }
    public void setManteniendoMelee(boolean manteniendo) { this.manteniendoMelee = manteniendo; }

    // --- Getters ---

    public Vector2 getDireccionMovimiento() {
        return direccionMovimiento;
    }

    public Vector2 getPosicionApuntado() {
        return posicionApuntado;
    }

    public boolean estaDisparando() {
        return disparando;
    }

    public boolean solicitaMelee() {
        return ataqueMelee;
    }

    public boolean solicitaHabilidadQ() {
        return habilidadQ;
    }

    public boolean estaManteniendoQ() {
        return manteniendoQ;
    }

    public boolean solicitaHabilidadE() {
        return habilidadE;
    }

    public boolean estaManteniendoE() {
        return eSostenido;
    }

    public boolean solicitaHabilidadShift() {
        return habilidadShift;
    }

    public boolean estaManteniendoShift() {
        return shiftSostenido;
    }

    public boolean solicitaDashAdelante() {
        return dashAdelante;
    }

    public boolean solicitaDashAtras() {
        return dashAtras;
    }

    public boolean solicitaPerk() {
        return usarPerk;
    }

    public boolean solicitaPausa() {
        return pausar;
    }
}