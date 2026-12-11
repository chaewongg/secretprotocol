package com.secretprotocol.naves.seraphm12;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.ArmaExplosiva;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.game.Melee;
import com.secretprotocol.naves.Nave;

public class Seraphm12 extends Nave {

    private final HabilidadEMultidisparoSeraph habilidadE =
        new HabilidadEMultidisparoSeraph();

    private final HabilidadQSeraphm12 habilidadQ =
        new HabilidadQSeraphm12();

    private final HabilidadShiftSeraphm12 habilidadShift =
        new HabilidadShiftSeraphm12();

    public Seraphm12(float x, float y) {
        super(
            x,
            y,
            800f,
            900f,
            6f,
            53f,
            53f,
            300f,
            crearArmaInicial(),
            new Melee(),
            "textures/Seraphm12/Seraphm12sinfuego.gif",
            "textures/Seraphm12/Seraphm12.gif"
        );
    }

    private static ArmaExplosiva crearArmaInicial() {
        float factorRadioCoop = 1f + getJugadoresExtraCoop() * 0.15f;
        ArmaExplosiva arma = new ArmaExplosiva(
            60f,
            900f,
            10f,
            0.50f,
            900f,
            200f * factorRadioCoop,
            120f
        );
        arma.setIdSonidoDisparo(GestorProyectiles.SONIDO_DISPARO_SERAPH);
        return arma;
    }

    @Override
    public void actualizar(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        habilidadE.actualizar(delta, this, gestorProyectiles, enemigos);
        habilidadShift.actualizar(delta, this, escenario, gestorProyectiles, enemigos, controlador);

        super.actualizar(
            delta,
            gestorProyectiles,
            escenario,
            enemigos,
            controlador
        );
    }

    @Override
    protected void actualizarHabilidadQ(float delta) {
        habilidadQ.actualizar(delta);
    }

    @Override
    protected boolean bloquearControlJugador() {
        return habilidadQ.estaActiva();
    }

    @Override
    public void dibujar(SpriteBatch batch) {
        habilidadShift.dibujar(batch, this);
        super.dibujar(batch);
    }

    @Override
    public void dibujarAparicion(ShapeRenderer renderer) {
        super.dibujarAparicion(renderer);
        habilidadE.dibujar(renderer, this);
        habilidadShift.dibujar(renderer, this);
    }

    @Override
    protected void activarHabilidadQ(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        habilidadQ.intentarActivar(this, cargaDefinitiva, gestorProyectiles, controlador);
    }

    @Override
    protected boolean activarHabilidadE(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        return habilidadE.activar(this, gestorProyectiles, enemigos);
    }

    @Override
    protected boolean activarHabilidadShift(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        return habilidadShift.activar(this, gestorProyectiles, enemigos, controlador);
    }

    public HabilidadShiftSeraphm12 getHabilidadShift() {
        return habilidadShift;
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

    @Override
    public void registrarDanioInfligido(float danioReal) {
        cargaDefinitiva.agregar(danioReal * 0.001f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarDanioRecibido(float danioReal) {
        cargaDefinitiva.agregar(danioReal * 0.001f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarProyectilesDestruidosConMelee(int cantidad) {
        cargaDefinitiva.agregar(cantidad * 0.4f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarProyectilesInterceptados(int cantidad) {
        cargaDefinitiva.agregar(cantidad * 0.4f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    protected void registrarUsoHabilidadE() {
        cargaDefinitiva.agregar(0.06f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    protected void registrarUsoHabilidadShift() {
        cargaDefinitiva.agregar(0.05f * getMultiplicadorCargaDefinitivaCoop());
    }
}