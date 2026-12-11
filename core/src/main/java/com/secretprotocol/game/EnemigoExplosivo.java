package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.secretprotocol.net.GestorRed;

public class EnemigoExplosivo extends Enemigo implements Explosivo {

    private static final float TAMANIO = 60f;

    // Datos de la explosión
    private static final float RADIO_EXPLOSION = 150f;
    private static final float DANIO_EXPLOSION_JUGADOR = 35f;
    private static final float DANIO_EXPLOSION_ENEMIGOS = 100f;

    private static final String RUTA_INACTIVO =
        "textures/Explosivo/Explosivo1.png";
    private static final String RUTA_PREPARANDO =
        "textures/Explosivo/Explosivo2.png";

    private final AtaqueDetonacion detonacion;

    // Sprite 2 (el sprite 1 lo carga la clase Enemigo)
    private Texture texturaPreparando;
    private Texture siluetaPreparando;

    private boolean muertoPorDanio;
    private boolean explosionConsumida;

    public EnemigoExplosivo(
            float x,
            float y,
            Array<EfectoExplosion> efectosExplosion) {

        this(x, y, new AtaqueDetonacion());
    }

    private EnemigoExplosivo(
            float x,
            float y,
            AtaqueDetonacion detonacion) {

        super(
            x, y,
            TAMANIO, TAMANIO,
            150f,
            0f,

            new MovimientoPersecucion(400f),

            detonacion,

            RUTA_INACTIVO
        );

        this.detonacion = detonacion;

        Pixmap original = new Pixmap(Gdx.files.internal(RUTA_PREPARANDO));
        texturaPreparando = new Texture(original);
        siluetaPreparando = crearSilueta(original);
        original.dispose();
    }

    // ------------------------------------------------------ Explosión

    @Override
    public void recibirDanio(float cantidad) {

        boolean estabaActivo = activa;

        super.recibirDanio(cantidad);

        if (estabaActivo && !activa && !detonacion.haDetonado()) {
            muertoPorDanio = true;
        }
    }

    @Override
    public void sincronizarEstadoRed(float vida, boolean activaRemota) {
        boolean estabaActivo = activa;
        super.sincronizarEstadoRed(vida, activaRemota);
        if (estabaActivo && !activa && !detonacion.haDetonado()) {
            muertoPorDanio = true;
        }
    }

    @Override
    public void alTocarJugador() {

        if (!activa || detonacion.haDetonado()) {
            return;
        }

        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer() && !red.isEsHost()) {
            // El cliente informa al host; no confirma localmente la muerte.
            recibirDanio(999999f);
            return;
        }

        detonacion.forzarDetonacion();
        destruir();
    }

    @Override
    public boolean consumirExplosionPendiente() {

        if (explosionConsumida) {
            return false;
        }

        if (muertoPorDanio || detonacion.haDetonado()) {
            if (detonacion.haDetonado()) {
                GestorRed red = GestorRed.obtener();
                if (red.esSesionMultiplayer() && !red.isEsHost()) {
                    // La detonación local es visual; el host resuelve el daño real.
                    recibirDanio(999999f);
                }
            }
            explosionConsumida = true;
            return true;
        }

        return false;
    }

    @Override
    public float getRadioExplosion() {
        return RADIO_EXPLOSION;
    }

    @Override
    public float getDanioExplosionJugador() {
        return DANIO_EXPLOSION_JUGADOR;
    }

    @Override
    public float getDanioExplosionEnemigos() {
        return DANIO_EXPLOSION_ENEMIGOS;
    }

    // ---------------------------------------------------------- Dibujo

    @Override
    protected boolean puedeMoverse() {
        return !detonacion.estaPreparando();
    }

    @Override
    protected Texture getTexturaActual() {
        return detonacion.estaPreparando() ? texturaPreparando : textura;
    }

    @Override
    protected Texture getTexturaDestelloActual() {
        return detonacion.estaPreparando() ? siluetaPreparando : texturaDestello;
    }

    @Override
    public void disposeTextura() {
        super.disposeTextura();

        if (texturaPreparando != null) {
            texturaPreparando.dispose();
            texturaPreparando = null;
        }
        if (siluetaPreparando != null) {
            siluetaPreparando.dispose();
            siluetaPreparando = null;
        }
    }

    @Override
    public void dibujar(ShapeRenderer shapeRenderer) {
    }
}