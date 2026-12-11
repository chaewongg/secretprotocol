package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;

public class GestorProyectiles {

    public static final String SONIDO_DISPARO_KAIRAX = "disparo_kairax";
    public static final String SONIDO_DISPARO_SERAPH = "disparo_seraphm12";
    public static final String SONIDO_DISPARO_ENEMIGO = "disparo_enemigo";

    private final Pool<Proyectil> poolProyectiles;
    private final Array<Proyectil> proyectilesActivos;
    private final Array<Proyectil> proyectilesConSpritesAliados;

    private final Rectangle rectA;
    private final Rectangle rectB;
    private final Vector2 dirTempRed = new Vector2();

    private final Texture texturaProyectilNaranja;
    private final Texture texturaProyectilVino;

    private final Texture texturaBasico;
    private final Texture texturaBasico2;
    private final Texture texturaBasico3;

    private final Texture texturaExplosivo;

    public GestorProyectiles() {
        this.poolProyectiles = new Pool<Proyectil>(100, 1000) {
            @Override
            protected Proyectil newObject() {
                return new Proyectil();
            }
        };

        this.proyectilesActivos = new Array<>(false, 256);
        this.proyectilesConSpritesAliados = new Array<>(false, 128);

        this.rectA = new Rectangle();
        this.rectB = new Rectangle();

        this.texturaProyectilNaranja = new Texture(
            Gdx.files.internal("textures/Proyectiles/Proyectil_Naranja.png")
        );

        this.texturaProyectilVino = new Texture(
            Gdx.files.internal("textures/Proyectiles/Proyectil_Vino.png")
        );

        this.texturaBasico = new Texture(
            Gdx.files.internal("textures/Proyectiles/Basico.png")
        );

        this.texturaBasico2 = new Texture(
            Gdx.files.internal("textures/Proyectiles/Basico2.png")
        );

        this.texturaBasico3 = new Texture(
            Gdx.files.internal("textures/Proyectiles/Basico3.png")
        );

        this.texturaExplosivo = new Texture(
            Gdx.files.internal("textures/Proyectiles/Explosivo.png")
        );
    }

    public void disparar(
        float x, float y, Vector2 dir, boolean esEnemigo,
        float velocidad, float tamanio, float danio,
        boolean destructiblePorJugador
    ) {
        disparar(
            x, y, dir, esEnemigo,
            velocidad, tamanio, danio,
            destructiblePorJugador,
            Float.MAX_VALUE,
            false,
            false
        );
    }

    public void disparar(
        float x, float y, Vector2 dir, boolean esEnemigo,
        float velocidad, float tamanio, float danio,
        boolean destructiblePorJugador,
        float alcanceMaximo,
        boolean atraviesaProyectiles
    ) {
        disparar(
            x, y, dir, esEnemigo,
            velocidad, tamanio, danio,
            destructiblePorJugador,
            alcanceMaximo,
            atraviesaProyectiles,
            false
        );
    }

    public void disparar(
        float x, float y, Vector2 dir, boolean esEnemigo,
        float velocidad, float tamanio, float danio,
        boolean destructiblePorJugador,
        float alcanceMaximo,
        boolean atraviesaProyectiles,
        boolean usarSpritesAliados
    ) {
        Proyectil p = poolProyectiles.obtain();

        p.init(
            x, y, dir, esEnemigo,
            velocidad, tamanio, danio,
            destructiblePorJugador, alcanceMaximo,
            atraviesaProyectiles
        );

        proyectilesActivos.add(p);

        if (!esEnemigo && usarSpritesAliados) {
            p.configurarSpriteAliado();
            proyectilesConSpritesAliados.add(p);
        }
    }

    public void dispararExplosivo(
        float x, float y, Vector2 dir, boolean esEnemigo,
        float velocidad, float tamanio, float danio,
        boolean destructiblePorJugador,
        float alcanceMaximo,
        boolean atraviesaProyectiles,
        float danioExplosion,
        float radioExplosion
    ) {
        dispararExplosivo(
            x, y, dir, esEnemigo,
            velocidad, tamanio, danio,
            destructiblePorJugador,
            alcanceMaximo,
            atraviesaProyectiles,
            danioExplosion,
            radioExplosion,
            false
        );
    }

    public void dispararExplosivo(
        float x, float y, Vector2 dir, boolean esEnemigo,
        float velocidad, float tamanio, float danio,
        boolean destructiblePorJugador,
        float alcanceMaximo,
        boolean atraviesaProyectiles,
        float danioExplosion,
        float radioExplosion,
        boolean usarSpritesAliados
    ) {
        Proyectil p = poolProyectiles.obtain();

        p.init(
            x, y, dir, esEnemigo,
            velocidad, tamanio, danio,
            destructiblePorJugador, alcanceMaximo,
            atraviesaProyectiles
        );

        p.configurarExplosion(danioExplosion, radioExplosion);

        proyectilesActivos.add(p);

        if (!esEnemigo && usarSpritesAliados) {
            p.configurarSpriteAliado();
            proyectilesConSpritesAliados.add(p);
        }
    }

    public void disparar(
        float x, float y, Vector2 dir, boolean esEnemigo
    ) {
        Proyectil p = poolProyectiles.obtain();

        p.init(x, y, dir, esEnemigo);
        proyectilesActivos.add(p);
    }

    public void resolverColisionesProyectiles() {
        int total = proyectilesActivos.size;
        if (total < 2) return;

        for (int i = 0; i < total; i++) {

            Proyectil aliada = proyectilesActivos.get(i);

            if (aliada == null
                    || aliada.isDestruido()
                    || aliada.isEsEnemigo()
                    || aliada.isAtraviesaProyectiles()
                    || aliada.isDetonacionPendiente()) {
                continue;
            }

            Vector2 posA = aliada.getPosicion();
            float tamA = aliada.getTamanio();

            rectA.set(posA.x, posA.y, tamA, tamA);

            for (int j = 0; j < total; j++) {

                Proyectil enemiga = proyectilesActivos.get(j);

                if (enemiga == null
                        || enemiga.isDestruido()
                        || enemiga.isDetonacionPendiente()
                        || !enemiga.isEsEnemigo()
                        || enemiga.isAtraviesaProyectiles()) {
                    continue;
                }

                Vector2 posB = enemiga.getPosicion();
                float tamB = enemiga.getTamanio();

                rectB.set(posB.x, posB.y, tamB, tamB);

                if (rectA.overlaps(rectB)) {
                    aliada.registrarImpactoVisual();
                    enemiga.destruir();
                    break;
                }
            }
        }
    }

    public void actualizar(
        float delta,
        Escenario escenario,
        float factorTiempoEnemigos
    ) {
        for (int i = proyectilesActivos.size - 1; i >= 0; i--) {

            Proyectil p = proyectilesActivos.get(i);

            float deltaProyectil = p.isEsEnemigo()
                ? delta * factorTiempoEnemigos
                : delta;

            p.actualizar(deltaProyectil, escenario);

            if (p.isListoParaLiberar()) {
                proyectilesActivos.removeIndex(i);
                if (!p.isEsEnemigo() && p.isUsarSpriteAliado()) {
                    proyectilesConSpritesAliados.removeValue(p, true);
                }
                poolProyectiles.free(p);
            }
        }
    }

    public void actualizar(float delta, Escenario escenario) {
        actualizar(delta, escenario, 1f);
    }

    public void dibujarSprites(SpriteBatch batch) {
        dibujarSprites(batch, null);
    }

    public void dibujarSprites(SpriteBatch batch, Rectangle vistaCamara) {
        float minX = vistaCamara != null ? vistaCamara.x : Float.NEGATIVE_INFINITY;
        float maxX = vistaCamara != null ? (vistaCamara.x + vistaCamara.width) : Float.POSITIVE_INFINITY;
        float minY = vistaCamara != null ? vistaCamara.y : Float.NEGATIVE_INFINITY;
        float maxY = vistaCamara != null ? (vistaCamara.y + vistaCamara.height) : Float.POSITIVE_INFINITY;

        for (int i = 0; i < proyectilesActivos.size; i++) {

            Proyectil p = proyectilesActivos.get(i);
            if (p == null) {
                continue;
            }

            // Frustum culling: omitir proyectiles fuera de la pantalla
            float px = p.getPosicion().x;
            float py = p.getPosicion().y;
            float margen = p.getTamanio() + 60f;
            if (px + margen < minX || px - margen > maxX || py + margen < minY || py - margen > maxY) {
                continue;
            }

            if (p.isEsEnemigo()) {

                if (p.isDestruido() || p.isDetonacionPendiente()) {
                    continue;
                }

                Texture textura = p.isDestructiblePorJugador()
                    ? texturaProyectilNaranja
                    : texturaProyectilVino;

                p.dibujarSprite(batch, textura);

            } else if (p.isExplosivo()) {

                p.dibujarSpriteExplosivo(batch, texturaExplosivo);

            } else if (p.isUsarSpriteAliado()) {

                if (p.isDestruido() && !p.isImpactoVisualActivo()) {
                    continue;
                }

                if (p.isDetonacionPendiente()
                        && !p.isImpactoVisualActivo()) {
                    continue;
                }

                p.dibujarSpriteAliado(
                    batch,
                    texturaBasico,
                    texturaBasico2,
                    texturaBasico3
                );
            }
        }
    }

    /** Reemplaza exclusivamente los proyectiles enemigos por el snapshot del host. */
    public void reemplazarProyectilesEnemigos(String snapshot, java.util.Set<String> ignorados) {
        for (int i = proyectilesActivos.size - 1; i >= 0; i--) {
            Proyectil p = proyectilesActivos.get(i);
            if (p != null && p.isEsEnemigo()) {
                proyectilesActivos.removeIndex(i);
                poolProyectiles.free(p);
            }
        }
        if (snapshot == null || snapshot.isEmpty()) return;
        String[] entradas = snapshot.split(";");
        for (String entrada : entradas) {
            String[] v = entrada.split(",");
            if (v.length != 14) continue;
            try {
                String idRed = v[0];
                if (ignorados != null && ignorados.contains(idRed)) continue;
                float x = Float.parseFloat(v[1]);
                float y = Float.parseFloat(v[2]);
                dirTempRed.set(Float.parseFloat(v[3]), Float.parseFloat(v[4]));
                float velocidad = Float.parseFloat(v[5]);
                float tamanio = Float.parseFloat(v[6]);
                float danio = Float.parseFloat(v[7]);
                boolean explosivo = "1".equals(v[8]);
                float danioExplosion = Float.parseFloat(v[9]);
                float radioExplosion = Float.parseFloat(v[10]);
                boolean destructible = "1".equals(v[11]);
                boolean atraviesa = "1".equals(v[12]);
                boolean detonacionPendiente = "1".equals(v[13]);
                if (explosivo) {
                    dispararExplosivo(x, y, dirTempRed, true, velocidad, tamanio, danio,
                        destructible, Float.POSITIVE_INFINITY, atraviesa,
                        danioExplosion, radioExplosion);
                } else {
                    disparar(x, y, dirTempRed, true, velocidad, tamanio, danio,
                        destructible, Float.POSITIVE_INFINITY, atraviesa, false);
                }
                Proyectil nuevo = proyectilesActivos.peek();
                if (nuevo != null) {
                    nuevo.sincronizarPosicionRed(x, y);
                    nuevo.setIdRed(idRed);
                    if (detonacionPendiente) nuevo.solicitarDetonacion();
                }
            } catch (NumberFormatException ignored) { }
        }
    }

    public Array<Proyectil> getProyectiles() {
        return proyectilesActivos;
    }

    public void dispose() {
        texturaProyectilNaranja.dispose();
        texturaProyectilVino.dispose();

        texturaBasico.dispose();
        texturaBasico2.dispose();
        texturaBasico3.dispose();

        texturaExplosivo.dispose();
    }
    
    public void dispararDirigido(
        float x, float y, Vector2 dir,
        float velocidad, float tamanio, float danio,
        float alcanceMaximo, boolean atraviesaProyectiles,
        Enemigo objetivo, float velocidadGiro
    ) {
        Proyectil p = poolProyectiles.obtain();

        p.init(
            x, y, dir, false,
            velocidad, tamanio, danio,
            false, alcanceMaximo,
            atraviesaProyectiles
        );

        p.configurarSeguimiento(objetivo, velocidadGiro);
        p.configurarSpriteAliado();

        proyectilesActivos.add(p);
        proyectilesConSpritesAliados.add(p);
    }
}