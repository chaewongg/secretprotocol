package com.secretprotocol.naves.aegis09;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Gestiona exclusivamente la representación visual del impacto
 * de la habilidad Q de Aegis-09.
 *
 * No aplica daño, no modifica enemigos y no controla la nave.
 */
public class AegisQVisual {

    private static final float DURACION_ONDA_IMPACTO = 0.65f;
    private static final float RADIO_ONDA_IMPACTO = 320f;

    private static final int CANTIDAD_PARTICULAS_IMPACTO = 32;
    private static final float DURACION_PARTICULAS = 0.75f;
    private static final float DURACION_DESTELLO_IMPACTO = 0.16f;

    private float tiempoOndaImpacto = 0f;
    private float tiempoDestelloImpacto = 0f;

    private final Vector2 centroOndaImpacto = new Vector2();

    private final Array<ParticulaImpacto> particulasImpacto =
        new Array<>(false, CANTIDAD_PARTICULAS_IMPACTO);

    private static class ParticulaImpacto {

        final Vector2 posicion = new Vector2();
        final Vector2 velocidad = new Vector2();

        float edad;
        float duracion;
        float longitud;

        ParticulaImpacto(
            float x,
            float y,
            float velocidadX,
            float velocidadY,
            float duracion,
            float longitud
        ) {
            posicion.set(x, y);
            velocidad.set(velocidadX, velocidadY);

            this.duracion = duracion;
            this.longitud = longitud;
        }
    }

    public void limpiarImpacto() {
        tiempoOndaImpacto = 0f;
        tiempoDestelloImpacto = 0f;
        particulasImpacto.clear();
        centroOndaImpacto.setZero();
    }

    public void iniciarImpacto(Vector2 centro) {
        centroOndaImpacto.set(centro);

        tiempoOndaImpacto = DURACION_ONDA_IMPACTO;
        tiempoDestelloImpacto = DURACION_DESTELLO_IMPACTO;

        crearParticulasImpacto();
    }

    public Vector2 getCentroImpacto() {
        return centroOndaImpacto;
    }

    public void actualizar(float delta) {

        if (tiempoOndaImpacto > 0f) {
            tiempoOndaImpacto = Math.max(
                0f,
                tiempoOndaImpacto - delta
            );
        }

        if (tiempoDestelloImpacto > 0f) {
            tiempoDestelloImpacto = Math.max(
                0f,
                tiempoDestelloImpacto - delta
            );
        }

        actualizarParticulasImpacto(delta);
    }

    private void crearParticulasImpacto() {

        particulasImpacto.clear();

        for (int i = 0; i < CANTIDAD_PARTICULAS_IMPACTO; i++) {

            float angulo =
                (float) (Math.PI * 2.0 * i / CANTIDAD_PARTICULAS_IMPACTO);

            float variacion =
                0.78f + (i % 5) * 0.11f;

            float velocidadParticula =
                (230f + (i % 7) * 65f) * variacion;

            float vx =
                (float) Math.cos(angulo) * velocidadParticula;

            float vy =
                (float) Math.sin(angulo) * velocidadParticula;

            float duracion =
                DURACION_PARTICULAS * (0.72f + (i % 4) * 0.09f);

            float longitud =
                9f + (i % 6) * 3f;

            particulasImpacto.add(
                new ParticulaImpacto(
                    centroOndaImpacto.x,
                    centroOndaImpacto.y,
                    vx,
                    vy,
                    duracion,
                    longitud
                )
            );
        }
    }

    private void actualizarParticulasImpacto(float delta) {

        for (int i = particulasImpacto.size - 1; i >= 0; i--) {

            ParticulaImpacto particula = particulasImpacto.get(i);

            particula.edad += delta;

            if (particula.edad >= particula.duracion) {
                particulasImpacto.removeIndex(i);
                continue;
            }

            particula.posicion.mulAdd(
                particula.velocidad,
                delta
            );

            particula.velocidad.scl(
                Math.max(0f, 1f - delta * 2.4f)
            );
        }
    }

    public void dibujar(ShapeRenderer renderer) {

        float progreso = 0f;

        if (tiempoOndaImpacto > 0f) {

            progreso =
                1f - tiempoOndaImpacto / DURACION_ONDA_IMPACTO;

            progreso = Math.max(0f, Math.min(1f, progreso));

            float suavizado =
                1f - (1f - progreso) * (1f - progreso);

            float alpha = 1f - progreso;

            float radioInterior = 35f + 190f * suavizado;

            renderer.setColor(
                0.75f,
                0.97f,
                1f,
                0.95f * alpha
            );

            renderer.circle(
                centroOndaImpacto.x,
                centroOndaImpacto.y,
                radioInterior,
                96
            );

            float progresoExterior = Math.max(
                0f,
                Math.min(1f, progreso * 0.82f)
            );

            float radioExterior =
                RADIO_ONDA_IMPACTO * progresoExterior;

            renderer.setColor(
                0.12f,
                0.72f,
                1f,
                0.75f * alpha
            );

            renderer.circle(
                centroOndaImpacto.x,
                centroOndaImpacto.y,
                radioExterior,
                112
            );

            float progresoTercero = Math.max(
                0f,
                Math.min(1f, (progreso - 0.12f) / 0.88f)
            );

            if (progresoTercero > 0f) {

                float radioTercero =
                    RADIO_ONDA_IMPACTO * progresoTercero;

                renderer.setColor(
                    0.48f,
                    0.90f,
                    1f,
                    0.45f * (1f - progresoTercero)
                );

                renderer.circle(
                    centroOndaImpacto.x,
                    centroOndaImpacto.y,
                    radioTercero,
                    112
                );
            }

            float radioNucleo = 55f * (1f - progreso);

            renderer.setColor(
                0.85f,
                0.97f,
                1f,
                0.9f * alpha
            );

            renderer.circle(
                centroOndaImpacto.x,
                centroOndaImpacto.y,
                radioNucleo,
                48
            );

            dibujarGrietasImpacto(renderer, progreso, alpha);
        }

        if (tiempoDestelloImpacto > 0f) {

            float progresoDestello =
                1f - tiempoDestelloImpacto / DURACION_DESTELLO_IMPACTO;

            float alphaDestello = 1f - progresoDestello;

            float radioDestello =
                100f + progresoDestello * 100f;

            renderer.setColor(
                0.82f,
                0.97f,
                1f,
                0.95f * alphaDestello
            );

            renderer.circle(
                centroOndaImpacto.x,
                centroOndaImpacto.y,
                radioDestello,
                64
            );

            renderer.setColor(
                1f,
                1f,
                1f,
                alphaDestello
            );

            renderer.circle(
                centroOndaImpacto.x,
                centroOndaImpacto.y,
                35f * (1f - progresoDestello),
                48
            );
        }

        dibujarParticulasImpacto(renderer);

        renderer.setColor(1f, 1f, 1f, 1f);
    }

    private void dibujarGrietasImpacto(
        ShapeRenderer renderer,
        float progreso,
        float alpha
    ) {

        if (progreso > 0.88f) {
            return;
        }

        float desaparicion =
            1f - progreso / 0.88f;

        float longitudBase =
            65f + 145f * Math.min(1f, progreso * 2.5f);

        for (int i = 0; i < 10; i++) {

            float angulo =
                (float) (Math.PI * 2f * i / 10f);

            float variacion =
                0.78f + (i % 4) * 0.12f;

            float longitud =
                longitudBase * variacion;

            float inicioX =
                centroOndaImpacto.x
                + (float) Math.cos(angulo) * 24f;

            float inicioY =
                centroOndaImpacto.y
                + (float) Math.sin(angulo) * 24f;

            float finalX =
                centroOndaImpacto.x
                + (float) Math.cos(angulo) * longitud;

            float finalY =
                centroOndaImpacto.y
                + (float) Math.sin(angulo) * longitud;

            renderer.setColor(
                0.25f,
                0.83f,
                1f,
                0.85f * alpha * desaparicion
            );

            renderer.line(
                inicioX,
                inicioY,
                finalX,
                finalY
            );

            float mitadX = (inicioX + finalX) / 2f;
            float mitadY = (inicioY + finalY) / 2f;

            float direccionRama =
                (i % 2 == 0) ? 0.55f : -0.55f;

            float anguloRama =
                angulo + direccionRama;

            float longitudRama = longitud * 0.22f;

            float ramaX =
                mitadX
                + (float) Math.cos(anguloRama) * longitudRama;

            float ramaY =
                mitadY
                + (float) Math.sin(anguloRama) * longitudRama;

            renderer.setColor(
                0.58f,
                0.94f,
                1f,
                0.65f * alpha * desaparicion
            );

            renderer.line(
                mitadX,
                mitadY,
                ramaX,
                ramaY
            );
        }
    }

    private void dibujarParticulasImpacto(ShapeRenderer renderer) {

        for (int i = 0; i < particulasImpacto.size; i++) {

            ParticulaImpacto particula =
                particulasImpacto.get(i);

            float progreso =
                particula.edad / particula.duracion;

            float alpha = 1f - progreso;

            float direccionX =
                particula.velocidad.x;

            float direccionY =
                particula.velocidad.y;

            if (direccionX == 0f && direccionY == 0f) {
                continue;
            }

            float longitud =
                particula.longitud * alpha;

            float magnitud =
                (float) Math.sqrt(
                    direccionX * direccionX
                    + direccionY * direccionY
                );

            float normalX = direccionX / magnitud;
            float normalY = direccionY / magnitud;

            float finalX =
                particula.posicion.x - normalX * longitud;

            float finalY =
                particula.posicion.y - normalY * longitud;

            renderer.setColor(
                0.35f,
                0.88f,
                1f,
                alpha
            );

            renderer.line(
                particula.posicion.x,
                particula.posicion.y,
                finalX,
                finalY
            );

            renderer.setColor(
                0.85f,
                0.98f,
                1f,
                alpha
            );

            renderer.circle(
                particula.posicion.x,
                particula.posicion.y,
                2f + 2f * alpha,
                8
            );
        }
    }
}