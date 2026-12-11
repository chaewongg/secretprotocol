package com.secretprotocol.hud;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.aegis09.Aegis09;
import com.secretprotocol.naves.kairax.Kairax;
import com.secretprotocol.naves.seraphm12.Seraphm12;

public class ControlesTactilesHUD {

    public static boolean FORZAR_EN_ESCRITORIO = false;

    private final boolean activo;
    private final Stage stage;
    private final ControladorJugador controlador;
    private Nave jugador;

    private Touchpad stickMovimiento;
    private Touchpad stickApuntado;

    private BotonDireccionalTactil btnE;
    private BotonDireccionalTactil btnShift;
    private BotonTactil btnQ;
    private BotonTactil btnMelee;
    private BotonTactil btnPausa;

    private Texture texBaseStick;
    private Texture texPerillaMov;
    private Texture texPerillaAtaque;
    private Texture texCirculoBoton;
    private Texture texCirculoCooldown;

    private final BitmapFont fuente;
    private final GlyphLayout layout = new GlyphLayout();

    // Margen izquierdo ampliado para alojar el botón MELEE a la izquierda del stick
    private static final float MARGEN_STICK_IZQ_X = 118f;
    private static final float MARGEN_BORDE_DER_X = 65f;
    private static final float MARGEN_INFERIOR_Y = 65f;
    private static final float STICK_MOV_TAM = 185f;
    private static final float STICK_ATK_TAM = 175f;

    private static final float BTN_E_TAM = 84f;
    private static final float BTN_S_TAM = 84f;
    private static final float BTN_Q_TAM = 108f;
    private static final float BTN_M_TAM = 82f;
    private static final float BTN_PAUSA_TAM = 66f;

    public ControlesTactilesHUD(Stage stage, ControladorJugador controlador, Nave jugador, BitmapFont fuente) {
        this.stage = stage;
        this.controlador = controlador;
        this.jugador = jugador;
        this.fuente = fuente;
        this.activo = (Gdx.app.getType() == Application.ApplicationType.Android) || FORZAR_EN_ESCRITORIO;

        if (!activo) {
            return;
        }

        crearTexturasProcedurales();
        construirWidgets();
        reubicarSegunViewport();
    }

    public boolean estaActivo() {
        return activo;
    }

    public void setJugador(Nave jugador) {
        this.jugador = jugador;
    }

    private void crearTexturasProcedurales() {
        texBaseStick = crearCirculo(180, new Color(0.10f, 0.14f, 0.22f, 0.38f), new Color(0.45f, 0.75f, 1.0f, 0.60f), 4);
        texPerillaMov = crearCirculo(80, new Color(0.35f, 0.70f, 1.0f, 0.75f), new Color(0.85f, 0.95f, 1.0f, 0.92f), 3);
        texPerillaAtaque = crearCirculo(80, new Color(1.0f, 0.38f, 0.28f, 0.80f), new Color(1.0f, 0.85f, 0.75f, 0.95f), 3);
        texCirculoBoton = crearCirculo(120, new Color(0.08f, 0.13f, 0.22f, 0.78f), new Color(0.40f, 0.82f, 1.0f, 0.88f), 4);
        texCirculoCooldown = crearCirculo(120, new Color(0.03f, 0.05f, 0.09f, 0.84f), new Color(0.35f, 0.42f, 0.52f, 0.65f), 4);
    }

    private Texture crearCirculo(int diametro, Color relleno, Color borde, int grosorBorde) {
        Pixmap pm = new Pixmap(diametro, diametro, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        int radio = diametro / 2;

        for (int y = 0; y < diametro; y++) {
            for (int x = 0; x < diametro; x++) {
                float dist = Vector2.dst(x + 0.5f, y + 0.5f, radio, radio);
                if (dist <= radio - grosorBorde) {
                    pm.setColor(relleno);
                    pm.drawPixel(x, y);
                } else if (dist <= radio) {
                    pm.setColor(borde);
                    pm.drawPixel(x, y);
                }
            }
        }
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private void construirWidgets() {
        Touchpad.TouchpadStyle estiloMov = new Touchpad.TouchpadStyle(
            new TextureRegionDrawable(new TextureRegion(texBaseStick)),
            new TextureRegionDrawable(new TextureRegion(texPerillaMov))
        );
        stickMovimiento = new Touchpad(10f, estiloMov);
        stickMovimiento.setResetOnTouchUp(true);
        stage.addActor(stickMovimiento);

        Touchpad.TouchpadStyle estiloAtk = new Touchpad.TouchpadStyle(
            new TextureRegionDrawable(new TextureRegion(texBaseStick)),
            new TextureRegionDrawable(new TextureRegion(texPerillaAtaque))
        );
        stickApuntado = new Touchpad(8f, estiloAtk);
        stickApuntado.setResetOnTouchUp(true);
        stage.addActor(stickApuntado);

        btnE = new BotonDireccionalTactil(BTN_E_TAM, "E", () -> controlador.dispararPulsoE());
        btnShift = new BotonDireccionalTactil(BTN_S_TAM, "SHIFT", () -> controlador.dispararPulsoShift());
        btnQ = new BotonTactil(BTN_Q_TAM, "Q", () -> controlador.dispararPulsoQ());
        btnMelee = new BotonTactil(BTN_M_TAM, "MELEE", () -> controlador.dispararPulsoMelee());
        btnPausa = new BotonTactil(BTN_PAUSA_TAM, "PAUSA", () -> controlador.dispararPulsoPausa());

        stage.addActor(btnE);
        stage.addActor(btnShift);
        stage.addActor(btnQ);
        stage.addActor(btnMelee);
        stage.addActor(btnPausa);

        // Listener global en el Stage para tocar directamente en pantalla el destino de la Q de Aegis
        stage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (jugador instanceof Aegis09 && ((Aegis09) jugador).estaOcultaAEnemigos()) {
                    Actor objetivoHit = stage.hit(x, y, true);
                    // Ignorar si tocó un botón HUD o stick
                    if (objetivoHit == null || objetivoHit == stage.getRoot()) {
                        controlador.solicitarToqueDestinoMundo(Gdx.input.getX(pointer), Gdx.input.getY(pointer));
                        return true;
                    }
                }
                return false;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (jugador instanceof Aegis09 && ((Aegis09) jugador).estaOcultaAEnemigos()) {
                    Actor objetivoHit = stage.hit(x, y, true);
                    if (objetivoHit == null || objetivoHit == stage.getRoot()) {
                        controlador.actualizarArrastreDestinoMundo(Gdx.input.getX(pointer), Gdx.input.getY(pointer));
                    }
                }
            }
        });
    }

    public void reubicarSegunViewport() {
        if (!activo || stage == null) return;

        float anchoMundo = stage.getViewport().getWorldWidth();
        float altoMundo = stage.getViewport().getWorldHeight();

        // Stick izquierdo
        stickMovimiento.setBounds(MARGEN_STICK_IZQ_X, MARGEN_INFERIOR_Y, STICK_MOV_TAM, STICK_MOV_TAM);

        // Botón Melee ubicado a la izquierda del joystick de dirección
        float centroMovX = MARGEN_STICK_IZQ_X + STICK_MOV_TAM * 0.5f;
        float centroMovY = MARGEN_INFERIOR_Y + STICK_MOV_TAM * 0.5f;
        colocarEnArco(btnMelee, centroMovX, centroMovY, 148f, 148f, BTN_M_TAM);

        // Stick derecho anclado a la esquina inferior derecha
        float atkX = anchoMundo - MARGEN_BORDE_DER_X - STICK_ATK_TAM;
        float atkY = MARGEN_INFERIOR_Y;
        stickApuntado.setBounds(atkX, atkY, STICK_ATK_TAM, STICK_ATK_TAM);

        // Orden en arco: SHIFT abajo (175°), E en medio (132°) y Q arriba (82°)
        float centroAtkX = atkX + STICK_ATK_TAM * 0.5f;
        float centroAtkY = atkY + STICK_ATK_TAM * 0.5f;
        float radioArco = 168f;

        colocarEnArco(btnShift, centroAtkX, centroAtkY, radioArco, 175f, BTN_S_TAM);
        colocarEnArco(btnE, centroAtkX, centroAtkY, radioArco, 132f, BTN_E_TAM);
        colocarEnArco(btnQ, centroAtkX, centroAtkY, radioArco + 12f, 82f, BTN_Q_TAM);

        // Botón de pausa arriba a la derecha
        btnPausa.setBounds(
            anchoMundo - MARGEN_BORDE_DER_X - BTN_PAUSA_TAM,
            altoMundo - 36f - BTN_PAUSA_TAM,
            BTN_PAUSA_TAM,
            BTN_PAUSA_TAM
        );
        btnPausa.toFront();
    }

    private void colocarEnArco(Actor actor, float cx, float cy, float radio, float anguloGrados, float tam) {
        float rad = (float) Math.toRadians(anguloGrados);
        float bx = cx + (float) Math.cos(rad) * radio - tam * 0.5f;
        float by = cy + (float) Math.sin(rad) * radio - tam * 0.5f;
        actor.setBounds(bx, by, tam, tam);
    }

    /** Botón táctil estándar (Q, MELEE, PAUSA) */
    private class BotonTactil extends Actor {
        protected final String tipo;
        protected final ClickListener clickListener;

        BotonTactil(float tam, final String tipo, final Runnable accionAlPresionar) {
            this.tipo = tipo;
            this.clickListener = new ClickListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    boolean ok = super.touchDown(event, x, y, pointer, button);
                    if (ok && accionAlPresionar != null) {
                        accionAlPresionar.run();
                    }
                    return ok;
                }
            };
            setSize(tam, tam);
            setTouchable(Touchable.enabled);
            addListener(clickListener);
        }

        public boolean estaMantenido() {
            return clickListener.isPressed();
        }

        @Override
        public Actor hit(float x, float y, boolean touchable) {
            if (touchable && getTouchable() != Touchable.enabled) return null;
            float radioHit = (getWidth() * 0.5f) + 18f;
            float dx = x - (getWidth() * 0.5f);
            float dy = y - (getHeight() * 0.5f);
            return (dx * dx + dy * dy <= radioHit * radioHit) ? this : null;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            float escalaPresion = clickListener.isVisualPressed() ? 0.88f : 1.0f;
            float w = getWidth() * escalaPresion;
            float h = getHeight() * escalaPresion;
            float dx = getX() + (getWidth() - w) * 0.5f;
            float dy = getY() + (getHeight() - h) * 0.5f;

            boolean disponible = esHabilidadDisponible(tipo);
            float cdSegundos = obtenerCooldownRestante(tipo);
            boolean aegisApuntandoQ = tipo.equals("Q")
                && jugador instanceof Aegis09
                && ((Aegis09) jugador).estaOcultaAEnemigos();

            batch.setColor(Color.WHITE);
            batch.draw(disponible ? texCirculoBoton : texCirculoCooldown, dx, dy, w, h);

            if (tipo.equals("PAUSA")) {
                dibujarTextoCentrado(batch, "II", getX(), getY(), getWidth(), getHeight(), Color.WHITE, 1.35f);
                return;
            }

            String etiquetaTecla = tipo;
            float escalaTecla = tipo.equals("Q") ? 1.55f : (tipo.equals("SHIFT") || tipo.equals("MELEE") ? 0.95f : 1.30f);

            if (cdSegundos > 0.05f) {
                dibujarTextoCentrado(batch, etiquetaTecla, getX(), getY() + getHeight() * 0.22f, getWidth(), getHeight() * 0.5f, Color.LIGHT_GRAY, escalaTecla * 0.72f);
                String textoCd = String.format("%.1fs", cdSegundos);
                dibujarTextoCentrado(batch, textoCd, getX(), getY() - getHeight() * 0.16f, getWidth(), getHeight() * 0.55f, Color.YELLOW, 1.15f);
            } else if (tipo.equals("Q") && !aegisApuntandoQ && jugador != null && jugador.getCargaDefinitiva() != null && !jugador.getCargaDefinitiva().estaCompleta()) {
                int pct = (int) jugador.getCargaDefinitiva().getPorcentaje();
                dibujarTextoCentrado(batch, "Q", getX(), getY() + getHeight() * 0.22f, getWidth(), getHeight() * 0.5f, Color.LIGHT_GRAY, 1.10f);
                dibujarTextoCentrado(batch, pct + "%", getX(), getY() - getHeight() * 0.16f, getWidth(), getHeight() * 0.55f, Color.CYAN, 1.10f);
            } else {
                Color colorListo = tipo.equals("Q") ? Color.CYAN : Color.WHITE;
                dibujarTextoCentrado(batch, etiquetaTecla, getX(), getY(), getWidth(), getHeight(), colorListo, escalaTecla);

                if (tipo.equals("SHIFT") && jugador instanceof Kairax && jugador.getSistemaCargasHabilidadShift() != null) {
                    int cargas = jugador.getSistemaCargasHabilidadShift().getCargasActuales();
                    dibujarTextoCentrado(batch, "x" + cargas, getX(), getY() - getHeight() * 0.28f, getWidth(), getHeight() * 0.4f, Color.CYAN, 0.85f);
                }
            }

            batch.setColor(Color.WHITE);
        }
    }

    /** Botón que permite presionar y arrastrar en cualquier dirección para apuntar E y SHIFT */
    private class BotonDireccionalTactil extends BotonTactil {
        private final Vector2 vectorArrastre = new Vector2();
        private boolean arrastrandoDireccion = false;

        BotonDireccionalTactil(float tam, String tipo, Runnable accionAlPresionar) {
            super(tam, tipo, accionAlPresionar);
            addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    arrastrandoDireccion = false;
                    vectorArrastre.setZero();
                    return true;
                }

                @Override
                public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    float cx = getWidth() * 0.5f;
                    float cy = getHeight() * 0.5f;
                    float dx = x - cx;
                    float dy = y - cy;
                    float dist = (float) Math.sqrt(dx * dx + dy * dy);
                    if (dist > 14f) {
                        arrastrandoDireccion = true;
                        vectorArrastre.set(dx / dist, dy / dist);
                    }
                }

                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    arrastrandoDireccion = false;
                    vectorArrastre.setZero();
                }
            });
        }

        public boolean tieneDireccionActiva() {
            return estaMantenido() && arrastrandoDireccion && !vectorArrastre.isZero();
        }

        public Vector2 getDireccionArrastre() {
            return vectorArrastre;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            super.draw(batch, parentAlpha);
            // Dibujar indicador direccional cuando se arrastra el botón
            if (tieneDireccionActiva()) {
                float cx = getX() + getWidth() * 0.5f + vectorArrastre.x * (getWidth() * 0.58f);
                float cy = getY() + getHeight() * 0.5f + vectorArrastre.y * (getHeight() * 0.58f);
                batch.setColor(Color.CYAN);
                batch.draw(texPerillaMov, cx - 12f, cy - 12f, 24f, 24f);
                batch.setColor(Color.WHITE);
            }
        }
    }

    private boolean esHabilidadDisponible(String tipo) {
        if (jugador == null) return true;
        switch (tipo) {
            case "Q":
                if (jugador instanceof Aegis09 && ((Aegis09) jugador).estaOcultaAEnemigos()) {
                    return true;
                }
                return jugador.getCargaDefinitiva() != null && jugador.getCargaDefinitiva().estaCompleta();
            case "E":
                if (jugador instanceof Aegis09) return !((Aegis09) jugador).estaEEnCooldown();
                if (jugador instanceof Kairax) return ((Kairax) jugador).estaRebobinadoDisponible();
                return jugador.getTiempoRecargaHabilidadE() <= 0f;
            case "SHIFT":
                if (jugador instanceof Kairax) {
                    return jugador.getSistemaCargasHabilidadShift() != null
                        && jugador.getSistemaCargasHabilidadShift().getCargasActuales() > 0;
                }
                if (jugador instanceof Aegis09) return !((Aegis09) jugador).estaShiftEnCooldown();
                if (jugador instanceof Seraphm12) {
                    return ((Seraphm12) jugador).getHabilidadShift() != null
                        && ((Seraphm12) jugador).getHabilidadShift().getTiempoRecarga() <= 0f;
                }
                return true;
            default:
                return true;
        }
    }

    private float obtenerCooldownRestante(String tipo) {
        if (jugador == null) return 0f;
        switch (tipo) {
            case "E":
                return Math.max(0f, jugador.getTiempoRecargaHabilidadE());
            case "SHIFT":
                if (jugador instanceof Aegis09) return Math.max(0f, ((Aegis09) jugador).getTiempoCooldownShift());
                if (jugador instanceof Seraphm12 && ((Seraphm12) jugador).getHabilidadShift() != null) {
                    return Math.max(0f, ((Seraphm12) jugador).getHabilidadShift().getTiempoRecarga());
                }
                return 0f;
            default:
                return 0f;
        }
    }

    private void dibujarTextoCentrado(Batch batch, String texto, float x, float y, float w, float h, Color color, float escala) {
        if (fuente == null) return;
        float escOrigX = fuente.getData().scaleX;
        float escOrigY = fuente.getData().scaleY;

        fuente.getData().setScale(escala);
        layout.setText(fuente, texto);
        fuente.setColor(color);
        fuente.draw(batch, layout, x + (w - layout.width) * 0.5f, y + (h + layout.height) * 0.5f);

        fuente.getData().setScale(escOrigX, escOrigY);
        fuente.setColor(Color.WHITE);
    }

    public void actualizar() {
        if (!activo || controlador == null) return;

        btnPausa.toFront();

        controlador.setStickIzquierdo(
            stickMovimiento.getKnobPercentX(),
            stickMovimiento.getKnobPercentY()
        );

        controlador.setStickDerecho(
            stickApuntado.getKnobPercentX(),
            stickApuntado.getKnobPercentY(),
            stickApuntado.isTouched()
        );

        // Enviar estado continuo y dirección de arrastre de E y SHIFT
        controlador.setManteniendoE(btnE.estaMantenido());
        if (btnE.tieneDireccionActiva()) {
            controlador.setDireccionHabilidadTactil(btnE.getDireccionArrastre().x, btnE.getDireccionArrastre().y, true);
        } else if (btnShift.tieneDireccionActiva()) {
            controlador.setDireccionHabilidadTactil(btnShift.getDireccionArrastre().x, btnShift.getDireccionArrastre().y, true);
        } else {
            controlador.setDireccionHabilidadTactil(0f, 0f, false);
        }

        controlador.setManteniendoShift(btnShift.estaMantenido());
        controlador.setManteniendoQ(btnQ.estaMantenido());
        controlador.setManteniendoMelee(btnMelee.estaMantenido());
    }

    public void dispose() {
        if (texBaseStick != null) texBaseStick.dispose();
        if (texPerillaMov != null) texPerillaMov.dispose();
        if (texPerillaAtaque != null) texPerillaAtaque.dispose();
        if (texCirculoBoton != null) texCirculoBoton.dispose();
        if (texCirculoCooldown != null) texCirculoCooldown.dispose();
    }
}