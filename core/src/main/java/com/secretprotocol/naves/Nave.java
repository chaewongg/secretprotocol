package com.secretprotocol.naves;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.Arma;
import com.secretprotocol.game.Armadura;
import com.secretprotocol.game.AudioMotorNave;
import com.secretprotocol.game.CargaDefinitiva;
import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.EfectoAparicionJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.Entidad;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.utilities.GifAnimation;
import com.secretprotocol.game.Melee;
import com.secretprotocol.game.Salud;
import com.secretprotocol.game.SistemaCargas;
import com.secretprotocol.utilities.GestorSonido;

public abstract class Nave extends Entidad implements com.secretprotocol.game.ObjetivoEnemigo {

    private static final String RUTA_GIF_SPAWN = "textures/Nave/SpawnNave.gif";
    private static final String RUTA_GIF_EXPLOSION = "textures/Nave/ExplocionNave.gif";

    private static final float RETRASO_INICIO_SPAWN = 0.003f;
    private static final float VELOCIDAD_ANIMACION_EXPLOSION = 4.5f;

    private static final float ESCALA_SPAWN_NAVE = 1.35f;
    private static final float ESCALA_EXPLOSION_NAVE = 2.10f;

    private static final float DURACION_FLASH_DANIO = 0.19f;
    private float tiempoFlashDanio = 0f;

    // Escalado cooperativo por cada jugador adicional en la sala
    private static final float BONO_VIDA_POR_ALIADO = 0.15f;
    private static final float BONO_ARMADURA_POR_ALIADO = 0.25f;
    private static final float BONO_DEFINITIVA_POR_ALIADO = 0.12f;

    protected final Vector2 direccion;
    private final Vector2 centro = new Vector2();

    protected final Salud salud;
    protected final Armadura armadura;
    protected final CargaDefinitiva cargaDefinitiva;
    protected Arma arma;
    protected final Melee melee;

    // Estadisticas
    protected final float velocidadMaxima;
    protected final float aceleracion;
    protected final float friccion;

    protected final float tamanio;
    protected final float hitbox;

    // Reaparicion
    private float tiempoRespawnActual = 0f;
    private final float tiempoRespawnTotal = 2.5f;

    private final float origenX;
    private final float origenY;

    // Aparicion holografica y sprite universal de spawn
    private final EfectoAparicionJugador efectoAparicion;
    private final GifAnimation animacionSpawn;
    private boolean materializando = true;
    private float tiempoEsperaSpawn = 0f;
    private boolean sonidoSpawnReproducido = false;

    // Explosion al perder todos los puntos de salud
    private final GifAnimation animacionExplosion;
    private boolean explotandoMuerte = false;
    private final Vector2 posicionExplosionMuerte = new Vector2();
    private boolean explosionMuertePendiente = false;

    // Audio dinamico de propulsores
    private final AudioMotorNave audioMotor = new AudioMotorNave();

    // Sombra proyectada
    private static final float SOMBRA_X = -7f;
    private static final float SOMBRA_Y = -9f;
    private static final float SOMBRA_ALPHA = 0.35f;

    // Animaciones de la nave
    private final GifAnimation animacionReposo;
    private final GifAnimation animacionMovimiento;
    private boolean animacionEnMovimiento = false;

    // Control de audio preventivo para avisos de ulti cargada
    private boolean ultiEstabaLista = false;

    // Factores globales balanceados de carga definitiva
    private static final float CARGA_PASIVA_POR_SEGUNDO = 0.45f;
    private static final float CARGA_POR_PUNTO_DANIO = 0.055f;
    private static final float CARGA_POR_HABILIDAD_E = 3.0f;
    private static final float CARGA_POR_HABILIDAD_SHIFT = 2.0f;

    protected Nave(
        float x,
        float y,
        float velocidadMaxima,
        float aceleracion,
        float friccion,
        float tamanio,
        float hitbox,
        float vidaMaxima,
        Arma arma,
        Melee melee,
        String rutaGifReposo,
        String rutaGifMovimiento
    ) {
        this(
            x,
            y,
            velocidadMaxima,
            aceleracion,
            friccion,
            tamanio,
            hitbox,
            vidaMaxima,
            0f,
            arma,
            melee,
            rutaGifReposo,
            rutaGifMovimiento
        );
    }

    protected Nave(
        float x,
        float y,
        float velocidadMaxima,
        float aceleracion,
        float friccion,
        float tamanio,
        float hitbox,
        float vidaMaxima,
        float armaduraBaseMaxima,
        Arma arma,
        Melee melee,
        String rutaGifReposo,
        String rutaGifMovimiento
    ) {
        super(x, y, 70f, 70f);

        this.origenX = x;
        this.origenY = y;

        this.direccion = new Vector2(0, 1);

        this.velocidadMaxima = velocidadMaxima;
        this.aceleracion = aceleracion;
        this.friccion = friccion;

        this.tamanio = tamanio;
        this.hitbox = hitbox;

        int aliadosExtra = getJugadoresExtraCoop();
        float factorVida = 1f + aliadosExtra * BONO_VIDA_POR_ALIADO;
        float factorArmadura = 1f + aliadosExtra * BONO_ARMADURA_POR_ALIADO;

        this.salud = new Salud(vidaMaxima * factorVida);
        this.salud.habilitarSonidoRegeneracion(true);
        this.armadura = new Armadura(armaduraBaseMaxima * factorArmadura);
        this.cargaDefinitiva = new CargaDefinitiva();
        this.arma = arma;
        this.melee = melee;

        this.animacionReposo = new GifAnimation(rutaGifReposo);
        this.animacionMovimiento = new GifAnimation(rutaGifMovimiento);

        this.animacionSpawn = Gdx.files.internal(RUTA_GIF_SPAWN).exists()
            ? new GifAnimation(RUTA_GIF_SPAWN, false)
            : null;

        this.animacionExplosion = Gdx.files.internal(RUTA_GIF_EXPLOSION).exists()
            ? new GifAnimation(RUTA_GIF_EXPLOSION, false)
            : null;

        this.efectoAparicion = new EfectoAparicionJugador();
    }

    protected static int getJugadoresExtraCoop() {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer()) {
            return 0;
        }
        return Math.max(0, red.getCantidadJugadores() - 1);
    }

    protected float getMultiplicadorCargaDefinitivaCoop() {
        return 1f + getJugadoresExtraCoop() * BONO_DEFINITIVA_POR_ALIADO;
    }

    // ------------------------------------------------ Actualizacion

    public void actualizarSoloAparicion(float delta) {
        if (!activa || !materializando) {
            return;
        }

        audioMotor.detenerTodo();

        if (tiempoEsperaSpawn < RETRASO_INICIO_SPAWN) {
            tiempoEsperaSpawn += delta;
            return;
        }

        if (!sonidoSpawnReproducido) {
            sonidoSpawnReproducido = true;
            GestorSonido.reproducir(GestorSonido.SONIDO_HUD_SPAWN, 0.9f, 1.0f);
        }

        if (animacionSpawn != null) {
            animacionSpawn.actualizar(delta);
            if (animacionSpawn.estaTerminado()) {
                materializando = false;
            }
        } else {
            efectoAparicion.actualizar(delta);
            if (efectoAparicion.estaTerminado()) {
                materializando = false;
            }
        }
    }

    public void actualizar(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    ) {
        actualizarHabilidadQ(delta);

        if (tiempoFlashDanio > 0f) {
            tiempoFlashDanio = Math.max(0f, tiempoFlashDanio - delta);
        }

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

        if (!activa) {
            audioMotor.detenerTodo();

            tiempoRespawnActual += delta;

            if (tiempoRespawnActual >= tiempoRespawnTotal) {
                respawnar();
            }

            return;
        }

        salud.actualizar(delta);

        boolean saludCompleta = salud.getVidaActual() >= salud.getVidaMaxima();
        armadura.actualizar(delta, saludCompleta);

        if (materializando) {
            audioMotor.detenerTodo();

            if (tiempoEsperaSpawn < RETRASO_INICIO_SPAWN) {
                tiempoEsperaSpawn += delta;
                return;
            }

            if (!sonidoSpawnReproducido) {
                sonidoSpawnReproducido = true;
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_SPAWN, 0.9f, 1.0f);
            }

            if (animacionSpawn != null) {
                animacionSpawn.actualizar(delta);
                if (animacionSpawn.estaTerminado()) {
                    materializando = false;
                }
            } else {
                efectoAparicion.actualizar(delta);
                if (efectoAparicion.estaTerminado()) {
                    materializando = false;
                }
            }

            return;
        }

        if (!cargaDefinitiva.estaCompleta()) {
            cargaDefinitiva.agregar(
                CARGA_PASIVA_POR_SEGUNDO * getMultiplicadorCargaDefinitivaCoop() * delta
            );
        }

        boolean ultiListaAhora = cargaDefinitiva.estaCompleta();
        if (ultiListaAhora && !ultiEstabaLista) {
            GestorSonido.reproducir("ulti_lista", 1.0f, 1.0f);
        }
        ultiEstabaLista = ultiListaAhora;

        arma.actualizar(delta);
        melee.actualizar(delta);

        float velocidadMaxEfectiva = getVelocidadMaximaEfectiva();

        if (bloquearControlJugador()) {
            actualizarAnimacion(delta, false);
            audioMotor.actualizar(
                delta,
                activa,
                materializando,
                velocidad,
                velocidadMaxEfectiva,
                Vector2.Zero
            );
            return;
        }

        if (controlador.solicitaMelee()) {
            melee.activar();
            GestorSonido.reproducir("melee", 0.8f, 1.0f);
        }

        if (controlador.solicitaHabilidadQ()) {
            activarHabilidadQ(
                delta,
                gestorProyectiles,
                escenario,
                enemigos,
                controlador
            );
            GestorSonido.reproducir("ulti_activar", 1.0f, 1.0f);
        }

        if (controlador.solicitaHabilidadE()) {
            boolean activada = activarHabilidadE(
                delta,
                gestorProyectiles,
                escenario,
                enemigos,
                controlador
            );

            if (activada) {
                registrarUsoHabilidadE();
                GestorSonido.reproducir("habilidad_e", 0.8f, 1.0f);
            } else {
                GestorSonido.reproducir("habilidad_no_disponible", 0.5f, 1.1f);
            }

            if (bloquearControlJugador()) {
                actualizarAnimacion(delta, false);
                audioMotor.actualizar(
                    delta,
                    activa,
                    materializando,
                    velocidad,
                    velocidadMaxEfectiva,
                    Vector2.Zero
                );
                return;
            }
        }

        if (permiteActivacionManualShift() && controlador.solicitaHabilidadShift()) {
            boolean activada = activarHabilidadShift(
                delta,
                gestorProyectiles,
                escenario,
                enemigos,
                controlador
            );

            if (activada) {
                registrarUsoHabilidadShift();
                GestorSonido.reproducir("habilidad_shift", 0.9f, 1.0f);
            } else {
                GestorSonido.reproducir("habilidad_no_disponible", 0.5f, 1.1f);
            }
        }

        Vector2 entrada = controlador.getDireccionMovimiento();
        actualizarAnimacion(delta, !entrada.isZero());

        if (!entrada.isZero()) {
            velocidad.mulAdd(entrada, aceleracion * delta);
            if (velocidad.len() > velocidadMaxEfectiva) {
                velocidad.setLength(velocidadMaxEfectiva);
            }
        } else {
            velocidad.lerp(Vector2.Zero, friccion * delta);
            if (velocidad.len() < 5f) {
                velocidad.setZero();
            }
        }

        float medio = tamanio / 2f;
        float radio = hitbox / 2f;

        float nuevoX = posicion.x + velocidad.x * delta;
        if (escenario.cabe(nuevoX + medio, posicion.y + medio, radio)) {
            posicion.x = nuevoX;
        } else {
            velocidad.x = 0f;
        }

        float nuevoY = posicion.y + velocidad.y * delta;
        if (escenario.cabe(posicion.x + medio, nuevoY + medio, radio)) {
            posicion.y = nuevoY;
        } else {
            velocidad.y = 0f;
        }

        audioMotor.actualizar(
            delta,
            activa,
            materializando,
            velocidad,
            velocidadMaxEfectiva,
            entrada
        );

        float centroX = posicion.x + medio;
        float centroY = posicion.y + medio;

        Vector2 mouseMundo = controlador.getPosicionApuntado();
        Vector2 direccionObjetivo = new Vector2(
            mouseMundo.x - centroX,
            mouseMundo.y - centroY
        );

        if (!direccionObjetivo.isZero()) {
            direccionObjetivo.nor();
            direccion.lerp(direccionObjetivo, 12f * delta);
            direccion.nor();
        }

        if (controlador.estaDisparando() && puedeDisparar()) {
            float distanciaAdelante = medio + 12f;
            Vector2 origenDisparo = new Vector2(
                centroX + direccion.x * distanciaAdelante,
                centroY + direccion.y * distanciaAdelante
            );

            arma.intentarDisparar(
                origenDisparo,
                direccion,
                false,
                gestorProyectiles
            );
        }
    }

    // ------------------------------------------------ Hooks polimorficos para subclases

    protected float getVelocidadMaximaEfectiva() {
        return velocidadMaxima;
    }

    public boolean puedeDisparar() {
        return true;
    }

    public boolean estaBloqueandoRetroceso() {
        return false;
    }

    protected boolean permiteActivacionManualShift() {
        return true;
    }

    // ------------------------------------------------ Habilidades

    protected abstract void activarHabilidadQ(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    );

    protected abstract boolean activarHabilidadE(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    );

    protected abstract boolean activarHabilidadShift(
        float delta,
        GestorProyectiles gestorProyectiles,
        Escenario escenario,
        Array<Enemigo> enemigos,
        ControladorJugador controlador
    );

    protected void actualizarHabilidadQ(float delta) {
    }

    public float getFactorTiempoEnemigos() {
        return 1f;
    }

    // ------------------------------------------------ Control temporal

    protected boolean bloquearControlJugador() {
        return false;
    }

    public boolean estaBloqueandoControl() {
        return bloquearControlJugador();
    }

    protected boolean esInvulnerableTemporal() {
        return false;
    }

    // ------------------------------------------------ Desplazamiento visual

    public float getDesplazamientoVisualY() {
        return 0f;
    }

    public float getEscalaVisual() {
        return 1f;
    }

    public float getAlphaVisual() {
        return 1f;
    }

    public boolean debeDibujarNave() {
        return true;
    }

    // ------------------------------------------------ Reduccion de dano

    protected float getReduccionDanioArmadura() {
        return 0f;
    }

    // ------------------------------------------------ Indicador generico de habilidad E

    public boolean tieneIndicadorHabilidadE() {
        return false;
    }

    public float getPorcentajeRecargaHabilidadE() {
        return 0f;
    }

    public float getTiempoRecargaHabilidadE() {
        return 0f;
    }

    public boolean estaPreparandoHabilidadE() {
        return false;
    }

    public float getProgresoPreparacionHabilidadE() {
        return 0f;
    }

    // ------------------------------------------------ Carga definitiva

    public void registrarDanioInfligido(float danioReal) {
        if (danioReal > 0f && !cargaDefinitiva.estaCompleta()) {
            cargaDefinitiva.agregar(
                danioReal * CARGA_POR_PUNTO_DANIO * getMultiplicadorCargaDefinitivaCoop()
            );
        }
    }

    public void registrarDanioRecibido(float danioReal) {
    }

    public void registrarProyectilesDestruidosConMelee(int cantidad) {
    }

    public void registrarProyectilesInterceptados(int cantidad) {
    }

    protected void registrarUsoHabilidadE() {
        if (!cargaDefinitiva.estaCompleta()) {
            cargaDefinitiva.agregar(
                CARGA_POR_HABILIDAD_E * getMultiplicadorCargaDefinitivaCoop()
            );
        }
    }

    protected void registrarUsoHabilidadShift() {
        if (!cargaDefinitiva.estaCompleta()) {
            cargaDefinitiva.agregar(
                CARGA_POR_HABILIDAD_SHIFT * getMultiplicadorCargaDefinitivaCoop()
            );
        }
    }

    // ------------------------------------------------ Retroceso

    public void aplicarRetroceso(Vector2 direccion, float fuerza) {
        if (!activa
                || materializando
                || esInvulnerableTemporal()
                || estaBloqueandoRetroceso()
                || direccion.isZero()) {
            return;
        }

        velocidad.set(direccion).nor().scl(fuerza);
    }

    // ------------------------------------------------ Dibujo

    public void dibujar(SpriteBatch batch) {
        if (explotandoMuerte && animacionExplosion != null) {
            Texture fotogramaExplosion = animacionExplosion.obtenerFotogramaActual();
            float tamanioExplosion = tamanio * ESCALA_EXPLOSION_NAVE;

            batch.setColor(1f, 1f, 1f, 1f);
            batch.draw(
                fotogramaExplosion,
                posicionExplosionMuerte.x - tamanioExplosion / 2f,
                posicionExplosionMuerte.y - tamanioExplosion / 2f,
                tamanioExplosion,
                tamanioExplosion
            );
        }

        if (!activa) {
            return;
        }

        if (materializando) {
            if (animacionSpawn != null && tiempoEsperaSpawn >= RETRASO_INICIO_SPAWN) {
                Texture fotogramaSpawn = animacionSpawn.obtenerFotogramaActual();
                float tamanioSpawn = tamanio * ESCALA_SPAWN_NAVE;
                Vector2 centroNave = getCentro();

                batch.setColor(1f, 1f, 1f, 1f);
                batch.draw(
                    fotogramaSpawn,
                    centroNave.x - tamanioSpawn / 2f,
                    centroNave.y - tamanioSpawn / 2f,
                    tamanioSpawn / 2f,
                    tamanioSpawn / 2f,
                    tamanioSpawn,
                    tamanioSpawn,
                    1f,
                    1f,
                    0f,
                    0,
                    0,
                    fotogramaSpawn.getWidth(),
                    fotogramaSpawn.getHeight(),
                    false,
                    false
                );
            }
            return;
        }

        if (!debeDibujarNave()) {
            return;
        }

        float angulo = direccion.angleDeg() - 90;
        Texture texturaActual = obtenerAnimacionActual().obtenerFotogramaActual();

        batch.setColor(0f, 0f, 0f, SOMBRA_ALPHA);
        dibujarTextura(
            batch,
            texturaActual,
            posicion.x + SOMBRA_X,
            posicion.y + SOMBRA_Y,
            angulo,
            1f
        );

        float intensidadFlash = tiempoFlashDanio > 0f
            ? (tiempoFlashDanio / DURACION_FLASH_DANIO)
            : 0f;

        batch.setColor(
            1f,
            1f - 0.78f * intensidadFlash,
            1f - 0.78f * intensidadFlash,
            getAlphaVisual()
        );

        dibujarTextura(
            batch,
            texturaActual,
            posicion.x,
            posicion.y + getDesplazamientoVisualY(),
            angulo,
            getEscalaVisual()
        );

        batch.setColor(1f, 1f, 1f, 1f);
    }

    private void dibujarTextura(
        SpriteBatch batch,
        Texture textura,
        float x,
        float y,
        float angulo,
        float escala
    ) {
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

    public void dibujarAparicion(ShapeRenderer renderer) {
        if (!activa
                || !materializando
                || animacionSpawn != null
                || tiempoEsperaSpawn < RETRASO_INICIO_SPAWN) {
            return;
        }

        Vector2 centroNave = getCentro();
        efectoAparicion.dibujar(renderer, centroNave.x, centroNave.y);
    }

    private void actualizarAnimacion(float delta, boolean enMovimiento) {
        if (animacionEnMovimiento != enMovimiento) {
            animacionEnMovimiento = enMovimiento;
            obtenerAnimacionActual().reiniciar();
        }
        obtenerAnimacionActual().actualizar(delta);
    }

    private GifAnimation obtenerAnimacionActual() {
        return animacionEnMovimiento ? animacionMovimiento : animacionReposo;
    }

    // ------------------------------------------------ Salud y armadura

    public void recibirDanio(int cantidad) {
        if (!activa
                || materializando
                || esInvulnerableTemporal()) {
            return;
        }

        if (cantidad <= 0) {
            return;
        }

        float vidaAntes = salud.getVidaActual();
        float armaduraAntes = armadura.getArmaduraActual();

        float danioRestante = cantidad;

        if (armadura.tieneArmadura()) {
            float reduccion = Math.max(0f, Math.min(1f, getReduccionDanioArmadura()));
            danioRestante *= (1f - reduccion);
            danioRestante = armadura.recibirDanio(danioRestante);
        }

        salud.recibirDanio(danioRestante);

        float danioReal = vidaAntes - salud.getVidaActual();
        float armaduraConsumida = armaduraAntes - armadura.getArmaduraActual();

        if (danioReal > 0f || armaduraConsumida > 0f) {
            tiempoFlashDanio = DURACION_FLASH_DANIO;
            GestorSonido.reproducir("danio_jugador", 1.0f, 1.0f);
        }

        registrarDanioRecibido(danioReal);

        if (!salud.estaVivo()) {
            posicionExplosionMuerte.set(getCentro());
            explotandoMuerte = true;
            explosionMuertePendiente = true;
            if (animacionExplosion != null) {
                animacionExplosion.reiniciar();
            }

            destruir();
            audioMotor.detenerTodo();
            GestorSonido.reproducirExplosion(1.0f);

            tiempoRespawnActual = 0f;
            velocidad.setZero();
        }
    }

    public boolean consumirEventoExplosionMuerte() {
        boolean pendiente = explosionMuertePendiente;
        explosionMuertePendiente = false;
        return pendiente;
    }

    // ------------------------------------------------ Respawn

    private void respawnar() {
        posicion.set(origenX, origenY);

        salud.restaurar();
        armadura.restaurarArmaduraBase();

        activa = true;
        velocidad.setZero();

        tiempoRespawnActual = 0f;
        tiempoFlashDanio = 0f;

        materializando = true;
        tiempoEsperaSpawn = 0f;
        sonidoSpawnReproducido = false;
        efectoAparicion.reiniciar();
        if (animacionSpawn != null) {
            animacionSpawn.reiniciar();
        }
    }

    public boolean isDestruida() {
        return !activa;
    }

    public boolean estaMaterializando() {
        return materializando;
    }

    // ------------------------------------------------ Liberar recursos

    public void dispose() {
        audioMotor.detenerTodo();

        if (animacionReposo != null) animacionReposo.dispose();
        if (animacionMovimiento != null) animacionMovimiento.dispose();
        if (animacionSpawn != null) animacionSpawn.dispose();
        if (animacionExplosion != null) animacionExplosion.dispose();
    }

    // ------------------------------------------------ Accesos (Getters y Setters)

    public Vector2 getCentro() {
        return centro.set(
            posicion.x + tamanio / 2f,
            posicion.y + tamanio / 2f
        );
    }

    public Vector2 getDireccion() {
        return direccion;
    }

    public Texture getTexturaActual() {
        return obtenerAnimacionActual().obtenerFotogramaActual();
    }

    public float getTamanio() {
        return tamanio;
    }

    public float getHitbox() {
        return hitbox;
    }

    public Melee getMelee() {
        return melee;
    }

    public Salud getSalud() {
        return salud;
    }

    public Armadura getArmadura() {
        return armadura;
    }

    public CargaDefinitiva getCargaDefinitiva() {
        return cargaDefinitiva;
    }

    public SistemaCargas getSistemaCargasHabilidadShift() {
        return null;
    }

    public Arma getArma() {
        return arma;
    }

    public void setArma(Arma arma) {
        this.arma = arma;
    }
}