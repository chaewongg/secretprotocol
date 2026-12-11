package com.secretprotocol.game;
import com.secretprotocol.naves.kairax.Kairax;
import com.secretprotocol.utilities.GestorSonido;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;

public class Proyectil implements Pool.Poolable {

    private static final float SOMBRA_X = -7f;
    private static final float SOMBRA_Y = -9f;
    private static final float SOMBRA_ALPHA = 0.35f;

    private static final float ESCALA_PROYECTIL_ENEMIGO = 1.10f;

    private static final float DURACION_SPRITE_INICIAL = 0.10f;
    private static final float DURACION_IMPACTO = 0.12f;

    private static final float VOLUMEN_FAIL_HIT_ENTORNO = 0.10f;

    private final Vector2 posicion;
    private final Vector2 direccion;
    private final Vector2 posicionDetonacion;
    private final Vector2 posicionAnterior;
    private final Vector2 direccionObjetivoTemp;

    private float velocidad;
    private float tamanio;
    private float danio;

    private float alcanceMaximo;
    private float distanciaRecorrida;

    private float danioExplosion;
    private float radioExplosion;

    private boolean esEnemigo;
    private boolean destructiblePorJugador;
    private boolean atraviesaProyectiles;
    private boolean explosivo;
    private boolean detonacionPendiente;
    private boolean destruido;
    private String idRed;

    // Seguimiento (homing)
    private Enemigo objetivoDirigido;
    private float velocidadGiro;

    // Estado visual del proyectil aliado.
    private boolean usarSpriteAliado;
    private float tiempoSpriteInicial;
    private float tiempoImpacto;
    private boolean impactoVisualActivo;

    public Proyectil() {
        this.posicion = new Vector2();
        this.direccion = new Vector2();
        this.posicionDetonacion = new Vector2();
        this.posicionAnterior = new Vector2();
        this.direccionObjetivoTemp = new Vector2();

        this.velocidad = 879f;
        this.tamanio = 8f;
        this.danio = 1f;

        this.alcanceMaximo = Float.POSITIVE_INFINITY;
        this.distanciaRecorrida = 0f;

        this.danioExplosion = 0f;
        this.radioExplosion = 0f;

        this.esEnemigo = false;
        this.destructiblePorJugador = false;
        this.atraviesaProyectiles = false;
        this.explosivo = false;
        this.detonacionPendiente = false;
        this.destruido = true;
        this.idRed = null;

        this.objetivoDirigido = null;
        this.velocidadGiro = 0f;

        this.usarSpriteAliado = false;
        this.tiempoSpriteInicial = 0f;
        this.tiempoImpacto = 0f;
        this.impactoVisualActivo = false;
    }

    public void init(
        float x,
        float y,
        Vector2 dir,
        boolean esEnemigo,
        float velocidad,
        float tamanio,
        float danio,
        boolean destructiblePorJugador
    ) {
        init(
            x,
            y,
            dir,
            esEnemigo,
            velocidad,
            tamanio,
            danio,
            destructiblePorJugador,
            Float.POSITIVE_INFINITY,
            false
        );
    }

    public void init(
        float x,
        float y,
        Vector2 dir,
        boolean esEnemigo,
        float velocidad,
        float tamanio,
        float danio,
        boolean destructiblePorJugador,
        float alcanceMaximo
    ) {
        init(
            x,
            y,
            dir,
            esEnemigo,
            velocidad,
            tamanio,
            danio,
            destructiblePorJugador,
            alcanceMaximo,
            false
        );
    }

    public void init(
        float x,
        float y,
        Vector2 dir,
        boolean esEnemigo,
        float velocidad,
        float tamanio,
        float danio,
        boolean destructiblePorJugador,
        float alcanceMaximo,
        boolean atraviesaProyectiles
    ) {
        float nuevoTamanio = esEnemigo
            ? tamanio * ESCALA_PROYECTIL_ENEMIGO
            : tamanio;

        float desplazamiento = (nuevoTamanio - tamanio) / 2f;

        this.posicion.set(
            x - desplazamiento,
            y - desplazamiento
        );

        this.direccion.set(dir).nor();

        this.velocidad = velocidad;
        this.tamanio = nuevoTamanio;
        this.danio = danio;

        this.alcanceMaximo = alcanceMaximo;
        this.distanciaRecorrida = 0f;

        this.danioExplosion = 0f;
        this.radioExplosion = 0f;

        this.esEnemigo = esEnemigo;
        this.destructiblePorJugador =
            esEnemigo && destructiblePorJugador;
        this.atraviesaProyectiles =
            !esEnemigo && atraviesaProyectiles;

        this.explosivo = false;
        this.detonacionPendiente = false;
        this.destruido = false;
        this.idRed = null;

        this.objetivoDirigido = null;
        this.velocidadGiro = 0f;

        this.usarSpriteAliado = false;
        this.tiempoSpriteInicial = 0f;
        this.tiempoImpacto = 0f;
        this.impactoVisualActivo = false;

        this.posicionDetonacion.setZero();
        this.posicionAnterior.set(this.posicion);
    }

    public void init(
        float x,
        float y,
        Vector2 dir,
        boolean esEnemigo
    ) {
        init(
            x,
            y,
            dir,
            esEnemigo,
            700f,
            8f,
            esEnemigo ? 10f : 1f,
            false,
            Float.POSITIVE_INFINITY,
            false
        );
    }

    public void configurarSeguimiento(Enemigo objetivo, float velocidadGiro) {
        if (destruido) {
            return;
        }
        this.objetivoDirigido = objetivo;
        this.velocidadGiro = Math.max(0f, velocidadGiro);
    }

    public void configurarSpriteAliado() {
        if (destruido || esEnemigo) {
            return;
        }

        usarSpriteAliado = true;
        tiempoSpriteInicial = DURACION_SPRITE_INICIAL;
        tiempoImpacto = 0f;
        impactoVisualActivo = false;
    }

    public void registrarImpactoVisual() {
        if (!usarSpriteAliado || esEnemigo) {
            return;
        }

        tiempoSpriteInicial = 0f;
        tiempoImpacto = DURACION_IMPACTO;
        impactoVisualActivo = true;
    }

    public boolean isImpactoVisualActivo() {
        return impactoVisualActivo;
    }

    public boolean isListoParaLiberar() {
        return destruido && !impactoVisualActivo;
    }

    public void configurarExplosion(
        float danioExplosion,
        float radioExplosion
    ) {
        if (destruido) {
            return;
        }

        this.danioExplosion = Math.max(0f, danioExplosion);
        this.radioExplosion = Math.max(0f, radioExplosion);
        this.explosivo = true;
    }

    @Override
    public void reset() {
        posicion.set(0, 0);
        direccion.set(0, 0);
        posicionDetonacion.set(0, 0);
        posicionAnterior.set(0, 0);
        direccionObjetivoTemp.set(0, 0);

        velocidad = 700f;
        tamanio = 8f;
        danio = 1f;

        alcanceMaximo = Float.POSITIVE_INFINITY;
        distanciaRecorrida = 0f;

        danioExplosion = 0f;
        radioExplosion = 0f;

        esEnemigo = false;
        destructiblePorJugador = false;
        atraviesaProyectiles = false;
        explosivo = false;
        detonacionPendiente = false;
        destruido = true;
        idRed = null;

        objetivoDirigido = null;
        velocidadGiro = 0f;

        usarSpriteAliado = false;
        tiempoSpriteInicial = 0f;
        tiempoImpacto = 0f;
        impactoVisualActivo = false;
    }

    public void actualizar(float delta, Escenario escenario) {

        if (tiempoSpriteInicial > 0f) {
            tiempoSpriteInicial = Math.max(
                0f,
                tiempoSpriteInicial - delta
            );
        }

        if (impactoVisualActivo) {
            tiempoImpacto = Math.max(
                0f,
                tiempoImpacto - delta
            );

            if (tiempoImpacto <= 0f) {
                impactoVisualActivo = false;
            }
        }

        if (destruido || detonacionPendiente) {
            return;
        }

        actualizarSeguimiento(delta);

        float distanciaMovimiento = velocidad * delta;

        if (distanciaRecorrida + distanciaMovimiento
            >= alcanceMaximo) {

            float distanciaRestante = Math.max(
                0f,
                alcanceMaximo - distanciaRecorrida
            );

            posicion.mulAdd(direccion, distanciaRestante);

            distanciaRecorrida += distanciaRestante;

            if (explosivo) {
                solicitarDetonacion();
            } else {
                destruir();
            }

            return;
        }

        posicionAnterior.set(posicion);

        float nuevaX = posicion.x + direccion.x * distanciaMovimiento;
        float nuevaY = posicion.y + direccion.y * distanciaMovimiento;

        float radio = tamanio / 2f;

        if (!escenario.cabe(
            nuevaX + radio,
            nuevaY + radio,
            radio
        )) {

            posicion.set(posicionAnterior);

            registrarImpactoVisual();

            // Solo proyectiles aliados de Kairax/Aegis (no explosivos) reproducen FailHit1-3 al chocar con paredes o puertas
            if (!esEnemigo && !explosivo && usarSpriteAliado) {
                GestorSonido.reproducirFailHitEntornoAleatorio(VOLUMEN_FAIL_HIT_ENTORNO);
            }

            if (explosivo) {
                solicitarDetonacion();
            } else {
                destruir();
            }

            return;
        }

        posicion.set(nuevaX, nuevaY);
        distanciaRecorrida += distanciaMovimiento;
    }

    private void actualizarSeguimiento(float delta) {
        if (objetivoDirigido == null) {
            return;
        }

        if (!objetivoDirigido.estaActiva() || !objetivoDirigido.getSalud().estaVivo()) {
            objetivoDirigido = null;
            return;
        }

        Vector2 centroObjetivo = objetivoDirigido.getCentro();
        float centroX = posicion.x + tamanio / 2f;
        float centroY = posicion.y + tamanio / 2f;

        direccionObjetivoTemp.set(
            centroObjetivo.x - centroX,
            centroObjetivo.y - centroY
        );

        if (direccionObjetivoTemp.isZero()) {
            return;
        }

        direccionObjetivoTemp.nor();

        float factorGiro = Math.min(1f, velocidadGiro * delta);
        direccion.lerp(direccionObjetivoTemp, factorGiro);

        if (!direccion.isZero()) {
            direccion.nor();
        }
    }

    public void solicitarDetonacion() {
        if (destruido || !explosivo || detonacionPendiente) {
            return;
        }

        posicionDetonacion.set(
            posicion.x + tamanio / 2f,
            posicion.y + tamanio / 2f
        );

        detonacionPendiente = true;
    }

    public void finalizarDetonacion() {
        if (!detonacionPendiente) {
            return;
        }

        detonacionPendiente = false;
        destruir();
    }

    public void repeler(
        Vector2 centroRepulsion,
        float velocidadRepulsion
    ) {
        if (destruido
                || detonacionPendiente
                || !esEnemigo
                || centroRepulsion == null) {
            return;
        }

        float centroX = posicion.x + tamanio / 2f;
        float centroY = posicion.y + tamanio / 2f;

        direccion.set(
            centroX - centroRepulsion.x,
            centroY - centroRepulsion.y
        );

        if (direccion.isZero()) {

            if (this.direccion.isZero()) {
                direccion.set(1f, 0f);
            } else {
                direccion.scl(-1f);
            }

        } else {
            direccion.nor();
        }

        velocidad = Math.max(
            velocidad,
            velocidadRepulsion
        );
    }

    // ------------------------------------------------ Renderizado geometrico

    public void dibujar(ShapeRenderer shapeRenderer) {
        if (destruido
                || detonacionPendiente
                || esEnemigo
                || usarSpriteAliado
                || explosivo) {
            return;
        }

        shapeRenderer.setColor(
            0f,
            0f,
            0f,
            SOMBRA_ALPHA
        );

        shapeRenderer.rect(
            posicion.x + SOMBRA_X,
            posicion.y + SOMBRA_Y,
            tamanio,
            tamanio
        );

        if (atraviesaProyectiles) {
            shapeRenderer.setColor(0.35f, 0.9f, 1f, 1f);
        } else {
            shapeRenderer.setColor(1f, 1f, 0.2f, 1f);
        }

        shapeRenderer.rect(
            posicion.x,
            posicion.y,
            tamanio,
            tamanio
        );
    }

    // ------------------------------------------------ Renderizado con sprites enemigos

    public void dibujarSprite(
        SpriteBatch batch,
        Texture textura
    ) {
        if (destruido
                || detonacionPendiente
                || !esEnemigo
                || textura == null) {
            return;
        }

        batch.setColor(
            0f,
            0f,
            0f,
            SOMBRA_ALPHA
        );

        batch.draw(
            textura,
            posicion.x + SOMBRA_X,
            posicion.y + SOMBRA_Y,
            tamanio,
            tamanio
        );

        batch.setColor(1f, 1f, 1f, 1f);

        batch.draw(
            textura,
            posicion.x,
            posicion.y,
            tamanio,
            tamanio
        );
    }

    // ------------------------------------------------ Renderizado con sprite explosivo

    public void dibujarSpriteExplosivo(
        SpriteBatch batch,
        Texture textura
    ) {
        if (destruido
                || detonacionPendiente
                || esEnemigo
                || !explosivo
                || textura == null) {
            return;
        }

        float ancho = tamanio * 2f;

        float proporcion = (float) textura.getHeight()
            / textura.getWidth();

        float alto = ancho * proporcion;

        float centroX = ancho / 2f;
        float centroY = alto / 2f;

        float x = posicion.x + (tamanio - ancho) / 2f;
        float y = posicion.y + (tamanio - alto) / 2f;

        float rotacion = direccion.isZero()
            ? 0f
            : direccion.angleDeg() - 90f;

        batch.setColor(
            0f,
            0f,
            0f,
            SOMBRA_ALPHA
        );

        batch.draw(
            textura,
            x + SOMBRA_X,
            y + SOMBRA_Y,
            centroX,
            centroY,
            ancho,
            alto,
            1f,
            1f,
            rotacion,
            0,
            0,
            textura.getWidth(),
            textura.getHeight(),
            false,
            false
        );

        batch.setColor(1f, 1f, 1f, 1f);

        batch.draw(
            textura,
            x,
            y,
            centroX,
            centroY,
            ancho,
            alto,
            1f,
            1f,
            rotacion,
            0,
            0,
            textura.getWidth(),
            textura.getHeight(),
            false,
            false
        );

        batch.setColor(1f, 1f, 1f, 1f);
    }

    // ------------------------------------------------ Renderizado con sprites aliados

    public void dibujarSpriteAliado(
        SpriteBatch batch,
        Texture texturaBasico,
        Texture texturaBasico2,
        Texture texturaBasico3
    ) {
        if ((destruido && !impactoVisualActivo)
                || esEnemigo
                || !usarSpriteAliado
                || texturaBasico == null
                || texturaBasico2 == null
                || texturaBasico3 == null) {
            return;
        }

        Texture texturaActual;

        if (impactoVisualActivo) {
            texturaActual = texturaBasico3;
        } else if (tiempoSpriteInicial > 0f) {
            texturaActual = texturaBasico;
        } else {
            texturaActual = texturaBasico2;
        }

        float ancho;
        float alto;

        if (impactoVisualActivo) {
            ancho = tamanio * 2.5f;
            alto = ancho;
        } else {
            ancho = tamanio;

            float proporcion = (float) texturaActual.getHeight()
                / texturaActual.getWidth();

            alto = ancho * proporcion;
        }

        float rotacion = direccion.isZero()
            ? 0f
            : direccion.angleDeg() - 90f;

        float centroX = ancho / 2f;
        float centroY = alto / 2f;

        float x = posicion.x + (tamanio - ancho) / 2f;
        float y = posicion.y + (tamanio - alto) / 2f;

        float alfaImpacto = impactoVisualActivo
            ? Math.min(1f, tiempoImpacto / DURACION_IMPACTO)
            : 1f;

        batch.setColor(
            0f,
            0f,
            0f,
            SOMBRA_ALPHA * alfaImpacto
        );

        batch.draw(
            texturaActual,
            x + SOMBRA_X,
            y + SOMBRA_Y,
            centroX,
            centroY,
            ancho,
            alto,
            1f,
            1f,
            rotacion,
            0,
            0,
            texturaActual.getWidth(),
            texturaActual.getHeight(),
            false,
            false
        );

        batch.setColor(
            1f,
            1f,
            1f,
            alfaImpacto
        );

        batch.draw(
            texturaActual,
            x,
            y,
            centroX,
            centroY,
            ancho,
            alto,
            1f,
            1f,
            rotacion,
            0,
            0,
            texturaActual.getWidth(),
            texturaActual.getHeight(),
            false,
            false
        );

        batch.setColor(1f, 1f, 1f, 1f);
    }

    // ------------------------------------------------ Accesos

    public Vector2 getPosicion() {
        return posicion;
    }

    public Vector2 getDireccion() {
        return direccion;
    }

    public Vector2 getPosicionDetonacion() {
        return posicionDetonacion;
    }

    public float getVelocidad() {
        return velocidad;
    }

    public float getTamanio() {
        return tamanio;
    }

    public float getDanio() {
        return danio;
    }

    public float getDanioExplosion() {
        return danioExplosion;
    }

    public Enemigo getObjetivoDirigido() { return objetivoDirigido; }
    public float getVelocidadGiro() { return velocidadGiro; }

    public float getRadioExplosion() {
        return radioExplosion;
    }

    public boolean isEsEnemigo() {
        return esEnemigo;
    }

    public boolean isDestructiblePorJugador() {
        return destructiblePorJugador;
    }

    public boolean isAtraviesaProyectiles() {
        return atraviesaProyectiles;
    }

    public boolean isExplosivo() {
        return explosivo;
    }
    
    public boolean isUsarSpriteAliado() {
        return usarSpriteAliado;
    }

    public boolean isDetonacionPendiente() {
        return detonacionPendiente;
    }

    public boolean isDestruido() {
        return destruido;
    }

    public String getIdRed() { return idRed; }
    public void setIdRed(String idRed) { this.idRed = idRed; }
    public void sincronizarPosicionRed(float x, float y) {
        posicion.set(x, y);
        posicionAnterior.set(x, y);
    }

    public void setDestruido(boolean destruido) {
        this.destruido = destruido;
    }

    public void destruir() {
        destruido = true;
    }
}
