package com.secretprotocol.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import com.secretprotocol.game.CamaraJuego;
import com.secretprotocol.game.CapturadorEscena;
import com.secretprotocol.game.CompositorEscena;
import com.secretprotocol.game.DatosCheckpoint;
import com.secretprotocol.game.EfectoDestello;
import com.secretprotocol.game.EfectoDistorsionTemporal;
import com.secretprotocol.game.EfectoRebobinado;
import com.secretprotocol.game.EfectoTransicion;
import com.secretprotocol.game.EfectoVinetado;
import com.secretprotocol.game.Escenario;
import com.secretprotocol.game.MundoJuego;
import com.secretprotocol.hud.ChatPartidaHUD;
import com.secretprotocol.hud.ControlesTactilesHUD;
import com.secretprotocol.hud.NuevoHUD;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.aegis09.Aegis09;
import com.secretprotocol.naves.kairax.Kairax;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.net.ProtocoloRed;
import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.EditorLayoutF5;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import com.secretprotocol.utilities.GestorTransiciones;
import com.secretprotocol.utilities.VisorMediaAnimado;

public class JuegoScreen implements Screen {

    private final Game game;

    private static final float VISTA_ANCHO = 1280f;
    private static final float VISTA_ALTO = 720f;
    private static final float DELTA_MAXIMO = 1f / 20f;

    private static final float TEMBLOR_IMPULSO_AEGIS = 0.35f;
    private static final float TEMBLOR_IMPACTO_AEGIS = 0.85f;
    private static final float TEMBLOR_INICIO_ARRANQUE = 0.78f;
    private static final float TEMBLOR_AVISO_NUCLEO = 0.78f;
    private static final float ESCALA_TIEMPO_MUERTE = 0.2f;

    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;

    private CamaraJuego camaraJuego;
    private Escenario escenario;
    private MundoJuego mundoJuego;
    private NuevoHUD nuevoHUD;
    private ControlesTactilesHUD controlesTactilesHUD;
    private ChatPartidaHUD chatPartidaHUD;

    private OverlayPausa overlayPausa;
    private SecuenciaInicio secuenciaInicio;
    private AvisoNucleo avisoNucleo;
    private SecuenciaVictoria secuenciaVictoria;
    private SecuenciaMuerte secuenciaMuerte;

    private EfectoVinetado efectoVinetado;
    private EfectoTransicion efectoTransicion;
    private EfectoDistorsionTemporal efectoDistorsionTemporal;

    private CapturadorEscena capturadorEscena;
    private CompositorEscena compositorEscena;
    private GestorMusica gestorMusica;

    private Stage stageUI;
    private BitmapFont fontUI;

    private final DatosCheckpoint checkpointInicial;

    private final Vector3 posicionOrigenPantalla = new Vector3();
    private final Vector3 posicionDestinoPantalla = new Vector3();
    private final Vector3 posicionPreparacionPantalla = new Vector3();
    private final Vector3 posicionOrigenRebobinadoPantalla = new Vector3();
    private final Vector3 posicionDestinoRebobinadoPantalla = new Vector3();

    private float vidaAnterior;
    private boolean distorsionAnterior = false;
    private boolean sonidoAvisoNucleoReproducido = false;
    private boolean primerFrameRenderizado = false;

    public JuegoScreen(Game game) {
        this(game, null);
    }

    public JuegoScreen(Game game, DatosCheckpoint checkpointInicial) {
        this.game = game;
        this.checkpointInicial = checkpointInicial;
    }

    @Override
    public void show() {
        VisorMediaAnimado.limpiarCacheGlobal();
        GestorSonido.cargarRecursos();

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();

        escenario = new Escenario(ConfiguracionJuego.obtenerMapaActual());
        mundoJuego = new MundoJuego(escenario, checkpointInicial);

        camaraJuego = new CamaraJuego(
            VISTA_ANCHO,
            VISTA_ALTO,
            EfectoDistorsionTemporal.ALTO_INTERNO
        );

        camaraJuego.setLimites(escenario.getAncho(), escenario.getAlto());
        escenario.setCamara(camaraJuego);

        stageUI = new Stage(new ExtendViewport(VISTA_ANCHO, VISTA_ALTO));
        stageUI.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        fontUI = new BitmapFont();

        nuevoHUD = new NuevoHUD(mundoJuego.getJugador(), fontUI);
        controlesTactilesHUD = new ControlesTactilesHUD(
            stageUI,
            mundoJuego.getControladorJugador(),
            mundoJuego.getJugador(),
            fontUI
        );

        if (GestorRed.obtener().esSesionMultiplayer()) {
            chatPartidaHUD = new ChatPartidaHUD(stageUI, fontUI);
        }

        efectoVinetado = new EfectoVinetado();
        efectoTransicion = new EfectoTransicion();
        efectoDistorsionTemporal = new EfectoDistorsionTemporal();

        capturadorEscena = new CapturadorEscena();
        compositorEscena = new CompositorEscena();

        vidaAnterior = mundoJuego.getJugador().getSalud().getVidaActual();

        gestorMusica = GestorMusica.obtener();
        gestorMusica.prepararMusicaPorCapas(
            ConfiguracionJuego.obtenerMusicaBaseActual(),
            ConfiguracionJuego.obtenerMusicaExtraActual()
        );

        overlayPausa = new OverlayPausa(
            game,
            this,
            stageUI,
            fontUI,
            gestorMusica
        );

        secuenciaInicio = new SecuenciaInicio(stageUI, fontUI);
        avisoNucleo = new AvisoNucleo(stageUI, fontUI);
        secuenciaVictoria = new SecuenciaVictoria(game, this, stageUI, fontUI);
        secuenciaMuerte = new SecuenciaMuerte(stageUI, fontUI, gestorMusica);

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(stageUI);
        Gdx.input.setInputProcessor(multiplexer);

        primerFrameRenderizado = false;
    }

    @Override
    public void render(float deltaReal) {
        if (Gdx.graphics.getWidth() <= 0 || Gdx.graphics.getHeight() <= 0) {
            return;
        }

        if (!primerFrameRenderizado) {
            primerFrameRenderizado = true;
            deltaReal = 1f / 60f;
        }

        boolean bloqueadoPorSecuencia =
            (secuenciaMuerte != null && secuenciaMuerte.estaActiva())
            || (secuenciaVictoria != null && secuenciaVictoria.estaActiva());

        boolean escribiendoChat = chatPartidaHUD != null && chatPartidaHUD.estaEscribiendo();

        if (overlayPausa != null && !bloqueadoPorSecuencia && !escribiendoChat) {
            overlayPausa.manejarEntrada();
            if (mundoJuego.getControladorJugador().consumirPulsoPausaTactil()) {
                overlayPausa.alternarPausa();
            }
        }

        float delta = Math.min(deltaReal, DELTA_MAXIMO);

        if (overlayPausa != null) {
            overlayPausa.actualizar(delta);
        }

        if (chatPartidaHUD != null) {
            chatPartidaHUD.actualizar(delta);
        }

        if (gestorMusica != null) {
            gestorMusica.actualizar(delta);
        }

        efectoTransicion.actualizar(delta);

        boolean estaEnPausa = overlayPausa != null && overlayPausa.estaEnPausa();
        boolean esMultiplayer = GestorRed.obtener().esSesionMultiplayer();

        if (!estaEnPausa || esMultiplayer) {
            if (secuenciaInicio != null) {
                secuenciaInicio.actualizar(delta);
                if (secuenciaInicio.consumirEventoTemblor()) {
                    camaraJuego.agregarTemblor(TEMBLOR_INICIO_ARRANQUE);
                }
            }

            boolean bloquearJugador =
                (secuenciaInicio != null && secuenciaInicio.estaBloqueandoJugador())
                || (estaEnPausa && esMultiplayer)
                || escribiendoChat;

            if (controlesTactilesHUD != null) {
                controlesTactilesHUD.setJugador(mundoJuego.getJugador());
                controlesTactilesHUD.actualizar();
            }

            if (esMultiplayer) {
                if (mundoJuego.isJugadorMuerto()) {
                    if (!mundoJuego.estanTodosLosJugadoresMuertos()) {
                        mundoJuego.actualizarReaparicionCooperativa(delta);
                    } else if (secuenciaMuerte != null && !secuenciaMuerte.estaActiva()) {
                        secuenciaMuerte.iniciar();
                    }
                }
            } else {
                if (secuenciaMuerte != null
                        && !secuenciaMuerte.estaActiva()
                        && mundoJuego.isJugadorMuerto()) {
                    secuenciaMuerte.iniciar();
                }
            }

            if (secuenciaMuerte != null && secuenciaMuerte.estaActiva()) {
                mundoJuego.actualizar(
                    delta * ESCALA_TIEMPO_MUERTE,
                    camaraJuego.getViewport(),
                    camaraJuego
                );

                if (secuenciaMuerte.actualizar(delta)) {
                    reiniciarDesdeCheckpoint();
                }
            } else {
                mundoJuego.actualizar(
                    delta,
                    camaraJuego.getViewport(),
                    camaraJuego,
                    bloquearJugador
                );

                boolean encuentroNucleoActivo = mundoJuego.isEncuentroNucleoActivado();

                if (encuentroNucleoActivo && !sonidoAvisoNucleoReproducido) {
                    sonidoAvisoNucleoReproducido = true;
                    GestorSonido.reproducir(
                        GestorSonido.SONIDO_HUD_PANTALLA_NUCLEO,
                        1.0f,
                        1.0f
                    );
                }

                if (avisoNucleo != null) {
                    avisoNucleo.actualizar(delta, encuentroNucleoActivo);
                    if (avisoNucleo.consumirEventoTemblor()) {
                        camaraJuego.agregarTemblor(TEMBLOR_AVISO_NUCLEO);
                    }
                }

                if (secuenciaVictoria != null) {
                    secuenciaVictoria.actualizar(
                        delta,
                        mundoJuego.isNucleoDestruido(),
                        mundoJuego.isJefeMegaArtilleroDerrotado()
                    );
                }

                Nave jugadorActual = mundoJuego.getJugador();
                nuevoHUD.setJugador(jugadorActual);

                efectoDistorsionTemporal.actualizar(
                    delta,
                    mundoJuego.getTiempoDistorsionTemporalGlobal()
                );

                reaccionarAlJugador(jugadorActual);

                camaraJuego.seguir(
                    jugadorActual.getCentro(),
                    mundoJuego.getControladorJugador().getPosicionApuntado(),
                    delta
                );
            }
        }

        actualizarDistorsionDestello();
        actualizarDistorsionRebobinado();

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camaraJuego.getViewport().apply();
        batch.setProjectionMatrix(camaraJuego.getCamara().combined);
        shapeRenderer.setProjectionMatrix(camaraJuego.getCamara().combined);

        capturadorEscena.comenzarCaptura();

        dibujarEscenarioYJugador();
        dibujarElementosDelMundo();
        dibujarEfectos();
        dibujarAparicionJugador();
        dibujarVinetado();

        capturadorEscena.finalizarCaptura();

        float intensidadGris = (secuenciaMuerte != null) ? secuenciaMuerte.getIntensidadGris() : 0f;

        compositorEscena.componer(
            batch,
            capturadorEscena.obtenerTexturaCapturada(),
            efectoDistorsionTemporal,
            intensidadGris,
            Gdx.graphics.getBackBufferWidth(),
            Gdx.graphics.getBackBufferHeight()
        );

        stageUI.getViewport().apply();
        dibujarHUD();
        dibujarTransicion();

        stageUI.act(delta);
        stageUI.draw();

        EditorLayoutF5.obtener().actualizarYDibujarEnStage("JuegoScreen", stageUI, deltaReal);

        GestorTransiciones.obtener().actualizarYDibujar(deltaReal);
    }

    public void reiniciarDesdeCheckpoint() {
        if (GestorTransiciones.obtener().estaEnTransicion()) {
            return;
        }

        GestorSonido.detenerTodos();
        DatosCheckpoint cp = mundoJuego.getCheckpointActual();

        GestorTransiciones.obtener().cambiarPantalla(
            game,
            this,
            new JuegoScreen(game, cp)
        );
    }

    public void reiniciarNivel() {
        if (GestorTransiciones.obtener().estaEnTransicion()) {
            return;
        }

        GestorSonido.detenerTodos();

        GestorTransiciones.obtener().cambiarPantalla(
            game,
            this,
            new JuegoScreen(game, null)
        );
    }

    private void reaccionarAlJugador(Nave jugador) {
        float vida = jugador.getSalud().getVidaActual();
        float perdida = vidaAnterior - vida;

        if (perdida > 0f) {
            float fraccion = perdida / jugador.getSalud().getVidaMaxima();
            camaraJuego.agregarTemblor(Math.min(0.5f, 0.15f + fraccion * 2f));
        }

        vidaAnterior = vida;

        if (jugador instanceof Kairax) {
            Kairax kairax = (Kairax) jugador;
            boolean distorsion = kairax.estaDistorsionActiva();
            if (distorsion && !distorsionAnterior) {
                camaraJuego.agregarTemblor(0.35f);
            }
            distorsionAnterior = distorsion;
        }

        if (jugador instanceof Aegis09) {
            Aegis09 aegis = (Aegis09) jugador;

            if (aegis.consumirEventoImpulso()) {
                camaraJuego.agregarTemblor(TEMBLOR_IMPULSO_AEGIS);
            }

            if (aegis.consumirEventoImpacto()) {
                camaraJuego.agregarTemblor(TEMBLOR_IMPACTO_AEGIS);
                if (GestorRed.obtener().esSesionMultiplayer()) {
                    Vector2 c = aegis.getCentro();
                    GestorRed.obtener().enviar(ProtocoloRed.habilidad(
                        "AEGIS09", "Q_IMPACTO", c.x, c.y, 0f, 0f
                    ));
                }
            }

            float vibracionImpactoShift = aegis.consumirVibracionImpactoShift();
            if (vibracionImpactoShift > 0f) {
                camaraJuego.agregarTemblor(vibracionImpactoShift);
            }
        }
    }

    private void actualizarDistorsionDestello() {
        EfectoDestello efecto = mundoJuego.getEfectoDestelloActivo();

        if (efecto == null) {
            efectoDistorsionTemporal.limpiarDestellos();
            return;
        }

        int anchoPantalla = Gdx.graphics.getWidth();
        int altoPantalla = Gdx.graphics.getHeight();

        if (anchoPantalla <= 0 || altoPantalla <= 0) {
            efectoDistorsionTemporal.limpiarDestellos();
            return;
        }

        OrthographicCamera camara = camaraJuego.getCamara();

        posicionOrigenPantalla.set(efecto.getOrigenX(), efecto.getOrigenY(), 0f);
        camara.project(posicionOrigenPantalla);

        posicionDestinoPantalla.set(efecto.getDestinoX(), efecto.getDestinoY(), 0f);
        camara.project(posicionDestinoPantalla);

        efectoDistorsionTemporal.configurarDestellos(
            posicionOrigenPantalla.x / anchoPantalla,
            posicionOrigenPantalla.y / altoPantalla,
            posicionDestinoPantalla.x / anchoPantalla,
            posicionDestinoPantalla.y / altoPantalla,
            efecto.getProgreso(),
            efecto.getIntensidad()
        );
    }

    private void actualizarDistorsionRebobinado() {
        int anchoPantalla = Gdx.graphics.getWidth();
        int altoPantalla = Gdx.graphics.getHeight();

        if (anchoPantalla <= 0 || altoPantalla <= 0) {
            efectoDistorsionTemporal.limpiarPreparacionRebobinado();
            efectoDistorsionTemporal.limpiarEjecucionRebobinado();
            return;
        }

        OrthographicCamera camara = camaraJuego.getCamara();

        if (mundoJuego.getJugador() instanceof Kairax
                && ((Kairax) mundoJuego.getJugador()).estaPreparandoRebobinado()) {
            Kairax jugador = (Kairax) mundoJuego.getJugador();
            Vector2 centro = jugador.getCentro();
            posicionPreparacionPantalla.set(centro.x, centro.y, 0f);
            camara.project(posicionPreparacionPantalla);

            efectoDistorsionTemporal.configurarPreparacionRebobinado(
                posicionPreparacionPantalla.x / anchoPantalla,
                posicionPreparacionPantalla.y / altoPantalla,
                jugador.getProgresoPreparacionRebobinado(),
                1f
            );

            efectoDistorsionTemporal.limpiarEjecucionRebobinado();
            return;
        }

        efectoDistorsionTemporal.limpiarPreparacionRebobinado();

        EfectoRebobinado efecto = mundoJuego.getEfectoRebobinadoActivo();
        if (efecto == null) {
            efectoDistorsionTemporal.limpiarEjecucionRebobinado();
            return;
        }

        posicionOrigenRebobinadoPantalla.set(efecto.getOrigenX(), efecto.getOrigenY(), 0f);
        camara.project(posicionOrigenRebobinadoPantalla);

        posicionDestinoRebobinadoPantalla.set(efecto.getDestinoX(), efecto.getDestinoY(), 0f);
        camara.project(posicionDestinoRebobinadoPantalla);

        efectoDistorsionTemporal.configurarEjecucionRebobinado(
            posicionOrigenRebobinadoPantalla.x / anchoPantalla,
            posicionOrigenRebobinadoPantalla.y / altoPantalla,
            posicionDestinoRebobinadoPantalla.x / anchoPantalla,
            posicionDestinoRebobinadoPantalla.y / altoPantalla,
            efecto.getProgresoOndaOrigen(),
            efecto.getIntensidadOndaOrigen(),
            efecto.getProgresoOndaDestino(),
            efecto.getIntensidadOndaDestino()
        );
    }

    private void dibujarEscenarioYJugador() {
        escenario.dibujar(batch, camaraJuego.getCamara());

        Nave jugador = mundoJuego.getJugador();
        ShaderProgram shaderAnterior = batch.getShader();
        ShaderProgram shaderAegis = null;

        if (jugador instanceof Aegis09) {
            shaderAegis = ((Aegis09) jugador).obtenerShaderSobrecarga();
            if (shaderAegis != null) {
                batch.setShader(shaderAegis);
            }
        }

        batch.begin();
        jugador.dibujar(batch);
        batch.end();

        if (shaderAegis != null) {
            batch.setShader(shaderAnterior);
        }
    }

    private void dibujarElementosDelMundo() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (escenario != null) {
            escenario.dibujarParedes(shapeRenderer);
        }
        mundoJuego.dibujarFilled(shapeRenderer);
        shapeRenderer.end();

        batch.begin();
        mundoJuego.dibujarSprites(batch);
        batch.end();
    }

    private void dibujarEfectos() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        mundoJuego.dibujarLine(shapeRenderer);
        if (mundoJuego.getJugador() instanceof Kairax) {
            ((Kairax) mundoJuego.getJugador()).dibujarPreparacionRebobinado(shapeRenderer);
        }
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void dibujarAparicionJugador() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        mundoJuego.getJugador().dibujarAparicion(shapeRenderer);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void dibujarVinetado() {
        OrthographicCamera camaraUI = camaraJuego.getCamaraUI();
        batch.setProjectionMatrix(camaraUI.combined);
        efectoVinetado.dibujar(batch, camaraUI, VISTA_ANCHO, VISTA_ALTO);
    }

    private void dibujarHUD() {
        if (secuenciaMuerte != null && secuenciaMuerte.estaActiva()) {
            return;
        }

        float alphaHUD = overlayPausa != null ? overlayPausa.getAlphaHUD() : 1f;
        if (alphaHUD <= 0.005f) {
            return;
        }

        OrthographicCamera camaraUI = (OrthographicCamera) stageUI.getCamera();
        batch.setProjectionMatrix(camaraUI.combined);

        batch.begin();
        batch.setColor(1f, 1f, 1f, alphaHUD);

        nuevoHUD.dibujar(batch, camaraUI);

        batch.setProjectionMatrix(camaraUI.combined);
        mundoJuego.dibujarBarraVidaNucleoUI(batch, camaraUI, alphaHUD);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void dibujarTransicion() {
        OrthographicCamera camaraUI = (OrthographicCamera) stageUI.getCamera();
        batch.setProjectionMatrix(camaraUI.combined);
        efectoTransicion.dibujar(batch, camaraUI, camaraUI.viewportWidth, camaraUI.viewportHeight);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (camaraJuego != null) {
            camaraJuego.redimensionar(width, height);
        }
        if (capturadorEscena != null) {
            capturadorEscena.redimensionar();
        }
        if (stageUI != null) {
            stageUI.getViewport().update(width, height, true);
        }
        if (controlesTactilesHUD != null) {
            controlesTactilesHUD.reubicarSegunViewport();
        }
    }

    @Override public void pause() {}

    @Override
    public void resume() {
        primerFrameRenderizado = false;
        if (camaraJuego != null
                && mundoJuego != null
                && mundoJuego.getJugador() != null) {
            camaraJuego.centrarEn(mundoJuego.getJugador().getCentro());
        }
    }

    @Override public void hide() {}

    @Override
    public void dispose() {
        if (nuevoHUD != null) nuevoHUD.dispose();
        if (controlesTactilesHUD != null) controlesTactilesHUD.dispose();
        if (chatPartidaHUD != null) chatPartidaHUD.dispose();
        if (overlayPausa != null) overlayPausa.dispose();
        if (secuenciaInicio != null) secuenciaInicio.dispose();
        if (avisoNucleo != null) avisoNucleo.dispose();
        if (secuenciaVictoria != null) secuenciaVictoria.dispose();
        if (secuenciaMuerte != null) secuenciaMuerte.dispose();

        if (shapeRenderer != null) shapeRenderer.dispose();
        if (batch != null) batch.dispose();

        if (escenario != null) escenario.dispose();
        if (mundoJuego != null) mundoJuego.dispose();

        if (efectoVinetado != null) efectoVinetado.dispose();
        if (efectoTransicion != null) efectoTransicion.dispose();
        if (efectoDistorsionTemporal != null) efectoDistorsionTemporal.dispose();

        if (capturadorEscena != null) capturadorEscena.dispose();
        if (compositorEscena != null) compositorEscena.dispose();

        if (stageUI != null) stageUI.dispose();
        if (fontUI != null) fontUI.dispose();
    }
}