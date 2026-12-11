package com.secretprotocol.naves.seraphm12;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import com.secretprotocol.game.Enemigo;
import com.secretprotocol.game.EnemigoNucleo;
import com.secretprotocol.game.GestorProyectiles;
import com.secretprotocol.utilities.GestorSonido;

public class HabilidadEMultidisparoSeraph {

    private static final float DURACION_ACTIVA = 4.0f;
    private static final float COOLDOWN_TOTAL = 10.0f;
    private static final int MAX_OBJETIVOS_SIMULTANEOS = 6;

    private static final float INTERVALO_RAFAGA = 0.50f;
    private static final float RANGO_DETECCION = 400f;

    private static final float DANIO_PROYECTIL = 125f;
    private static final float VELOCIDAD_PROYECTIL = 1200f;
    private static final float TAMANIO_PROYECTIL = 14f;
    private static final float ALCANCE_MAXIMO = 1000f;
    private static final float VELOCIDAD_GIRO_HOMING = 14f;

    private boolean activa = false;
    private float tiempoActiva = 0f;
    private float tiempoCooldown = 0f;
    private float temporizadorRafaga = 0f;

    private final Array<Enemigo> objetivosFijados = new Array<>(false, MAX_OBJETIVOS_SIMULTANEOS);
    private final Array<Enemigo> candidatosTemp = new Array<>(false, 64);
    private final Array<Float> distanciasTemp = new Array<>(false, 64);
    private final Vector2 direccionSalidaTemp = new Vector2();

    public boolean activar(
        Seraphm12 nave,
        GestorProyectiles gestorProyectiles,
        Array<Enemigo> enemigos
    ) {
        if (activa || tiempoCooldown > 0f) {
            return false;
        }

        activa = true;
        tiempoActiva = DURACION_ACTIVA;
        temporizadorRafaga = 0f;

        dispararRafaga(nave, gestorProyectiles, enemigos);
        return true;
    }

    public void actualizar(
        float delta,
        Seraphm12 nave,
        GestorProyectiles gestorProyectiles,
        Array<Enemigo> enemigos
    ) {
        if (tiempoCooldown > 0f) {
            tiempoCooldown = Math.max(0f, tiempoCooldown - delta);
        }

        if (!activa) {
            objetivosFijados.clear();
            return;
        }

        tiempoActiva -= delta;
        if (tiempoActiva <= 0f) {
            activa = false;
            tiempoActiva = 0f;
            tiempoCooldown = COOLDOWN_TOTAL;
            objetivosFijados.clear();
            return;
        }

        temporizadorRafaga += delta;
        if (temporizadorRafaga >= INTERVALO_RAFAGA) {
            temporizadorRafaga -= INTERVALO_RAFAGA;
            dispararRafaga(nave, gestorProyectiles, enemigos);
        }
    }

    private void dispararRafaga(
        Seraphm12 nave,
        GestorProyectiles gestorProyectiles,
        Array<Enemigo> enemigos
    ) {
        seleccionarObjetivosCercanos(nave.getCentro(), enemigos);

        if (objetivosFijados.size == 0) {
            return;
        }

        Vector2 centroNave = nave.getCentro();
        float anguloBase = nave.getDireccion().angleDeg();
        int total = objetivosFijados.size;
        float pasoAbanico = 16f;
        float inicioAbanico = -pasoAbanico * (total - 1) * 0.5f;

        for (int i = 0; i < total; i++) {
            Enemigo objetivo = objetivosFijados.get(i);

            float anguloSalida = anguloBase + inicioAbanico + i * pasoAbanico;
            direccionSalidaTemp.set(
                MathUtils.cosDeg(anguloSalida),
                MathUtils.sinDeg(anguloSalida)
            );

            float origenX = centroNave.x + direccionSalidaTemp.x * 24f - TAMANIO_PROYECTIL / 2f;
            float origenY = centroNave.y + direccionSalidaTemp.y * 24f - TAMANIO_PROYECTIL / 2f;

            gestorProyectiles.dispararDirigido(
                origenX,
                origenY,
                direccionSalidaTemp,
                VELOCIDAD_PROYECTIL,
                TAMANIO_PROYECTIL,
                DANIO_PROYECTIL,
                ALCANCE_MAXIMO,
                true,
                objetivo,
                VELOCIDAD_GIRO_HOMING
            );
        }

        GestorSonido.reproducir(GestorProyectiles.SONIDO_DISPARO_SERAPH, 0.55f, 1.25f);
    }

    private void seleccionarObjetivosCercanos(
        Vector2 origen,
        Array<Enemigo> enemigos
    ) {
        objetivosFijados.clear();
        candidatosTemp.clear();
        distanciasTemp.clear();

        if (enemigos == null || enemigos.size == 0) {
            return;
        }

        float rangoCuadrado = RANGO_DETECCION * RANGO_DETECCION;

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (enemigo == null || !enemigo.estaActiva() || !enemigo.getSalud().estaVivo()) {
                continue;
            }
            if (enemigo instanceof EnemigoNucleo && ((EnemigoNucleo) enemigo).estaMuriendo()) {
                continue;
            }

            float dist2 = origen.dst2(enemigo.getCentro());
            if (dist2 <= rangoCuadrado) {
                candidatosTemp.add(enemigo);
                distanciasTemp.add(dist2);
            }
        }

        int cantidadSeleccionar = Math.min(MAX_OBJETIVOS_SIMULTANEOS, candidatosTemp.size);

        for (int k = 0; k < cantidadSeleccionar; k++) {
            int mejorIndice = -1;
            float mejorDist = Float.MAX_VALUE;

            for (int j = 0; j < candidatosTemp.size; j++) {
                float d = distanciasTemp.get(j);
                if (d < mejorDist) {
                    mejorDist = d;
                    mejorIndice = j;
                }
            }

            if (mejorIndice >= 0) {
                objetivosFijados.add(candidatosTemp.get(mejorIndice));
                candidatosTemp.removeIndex(mejorIndice);
                distanciasTemp.removeIndex(mejorIndice);
            }
        }
    }

    public void dibujar(ShapeRenderer renderer, Seraphm12 nave) {
        if (!activa) {
            return;
        }

        Vector2 centro = nave.getCentro();
        renderer.setColor(0.25f, 0.95f, 1f, 0.55f);
        renderer.circle(centro.x, centro.y, 42f, 36);

        for (int i = 0; i < objetivosFijados.size; i++) {
            Enemigo objetivo = objetivosFijados.get(i);
            if (objetivo != null && objetivo.estaActiva()) {
                Vector2 cObj = objetivo.getCentro();
                float radioMarca = Math.max(objetivo.getAncho(), objetivo.getAlto()) * 0.55f + 6f;
                renderer.circle(cObj.x, cObj.y, radioMarca, 24);
            }
        }
    }

    public boolean estaActiva() {
        return activa;
    }

    public float getProgresoActiva() {
        return activa ? MathUtils.clamp(tiempoActiva / DURACION_ACTIVA, 0f, 1f) : 0f;
    }

    public float getTiempoRecarga() {
        return tiempoCooldown;
    }

    public float getPorcentajeRecarga() {
        if (activa) {
            return 0f;
        }
        if (tiempoCooldown <= 0f) {
            return 1f;
        }
        return 1f - MathUtils.clamp(tiempoCooldown / COOLDOWN_TOTAL, 0f, 1f);
    }
}