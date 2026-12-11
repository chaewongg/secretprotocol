package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import com.secretprotocol.naves.Nave;

public class EnemigoMegaArtillero extends Enemigo {

    private static final float TAMANIO = 145f;
    private static final float VIDA_MAXIMA = 48576f;
    private static final float DANIO_CONTACTO = 25f;

    private static final String RUTA_MARCO_BARRA =
        "textures/Nucleo/MarcoBarraNucleo.png";
    private static final String RUTA_BARRA =
        "textures/Nucleo/BarraNucleo.png";
    private static final String RUTA_FUENTE =
        "HUD/HealthBar/unispace_bd.ttf";

    private static final float ANCHO_BARRA_UI = 560f;      // antes 720f
    private static final float ALTO_BARRA_UI = 24f;
    private static final float MARGEN_SUPERIOR_UI = 26f; // antes 42f
    private static final float TAMANO_FUENTE_UI = 18f;
    private static final float DURACION_IMPACTO_BARRA = 0.14f;

    private final Texture texturaArriba;
    private final Texture texturaAbajo;
    private final Texture texturaIzquierda;
    private final Texture texturaDerecha;

    private final Texture siluetaArriba;
    private final Texture siluetaAbajo;
    private final Texture siluetaIzquierda;
    private final Texture siluetaDerecha;

    private final Texture marcoBarra;
    private final Texture barra;
    private final BitmapFont fuenteVida;
    private final GlyphLayout layoutTexto = new GlyphLayout();

    private final Vector2 direccionObjetivo = new Vector2(1f, 0f);

    private float tiempoImpactoBarra = 0f;
    private float porcentajeVidaVisible = 1f;
    private float porcentajeRetrasoVisible = 1f;

    private boolean recursosLiberados;

    public EnemigoMegaArtillero(float x, float y) {

        super(
            x,
            y,
            TAMANIO,
            TAMANIO,
            VIDA_MAXIMA,
            DANIO_CONTACTO,
            new MovimientoDistancia(85f, 270f),
            new AtaqueMegaArtillero()
        );

        Pixmap arriba = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_arriba.png"
            )
        );
        texturaArriba = new Texture(arriba);
        siluetaArriba = crearSilueta(arriba);
        arriba.dispose();

        Pixmap abajo = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_abajo.png"
            )
        );
        texturaAbajo = new Texture(abajo);
        siluetaAbajo = crearSilueta(abajo);
        abajo.dispose();

        Pixmap izquierda = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_izquierda.png"
            )
        );
        texturaIzquierda = new Texture(izquierda);
        siluetaIzquierda = crearSilueta(izquierda);
        izquierda.dispose();

        Pixmap derecha = new Pixmap(
            Gdx.files.internal(
                "textures/Artillero/artillero_derecha.png"
            )
        );
        texturaDerecha = new Texture(derecha);
        siluetaDerecha = crearSilueta(derecha);
        derecha.dispose();

        textura = texturaDerecha;
        texturaDestello = siluetaDerecha;

        marcoBarra = new Texture(Gdx.files.internal(RUTA_MARCO_BARRA));
        barra = new Texture(Gdx.files.internal(RUTA_BARRA));

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal(RUTA_FUENTE));

        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = (int) TAMANO_FUENTE_UI;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 0f;
        parameter.shadowOffsetX = 1;
        parameter.shadowOffsetY = 1;
        parameter.shadowColor = new Color(0f, 0f, 0f, 0.9f);

        fuenteVida = generator.generateFont(parameter);
        generator.dispose();
    }

    @Override
    public void actualizar(
            float delta,
            ObjetivoEnemigo objetivo,
            GestorProyectiles gestorProyectiles,
            Escenario escenario) {

        if (tiempoImpactoBarra > 0f) {
            tiempoImpactoBarra = Math.max(0f, tiempoImpactoBarra - delta);
        }

        actualizarAnimacionBarra(delta);

        super.actualizar(
            delta,
            objetivo,
            gestorProyectiles,
            escenario
        );

        if (!activa
                || objetivo == null
                || objetivo.isDestruida()) {
            return;
        }

        direccionObjetivo
            .set(Enemigo.obtenerCentroObjetivo(objetivo))
            .sub(getCentro());

        if (direccionObjetivo.isZero()) {
            direccionObjetivo.set(1f, 0f);
        }
    }

    private void actualizarAnimacionBarra(float delta) {
        float vidaMax = salud.getVidaMaxima();

        float objetivoVida = vidaMax > 0f
            ? MathUtils.clamp(salud.getVidaActual() / vidaMax, 0f, 1f)
            : 0f;

        porcentajeVidaVisible = MathUtils.lerp(
            porcentajeVidaVisible,
            objetivoVida,
            Math.min(1f, delta * 18f)
        );

        if (porcentajeRetrasoVisible > porcentajeVidaVisible) {
            porcentajeRetrasoVisible = MathUtils.lerp(
                porcentajeRetrasoVisible,
                porcentajeVidaVisible,
                Math.min(1f, delta * 5f)
            );
        } else {
            porcentajeRetrasoVisible = porcentajeVidaVisible;
        }
    }

    @Override
    public void recibirDanio(float cantidad) {
        float vidaAntes = salud.getVidaActual();
        super.recibirDanio(cantidad);

        if (salud.getVidaActual() < vidaAntes) {
            tiempoImpactoBarra = DURACION_IMPACTO_BARRA;
        }
    }

    @Override
    public void recibirDanio(float cantidad, Vector2 direccionImpacto) {
        recibirDanio(cantidad);
    }

    @Override
    public void recibirEmpujeAegis(Vector2 direccion) {
    }

    @Override
    public void recibirEmpujeAegisSinRed(Vector2 direccion) {
    }

    @Override
    public void recibirEmpujeDestello(
            Vector2 direccion,
            Vector2 centroJugadorDestino,
            float radioJugador,
            Escenario escenario) {
    }

    public void dibujarBarraVidaUI(
            SpriteBatch batch,
            OrthographicCamera camaraUI,
            float alpha) {

        if (!activa || !salud.estaVivo()
                || batch == null || camaraUI == null || alpha <= 0.005f) {
            return;
        }

        float anchoDisponible = camaraUI.viewportWidth;
        float altoDisponible = camaraUI.viewportHeight;

        float anchoDibujo = Math.min(
            ANCHO_BARRA_UI,
            anchoDisponible - 80f
        );

        if (anchoDibujo <= 0f) {
            return;
        }

        float altoDibujo = ALTO_BARRA_UI;

        float bordeIzquierdo = camaraUI.position.x - anchoDisponible * 0.5f;
        float bordeSuperior = camaraUI.position.y + altoDisponible * 0.5f;

        float x = bordeIzquierdo + (anchoDisponible - anchoDibujo) * 0.5f;
        float y = bordeSuperior - MARGEN_SUPERIOR_UI - altoDibujo;

        float porcentajeActual = MathUtils.clamp(
            porcentajeVidaVisible,
            0f,
            1f
        );

        float porcentajeRetraso = MathUtils.clamp(
            porcentajeRetrasoVisible,
            0f,
            1f
        );

        float escalaPulso = tiempoImpactoBarra > 0f
            ? 1f + 0.035f * (tiempoImpactoBarra / DURACION_IMPACTO_BARRA)
            : 1f;

        float anchoFinal = anchoDibujo * escalaPulso;
        float altoFinal = altoDibujo * escalaPulso;

        float xFinal = x - (anchoFinal - anchoDibujo) * 0.5f;
        float yFinal = y - (altoFinal - altoDibujo) * 0.5f;

        batch.setColor(1f, 1f, 1f, 0.55f * alpha);
        batch.draw(
            barra,
            xFinal,
            yFinal,
            anchoFinal * porcentajeRetraso,
            altoFinal
        );

        if (tiempoImpactoBarra > 0f) {
            batch.setColor(1f, 0.75f, 0.75f, alpha);
        } else {
            batch.setColor(1f, 1f, 1f, alpha);
        }

        batch.draw(
            barra,
            xFinal,
            yFinal,
            anchoFinal * porcentajeActual,
            altoFinal
        );

        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(
            marcoBarra,
            xFinal,
            yFinal,
            anchoFinal,
            altoFinal
        );

        int vidaActual = Math.max(
            0,
            Math.round(salud.getVidaActual())
        );

        int vidaMaxima = Math.max(
            1,
            Math.round(salud.getVidaMaxima())
        );

        String texto = "MEGA ARTILLERO  " + vidaActual + " / " + vidaMaxima;

        fuenteVida.setColor(1f, 1f, 1f, alpha);
        layoutTexto.setText(fuenteVida, texto);

        float textoX = xFinal + (anchoFinal - layoutTexto.width) * 0.5f;
        float textoY = yFinal + (altoFinal + layoutTexto.height) * 0.5f;

        fuenteVida.draw(batch, texto, textoX, textoY);

        fuenteVida.setColor(Color.WHITE);
        batch.setColor(Color.WHITE);
    }

    private int obtenerOrientacion() {
        float x = direccionObjetivo.x;
        float y = direccionObjetivo.y;

        if (Math.abs(x) >= Math.abs(y)) {
            return x >= 0f ? 3 : 2;
        }

        return y >= 0f ? 0 : 1;
    }

    @Override
    protected Texture getTexturaActual() {
        switch (obtenerOrientacion()) {
            case 0:
                return texturaArriba;
            case 1:
                return texturaAbajo;
            case 2:
                return texturaIzquierda;
            default:
                return texturaDerecha;
        }
    }

    @Override
    protected Texture getTexturaDestelloActual() {
        switch (obtenerOrientacion()) {
            case 0:
                return siluetaArriba;
            case 1:
                return siluetaAbajo;
            case 2:
                return siluetaIzquierda;
            default:
                return siluetaDerecha;
        }
    }

    @Override
    public void dibujar(ShapeRenderer shapeRenderer) {
    }

    @Override
    public void disposeTextura() {
        if (recursosLiberados) {
            return;
        }

        recursosLiberados = true;

        texturaArriba.dispose();
        texturaAbajo.dispose();
        texturaIzquierda.dispose();
        texturaDerecha.dispose();

        siluetaArriba.dispose();
        siluetaAbajo.dispose();
        siluetaIzquierda.dispose();
        siluetaDerecha.dispose();

        marcoBarra.dispose();
        barra.dispose();
        fuenteVida.dispose();

        textura = null;
        texturaDestello = null;
    }

    private static class AtaqueMegaArtillero implements AtaqueEnemigo {

        private final AtaqueDirigido canonPesado;
        private final DisparoRadial descargaRadial;

        public AtaqueMegaArtillero() { 
            this.canonPesado = new AtaqueDirigido(
                new ArmaRecta(
                    23f,
                    300f,
                    16f,
                    0.90f,
                    5,
                    18f
                )
            );

            this.descargaRadial = new DisparoRadial(
                new ArmaRadial(
                    19f,
                    100f,
                    11f,
                    0.6f,
                    15
                )
            );
        }

        @Override
        public void actualizar(
                Enemigo enemigo,
                float delta,
                ObjetivoEnemigo objetivo,
                GestorProyectiles gestorProyectiles,
                Escenario escenario) {

            canonPesado.actualizar(
                enemigo,
                delta,
                objetivo,
                gestorProyectiles,
                escenario
            );

            descargaRadial.actualizar(
                enemigo,
                delta,
                objetivo,
                gestorProyectiles,
                escenario
            );
        }
    }
}