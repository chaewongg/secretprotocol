package com.secretprotocol.naves.kairax;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.ArmaDual;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.game.Melee;
import com.secretprotocol.game.Proyectil;
import com.secretprotocol.game.SistemaCargas;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.utilities.GestorSonido;

public class Kairax extends Nave {

    private static final float VOLUMEN_SONIDO_SHIFT = 0.70f;
    private static final float VOLUMEN_SONIDO_E = 0.80f;
    private static final float VOLUMEN_SONIDO_Q = 0.85f;

    // ------------------------------------------------ Distorsion temporal

    private static final float DURACION_DISTORSION = 6f;
    private static final float BONO_DURACION_DISTORSION_POR_ALIADO = 1.0f;
    private static final float FACTOR_TIEMPO_ENEMIGOS = 0.25f;

    private float tiempoDistorsion = 0f;

    // ------------------------------------------------ Destello

    private static final int CARGAS_MAXIMAS_DESTELLO = 3;
    private static final float TIEMPO_RECARGA_DESTELLO = 4f;
    private static final float DISTANCIA_DESTELLO = 190f;
    private static final float PASO_COLISION_DESTELLO = 4f;

    private final SistemaCargas cargasDestello =
        new SistemaCargas(CARGAS_MAXIMAS_DESTELLO, TIEMPO_RECARGA_DESTELLO);

    private final Vector2 origenDestello = new Vector2();
    private final Vector2 destinoDestello = new Vector2();

    private final Rectangle rectDestello = new Rectangle();
    private final Rectangle rectObjetivoDestello = new Rectangle();

    private boolean eventoDestelloPendiente = false;

    // ------------------------------------------------ Rebobinado

    private static final float DURACION_REBOBINADO = 5f;
    private static final float RECARGA_REBOBINADO = 8f;
    private static final float RADIO_IMPACTO_REBOBINADO = 190f;
    private static final float DANIO_REBOBINADO = 300f;

    private static final float DURACION_PREPARACION_REBOBINADO = 0.4f;

    private final Array<EstadoRebobinado> historialRebobinado = new Array<>(true, 360);
    private final Array<Vector2> recorridoRebobinado = new Array<>(false, 360);

    private final Vector2 posicionRebobinado = new Vector2();
    private final Rectangle rectObjetivoRebobinado = new Rectangle();
    private final Vector2 direccionEmpujeRebobinado = new Vector2();

    private float tiempoHistorialRebobinado = 0f;
    private float tiempoRecargaRebobinado = 0f;
    private float tiempoPreparacionRebobinado = 0f;
    private long idSonidoRebobinadoActivo = -1L;

    private EstadoRebobinado estadoPendienteRebobinado;

    private boolean ejecucionRebobinadoPendiente = false;
    private boolean eventoRebobinadoPendiente = false;
    private boolean reposicionamientoPendiente = false;

    private static class EstadoRebobinado {

        private final float tiempo;
        private final float x;
        private final float y;
        private final float vida;

        private EstadoRebobinado(float tiempo, float x, float y, float vida) {
            this.tiempo = tiempo;
            this.x = x;
            this.y = y;
            this.vida = vida;
        }
    }

    // ------------------------------------------------ Constructor

    public Kairax(float x, float y) {
        super(
            x,
            y,
            1000f,
            1200f,
            7f,
            41f,
            41f,
            175f,
            new ArmaDual(41f, 2700f, 10f, 0.10f, 18f, 1000f),
            new Melee(),
            "textures/Kairax/Kairaxsin fuego1.gif",
            "textures/Kairax/Kairax4.gif"
        );
    }

    // ------------------------------------------------ Habilidad Q

    @Override
    protected void activarHabilidadQ(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        if (tiempoDistorsion > 0f) {
            return;
        }
        if (!cargaDefinitiva.consumir()) {
            return;
        }

        tiempoDistorsion = DURACION_DISTORSION
            + getJugadoresExtraCoop() * BONO_DURACION_DISTORSION_POR_ALIADO;

        GestorSonido.reproducir(
            GestorSonido.SONIDO_KAIRAX_Q,
            VOLUMEN_SONIDO_Q,
            1.0f
        );
    }

    @Override
    protected void actualizarHabilidadQ(float delta) {
        if (tiempoDistorsion > 0f) {
            tiempoDistorsion = Math.max(0f, tiempoDistorsion - delta);
        }

        cargasDestello.actualizar(delta);

        if (tiempoRecargaRebobinado > 0f) {
            tiempoRecargaRebobinado = Math.max(0f, tiempoRecargaRebobinado - delta);
        }

        if (tiempoPreparacionRebobinado > 0f) {
            tiempoPreparacionRebobinado = Math.max(0f, tiempoPreparacionRebobinado - delta);
            if (tiempoPreparacionRebobinado <= 0f && estadoPendienteRebobinado != null) {
                ejecucionRebobinadoPendiente = true;
            }
        }
    }

    @Override
    public float getFactorTiempoEnemigos() {
        return tiempoDistorsion > 0f ? FACTOR_TIEMPO_ENEMIGOS : 1f;
    }

    public boolean estaDistorsionActiva() {
        return tiempoDistorsion > 0f;
    }

    public float getTiempoDistorsionRestante() {
        return tiempoDistorsion;
    }

    // ------------------------------------------------ Actualizacion de Kairax

    @Override
    public void actualizar(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        super.actualizar(delta, gestorProyectiles, escenario, enemigos, controlador);

        if (isDestruida() || estaMaterializando()) {
            cancelarPreparacionRebobinado();
            limpiarHistorialRebobinado();
            return;
        }

        if (ejecucionRebobinadoPendiente) {
            ejecutarRebobinado(gestorProyectiles, enemigos);
        }

        if (reposicionamientoPendiente) {
            posicion.set(
                posicionRebobinado.x - tamanio / 2f,
                posicionRebobinado.y - tamanio / 2f
            );
            reposicionamientoPendiente = false;
        }

        if (tiempoPreparacionRebobinado > 0f || ejecucionRebobinadoPendiente) {
            return;
        }

        actualizarHistorialRebobinado(delta);
    }

    // ------------------------------------------------ Habilidad E: Rebobinado

    @Override
    protected boolean activarHabilidadE(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        if (tiempoRecargaRebobinado > 0f
                || tiempoPreparacionRebobinado > 0f
                || estadoPendienteRebobinado != null) {
            return false;
        }

        EstadoRebobinado estado = obtenerEstadoHaceCincoSegundos();
        if (estado == null) {
            return false;
        }

        float centroX = estado.x + tamanio / 2f;
        float centroY = estado.y + tamanio / 2f;

        if (!escenario.cabe(centroX, centroY, hitbox / 2f)) {
            return false;
        }

        construirRecorridoRebobinado(estado);
        posicionRebobinado.set(centroX, centroY);
        estadoPendienteRebobinado = estado;
        tiempoPreparacionRebobinado = DURACION_PREPARACION_REBOBINADO;

        idSonidoRebobinadoActivo = GestorSonido.reproducir(
            GestorSonido.SONIDO_KAIRAX_E,
            VOLUMEN_SONIDO_E,
            1.0f
        );

        return true;
    }

    private void ejecutarRebobinado(
        GestorProyectiles gestorProyectiles,
        Array<Enemigo> enemigos
    ) {
        if (estadoPendienteRebobinado == null) {
            cancelarPreparacionRebobinado();
            return;
        }

        EstadoRebobinado estado = estadoPendienteRebobinado;
        posicion.set(estado.x, estado.y);
        salud.restaurarVida(estado.vida);

        aplicarImpactoRebobinado(gestorProyectiles, enemigos, posicionRebobinado);

        tiempoRecargaRebobinado = RECARGA_REBOBINADO;
        eventoRebobinadoPendiente = true;
        reposicionamientoPendiente = true;

        estadoPendienteRebobinado = null;
        ejecucionRebobinadoPendiente = false;
        tiempoPreparacionRebobinado = 0f;
        idSonidoRebobinadoActivo = -1L;

        historialRebobinado.clear();
        tiempoHistorialRebobinado = 0f;
    }

    private void cancelarPreparacionRebobinado() {
        if (idSonidoRebobinadoActivo >= 0L) {
            GestorSonido.detenerInstancia(GestorSonido.SONIDO_KAIRAX_E, idSonidoRebobinadoActivo);
            idSonidoRebobinadoActivo = -1L;
        }

        tiempoPreparacionRebobinado = 0f;
        estadoPendienteRebobinado = null;
        ejecucionRebobinadoPendiente = false;
    }

    @Override
    protected boolean bloquearControlJugador() {
        return tiempoPreparacionRebobinado > 0f || ejecucionRebobinadoPendiente;
    }

    // ------------------------------------------------ Efecto visual de preparación

    public boolean estaPreparandoRebobinado() {
        return tiempoPreparacionRebobinado > 0f;
    }

    public float getProgresoPreparacionRebobinado() {
        float progreso = 1f - tiempoPreparacionRebobinado / DURACION_PREPARACION_REBOBINADO;
        return Math.max(0f, Math.min(1f, progreso));
    }

    public void dibujarPreparacionRebobinado(ShapeRenderer shapeRenderer) {
        if (!estaPreparandoRebobinado()) {
            return;
        }

        Vector2 centro = getCentro();
        float progreso = getProgresoPreparacionRebobinado();
        float tiempo = DURACION_PREPARACION_REBOBINADO - tiempoPreparacionRebobinado;

        float pulso = (float) Math.sin(tiempo * 28f);
        float intensidad = 0.65f + pulso * 0.2f;

        float radioExterior = 65f - progreso * 25f;
        float radioInterior = 28f + progreso * 12f;

        shapeRenderer.setColor(0.12f, 0.65f, 1f, intensidad);
        shapeRenderer.circle(centro.x, centro.y, radioExterior, 48);

        shapeRenderer.setColor(0.35f, 0.9f, 1f, 0.85f);
        shapeRenderer.circle(centro.x, centro.y, radioInterior, 40);

        float rotacion = tiempo * 260f;
        shapeRenderer.setColor(0.55f, 0.95f, 1f, 1f);
        shapeRenderer.arc(centro.x, centro.y, radioExterior + 7f, rotacion, 100f, 24);
        shapeRenderer.arc(centro.x, centro.y, radioExterior + 7f, rotacion + 180f, 100f, 24);

        for (int i = 0; i < 8; i++) {
            float angulo = (float) Math.toRadians(rotacion + i * 45f);
            float distanciaExterior = radioExterior + 15f;
            float distanciaInterior = radioInterior - 5f;

            float x1 = centro.x + (float) Math.cos(angulo) * distanciaExterior;
            float y1 = centro.y + (float) Math.sin(angulo) * distanciaExterior;
            float x2 = centro.x + (float) Math.cos(angulo) * distanciaInterior;
            float y2 = centro.y + (float) Math.sin(angulo) * distanciaInterior;

            shapeRenderer.setColor(0.3f, 0.85f, 1f, 0.8f);
            shapeRenderer.line(x1, y1, x2, y2);

            shapeRenderer.setColor(0.7f, 0.95f, 1f, 1f);
            shapeRenderer.circle(x1, y1, 2.5f, 8);
        }

        shapeRenderer.setColor(0.7f, 0.95f, 1f, 0.75f + pulso * 0.2f);
        shapeRenderer.circle(centro.x, centro.y, 9f + progreso * 5f, 20);
    }

    // ------------------------------------------------ Historial de Rebobinado

    private void actualizarHistorialRebobinado(float delta) {
        if (historialRebobinado.size == 0) {
            tiempoHistorialRebobinado = 0f;
            historialRebobinado.add(
                new EstadoRebobinado(0f, posicion.x, posicion.y, salud.getVidaActual())
            );
            return;
        }

        tiempoHistorialRebobinado += delta;
        historialRebobinado.add(
            new EstadoRebobinado(tiempoHistorialRebobinado, posicion.x, posicion.y, salud.getVidaActual())
        );

        float limite = tiempoHistorialRebobinado - DURACION_REBOBINADO;
        while (historialRebobinado.size > 2 && historialRebobinado.get(1).tiempo < limite) {
            historialRebobinado.removeIndex(0);
        }
    }

    private EstadoRebobinado obtenerEstadoHaceCincoSegundos() {
        if (historialRebobinado.size < 2 || tiempoHistorialRebobinado < DURACION_REBOBINADO) {
            return null;
        }

        float tiempoObjetivo = tiempoHistorialRebobinado - DURACION_REBOBINADO;
        EstadoRebobinado primero = historialRebobinado.first();
        EstadoRebobinado ultimo = historialRebobinado.peek();

        if (tiempoObjetivo < primero.tiempo) {
            return null;
        }

        for (int i = 1; i < historialRebobinado.size; i++) {
            EstadoRebobinado siguiente = historialRebobinado.get(i);
            if (siguiente.tiempo < tiempoObjetivo) {
                continue;
            }

            EstadoRebobinado anterior = historialRebobinado.get(i - 1);
            float intervalo = siguiente.tiempo - anterior.tiempo;
            float progreso = intervalo <= 0f ? 0f : (tiempoObjetivo - anterior.tiempo) / intervalo;

            return new EstadoRebobinado(
                tiempoObjetivo,
                anterior.x + (siguiente.x - anterior.x) * progreso,
                anterior.y + (siguiente.y - anterior.y) * progreso,
                anterior.vida + (siguiente.vida - anterior.vida) * progreso
            );
        }

        if (tiempoObjetivo <= ultimo.tiempo) {
            return new EstadoRebobinado(tiempoObjetivo, ultimo.x, ultimo.y, ultimo.vida);
        }

        return null;
    }

    private void construirRecorridoRebobinado(EstadoRebobinado estadoDestino) {
        recorridoRebobinado.clear();
        recorridoRebobinado.add(new Vector2(getCentro()));

        float tiempoObjetivo = tiempoHistorialRebobinado - DURACION_REBOBINADO;
        for (int i = historialRebobinado.size - 1; i >= 0; i--) {
            EstadoRebobinado estado = historialRebobinado.get(i);
            if (estado.tiempo <= tiempoObjetivo) {
                break;
            }
            recorridoRebobinado.add(
                new Vector2(estado.x + tamanio / 2f, estado.y + tamanio / 2f)
            );
        }

        recorridoRebobinado.add(
            new Vector2(estadoDestino.x + tamanio / 2f, estadoDestino.y + tamanio / 2f)
        );
    }

    private void limpiarHistorialRebobinado() {
        historialRebobinado.clear();
        tiempoHistorialRebobinado = 0f;
        reposicionamientoPendiente = false;
    }

    // ------------------------------------------------ Impacto de Rebobinado

    private void aplicarImpactoRebobinado(
        GestorProyectiles gestorProyectiles,
        Array<Enemigo> enemigos,
        Vector2 centroImpacto
    ) {
        if (gestorProyectiles != null) {
            Array<Proyectil> proyectiles = gestorProyectiles.getProyectiles();
            for (int i = proyectiles.size - 1; i >= 0; i--) {
                Proyectil proyectil = proyectiles.get(i);
                if (proyectil.isDestruido() || !proyectil.isEsEnemigo()) {
                    continue;
                }

                rectObjetivoRebobinado.set(
                    proyectil.getPosicion().x,
                    proyectil.getPosicion().y,
                    proyectil.getTamanio(),
                    proyectil.getTamanio()
                );

                if (intersectaRadioRebobinado(centroImpacto, rectObjetivoRebobinado)) {
                    proyectil.destruir();
                }
            }
        }

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (!enemigo.estaActiva()) {
                continue;
            }

            rectObjetivoRebobinado.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (!intersectaRadioRebobinado(centroImpacto, rectObjetivoRebobinado)) {
                continue;
            }

            direccionEmpujeRebobinado.set(
                enemigo.getPosicion().x + enemigo.getAncho() / 2f,
                enemigo.getPosicion().y + enemigo.getAlto() / 2f
            ).sub(centroImpacto);

            if (direccionEmpujeRebobinado.isZero()) {
                direccionEmpujeRebobinado.set(1f, 0f);
            }

            enemigo.recibirDanio(DANIO_REBOBINADO, direccionEmpujeRebobinado);
        }
    }

    private boolean intersectaRadioRebobinado(Vector2 centro, Rectangle objetivo) {
        float puntoX = Math.max(objetivo.x, Math.min(centro.x, objetivo.x + objetivo.width));
        float puntoY = Math.max(objetivo.y, Math.min(centro.y, objetivo.y + objetivo.height));
        float dx = centro.x - puntoX;
        float dy = centro.y - puntoY;
        return dx * dx + dy * dy <= RADIO_IMPACTO_REBOBINADO * RADIO_IMPACTO_REBOBINADO;
    }

    // ------------------------------------------------ Accesos de Rebobinado

    public boolean consumirEventoRebobinado() {
        boolean pendiente = eventoRebobinadoPendiente;
        eventoRebobinadoPendiente = false;
        return pendiente;
    }

    public Array<Vector2> getRecorridoRebobinado() {
        return recorridoRebobinado;
    }

    public Vector2 getPosicionRebobinado() {
        return posicionRebobinado;
    }

    public float getTiempoRecargaRebobinado() {
        return tiempoRecargaRebobinado;
    }

    public float getPorcentajeRecargaRebobinado() {
        float porcentaje = 1f - tiempoRecargaRebobinado / RECARGA_REBOBINADO;
        return Math.max(0f, Math.min(1f, porcentaje));
    }

    public boolean estaRebobinadoDisponible() {
        return tiempoRecargaRebobinado <= 0f
            && tiempoPreparacionRebobinado <= 0f
            && estadoPendienteRebobinado == null
            && obtenerEstadoHaceCincoSegundos() != null;
    }

    // ------------------------------------------------ Indicador generico de habilidad E

    @Override
    public boolean tieneIndicadorHabilidadE() {
        return true;
    }

    @Override
    public float getPorcentajeRecargaHabilidadE() {
        return getPorcentajeRecargaRebobinado();
    }

    @Override
    public float getTiempoRecargaHabilidadE() {
        return tiempoRecargaRebobinado;
    }

    @Override
    public boolean estaPreparandoHabilidadE() {
        return tiempoPreparacionRebobinado > 0f
            || (tiempoRecargaRebobinado <= 0f && obtenerEstadoHaceCincoSegundos() == null);
    }

    @Override
    public float getProgresoPreparacionHabilidadE() {
        if (tiempoPreparacionRebobinado > 0f) {
            return getProgresoPreparacionRebobinado();
        }
        float progreso = tiempoHistorialRebobinado / DURACION_REBOBINADO;
        return Math.max(0f, Math.min(1f, progreso));
    }

    // ------------------------------------------------ Habilidad Shift: Destello

    @Override
    protected boolean activarHabilidadShift(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        if (!cargasDestello.tieneCargas()) {
            return false;
        }

        Vector2 direccionDestello = new Vector2(controlador.getDireccionMovimiento());
        if (direccionDestello.isZero()) {
            return false;
        }

        direccionDestello.nor();
        Vector2 centroActual = new Vector2(getCentro());
        origenDestello.set(centroActual);

        float distanciaRecorrida = 0f;
        while (distanciaRecorrida < DISTANCIA_DESTELLO) {
            float paso = Math.min(PASO_COLISION_DESTELLO, DISTANCIA_DESTELLO - distanciaRecorrida);
            float siguienteX = centroActual.x + direccionDestello.x * (distanciaRecorrida + paso);
            float siguienteY = centroActual.y + direccionDestello.y * (distanciaRecorrida + paso);

            if (!escenario.cabe(siguienteX, siguienteY, hitbox / 2f)) {
                break;
            }
            distanciaRecorrida += paso;
        }

        if (distanciaRecorrida <= 0f || !cargasDestello.consumir()) {
            return false;
        }

        Vector2 centroDestino = new Vector2(
            centroActual.x + direccionDestello.x * distanciaRecorrida,
            centroActual.y + direccionDestello.y * distanciaRecorrida
        );

        aplicarInteraccionesDestello(
            gestorProyectiles,
            enemigos,
            centroActual,
            centroDestino,
            direccionDestello,
            distanciaRecorrida,
            escenario
        );

        posicion.set(
            centroDestino.x - tamanio / 2f,
            centroDestino.y - tamanio / 2f
        );

        destinoDestello.set(getCentro());
        eventoDestelloPendiente = true;

        GestorSonido.reproducir(
            GestorSonido.SONIDO_KAIRAX_SHIFT,
            VOLUMEN_SONIDO_SHIFT,
            MathUtils.random(0.96f, 1.05f)
        );

        return true;
    }

    private void aplicarInteraccionesDestello(
        GestorProyectiles gestorProyectiles,
        Array<Enemigo> enemigos,
        Vector2 centroInicial,
        Vector2 centroDestino,
        Vector2 direccion,
        float distanciaRecorrida,
        Escenario escenario
    ) {
        Array<Proyectil> proyectiles = gestorProyectiles.getProyectiles();
        Array<Enemigo> enemigosAfectados = new Array<>(false, 16);

        for (float distancia = 0f; distancia < distanciaRecorrida; distancia += PASO_COLISION_DESTELLO) {
            comprobarInteraccionesEnPuntoDestello(
                proyectiles,
                enemigos,
                enemigosAfectados,
                centroInicial.x + direccion.x * distancia,
                centroInicial.y + direccion.y * distancia,
                direccion,
                centroDestino,
                escenario
            );
        }

        comprobarInteraccionesEnPuntoDestello(
            proyectiles,
            enemigos,
            enemigosAfectados,
            centroInicial.x + direccion.x * distanciaRecorrida,
            centroInicial.y + direccion.y * distanciaRecorrida,
            direccion,
            centroDestino,
            escenario
        );
    }

    private void comprobarInteraccionesEnPuntoDestello(
        Array<Proyectil> proyectiles,
        Array<Enemigo> enemigos,
        Array<Enemigo> enemigosAfectados,
        float centroX,
        float centroY,
        Vector2 direccion,
        Vector2 centroDestino,
        Escenario escenario
    ) {
        float radio = hitbox / 2f;
        rectDestello.set(centroX - radio, centroY - radio, hitbox, hitbox);

        for (int i = proyectiles.size - 1; i >= 0; i--) {
            Proyectil proyectil = proyectiles.get(i);
            if (proyectil.isDestruido() || !proyectil.isEsEnemigo()) {
                continue;
            }

            rectObjetivoDestello.set(
                proyectil.getPosicion().x,
                proyectil.getPosicion().y,
                proyectil.getTamanio(),
                proyectil.getTamanio()
            );

            if (rectDestello.overlaps(rectObjetivoDestello)) {
                proyectil.destruir();
            }
        }

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (!enemigo.estaActiva() || enemigosAfectados.contains(enemigo, true)) {
                continue;
            }

            rectObjetivoDestello.set(
                enemigo.getPosicion().x,
                enemigo.getPosicion().y,
                enemigo.getAncho(),
                enemigo.getAlto()
            );

            if (rectDestello.overlaps(rectObjetivoDestello)) {
                enemigo.recibirEmpujeDestello(direccion, centroDestino, hitbox / 2f, escenario);
                enemigosAfectados.add(enemigo);
            }
        }
    }

    // ------------------------------------------------ Sistema de cargas

    @Override
    public SistemaCargas getSistemaCargasHabilidadShift() {
        return cargasDestello;
    }

    public int getCargasDestello() {
        return cargasDestello.getCargasActuales();
    }

    public float getTiempoRecargaDestello() {
        return cargasDestello.getTiempoRestanteRecarga();
    }

    // ------------------------------------------------ Efecto visual de Destello

    public Vector2 getOrigenDestello() {
        return origenDestello;
    }

    public Vector2 getDestinoDestello() {
        return destinoDestello;
    }

    public boolean consumirEventoDestello() {
        boolean pendiente = eventoDestelloPendiente;
        eventoDestelloPendiente = false;
        return pendiente;
    }

    // ------------------------------------------------ Carga definitiva

    @Override
    public void registrarDanioInfligido(float danioReal) {
        cargaDefinitiva.agregar(danioReal * 0.085f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarDanioRecibido(float danioReal) {
        cargaDefinitiva.agregar(danioReal * 0.05f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarProyectilesDestruidosConMelee(int cantidad) {
        cargaDefinitiva.agregar(cantidad * 0.85f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    public void registrarProyectilesInterceptados(int cantidad) {
        cargaDefinitiva.agregar(cantidad * 0.85f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    protected void registrarUsoHabilidadE() {
        cargaDefinitiva.agregar(5.0f * getMultiplicadorCargaDefinitivaCoop());
    }

    @Override
    protected void registrarUsoHabilidadShift() {
        cargaDefinitiva.agregar(3.5f * getMultiplicadorCargaDefinitivaCoop());
    }
}