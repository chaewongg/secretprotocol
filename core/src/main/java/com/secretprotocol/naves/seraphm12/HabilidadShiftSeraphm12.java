package com.secretprotocol.naves.seraphm12;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.ControladorJugador;
import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.EnemigoNucleo;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.utilities.GestorSonido;

public class HabilidadShiftSeraphm12 {

    private static final float COOLDOWN = 12f;
    private static final float DURACION = 3.2f;
    private static final float VIDA_MAX = 180f;
    private static final float VELOCIDAD_DESPLAZAMIENTO = 1000f;
    private static final float LONGITUD_MIRA_APUNTADO = 280f;

    // Disparo autonomo del holograma mientras avanza
    private static final float CADENCIA_DISPARO_CLON = 0.42f;
    private static final float RANGO_DETECCION_CLON = 620f;
    private static final float VELOCIDAD_DISPARO_CLON = 850f;
    private static final float TAMANIO_DISPARO_CLON = 9f;
    private static final float DANIO_DISPARO_CLON = 40f;
    private static final float ALCANCE_DISPARO_CLON = 650f;

    // Onda de choque central al detonar
    private static final float RADIO_ONDA_CHOQUE = 195f;
    private static final float DANIO_ONDA_CHOQUE = 135f;

    // Nova perforante al detonar
    private static final int PROYECTILES_NOVA = 16;
    private static final float VELOCIDAD_PROYECTIL = 920f;
    private static final float TAMANIO_PROYECTIL = 11f;
    private static final float DANIO_PROYECTIL = 90f;
    private static final float ALCANCE_PROYECTIL = 620f;

    // Ojivas explosivas adicionales en cruz
    private static final int OJIVAS_EXPLOSIVAS = 4;
    private static final float VELOCIDAD_OJIVA = 720f;
    private static final float TAMANIO_OJIVA = 12f;
    private static final float DANIO_DIRECTO_OJIVA = 75f;
    private static final float DANIO_EXPLOSION_OJIVA = 165f;
    private static final float RADIO_EXPLOSION_OJIVA = 115f;
    private static final float ALCANCE_OJIVA = 520f;

    private boolean apuntando = false;
    private boolean activo = false;
    private boolean esperandoSoltarTrasLanzamiento = false;
    private float tiempoRestante = 0f;
    private float vidaActual = 0f;
    private float cooldownRestante = 0f;
    private float temporizadorDisparo = 0f;

    private float tamanioVisual = 53f;
    private float tamanioHitbox = 53f;
    private float anguloVisual = 0f;

    private final Vector2 posicionCentro = new Vector2();
    private final Vector2 direccionApuntado = new Vector2(0f, 1f);
    private final Vector2 direccionMovimiento = new Vector2();
    private final Vector2 direccionDisparo = new Vector2();
    private final Vector2 direccionEmpuje = new Vector2();

    public boolean activar(
            Nave nave,
            GestorProyectiles gestorProyectiles,
            Array<Enemigo> enemigos,
            ControladorJugador controlador) {

        if (nave == null) {
            return false;
        }

        // Fase 3: Si la proyección ya salió disparada y el jugador volvió a presionar Shift, detonar
        if (activo) {
            if (esperandoSoltarTrasLanzamiento) {
                return false;
            }
            detonar(gestorProyectiles, enemigos);
            return true;
        }

        // Si ya está apuntando, actualizar la dirección mientras siga presionado
        if (apuntando) {
            actualizarDireccionApuntado(nave, controlador);
            return false;
        }

        if (cooldownRestante > 0f) {
            return false;
        }

        // Fase 1: Al presionar por primera vez, entrar en modo selección de dirección
        apuntando = true;
        actualizarDireccionApuntado(nave, controlador);
        return false;
    }

    private void actualizarDireccionApuntado(Nave nave, ControladorJugador controlador) {
        if (nave == null) return;

        if (controlador != null && controlador.tieneDireccionHabilidadTactil()) {
            direccionApuntado.set(controlador.getDireccionHabilidadTactil()).nor();
        } else if (controlador != null && !controlador.esModoTactil()) {
            Vector2 deltaMouse = new Vector2(controlador.getPosicionApuntado()).sub(nave.getCentro());
            if (!deltaMouse.isZero()) {
                direccionApuntado.set(deltaMouse).nor();
            } else if (!nave.getDireccion().isZero()) {
                direccionApuntado.set(nave.getDireccion()).nor();
            }
        } else if (controlador != null && !controlador.getDireccionMovimiento().isZero()) {
            direccionApuntado.set(controlador.getDireccionMovimiento()).nor();
        } else if (!nave.getDireccion().isZero()) {
            direccionApuntado.set(nave.getDireccion()).nor();
        }
    }

    private void lanzarProyeccion(Nave nave) {
        apuntando = false;
        posicionCentro.set(nave.getCentro());
        tamanioVisual = nave.getTamanio();
        tamanioHitbox = nave.getHitbox();

        if (direccionApuntado.isZero()) {
            direccionApuntado.set(nave.getDireccion());
            if (direccionApuntado.isZero()) {
                direccionApuntado.set(0f, 1f);
            }
        }

        direccionMovimiento.set(direccionApuntado).nor();
        anguloVisual = direccionMovimiento.angleDeg() - 90f;

        activo = true;
        esperandoSoltarTrasLanzamiento = false;
        tiempoRestante = DURACION;
        vidaActual = VIDA_MAX;
        cooldownRestante = COOLDOWN;
        temporizadorDisparo = 0.15f;
    }

    public void actualizar(
            float delta,
            Nave nave,
            Escenario escenario,
            GestorProyectiles gestorProyectiles,
            Array<Enemigo> enemigos,
            ControladorJugador controlador) {

        if (cooldownRestante > 0f) {
            cooldownRestante = Math.max(0f, cooldownRestante - delta);
        }

        // Fase 1 -> Fase 2: Mantener presionado para elegir dirección y soltar para disparar
        if (apuntando) {
            if (nave == null || controlador == null) {
                apuntando = false;
                return;
            }

            actualizarDireccionApuntado(nave, controlador);

            if (!controlador.estaManteniendoShift()) {
                lanzarProyeccion(nave);
            }
            return;
        }

        if (!activo) {
            esperandoSoltarTrasLanzamiento = false;
            return;
        }

        if (controlador != null && !controlador.estaManteniendoShift()) {
            esperandoSoltarTrasLanzamiento = false;
        }

        // Desplazamiento con deslizamiento contra paredes y contra EnemigoNucleo
        float radio = tamanioHitbox * 0.5f;
        float nuevoX = posicionCentro.x + direccionMovimiento.x * VELOCIDAD_DESPLAZAMIENTO * delta;
        float nuevoY = posicionCentro.y + direccionMovimiento.y * VELOCIDAD_DESPLAZAMIENTO * delta;

        if ((escenario == null || escenario.cabe(nuevoX, posicionCentro.y, radio))
                && !colisionaConNucleo(nuevoX, posicionCentro.y, radio, enemigos)) {
            posicionCentro.x = nuevoX;
        }
        if ((escenario == null || escenario.cabe(posicionCentro.x, nuevoY, radio))
                && !colisionaConNucleo(posicionCentro.x, nuevoY, radio, enemigos)) {
            posicionCentro.y = nuevoY;
        }

        // Fuego de supresion del holograma hacia el enemigo mas cercano
        temporizadorDisparo -= delta;
        if (temporizadorDisparo <= 0f) {
            temporizadorDisparo = CADENCIA_DISPARO_CLON;
            dispararSupresion(gestorProyectiles, enemigos, escenario);
        }

        tiempoRestante -= delta;

        if (tiempoRestante <= 0f || vidaActual <= 0f) {
            detonar(gestorProyectiles, enemigos);
        }
    }

    public void actualizar(
            float delta,
            Nave nave,
            Escenario escenario,
            GestorProyectiles gestorProyectiles,
            Array<Enemigo> enemigos) {
        actualizar(delta, nave, escenario, gestorProyectiles, enemigos, null);
    }

    private boolean colisionaConNucleo(
            float centroX,
            float centroY,
            float radio,
            Array<Enemigo> enemigos) {

        if (enemigos == null) {
            return false;
        }

        float minX = centroX - radio;
        float maxX = centroX + radio;
        float minY = centroY - radio;
        float maxY = centroY + radio;

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (!(enemigo instanceof EnemigoNucleo) || !enemigo.estaActiva()) {
                continue;
            }

            float nucX = enemigo.getPosicion().x;
            float nucY = enemigo.getPosicion().y;
            float nucW = enemigo.getAncho();
            float nucH = enemigo.getAlto();

            if (maxX > nucX && minX < nucX + nucW
                    && maxY > nucY && minY < nucY + nucH) {
                return true;
            }
        }

        return false;
    }

    private void dispararSupresion(
            GestorProyectiles gestorProyectiles,
            Array<Enemigo> enemigos,
            Escenario escenario) {

        if (gestorProyectiles == null) {
            return;
        }

        Enemigo objetivoCercano = buscarEnemigoMasCercano(enemigos, escenario);

        if (objetivoCercano != null) {
            direccionDisparo.set(objetivoCercano.getCentro()).sub(posicionCentro);
            if (direccionDisparo.isZero()) {
                direccionDisparo.set(direccionMovimiento);
            } else {
                direccionDisparo.nor();
            }
            anguloVisual = direccionDisparo.angleDeg() - 270f;
        } else {
            direccionDisparo.set(direccionMovimiento).nor();
        }

        float distanciaBoca = (tamanioVisual * 0.5f) + 8f;
        float spawnX = posicionCentro.x + direccionDisparo.x * distanciaBoca - (TAMANIO_DISPARO_CLON * 0.5f);
        float spawnY = posicionCentro.y + direccionDisparo.y * distanciaBoca - (TAMANIO_DISPARO_CLON * 0.5f);

        gestorProyectiles.disparar(
            spawnX,
            spawnY,
            direccionDisparo,
            false,
            VELOCIDAD_DISPARO_CLON,
            TAMANIO_DISPARO_CLON,
            DANIO_DISPARO_CLON,
            false,
            ALCANCE_DISPARO_CLON,
            false,
            true
        );

        GestorSonido.reproducir(GestorProyectiles.SONIDO_DISPARO_SERAPH, 0.35f, 1.25f);
    }

    private Enemigo buscarEnemigoMasCercano(
            Array<Enemigo> enemigos,
            Escenario escenario) {

        if (enemigos == null || enemigos.size == 0) {
            return null;
        }

        Enemigo mejor = null;
        float mejorDist2 = RANGO_DETECCION_CLON * RANGO_DETECCION_CLON;

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (enemigo == null || !enemigo.estaActiva()) {
                continue;
            }

            Vector2 centroEnemigo = enemigo.getCentro();
            float dist2 = posicionCentro.dst2(centroEnemigo);

            if (dist2 < mejorDist2) {
                if (escenario == null || escenario.hayLineaDeVision(posicionCentro, centroEnemigo)) {
                    mejorDist2 = dist2;
                    mejor = enemigo;
                }
            }
        }

        return mejor;
    }

    private void detonar(
            GestorProyectiles gestorProyectiles,
            Array<Enemigo> enemigos) {

        apuntando = false;
        activo = false;
        esperandoSoltarTrasLanzamiento = false;

        GestorSonido.reproducirExplosion(1.0f);

        // 1. Onda expansiva inmediata con dano en area y empuje radial
        if (enemigos != null) {
            float radioCuadrado = RADIO_ONDA_CHOQUE * RADIO_ONDA_CHOQUE;

            for (int i = 0; i < enemigos.size; i++) {
                Enemigo enemigo = enemigos.get(i);
                if (enemigo == null || !enemigo.estaActiva()) {
                    continue;
                }

                Vector2 centroEnemigo = enemigo.getCentro();
                if (posicionCentro.dst2(centroEnemigo) <= radioCuadrado) {
                    direccionEmpuje.set(centroEnemigo).sub(posicionCentro);
                    if (direccionEmpuje.isZero()) {
                        direccionEmpuje.set(1f, 0f);
                    }
                    enemigo.recibirDanio(DANIO_ONDA_CHOQUE, direccionEmpuje);
                }
            }
        }

        if (gestorProyectiles == null) {
            return;
        }

        // 2. Nova de 16 proyectiles perforantes de alto dano
        float pasoAnguloNova = 360f / PROYECTILES_NOVA;
        float spawnNovaX = posicionCentro.x - (TAMANIO_PROYECTIL * 0.5f);
        float spawnNovaY = posicionCentro.y - (TAMANIO_PROYECTIL * 0.5f);

        for (int i = 0; i < PROYECTILES_NOVA; i++) {
            float rad = i * pasoAnguloNova * MathUtils.degreesToRadians;
            direccionDisparo.set(MathUtils.cos(rad), MathUtils.sin(rad));

            gestorProyectiles.disparar(
                spawnNovaX,
                spawnNovaY,
                direccionDisparo,
                false,
                VELOCIDAD_PROYECTIL,
                TAMANIO_PROYECTIL,
                DANIO_PROYECTIL,
                false,
                ALCANCE_PROYECTIL,
                true,
                true
            );
        }

        // 3. 4 ojivas explosivas en diagonal para rematar grupos
        float pasoAnguloOjiva = 360f / OJIVAS_EXPLOSIVAS;
        float spawnOjivaX = posicionCentro.x - (TAMANIO_OJIVA * 0.5f);
        float spawnOjivaY = posicionCentro.y - (TAMANIO_OJIVA * 0.5f);

        for (int i = 0; i < OJIVAS_EXPLOSIVAS; i++) {
            float rad = (45f + i * pasoAnguloOjiva) * MathUtils.degreesToRadians;
            direccionDisparo.set(MathUtils.cos(rad), MathUtils.sin(rad));

            gestorProyectiles.dispararExplosivo(
                spawnOjivaX,
                spawnOjivaY,
                direccionDisparo,
                false,
                VELOCIDAD_OJIVA,
                TAMANIO_OJIVA,
                DANIO_DIRECTO_OJIVA,
                false,
                ALCANCE_OJIVA,
                true,
                DANIO_EXPLOSION_OJIVA,
                RADIO_EXPLOSION_OJIVA,
                true
            );
        }
    }

    public void dibujar(SpriteBatch batch, Nave nave) {
        if (!activo || batch == null || nave == null) {
            return;
        }

        Texture textura = nave.getTexturaActual();
        if (textura == null) {
            return;
        }

        float alpha = 0.68f;
        if (tiempoRestante < 1f) {
            alpha = ((int) (tiempoRestante * 12f) % 2 == 0) ? 0.9f : 0.25f;
        }

        float jitterX = MathUtils.sin(tiempoRestante * 42f) * 1.1f;

        float drawX = posicionCentro.x - (tamanioVisual * 0.5f) + jitterX;
        float drawY = posicionCentro.y - (tamanioVisual * 0.5f);

        batch.setColor(0.25f, 0.88f, 1f, alpha);
        batch.draw(
            textura,
            drawX,
            drawY,
            tamanioVisual * 0.5f,
            tamanioVisual * 0.5f,
            tamanioVisual,
            tamanioVisual,
            1f,
            1f,
            anguloVisual,
            0,
            0,
            textura.getWidth(),
            textura.getHeight(),
            false,
            false
        );
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void dibujar(ShapeRenderer renderer, Nave nave) {
        if (renderer == null || nave == null) {
            return;
        }

        // Vista previa de trayectoria mientras el jugador mantiene pulsado Shift
        if (apuntando) {
            Vector2 origen = nave.getCentro();
            float finX = origen.x + direccionApuntado.x * LONGITUD_MIRA_APUNTADO;
            float finY = origen.y + direccionApuntado.y * LONGITUD_MIRA_APUNTADO;

            renderer.setColor(0.25f, 0.92f, 1f, 0.85f);
            renderer.line(origen.x, origen.y, finX, finY);
            renderer.circle(finX, finY, 16f, 20);
            return;
        }

        if (!activo) {
            return;
        }

        float alpha = 0.72f;
        if (tiempoRestante < 1f) {
            alpha = ((int) (tiempoRestante * 12f) % 2 == 0) ? 0.95f : 0.25f;
        }

        float radioBase = tamanioVisual * 0.5f;
        float progresoTiempo = Math.max(0f, tiempoRestante / DURACION);

        renderer.setColor(0.25f, 0.88f, 1f, alpha);
        renderer.circle(posicionCentro.x, posicionCentro.y, radioBase * progresoTiempo, 20);

        float pulso = (DURACION - tiempoRestante) % 0.8f / 0.8f;
        renderer.setColor(0.25f, 0.88f, 1f, (1f - pulso) * 0.45f);
        renderer.circle(posicionCentro.x, posicionCentro.y, RADIO_ONDA_CHOQUE * pulso, 32);
    }

    // ------------------------------------------------ Colisiones e IA

    public void recibirDanio(float danio) {
        if (activo && danio > 0f) {
            vidaActual -= danio;
        }
    }

    public boolean estaApuntando() {
        return apuntando;
    }

    public boolean estaActivo() {
        return activo;
    }

    public Vector2 getPosicionCentro() {
        return posicionCentro;
    }

    public float getX() {
        return posicionCentro.x - (tamanioHitbox * 0.5f);
    }

    public float getY() {
        return posicionCentro.y - (tamanioHitbox * 0.5f);
    }

    public float getAncho() {
        return tamanioHitbox;
    }

    public float getAlto() {
        return tamanioHitbox;
    }

    // ------------------------------------------------ Indicadores UI

    public float getPorcentajeRecarga() {
        return 1f - (cooldownRestante / COOLDOWN);
    }

    public float getTiempoRecarga() {
        return cooldownRestante;
    }

    public float getProgresoActiva() {
        return activo ? Math.max(0f, tiempoRestante / DURACION) : 0f;
    }
}