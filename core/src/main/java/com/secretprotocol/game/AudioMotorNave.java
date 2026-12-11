package com.secretprotocol.game;
import com.secretprotocol.utilities.GestorSonido;


import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class AudioMotorNave {

    private enum EstadoMotor {
        APAGADO,
        REPOSO,
        ACELERANDO,
        SOSTENIDO,
        DESACELERANDO
    }

    // Volúmenes base (ajústalos a oído según la mezcla de tus .ogg)
    private static final float VOL_REPOSO_MAX = 0.70f;
    private static final float VOL_ACELERACION_MAX = 0.95f;
    private static final float VOL_SOSTENIDO_MAX = 0.88f;
    private static final float VOL_DESACELERACION_MAX = 0.90f;

    // Tiempos de transición y fundido
    private static final float VELOCIDAD_FADE = 6.5f;
    private static final float DURACION_TRANSICION_ACEL = 0.55f;
    private static final float COOLDOWN_DISPARO_TRANSICION = 0.35f;

    // Umbral de tiempo real sin actualizar (250 ms) para autodetectar pausa
    private static final long UMBRAL_PAUSA_NANOS = 250_000_000L;

    private EstadoMotor estadoActual = EstadoMotor.APAGADO;

    private long idLoopReposo = -1L;
    private long idLoopSostenido = -1L;
    private long idSonidoAceleracion = -1L;
    private long idSonidoDesaceleracion = -1L;

    private float volReposo = 0f;
    private float volSostenido = 0f;

    private float temporizadorAceleracion = 0f;
    private float cooldownTransicion = 0f;
    private boolean estabaAcelerandoAntes = false;
    private long ultimoTickNanos = 0L;

    private final Vector2 dirVelocidadTemp = new Vector2();
    private final Vector2 dirEntradaTemp = new Vector2();

    public void actualizar(
        float delta,
        boolean naveActiva,
        boolean materializando,
        Vector2 velocidadActual,
        float velocidadMaxima,
        Vector2 entradaMovimiento
    ) {
        long ahora = System.nanoTime();
        if (delta <= 0f || (ultimoTickNanos > 0L && (ahora - ultimoTickNanos) > UMBRAL_PAUSA_NANOS)) {
            detenerTodo();
            ultimoTickNanos = ahora;
            return;
        }
        ultimoTickNanos = ahora;

        if (!naveActiva || materializando) {
            detenerTodo();
            return;
        }

        if (cooldownTransicion > 0f) {
            cooldownTransicion = Math.max(0f, cooldownTransicion - delta);
        }

        asegurarLoopsIniciados();

        float rapidez = velocidadActual.len();
        float ratioVelocidad = velocidadMaxima > 0f
            ? MathUtils.clamp(rapidez / velocidadMaxima, 0f, 1.3f)
            : 0f;

        boolean hayEntrada = entradaMovimiento != null && !entradaMovimiento.isZero(0.05f);

        // Detectar cambio brusco de dirección (ej. ir hacia arriba y pulsar abajo)
        boolean cambioBruscoDireccion = false;
        if (hayEntrada && ratioVelocidad > 0.30f) {
            dirVelocidadTemp.set(velocidadActual).nor();
            dirEntradaTemp.set(entradaMovimiento).nor();
            float alineacion = dirVelocidadTemp.dot(dirEntradaTemp);
            cambioBruscoDireccion = alineacion < -0.25f;
        }

        // Decidir transición de estado
        if (hayEntrada) {
            if ((!estabaAcelerandoAntes && ratioVelocidad < 0.65f) || cambioBruscoDireccion) {
                if (estadoActual != EstadoMotor.ACELERANDO && cooldownTransicion <= 0f) {
                    cambiarEstado(EstadoMotor.ACELERANDO, ratioVelocidad);
                }
            } else if (estadoActual == EstadoMotor.ACELERANDO) {
                temporizadorAceleracion -= delta;
                if (temporizadorAceleracion <= 0f) {
                    cambiarEstado(EstadoMotor.SOSTENIDO, ratioVelocidad);
                }
            } else if (estadoActual != EstadoMotor.SOSTENIDO) {
                cambiarEstado(EstadoMotor.SOSTENIDO, ratioVelocidad);
            }
        } else {
            // Se soltaron las teclas de movimiento
            if (estabaAcelerandoAntes && ratioVelocidad > 0.22f) {
                if (estadoActual != EstadoMotor.DESACELERANDO && cooldownTransicion <= 0f) {
                    cambiarEstado(EstadoMotor.DESACELERANDO, ratioVelocidad);
                }
            } else if (ratioVelocidad <= 0.12f) {
                if (estadoActual != EstadoMotor.REPOSO) {
                    cambiarEstado(EstadoMotor.REPOSO, ratioVelocidad);
                }
            }
        }

        estabaAcelerandoAntes = hayEntrada;

        // Actualizar volúmenes con crossfade suave
        float objetivoReposo = (estadoActual == EstadoMotor.REPOSO || estadoActual == EstadoMotor.DESACELERANDO)
            ? VOL_REPOSO_MAX * (1f - MathUtils.clamp(ratioVelocidad * 1.4f, 0f, 1f))
            : 0f;

        float objetivoSostenido = (estadoActual == EstadoMotor.SOSTENIDO)
            ? VOL_SOSTENIDO_MAX
            : (estadoActual == EstadoMotor.ACELERANDO ? VOL_SOSTENIDO_MAX * 0.45f : 0f);

        volReposo = MathUtils.lerp(volReposo, objetivoReposo, Math.min(1f, VELOCIDAD_FADE * delta));
        volSostenido = MathUtils.lerp(volSostenido, objetivoSostenido, Math.min(1f, VELOCIDAD_FADE * delta));

        float pitchReposo = 0.96f + ratioVelocidad * 0.08f;
        float pitchSostenido = 0.88f + ratioVelocidad * 0.24f;

        GestorSonido.actualizarInstancia(
            GestorSonido.SONIDO_MOTOR_REPOSO,
            idLoopReposo,
            volReposo,
            pitchReposo
        );

        GestorSonido.actualizarInstancia(
            GestorSonido.SONIDO_MOTOR_SOSTENIDO,
            idLoopSostenido,
            volSostenido,
            pitchSostenido
        );
    }

    private void cambiarEstado(EstadoMotor nuevoEstado, float ratioVelocidad) {
        estadoActual = nuevoEstado;

        if (nuevoEstado == EstadoMotor.ACELERANDO) {
            temporizadorAceleracion = DURACION_TRANSICION_ACEL;
            cooldownTransicion = COOLDOWN_DISPARO_TRANSICION;

            GestorSonido.detenerInstancia(
                GestorSonido.SONIDO_MOTOR_DESACELERACION,
                idSonidoDesaceleracion
            );
            GestorSonido.detenerInstancia(
                GestorSonido.SONIDO_MOTOR_ACELERACION,
                idSonidoAceleracion
            );

            float pitch = 0.95f + ratioVelocidad * 0.12f;
            idSonidoAceleracion = GestorSonido.reproducir(
                GestorSonido.SONIDO_MOTOR_ACELERACION,
                VOL_ACELERACION_MAX,
                pitch
            );
        } else if (nuevoEstado == EstadoMotor.DESACELERANDO) {
            cooldownTransicion = COOLDOWN_DISPARO_TRANSICION;

            GestorSonido.detenerInstancia(
                GestorSonido.SONIDO_MOTOR_ACELERACION,
                idSonidoAceleracion
            );
            GestorSonido.detenerInstancia(
                GestorSonido.SONIDO_MOTOR_DESACELERACION,
                idSonidoDesaceleracion
            );

            float pitch = 0.92f + ratioVelocidad * 0.14f;
            idSonidoDesaceleracion = GestorSonido.reproducir(
                GestorSonido.SONIDO_MOTOR_DESACELERACION,
                VOL_DESACELERACION_MAX,
                pitch
            );
        }
    }

    private void asegurarLoopsIniciados() {
        if (idLoopReposo < 0L) {
            idLoopReposo = GestorSonido.iniciarLoop(
                GestorSonido.SONIDO_MOTOR_REPOSO,
                0f,
                1.0f
            );
        }
        if (idLoopSostenido < 0L) {
            idLoopSostenido = GestorSonido.iniciarLoop(
                GestorSonido.SONIDO_MOTOR_SOSTENIDO,
                0f,
                1.0f
            );
        }
    }

    public void detenerTodo() {
        if (estadoActual == EstadoMotor.APAGADO && idLoopReposo < 0L && idLoopSostenido < 0L) {
            return;
        }

        GestorSonido.detenerInstancia(GestorSonido.SONIDO_MOTOR_REPOSO, idLoopReposo);
        GestorSonido.detenerInstancia(GestorSonido.SONIDO_MOTOR_SOSTENIDO, idLoopSostenido);
        GestorSonido.detenerInstancia(GestorSonido.SONIDO_MOTOR_ACELERACION, idSonidoAceleracion);
        GestorSonido.detenerInstancia(GestorSonido.SONIDO_MOTOR_DESACELERACION, idSonidoDesaceleracion);

        idLoopReposo = -1L;
        idLoopSostenido = -1L;
        idSonidoAceleracion = -1L;
        idSonidoDesaceleracion = -1L;

        volReposo = 0f;
        volSostenido = 0f;
        estabaAcelerandoAntes = false;
        ultimoTickNanos = 0L;
        estadoActual = EstadoMotor.APAGADO;
    }
}
