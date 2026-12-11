package com.secretprotocol.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/** Chispas que salen disparadas cuando un enemigo recibe un impacto. */
public class EfectoImpacto {

    private static final float DURACION = 0.22f;
    private static final float LARGO_ESTELA = 10f;

    private final float x;
    private final float y;
    private final int cantidad;
    private final float[] angulos;
    private final float[] alcances;

    private float tiempo;

    /**
     * @param posicion centro desde donde salen las chispas
     * @param grande   true si el golpe mató al enemigo (más chispas y más lejos)
     */
    public EfectoImpacto(Vector2 posicion, boolean grande) {
        this.x = posicion.x;
        this.y = posicion.y;

        this.cantidad = grande ? 12 : 6;
        float alcanceBase = grande ? 60f : 34f;

        angulos = new float[cantidad];
        alcances = new float[cantidad];

        for (int i = 0; i < cantidad; i++) {
            angulos[i] = MathUtils.random(360f);
            alcances[i] = alcanceBase * MathUtils.random(0.6f, 1f);
        }
    }

    public void actualizar(float delta) {
        tiempo += delta;
    }

    public boolean estaActivo() {
        return tiempo < DURACION;
    }

    /** Se dibuja con ShapeType.Line y blending activado (igual que las explosiones). */
    public void dibujar(ShapeRenderer shapeRenderer) {
        float progreso = MathUtils.clamp(tiempo / DURACION, 0f, 1f);
        float opacidad = 1f - progreso;

        // Salen rápido y frenan al final
        float avance = 1f - (1f - progreso) * (1f - progreso);

        shapeRenderer.setColor(1f, 0.9f, 0.4f, opacidad);

        for (int i = 0; i < cantidad; i++) {
            float cabeza = alcances[i] * avance;
            float cola = Math.max(0f, cabeza - LARGO_ESTELA);

            float cos = MathUtils.cosDeg(angulos[i]);
            float sen = MathUtils.sinDeg(angulos[i]);

            shapeRenderer.line(
                x + cos * cola, y + sen * cola,
                x + cos * cabeza, y + sen * cabeza
            );
        }
    }
}
