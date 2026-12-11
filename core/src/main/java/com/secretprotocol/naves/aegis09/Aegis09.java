package com.secretprotocol.naves.aegis09;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.ArmaRecta;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.game.Melee;
import com.secretprotocol.game.OcultableAEnemigos;
import com.secretprotocol.game.SistemaCargas;
import com.secretprotocol.naves.Nave;

public class Aegis09 extends Nave implements OcultableAEnemigos {

    private final HabilidadQCaidaAegis habilidadQ = new HabilidadQCaidaAegis();
    private final HabilidadEMatrizDefensaAegis habilidadE = new HabilidadEMatrizDefensaAegis();
    private final HabilidadShiftSobrecargaAegis habilidadShift = new HabilidadShiftSobrecargaAegis();
    private final ShaderSobrecargaAegis shaderSobrecarga = new ShaderSobrecargaAegis();

    public Aegis09(float x, float y) {
        super(
            x,
            y,
            650f,
            700f,
            5.5f,
            58f,
            50f,
            450f,
            250f,
            new ArmaRecta(75f, 1180f, 16f, 0.13f, 2, true),
            new Melee(),
            "textures/Aegis09/Aegis09sin fuego1.gif",
            "textures/Aegis09/Aegis09.gif"
        );
    }

    @Override
    protected float getReduccionDanioArmadura() {
        float base = getJugadoresExtraCoop() > 0 ? 0.48f : 0.40f;
        float extraShift = habilidadShift.getReduccionDanioExtra();
        float tope = getJugadoresExtraCoop() > 0 ? 0.88f : 0.85f;
        return Math.min(tope, base + extraShift);
    }

    @Override
    public boolean puedeDisparar() {
        return !habilidadE.bloqueaDisparo() && !habilidadShift.bloqueaDisparo();
    }

    @Override
    protected float getVelocidadMaximaEfectiva() {
        return velocidadMaxima * getMultiplicadorVelocidadActual();
    }

    public float getMultiplicadorVelocidadActual() {
        return habilidadShift.getMultiplicadorVelocidad();
    }

    @Override
    public boolean estaBloqueandoRetroceso() {
        return habilidadShift.bloqueaRetroceso();
    }

    @Override
    protected boolean permiteActivacionManualShift() {
        return false;
    }

    public float consumirVibracionImpactoShift() {
        return habilidadShift.consumirVibracionImpacto();
    }

    public ShaderProgram obtenerShaderSobrecarga() {
        return shaderSobrecarga.obtenerYConfigurar(habilidadShift, getDireccion());
    }
    
    public int getModoShaderShift() {
        if (habilidadShift.estaImpulsando()) return 2;
        if (habilidadShift.estaCargando()) return 1;
        if (habilidadShift.estaEnCooldown()) return 3;
        return 0;
    }

    public float getIntensidadShaderShift() {
        if (habilidadShift.estaImpulsando()) return 1f;
        if (habilidadShift.estaCargando()) return habilidadShift.getCargaAcumulada();
        if (habilidadShift.estaEnCooldown()) return 1f - habilidadShift.getPorcentajeCooldown();
        return 0f;
    }

    public void liberarRecursosAegis() {
        habilidadShift.detenerSonidos();
        habilidadE.detenerSonidos();
        shaderSobrecarga.dispose();
    }

    @Override
    public boolean estaOcultaAEnemigos() {
        return habilidadQ.estaOcultaAEnemigos();
    }

    @Override
    protected void activarHabilidadQ(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        habilidadQ.activar(this, escenario);
    }

    @Override
    protected void actualizarHabilidadQ(float delta) {
        habilidadQ.actualizar(delta, this);
    }

    @Override
    public float getDesplazamientoVisualY() {
        return habilidadQ.getDesplazamientoVisualY();
    }

    @Override
    public float getEscalaVisual() {
        return habilidadQ.getEscalaVisual();
    }

    @Override
    public float getAlphaVisual() {
        return habilidadQ.getAlphaVisual();
    }

    @Override
    public boolean debeDibujarNave() {
        return habilidadQ.debeDibujarNave();
    }

    @Override
    protected boolean esInvulnerableTemporal() {
        return habilidadQ.esInvulnerable() || super.esInvulnerableTemporal();
    }

    public boolean consumirEventoImpulso() {
        return habilidadQ.consumirEventoImpulso();
    }

    public boolean consumirEventoImpacto() {
        return habilidadQ.consumirEventoImpacto();
    }

    @Override
    public void dibujarAparicion(ShapeRenderer renderer) {
        super.dibujarAparicion(renderer);
        habilidadShift.dibujar(renderer, this);
        habilidadE.dibujar(renderer, this);
        habilidadQ.dibujar(renderer, this);
    }

    @Override
    protected boolean activarHabilidadShift(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        return habilidadShift.estaActiva();
    }

    @Override
    protected boolean activarHabilidadE(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        return habilidadE.estaActiva();
    }

    @Override
    protected boolean bloquearControlJugador() {
        return habilidadQ.bloqueaControl();
    }

    @Override
    public void actualizar(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        shaderSobrecarga.actualizar(delta);

        habilidadQ.actualizarSeleccionYConfirmacion(this, escenario, controlador);
        habilidadShift.actualizar(delta, this, controlador, enemigos);
        habilidadE.actualizar(delta, this, controlador);

        if (habilidadShift.consumirEventoActivacion()) {
            registrarUsoHabilidadShift();
        }

        // Asegurar que en Android no quede un toque de destino congelando el apuntado
        if (controlador != null && !habilidadQ.bloqueaControl()) {
            controlador.limpiarDestinoMundoTactil();
        }

        super.actualizar(delta, gestorProyectiles, escenario, enemigos, controlador);

        habilidadE.absorberProyectiles(this, gestorProyectiles);
        habilidadQ.procesarImpactoPendiente(this, enemigos, gestorProyectiles);
        habilidadQ.limpiarBloqueoFrame();
    }

    public boolean tieneBarraCombustibleShift() {
        return true;
    }

    public float getPorcentajeCombustibleShift() {
        return habilidadShift.getPorcentajeCombustible();
    }

    public float getPorcentajeCooldownShift() {
        return habilidadShift.getPorcentajeCooldown();
    }

    public boolean estaShiftEnCooldown() {
        return habilidadShift.estaEnCooldown();
    }

    public float getTiempoCooldownShift() {
        return habilidadShift.getTiempoCooldown();
    }

    public boolean estaShiftActiva() {
        return habilidadShift.estaActiva();
    }

    @Override
    public SistemaCargas getSistemaCargasHabilidadShift() {
        return null;
    }

    @Override
    public boolean tieneIndicadorHabilidadE() {
        return true;
    }

    @Override
    public float getPorcentajeRecargaHabilidadE() {
        return habilidadE.getPorcentajeRecarga();
    }

    @Override
    public float getTiempoRecargaHabilidadE() {
        return habilidadE.getTiempoRecarga();
    }

    @Override
    public boolean estaPreparandoHabilidadE() {
        return habilidadE.estaActiva();
    }

    @Override
    public float getProgresoPreparacionHabilidadE() {
        return habilidadE.getProgresoActiva();
    }

    public boolean estaEActiva() {
        return habilidadE.estaActiva();
    }

    public boolean estaEEnCooldown() {
        return habilidadE.estaEnCooldown();
    }

    public float getPorcentajeRecursoE() {
        return habilidadE.getPorcentajeRecurso();
    }

    @Override
    public void registrarDanioRecibido(float danioReal) {
        super.registrarDanioRecibido(danioReal);
        cargaDefinitiva.agregar(danioReal * 0.04f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarDanioInfligido(float danioReal) {
        cargaDefinitiva.agregar(danioReal * 0.06f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarProyectilesDestruidosConMelee(int cantidad) {
        cargaDefinitiva.agregar(cantidad * 0.6f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarProyectilesInterceptados(int cantidad) {
        cargaDefinitiva.agregar(cantidad * 0.6f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    protected void registrarUsoHabilidadE() {
        cargaDefinitiva.agregar(2.5f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    protected void registrarUsoHabilidadShift() {
        cargaDefinitiva.agregar(2.5f * getMultiplicadorCargaDefinitivaCoop());
    }
}