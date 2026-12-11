package com.secretprotocol.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

import com.secretprotocol.game.CargaDefinitiva;
import com.secretprotocol.game.SistemaCargas;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.aegis09.Aegis09;
import com.secretprotocol.naves.kairax.Kairax;
import com.secretprotocol.naves.seraphm12.HabilidadShiftSeraphm12;
import com.secretprotocol.naves.seraphm12.Seraphm12;
import com.secretprotocol.utilities.GestorSonido;

public class ModuloHabilidadesHUD {

    // =========================================================
    // VALORES CALIBRADOS DE NÚMEROS DE COOLDOWN (E Y SHIFT STD)
    // =========================================================
    private static final float OFFSET_TEXTO_E_X = 4.0f;
    private static final float OFFSET_TEXTO_E_Y = 20.0f;
    private static final int TAMANO_FUENTE_E = 32;
    private static final float ESCALA_TEXTO_E = 1.00f;

    private static final float OFFSET_TEXTO_SHIFT_X = 4.0f;
    private static final float OFFSET_TEXTO_SHIFT_Y = 20.0f;
    private static final int TAMANO_FUENTE_SHIFT = 32;
    private static final float ESCALA_TEXTO_SHIFT = 1.00f;

    // =========================================================
    // VALORES CALIBRADOS AEGIS-09 HUD
    // =========================================================
    private static final float POS_SHIFT_AEGIS_X = 36.0f;
    private static final float POS_SHIFT_AEGIS_Y = -54.0f;
    private static final float ESCALA_SHIFT_AEGIS = 1.00f;

    // Sin desplazamiento negativo para posicionarla directamente junto a la barra de salud
    private static final float POS_FUEL_AEGIS_X = 0.0f;
    private static final float POS_FUEL_AEGIS_Y = 0.0f;
    private static final float ESCALA_FUEL_AEGIS = 0.92f;

    // =========================================================
    // VALORES CALIBRADOS DE KAIRAX Y BASE COMPARTIDA
    // =========================================================
    private static final float ESCALA_MODULO = 0.8f;
    private static final float ESCALA_Q = 1.0f;
    private static final float ESCALA_SHIFT = 1.0f;
    private static final float ESCALA_E = 1.0f;
    private static final float ESCALA_CARGA = 1.0f;
    private static final float ESCALA_RELOJ = 1.0f;

    private static final float POS_Q_X = 20.0f;
    private static final float POS_Q_Y = -47.0f;

    private static final float POS_SHIFT_X = 36.0f;
    private static final float POS_SHIFT_Y = -54.0f;

    private static final float POS_E_X = 141.0f;
    private static final float POS_E_Y = -54.0f;

    private static final float POS_CARGA_X = 13.0f;
    private static final float POS_CARGA_Y = 32.0f;

    private static final float AJUSTE_RELOJ_X = 0.0f;
    private static final float AJUSTE_RELOJ_Y = 0.0f;

    private static final String RUTA_FUENTE = "HUD/HealthBar/unispace_bd.ttf";
    private final BitmapFont fuenteCooldownE;
    private final BitmapFont fuenteCooldownShift;
    private final GlyphLayout layoutTexto = new GlyphLayout();

    // Texturas Ulti (Q)
    private final Texture texQMarco;
    private final Texture texQCargada;

    // Texturas Shift exclusivas de Kairax
    private final Texture texShiftKairaxDisponible;
    private final Texture texShiftKairaxNoDisponible;
    private final Texture texShiftKairaxUso;
    private final Texture[] texCargasKairax;
    private final Texture texRelojKairax;

    // Texturas Shift Standard y FuelBar (Aegis-09 / Seraphm12)
    private final Texture texShiftStdDisponible;
    private final Texture texShiftStdEnUso;
    private Texture texShiftStdNoDisponible;
    private final Texture texFuelBar;

    // Texturas E
    private final Texture texEDisponible;
    private final Texture texEUso;
    private Texture texENoDisponible;

    // Shaders
    private final ShaderBarraSalud shaderDiagonal;
    private final ShaderRadial shaderRadial;

    // Rutas compartidas (Q y E)
    private static final String RUTA_Q_MARCO = "HUD/Q/Q_Marco.png";
    private static final String RUTA_Q_CARGADA = "HUD/Q/Q_Cargada.png";

    private static final String RUTA_E_DISP = "HUD/E/E_Disponible.png";
    private static final String RUTA_E_USO = "HUD/E/E_uso.png";
    private static final String RUTA_E_NO_DISP = "HUD/E/E_NoDisponible.png";
    private static final String RUTA_E_NO_DISP_RESPALDO = "HUD/E/E_5.png";

    // Rutas exclusivas de Kairax
    private static final String RUTA_SHIFT_KAIRAX_DISP = "HUD/Shift/Kairax/Shift_disponible_Kairax.png";
    private static final String RUTA_SHIFT_KAIRAX_NO_DISP = "HUD/Shift/Kairax/Shift_NoDisponible_Kairax.png";
    private static final String RUTA_SHIFT_KAIRAX_USO = "HUD/Shift/Kairax/Shift_uso_Kairax.png";
    private static final String RUTA_RELOJ_KAIRAX = "HUD/Shift/Kairax/Reloj.png";

    // Rutas Standard y FuelBar (Aegis-09 / Seraphm12)
    private static final String RUTA_SHIFT_STD_DISP = "HUD/Shift/Standard/Shift_Disponible.png";
    private static final String RUTA_SHIFT_STD_USO = "HUD/Shift/Standard/Shift_En_Uso.png";
    private static final String RUTA_SHIFT_STD_NO_DISP = "HUD/Shift/Standard/Shift_NoDisponible.png";
    private static final String RUTA_SHIFT_STD_NO_DISP_RESPALDO = "HUD/Shift/Standard/Shift3.png";
    private static final String RUTA_FUEL_BAR = "HUD/Shift/Otros/FuelBar.png";

    // Calibración de barras diagonales
    private static final float INCLINACION_ULTI = -0.125f;
    private static final float LIMITE_IZQ_ULTI = 0.00f;
    private static final float LIMITE_DER_ULTI = 0.965f;
    private static final float VELOCIDAD_VACIADO_ULTI = 2.8f;

    private static final float INCLINACION_FUEL = 0.065f;
    private static final float LIMITE_IZQ_FUEL = 0.02f;
    private static final float LIMITE_DER_FUEL = 0.98f;

    private static final float TIEMPO_RECARGA_KAIRAX = 4.0f;

    private float porcentajeVisualUlti = 0f;
    private Nave ultimaNaveObservada = null;

    private int ultimoSegundoCooldownE = 0;
    private boolean eEstabaEnCooldown = false;
    private int ultimoSegundoCooldownShift = 0;
    private boolean shiftEstabaEnCooldown = false;
    private int ultimasCargasKairax = -1;

    public ModuloHabilidadesHUD() {
        this.shaderDiagonal = new ShaderBarraSalud();
        this.shaderRadial = new ShaderRadial();

        this.texQMarco = cargarTexturaSegura(RUTA_Q_MARCO);
        this.texQCargada = cargarTexturaSegura(RUTA_Q_CARGADA);

        this.texShiftKairaxDisponible = cargarTexturaSegura(RUTA_SHIFT_KAIRAX_DISP);
        this.texShiftKairaxNoDisponible = cargarTexturaSegura(RUTA_SHIFT_KAIRAX_NO_DISP);
        this.texShiftKairaxUso = cargarTexturaSegura(RUTA_SHIFT_KAIRAX_USO);
        this.texRelojKairax = cargarTexturaSegura(RUTA_RELOJ_KAIRAX);

        this.texCargasKairax = new Texture[4];
        for (int i = 0; i <= 3; i++) {
            this.texCargasKairax[i] = cargarTexturaSegura("HUD/Shift/Kairax/Carga " + i + ".png");
        }

        this.texShiftStdDisponible = cargarTexturaSegura(RUTA_SHIFT_STD_DISP);
        this.texShiftStdEnUso = cargarTexturaSegura(RUTA_SHIFT_STD_USO);
        this.texShiftStdNoDisponible = cargarTexturaSegura(RUTA_SHIFT_STD_NO_DISP);
        if (this.texShiftStdNoDisponible == null) {
            this.texShiftStdNoDisponible = cargarTexturaSegura(RUTA_SHIFT_STD_NO_DISP_RESPALDO);
        }
        this.texFuelBar = cargarTexturaSegura(RUTA_FUEL_BAR);

        this.texEDisponible = cargarTexturaSegura(RUTA_E_DISP);
        this.texEUso = cargarTexturaSegura(RUTA_E_USO);
        this.texENoDisponible = cargarTexturaSegura(RUTA_E_NO_DISP);
        if (this.texENoDisponible == null) {
            this.texENoDisponible = cargarTexturaSegura(RUTA_E_NO_DISP_RESPALDO);
        }

        this.fuenteCooldownE = generarFuenteConTamano(TAMANO_FUENTE_E);
        this.fuenteCooldownShift = generarFuenteConTamano(TAMANO_FUENTE_SHIFT);
    }

    private BitmapFont generarFuenteConTamano(int tamanoPx) {
        FileHandle archivoFuente = Gdx.files.internal(RUTA_FUENTE);
        if (archivoFuente.exists()) {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(archivoFuente);
            FreeTypeFontParameter param = new FreeTypeFontParameter();
            param.size = Math.max(8, Math.min(120, tamanoPx));
            param.color = Color.WHITE;
            param.shadowOffsetX = 2;
            param.shadowOffsetY = 2;
            param.shadowColor = new Color(0f, 0f, 0f, 0.75f);
            param.magFilter = Texture.TextureFilter.Linear;
            param.minFilter = Texture.TextureFilter.Linear;
            BitmapFont font = generator.generateFont(param);
            generator.dispose();
            return font;
        }
        return new BitmapFont();
    }

    private Texture cargarTexturaSegura(String ruta) {
        if (Gdx.files.internal(ruta).exists()) {
            Texture tex = new Texture(ruta);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            return tex;
        }
        return null;
    }

    public float getAnchoTotal() {
        if (texQMarco != null) {
            return texQMarco.getWidth() * ESCALA_MODULO * ESCALA_Q;
        }
        return 360f * ESCALA_MODULO;
    }

    public void dibujar(SpriteBatch batch, Nave nave, float x, float y) {
        if (nave == null) return;

        if (nave != ultimaNaveObservada) {
            ultimaNaveObservada = nave;
            porcentajeVisualUlti = obtenerPorcentajeUlti(nave);
            ultimoSegundoCooldownE = 0;
            eEstabaEnCooldown = false;
            ultimoSegundoCooldownShift = 0;
            shiftEstabaEnCooldown = false;
            ultimasCargasKairax = -1;
        }

        dibujarUltiQ(batch, nave, x + POS_Q_X, y + POS_Q_Y);

        if (nave instanceof Kairax) {
            dibujarShiftKairax(batch, (Kairax) nave, x + POS_SHIFT_X, y + POS_SHIFT_Y);
        } else if (nave instanceof Aegis09) {
            dibujarShiftAegis(batch, (Aegis09) nave, x, y);
        } else if (nave instanceof Seraphm12) {
            dibujarShiftSeraphm12(batch, (Seraphm12) nave, x + POS_SHIFT_X, y + POS_SHIFT_Y);
        }

        dibujarHabilidadE(batch, nave, x + POS_E_X, y + POS_E_Y);
    }

    public void dibujarFuelBarAegis(SpriteBatch batch, Aegis09 aegis, float baseX, float baseY) {
        if (texFuelBar == null || aegis == null) return;

        boolean enCooldown = aegis.estaShiftEnCooldown();
        float escalaFuel = ESCALA_MODULO * ESCALA_FUEL_AEGIS;
        float anchoFuel = texFuelBar.getWidth() * escalaFuel;
        float altoFuel = texFuelBar.getHeight() * escalaFuel;

        float fx = baseX + POS_FUEL_AEGIS_X;
        float fy = baseY + POS_FUEL_AEGIS_Y;

        batch.setShader(null);
        batch.setColor(0.15f, 0.15f, 0.18f, 0.55f);
        batch.draw(texFuelBar, fx, fy, anchoFuel, altoFuel);
        batch.setColor(Color.WHITE);

        float porcentajeVisual = enCooldown
            ? aegis.getPorcentajeCooldownShift()
            : aegis.getPorcentajeCombustibleShift();

        porcentajeVisual = Math.max(0f, Math.min(1f, porcentajeVisual));

        if (porcentajeVisual > 0.005f) {
            float corteFuel = (porcentajeVisual >= 1f)
                ? 1.15f
                : LIMITE_IZQ_FUEL + (porcentajeVisual * (LIMITE_DER_FUEL - LIMITE_IZQ_FUEL));

            if (enCooldown) {
                batch.setColor(1.0f, 0.45f, 0.35f, 1.0f);
            } else {
                batch.setColor(Color.WHITE);
            }

            batch.flush();
            batch.setShader(shaderDiagonal.preparar(-0.20f, corteFuel, INCLINACION_FUEL));
            batch.draw(texFuelBar, fx, fy, anchoFuel, altoFuel);
            batch.flush();
            batch.setShader(null);
        }

        batch.setColor(Color.WHITE);
    }

    private void dibujarNumeroCentrado(
        SpriteBatch batch,
        BitmapFont fuente,
        int segundos,
        float botonX,
        float botonY,
        float anchoBoton,
        float altoBoton,
        float offsetX,
        float offsetY,
        float escala
    ) {
        if (fuente == null || segundos <= 0) return;

        String textoSegundos = String.valueOf(segundos);

        fuente.getData().setScale(escala);
        layoutTexto.setText(fuente, textoSegundos);

        float centroX = botonX + (anchoBoton - layoutTexto.width) * 0.5f + offsetX;
        float centroY = botonY + (altoBoton + layoutTexto.height) * 0.5f + offsetY;

        fuente.setColor(1f, 1f, 1f, 0.92f);
        fuente.draw(batch, layoutTexto, centroX, centroY);
        fuente.setColor(Color.WHITE);
        fuente.getData().setScale(1f);
    }

    private void dibujarUltiQ(SpriteBatch batch, Nave nave, float x, float y) {
        if (texQMarco == null) return;

        float escala = ESCALA_MODULO * ESCALA_Q;
        float ancho = texQMarco.getWidth() * escala;
        float alto = texQMarco.getHeight() * escala;

        batch.setShader(null);
        batch.setColor(Color.WHITE);
        batch.draw(texQMarco, x, y, ancho, alto);

        float porcentajeReal = obtenerPorcentajeUlti(nave);

        if (porcentajeReal < porcentajeVisualUlti) {
            float delta = Gdx.graphics.getDeltaTime();
            porcentajeVisualUlti = Math.max(porcentajeReal, porcentajeVisualUlti - VELOCIDAD_VACIADO_ULTI * delta);
        } else {
            porcentajeVisualUlti = porcentajeReal;
        }

        if (texQCargada != null && porcentajeVisualUlti > 0.005f) {
            float corteDerecho;
            if (porcentajeVisualUlti >= 1.0f) {
                corteDerecho = 1.25f;
            } else {
                float compensacion = Math.max(0f, -INCLINACION_ULTI * 0.5f);
                float inicioVisual = LIMITE_IZQ_ULTI + compensacion;
                float finVisual = LIMITE_DER_ULTI + compensacion;
                corteDerecho = Math.min(0.999f, inicioVisual + (porcentajeVisualUlti * (finVisual - inicioVisual)));
            }

            batch.flush();
            batch.setShader(shaderDiagonal.preparar(-0.25f, corteDerecho, INCLINACION_ULTI));
            batch.draw(texQCargada, x, y, ancho, alto);
            batch.flush();
            batch.setShader(null);
        }
    }

    private void dibujarShiftSeraphm12(SpriteBatch batch, Seraphm12 seraph, float sx, float sy) {
        HabilidadShiftSeraphm12 shift = seraph.getHabilidadShift();
        if (shift == null) return;

        boolean enUso = shift.estaActivo();
        float tiempoRestante = Math.max(0f, shift.getTiempoRecarga());
        boolean enCooldown = !enUso && tiempoRestante > 0f;

        if (enCooldown) {
            int segundos = (int) Math.ceil(tiempoRestante);
            if (shiftEstabaEnCooldown && segundos < ultimoSegundoCooldownShift) {
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_COOLDOWN, 0.35f, 1.0f);
            }
            ultimoSegundoCooldownShift = segundos;
            shiftEstabaEnCooldown = true;
        } else {
            if (shiftEstabaEnCooldown && !enUso) {
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_HABILIDAD_LISTA, 0.7f, 1.0f);
            }
            shiftEstabaEnCooldown = false;
            ultimoSegundoCooldownShift = 0;
        }

        Texture texBoton = texShiftStdDisponible;
        if (enUso && texShiftStdEnUso != null) {
            texBoton = texShiftStdEnUso;
        } else if (enCooldown && texShiftStdNoDisponible != null) {
            texBoton = texShiftStdNoDisponible;
        }

        float anchoBoton = 0f;
        float altoBoton = 0f;

        if (texBoton != null) {
            float escalaShift = ESCALA_MODULO * ESCALA_SHIFT;
            anchoBoton = texBoton.getWidth() * escalaShift;
            altoBoton = texBoton.getHeight() * escalaShift;

            batch.setShader(null);
            batch.setColor(Color.WHITE);
            batch.draw(texBoton, sx, sy, anchoBoton, altoBoton);
        }

        if (enCooldown) {
            int segundos = (int) Math.ceil(tiempoRestante);
            dibujarNumeroCentrado(
                batch,
                fuenteCooldownShift,
                segundos,
                sx,
                sy,
                anchoBoton,
                altoBoton,
                OFFSET_TEXTO_SHIFT_X,
                OFFSET_TEXTO_SHIFT_Y,
                ESCALA_TEXTO_SHIFT
            );
        }
    }

    private void dibujarShiftAegis(SpriteBatch batch, Aegis09 aegis, float baseX, float baseY) {
        boolean enUso = aegis.estaShiftActiva();
        boolean enCooldown = aegis.estaShiftEnCooldown();
        float tiempoRestante = Math.max(0f, aegis.getTiempoCooldownShift());

        if (enCooldown && !enUso && tiempoRestante > 0f) {
            int segundos = (int) Math.ceil(tiempoRestante);
            if (shiftEstabaEnCooldown && segundos < ultimoSegundoCooldownShift) {
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_COOLDOWN, 0.35f, 1.0f);
            }
            ultimoSegundoCooldownShift = segundos;
            shiftEstabaEnCooldown = true;
        } else {
            if (shiftEstabaEnCooldown && !enCooldown) {
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_HABILIDAD_LISTA, 0.7f, 1.0f);
            }
            shiftEstabaEnCooldown = false;
            ultimoSegundoCooldownShift = 0;
        }

        Texture texBoton = texShiftStdDisponible;
        if (enUso && texShiftStdEnUso != null) {
            texBoton = texShiftStdEnUso;
        } else if (enCooldown && texShiftStdNoDisponible != null) {
            texBoton = texShiftStdNoDisponible;
        }

        float sx = baseX + POS_SHIFT_AEGIS_X;
        float sy = baseY + POS_SHIFT_AEGIS_Y;
        float anchoBoton = 0f;
        float altoBoton = 0f;

        if (texBoton != null) {
            float escalaShift = ESCALA_MODULO * ESCALA_SHIFT_AEGIS;
            anchoBoton = texBoton.getWidth() * escalaShift;
            altoBoton = texBoton.getHeight() * escalaShift;

            batch.setShader(null);
            batch.setColor(Color.WHITE);
            batch.draw(texBoton, sx, sy, anchoBoton, altoBoton);
        }

        if (enCooldown && !enUso && tiempoRestante > 0f) {
            int segundos = (int) Math.ceil(tiempoRestante);
            dibujarNumeroCentrado(
                batch,
                fuenteCooldownShift,
                segundos,
                sx,
                sy,
                anchoBoton,
                altoBoton,
                OFFSET_TEXTO_SHIFT_X,
                OFFSET_TEXTO_SHIFT_Y,
                ESCALA_TEXTO_SHIFT
            );
        }
    }

    private void dibujarShiftKairax(SpriteBatch batch, Kairax kairax, float x, float y) {
        SistemaCargas sistemaCargas = kairax.getSistemaCargasHabilidadShift();
        int cargasActuales = (sistemaCargas != null)
            ? Math.max(0, Math.min(3, sistemaCargas.getCargasActuales()))
            : 3;

        if (ultimasCargasKairax >= 0 && cargasActuales > ultimasCargasKairax) {
            float pitchCarga = 0.95f + cargasActuales * 0.05f;
            GestorSonido.reproducir(GestorSonido.SONIDO_HUD_HABILIDAD_LISTA, 0.65f, pitchCarga);
        }
        ultimasCargasKairax = cargasActuales;

        float restanteRecarga = kairax.getTiempoRecargaDestello();
        float progresoRecarga = 1f - Math.max(0f, Math.min(1f, restanteRecarga / TIEMPO_RECARGA_KAIRAX));

        boolean shiftManteniendo = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
            || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);

        Texture texBoton = texShiftKairaxDisponible;
        if (cargasActuales <= 0 && texShiftKairaxNoDisponible != null) {
            texBoton = texShiftKairaxNoDisponible;
        } else if (shiftManteniendo && texShiftKairaxUso != null) {
            texBoton = texShiftKairaxUso;
        }

        batch.setShader(null);
        batch.setColor(Color.WHITE);

        float escalaShift = ESCALA_MODULO * ESCALA_SHIFT;
        if (texBoton != null) {
            float ancho = texBoton.getWidth() * escalaShift;
            float alto = texBoton.getHeight() * escalaShift;
            batch.draw(texBoton, x, y, ancho, alto);
        }

        float badgeX = x + POS_CARGA_X;
        float badgeY = y + POS_CARGA_Y;

        Texture texNumero = texCargasKairax[cargasActuales];
        if (texNumero != null) {
            float escalaCarga = ESCALA_MODULO * ESCALA_CARGA;
            float anchoBadge = texNumero.getWidth() * escalaCarga;
            float altoBadge = texNumero.getHeight() * escalaCarga;
            batch.draw(texNumero, badgeX, badgeY, anchoBadge, altoBadge);

            if (cargasActuales < 3 && texRelojKairax != null) {
                float escalaReloj = ESCALA_MODULO * ESCALA_RELOJ;
                float anchoReloj = texRelojKairax.getWidth() * escalaReloj;
                float altoReloj = texRelojKairax.getHeight() * escalaReloj;

                float relojX = badgeX + ((anchoBadge - anchoReloj) * 0.5f) + AJUSTE_RELOJ_X;
                float relojY = badgeY + ((altoBadge - altoReloj) * 0.5f) + AJUSTE_RELOJ_Y;

                batch.flush();
                batch.setShader(shaderRadial.preparar(progresoRecarga));
                batch.draw(texRelojKairax, relojX, relojY, anchoReloj, altoReloj);
                batch.flush();
                batch.setShader(null);
            }
        }
    }

    private void dibujarHabilidadE(SpriteBatch batch, Nave nave, float x, float y) {
        if (nave instanceof Aegis09) {
            Aegis09 aegis = (Aegis09) nave;
            float escalaE = ESCALA_MODULO * ESCALA_E;
            Texture refTex = (texEDisponible != null) ? texEDisponible : texENoDisponible;
            if (refTex == null) return;

            float anchoBoton = refTex.getWidth() * escalaE;
            float altoBoton = refTex.getHeight() * escalaE;

            boolean enCooldown = aegis.estaEEnCooldown();
            boolean activa = aegis.estaEActiva();
            float porcentajeRecurso = Math.max(0f, Math.min(1f, aegis.getPorcentajeRecursoE()));
            float tiempoRestante = Math.max(0f, aegis.getTiempoRecargaHabilidadE());

            actualizarAudioCooldownE(enCooldown && tiempoRestante > 0f, tiempoRestante);

            batch.setShader(null);
            batch.setColor(Color.WHITE);

            if (enCooldown) {
                if (texENoDisponible != null) {
                    batch.draw(texENoDisponible, x, y, anchoBoton, altoBoton);
                }
                if (tiempoRestante > 0f) {
                    int segundos = (int) Math.ceil(tiempoRestante);
                    dibujarNumeroCentrado(
                        batch,
                        fuenteCooldownE,
                        segundos,
                        x,
                        y,
                        anchoBoton,
                        altoBoton,
                        OFFSET_TEXTO_E_X,
                        OFFSET_TEXTO_E_Y,
                        ESCALA_TEXTO_E
                    );
                }
            } else if (activa || porcentajeRecurso < 0.995f) {
                if (texENoDisponible != null) {
                    batch.draw(texENoDisponible, x, y, anchoBoton, altoBoton);
                }

                Texture texColor = activa ? texEUso : texEDisponible;
                if (texColor != null && porcentajeRecurso > 0.005f) {
                    int texW = texColor.getWidth();
                    int texH = texColor.getHeight();
                    int srcH = Math.max(1, Math.round(texH * porcentajeRecurso));
                    int srcY = texH - srcH;
                    float altoVisible = altoBoton * (srcH / (float) texH);

                    batch.draw(
                        texColor,
                        x,
                        y,
                        anchoBoton,
                        altoVisible,
                        0,
                        srcY,
                        texW,
                        srcH,
                        false,
                        false
                    );
                }
            } else {
                if (texEDisponible != null) {
                    batch.draw(texEDisponible, x, y, anchoBoton, altoBoton);
                }
            }
            return;
        }

        float tiempoRestante = Math.max(0f, nave.getTiempoRecargaHabilidadE());
        boolean enUso = false;
        boolean noDisponible = tiempoRestante > 0f;

        if (nave instanceof Kairax) {
            Kairax kairax = (Kairax) nave;
            enUso = kairax.estaPreparandoRebobinado();
            noDisponible = !kairax.estaRebobinadoDisponible();
        } else {
            enUso = esHabilidadEActiva(nave);
        }

        actualizarAudioCooldownE(tiempoRestante > 0f && !enUso, tiempoRestante);

        Texture texE = texEDisponible;

        if (enUso && texEUso != null) {
            texE = texEUso;
        } else if (noDisponible && texENoDisponible != null) {
            texE = texENoDisponible;
        }

        float anchoBoton = 0f;
        float altoBoton = 0f;

        if (texE != null) {
            float escalaE = ESCALA_MODULO * ESCALA_E;
            anchoBoton = texE.getWidth() * escalaE;
            altoBoton = texE.getHeight() * escalaE;
            batch.setShader(null);
            batch.setColor(Color.WHITE);
            batch.draw(texE, x, y, anchoBoton, altoBoton);
        }

        if (tiempoRestante > 0f && !enUso) {
            int segundos = (int) Math.ceil(tiempoRestante);
            dibujarNumeroCentrado(
                batch,
                fuenteCooldownE,
                segundos,
                x,
                y,
                anchoBoton,
                altoBoton,
                OFFSET_TEXTO_E_X,
                OFFSET_TEXTO_E_Y,
                ESCALA_TEXTO_E
            );
        }
    }

    private void actualizarAudioCooldownE(boolean enCooldown, float tiempoRestante) {
        if (enCooldown && tiempoRestante > 0f) {
            int segundos = (int) Math.ceil(tiempoRestante);
            if (eEstabaEnCooldown && segundos < ultimoSegundoCooldownE) {
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_COOLDOWN, 0.35f, 1.0f);
            }
            ultimoSegundoCooldownE = segundos;
            eEstabaEnCooldown = true;
        } else {
            if (eEstabaEnCooldown && !enCooldown) {
                GestorSonido.reproducir(GestorSonido.SONIDO_HUD_HABILIDAD_LISTA, 0.7f, 1.0f);
            }
            eEstabaEnCooldown = false;
            ultimoSegundoCooldownE = 0;
        }
    }

    private float obtenerPorcentajeUlti(Nave nave) {
        CargaDefinitiva carga = nave.getCargaDefinitiva();
        if (carga == null) return 0f;
        if (carga.estaCompleta()) return 1f;
        return Math.max(0f, Math.min(0.999f, carga.getPorcentaje() / 100f));
    }

    private boolean esHabilidadEActiva(Nave nave) {
        if (nave instanceof Aegis09) {
            return ((Aegis09) nave).getProgresoPreparacionHabilidadE() > 0f;
        }
        if (nave instanceof Kairax) {
            return ((Kairax) nave).estaPreparandoRebobinado();
        }
        return nave.estaPreparandoHabilidadE();
    }

    public void dispose() {
        if (texQMarco != null) texQMarco.dispose();
        if (texQCargada != null) texQCargada.dispose();
        if (texShiftKairaxDisponible != null) texShiftKairaxDisponible.dispose();
        if (texShiftKairaxNoDisponible != null) texShiftKairaxNoDisponible.dispose();
        if (texShiftKairaxUso != null) texShiftKairaxUso.dispose();
        if (texRelojKairax != null) texRelojKairax.dispose();
        if (texCargasKairax != null) {
            for (Texture t : texCargasKairax) if (t != null) t.dispose();
        }
        if (texShiftStdDisponible != null) texShiftStdDisponible.dispose();
        if (texShiftStdEnUso != null) texShiftStdEnUso.dispose();
        if (texShiftStdNoDisponible != null) texShiftStdNoDisponible.dispose();
        if (texFuelBar != null) texFuelBar.dispose();
        if (texEDisponible != null) texEDisponible.dispose();
        if (texEUso != null) texEUso.dispose();
        if (texENoDisponible != null) texENoDisponible.dispose();
        if (fuenteCooldownE != null) fuenteCooldownE.dispose();
        if (fuenteCooldownShift != null) fuenteCooldownShift.dispose();
        if (shaderDiagonal != null) shaderDiagonal.dispose();
        if (shaderRadial != null) shaderRadial.dispose();
    }
}