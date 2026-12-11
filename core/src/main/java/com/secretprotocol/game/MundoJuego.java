package com.secretprotocol.game;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.naves.aegis09.Aegis09;
import com.secretprotocol.naves.kairax.Kairax;
import com.secretprotocol.naves.seraphm12.Seraphm12;
import com.secretprotocol.net.AliadoRemoto;
import com.secretprotocol.net.EstadoJugadorRemoto;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.net.ProtocoloRed;
import com.secretprotocol.utilities.ConfiguracionJuego;
import com.secretprotocol.utilities.GestorMusica;
import com.secretprotocol.utilities.GestorSonido;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public class MundoJuego {

    private static final String CAPA_JUGADOR = "jugador";
    private static final String CAPA_OBJETIVOS = "objetivos";
    private static final String OBJETO_NUCLEO = "Nucleo";

    private static final float TAMANIO_NAVE = 70f;
    private static final float TIEMPO_RESPAWN_COOP = 3.0f;
    private static final int CHECKPOINT_TELEPORT_FINAL = 5;

    private static final float RESPALDO_X = 2380f;
    private static final float RESPALDO_Y = 1519f;

    // Límites de partículas y margen de cámara para evitar caídas de FPS en Android
    private static final int MAX_IMPACTOS_SIMULTANEOS =
        (Gdx.app != null && Gdx.app.getType() == Application.ApplicationType.Android) ? 48 : 128;
    private static final int MAX_EXPLOSIONES_SIMULTANEAS =
        (Gdx.app != null && Gdx.app.getType() == Application.ApplicationType.Android) ? 24 : 64;
    private static final float MARGEN_CULLING_CAMARA = 260f;

    private final Escenario escenario;
    private final Nave jugador;
    private final ControladorJugador controladorJugador;
    private final EfectoMelee efectoMelee;
    private final GestorProyectiles gestorProyectiles;
    private final SistemaColisiones sistemaColisiones;
    private final GestorCheckpoints gestorCheckpoints;

    private final SistemaExplosiones sistemaExplosiones =
        new SistemaExplosiones();

    private final Array<Enemigo> enemigos =
        new Array<>(false, 1024);

    private final Array<Enemigo> enemigosColision =
        new Array<>(false, 1050);

    private final Array<EfectoExplosion> efectosExplosion =
        new Array<>(false, 64);

    private final Array<EfectoImpacto> efectosImpacto =
        new Array<>(false, 128);

    private final Array<EfectoDestello> efectosDestello =
        new Array<>(false, 8);

    private final Array<EfectoRebobinado> efectosRebobinado =
        new Array<>(false, 8);

    private final GestorEncuentros gestorEncuentros;

    private EnemigoNucleo nucleo;
    private boolean nucleoDestruido;
    private boolean asaltoDetenido;

    private boolean jefeMegaArtilleroAparecido;
    private boolean jefeMegaArtilleroDerrotado;
    private boolean musicaJefeActivada;

    // --- Multijugador cooperativo (hasta 4 jugadores: 1 local + 3 remotos) ---
    private final Map<Integer, AliadoRemoto> aliadosRemotos = new HashMap<>();
    private BitmapFont fontAliado;
    private float temporizadorEnvioRed = 0f;
    private float temporizadorPosicionesEnemigos = 0f;
    private float temporizadorEstadoPuertas = 0f;
    private long siguienteIdProyectilEnemigo = 1L;
    private final Set<String> proyectilesEnemigosImpactadosLocal = new HashSet<>();
    private final Map<String, Vector2> objetivosPosicionEnemigos = new HashMap<>();
    private float temporizadorNucleoRed = 0f;
    private float temporizadorRespawnCoop = 0f;
    private boolean estadoCaidoEnviado = false;
    private boolean meleePresionadoAnterior = false;
    private int ultimoOrdenCheckpointSincronizado = -1;
    private boolean teleportCheckpoint5Ejecutado = false;
    private final Vector2 dirDisparoRemotoTemp = new Vector2();
    private final Vector2 vectorTempAegis = new Vector2();
    private final Rectangle vistaCamaraTemp = new Rectangle();

    public MundoJuego(Escenario escenario) {
        this(escenario, null);
    }

    public MundoJuego(Escenario escenario, DatosCheckpoint checkpointInicial) {

        this.escenario = escenario;
        this.gestorCheckpoints = new GestorCheckpoints(escenario.getMapa());

        Vector2 centro;

        if (checkpointInicial != null && !ConfiguracionJuego.esCompetitivo()) {

            gestorCheckpoints.seleccionarPorOrden(
                checkpointInicial.getOrden()
            );
            ultimoOrdenCheckpointSincronizado = checkpointInicial.getOrden();

            centro = new Vector2(
                checkpointInicial.getSpawnX(),
                checkpointInicial.getSpawnY()
            );

        } else {

            centro = leerPuntoReaparicion();
        }

        float spawnX = centro.x - TAMANIO_NAVE / 2f;
        float spawnY = centro.y - TAMANIO_NAVE / 2f;

        if ("SERAPHM12".equals(ConfiguracionJuego.naveSeleccionada)) {

            jugador = new Seraphm12(spawnX, spawnY);

        } else if ("AEGIS09".equals(ConfiguracionJuego.naveSeleccionada)) {

            jugador = new Aegis09(spawnX, spawnY);

        } else {

            jugador = new Kairax(spawnX, spawnY);
        }

        controladorJugador = new ControladorJugador();
        efectoMelee = new EfectoMelee();
        gestorProyectiles = new GestorProyectiles();
        sistemaColisiones = new SistemaColisiones();

        gestorEncuentros = new GestorEncuentros(
            escenario,
            enemigos,
            efectosExplosion
        );

        nucleo = leerNucleoTiled();

        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer()) {
            fontAliado = new BitmapFont();
            for (Map.Entry<Integer, EstadoJugadorRemoto> entry : red.getMapaRemotos().entrySet()) {
                aliadosRemotos.put(entry.getKey(), new AliadoRemoto(entry.getValue().nave));
            }
        }
    }

    private void registrarImpactoLimitado(Vector2 pos, boolean golpeFinal) {
        if (efectosImpacto.size >= MAX_IMPACTOS_SIMULTANEOS) {
            efectosImpacto.removeIndex(0);
        }
        efectosImpacto.add(new EfectoImpacto(pos, golpeFinal));
    }

    private void registrarExplosionLimitada(Vector2 pos) {
        if (efectosExplosion.size >= MAX_EXPLOSIONES_SIMULTANEAS) {
            efectosExplosion.removeIndex(0);
        }
        efectosExplosion.add(new EfectoExplosion(pos));
    }

    private void actualizarRectanguloCamara(Viewport viewport) {
        if (viewport == null || viewport.getCamera() == null) {
            Vector2 c = jugador.getCentro();
            vistaCamaraTemp.set(c.x - 1100f, c.y - 750f, 2200f, 1500f);
            return;
        }
        float cx = viewport.getCamera().position.x;
        float cy = viewport.getCamera().position.y;
        float halfW = (viewport.getWorldWidth() * 0.5f) + MARGEN_CULLING_CAMARA;
        float halfH = (viewport.getWorldHeight() * 0.5f) + MARGEN_CULLING_CAMARA;
        vistaCamaraTemp.set(cx - halfW, cy - halfH, halfW * 2f, halfH * 2f);
    }

    private boolean estaEnCamara(float x, float y, float w, float h) {
        return x + w >= vistaCamaraTemp.x
            && x <= vistaCamaraTemp.x + vistaCamaraTemp.width
            && y + h >= vistaCamaraTemp.y
            && y <= vistaCamaraTemp.y + vistaCamaraTemp.height;
    }

    private boolean estaPuntoEnCamara(float x, float y, float margen) {
        return x + margen >= vistaCamaraTemp.x
            && x - margen <= vistaCamaraTemp.x + vistaCamaraTemp.width
            && y + margen >= vistaCamaraTemp.y
            && y - margen <= vistaCamaraTemp.y + vistaCamaraTemp.height;
    }

    private AliadoRemoto obtenerOCrearAliadoVisual(int idJugador, String nave) {
        AliadoRemoto visual = aliadosRemotos.get(idJugador);
        if (visual == null) {
            visual = new AliadoRemoto(nave != null ? nave : "KAIRAX");
            aliadosRemotos.put(idJugador, visual);
        }
        return visual;
    }

    private Vector2 leerPuntoReaparicion() {

        if (escenario.getMapa() == null) {
            return new Vector2(RESPALDO_X, RESPALDO_Y);
        }

        MapLayer capa =
            escenario.getMapa().getLayers().get(CAPA_JUGADOR);

        if (capa == null) {
            return new Vector2(RESPALDO_X, RESPALDO_Y);
        }

        for (MapObject objeto : capa.getObjects()) {

            if (objeto instanceof PointMapObject) {
                return new Vector2(
                    ((PointMapObject) objeto).getPoint()
                );
            }

            if (objeto instanceof RectangleMapObject) {

                Rectangle r =
                    ((RectangleMapObject) objeto).getRectangle();

                return new Vector2(
                    r.x + r.width / 2f,
                    r.y + r.height / 2f
                );
            }
        }

        return new Vector2(RESPALDO_X, RESPALDO_Y);
    }

    private EnemigoNucleo leerNucleoTiled() {

        if (escenario.getMapa() == null) {
            return null;
        }

        MapLayer capa =
            escenario.getMapa().getLayers().get(CAPA_OBJETIVOS);

        if (capa == null) {
            return null;
        }

        for (MapObject objeto : capa.getObjects()) {

            if (!OBJETO_NUCLEO.equals(objeto.getName())) {
                continue;
            }

            if (!(objeto instanceof RectangleMapObject)) {
                return null;
            }

            Rectangle rectangulo =
                ((RectangleMapObject) objeto).getRectangle();

            return new EnemigoNucleo(
                rectangulo.x,
                rectangulo.y,
                rectangulo.width,
                rectangulo.height
            );
        }

        return null;
    }

    public void actualizar(
            float delta,
            Viewport viewport,
            CamaraJuego camaraJuego) {

        actualizar(delta, viewport, camaraJuego, false);
    }

    public void actualizar(
            float delta,
            Viewport viewport,
            CamaraJuego camaraJuego,
            boolean bloquearJugador) {

        actualizarRectanguloCamara(viewport);

        // Pasar el centro real de la nave para proyectar el apuntado táctil
        controladorJugador.actualizar(viewport, jugador.getCentro());

        actualizarListaColisiones();

        int proyectilesAntesJugador = gestorProyectiles.getProyectiles().size;

        if (bloquearJugador) {

            jugador.actualizarSoloAparicion(delta);

        } else {

            jugador.actualizar(
                delta,
                gestorProyectiles,
                escenario,
                enemigosColision,
                controladorJugador
            );

            enviarDisparosNuevosJugador(proyectilesAntesJugador);
            enviarHabilidadesActivasJugador();
        }

        if (jugador.consumirEventoExplosionMuerte()
                && camaraJuego != null) {

            camaraJuego.agregarTemblor(0.65f);
        }

        if (gestorCheckpoints != null
                && !isJugadorMuerto()
                && !ConfiguracionJuego.esCompetitivo()) {

            gestorCheckpoints.actualizar(jugador.getCentro());
            sincronizarCheckpointSiCambio();
        }

        actualizarEfectosDestello(delta);
        actualizarEfectosRebobinado(delta);

        float factorTiempoEnemigos = obtenerFactorTiempoEnemigosCooperativo();

        efectoMelee.actualizar(
            delta,
            jugador.getMelee(),
            jugador.getCentro()
        );

        gestorProyectiles.actualizar(
            delta,
            escenario,
            factorTiempoEnemigos
        );

        actualizarEncuentrosSincronizados(delta);
        evitarEncierroEnPuertas();

        actualizarEnemigos(
            delta,
            factorTiempoEnemigos,
            camaraJuego
        );

        GestorRed redPuertas = GestorRed.obtener();
        gestorEncuentros.actualizarDespuesDeEnemigos(
            !redPuertas.esSesionMultiplayer() || redPuertas.isEsHost()
        );

        actualizarExplosiones(delta);
        actualizarEfectosImpacto(delta);

        actualizarListaColisiones();

        sistemaColisiones.actualizar(
            gestorProyectiles,
            enemigosColision,
            jugador,
            escenario
        );

        gestorProyectiles.resolverColisionesProyectiles();
        registrarProyectilesEnemigosImpactadosLocal();

        actualizarNucleo(delta, camaraJuego);

        actualizarRedCooperativa(delta, camaraJuego);
    }

    private void sincronizarCheckpointSiCambio() {
        if (gestorCheckpoints == null) return;
        DatosCheckpoint actual = gestorCheckpoints.getCheckpointActual();
        if (actual == null) return;

        int orden = actual.getOrden();
        if (orden <= ultimoOrdenCheckpointSincronizado) {
            return;
        }

        ultimoOrdenCheckpointSincronizado = orden;
        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer()) {
            red.enviar(ProtocoloRed.checkpointAlcanzado(
                orden, actual.getSpawnX(), actual.getSpawnY()
            ));

            if (orden == CHECKPOINT_TELEPORT_FINAL && !teleportCheckpoint5Ejecutado) {
                teleportCheckpoint5Ejecutado = true;
                if (red.isEsHost()) {
                    red.enviar(ProtocoloRed.teleportCheckpoint(
                        orden, actual.getSpawnX(), actual.getSpawnY()
                    ));
                    teletransportarJugadorLocalACheckpoint(
                        actual.getSpawnX(), actual.getSpawnY()
                    );
                }
            }
        }
    }

    private void teletransportarJugadorLocalACheckpoint(float centroX, float centroY) {
        GestorRed red = GestorRed.obtener();
        int indicePiloto = Math.max(0, red.getMiIdJugador() - 1);
        float angulo = indicePiloto * 90f;
        float radio = 52f;

        float offsetX = MathUtils.cosDeg(angulo) * radio;
        float offsetY = MathUtils.sinDeg(angulo) * radio;

        float destinoCentroX = centroX + offsetX;
        float destinoCentroY = centroY + offsetY;

        if (!escenario.cabe(destinoCentroX, destinoCentroY, TAMANIO_NAVE * 0.45f)) {
            destinoCentroX = centroX;
            destinoCentroY = centroY;
        }

        float posX = destinoCentroX - TAMANIO_NAVE / 2f;
        float posY = destinoCentroY - TAMANIO_NAVE / 2f;

        if (jugador.getSalud().getVidaActual() <= 0f || jugador.isDestruida()) {
            revivirJugadorLocalEn(posX, posY);
        } else {
            jugador.getPosicion().set(posX, posY);
            jugador.getVelocidad().setZero();
        }
    }

    private float obtenerFactorTiempoEnemigosCooperativo() {
        float factor = jugador.getFactorTiempoEnemigos();
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer()) return factor;
        for (EstadoJugadorRemoto remoto : red.getMapaRemotos().values()) {
            if (remoto != null && remoto.conectado && remoto.inicializado
                    && "KAIRAX".equals(remoto.nave)
                    && remoto.tiempoDistorsionKairax > 0f) {
                factor = Math.min(factor, 0.25f);
            }
        }
        return factor;
    }

    private void actualizarEncuentrosSincronizados(float delta) {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer()) {
            gestorEncuentros.actualizarAntesDeEnemigos(delta, jugador, nucleo, true, true);
            return;
        }

        if (red.isEsHost()) {
            detectarYPublicarZona(jugador.getCentro().x, jugador.getCentro().y);
            if (!jugador.isDestruida()) {
                gestorEncuentros.activarEncuentroNucleoSiDentro(jugador.getCentro());
            }
            gestorEncuentros.actualizarZonasPuertaParaJugador(
                "local", jugador.getCentro(), !jugador.isDestruida()
            );

            for (Map.Entry<Integer, EstadoJugadorRemoto> entradaRemota : red.getMapaRemotos().entrySet()) {
                EstadoJugadorRemoto remoto = entradaRemota.getValue();
                if (remoto.conectado && remoto.inicializado && !remoto.caido) {
                    float rx = remoto.posicionActual.x + TAMANIO_NAVE / 2f;
                    float ry = remoto.posicionActual.y + TAMANIO_NAVE / 2f;
                    detectarYPublicarZona(rx, ry);
                    gestorEncuentros.activarEncuentroNucleoSiDentro(new Vector2(rx, ry));
                    gestorEncuentros.actualizarZonasPuertaParaJugador(
                        "remoto_" + entradaRemota.getKey(),
                        new Vector2(rx, ry), true
                    );
                } else {
                    gestorEncuentros.actualizarZonasPuertaParaJugador(
                        "remoto_" + entradaRemota.getKey(),
                        new Vector2(), false
                    );
                }
            }

            gestorEncuentros.actualizarAntesDeEnemigos(
                delta, jugador, nucleo, false, true
            );
        } else {
            gestorEncuentros.actualizarAntesDeEnemigos(
                delta, jugador, nucleo, false, false
            );
        }
    }

    private void detectarYPublicarZona(float x, float y) {
        String nombreZona = gestorEncuentros.obtenerZonaEn(new Vector2(x, y));
        if (nombreZona == null) {
            return;
        }

        if (gestorEncuentros.activarZona(nombreZona)) {
            GestorRed.obtener().enviar(ProtocoloRed.zonaTrigger(nombreZona));
        }
    }

    private void evitarEncierroEnPuertas() {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer() || isJugadorMuerto()) return;

        boolean atascadoEnPuerta = !escenario.cabe(
            jugador.getCentro().x,
            jugador.getCentro().y,
            20f
        );

        if (atascadoEnPuerta) {
            for (EstadoJugadorRemoto r : red.getMapaRemotos().values()) {
                if (r.conectado && r.inicializado && !r.caido) {
                    jugador.getPosicion().set(r.posicionActual);
                    jugador.getVelocidad().setZero();
                    break;
                }
            }
        }
    }

    private void enviarDisparosNuevosJugador(int indiceInicio) {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer()) {
            return;
        }

        Array<Proyectil> lista = gestorProyectiles.getProyectiles();
        for (int i = indiceInicio; i < lista.size; i++) {
            Proyectil p = lista.get(i);
            if (p != null && !p.isEsEnemigo() && !p.isDestruido()) {
                red.enviar(ProtocoloRed.disparo(
                    p.getPosicion().x,
                    p.getPosicion().y,
                    p.getDireccion().x,
                    p.getDireccion().y,
                    p.getVelocidad(),
                    p.getTamanio(),
                    p.getDanio(),
                    p.isExplosivo(),
                    p.isUsarSpriteAliado(),
                    p.isAtraviesaProyectiles(),
                    ConfiguracionJuego.naveSeleccionada,
                    p.getObjetivoDirigido() != null
                        ? (p.getObjetivoDirigido() == nucleo ? "NUCLEO_PRINCIPAL" : p.getObjetivoDirigido().getIdRed())
                        : "",
                    p.getVelocidadGiro()
                ));
            }
        }
    }

    private void enviarHabilidadesActivasJugador() {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer() || isJugadorMuerto()) return;

        String nave = ConfiguracionJuego.naveSeleccionada;
        float x = jugador.getPosicion().x;
        float y = jugador.getPosicion().y;
        float dx = jugador.getDireccion().x;
        float dy = jugador.getDireccion().y;

        if (controladorJugador.solicitaHabilidadQ()) {
            red.enviar(ProtocoloRed.habilidad(nave, "Q", x, y, dx, dy));
        }
        if (controladorJugador.solicitaHabilidadE()
                && !"KAIRAX".equals(nave)) {
            red.enviar(ProtocoloRed.habilidad(nave, "E", x, y, dx, dy));
        }
        if (controladorJugador.solicitaHabilidadShift()
                && !"KAIRAX".equals(nave)) {
            red.enviar(ProtocoloRed.habilidad(nave, "SHIFT", x, y, dx, dy));
        }
        boolean meleePresionado = controladorJugador.solicitaMelee();
        if (meleePresionado && !meleePresionadoAnterior) {
            red.enviar(ProtocoloRed.habilidad(nave, "MELEE", x, y, dx, dy));
        }
        meleePresionadoAnterior = meleePresionado;
    }

    private void actualizarRedCooperativa(float delta, CamaraJuego camaraJuego) {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer()) {
            return;
        }

        Map<Integer, EstadoJugadorRemoto> mapaRemotos = red.getMapaRemotos();

        if (red.isEsHost()) {
            temporizadorPosicionesEnemigos += delta;
            if (temporizadorPosicionesEnemigos >= 0.05f) {
                temporizadorPosicionesEnemigos = 0f;
                enviarPosicionesEnemigos(red);
                red.enviar(ProtocoloRed.enemigoProyectiles(serializarProyectilesEnemigos()));
            }
            temporizadorEstadoPuertas += delta;
            if (temporizadorEstadoPuertas >= 0.20f) {
                temporizadorEstadoPuertas = 0f;
                red.enviar(ProtocoloRed.puertasEstado(escenario.serializarEstadoPuertas()));
            }
        }

        String msg;
        while ((msg = red.siguienteMensaje()) != null) {
            int idOrigen = ProtocoloRed.extraerIdOrigen(msg);
            String[] p = ProtocoloRed.dividir(msg);
            if (p.length == 0) continue;

            EstadoJugadorRemoto estadoRemoto = idOrigen > 0 ? mapaRemotos.get(idOrigen) : null;
            if (estadoRemoto == null && idOrigen > 0 && !ProtocoloRed.SALIR.equals(p[0])) {
                estadoRemoto = new EstadoJugadorRemoto(idOrigen);
                estadoRemoto.conectado = true;
                mapaRemotos.put(idOrigen, estadoRemoto);
            }

            switch (p[0]) {
                case ProtocoloRed.ESTADO:
                    if (estadoRemoto != null && p.length >= 17) {
                        try {
                            float rx = Float.parseFloat(p[1]);
                            float ry = Float.parseFloat(p[2]);
                            float rangulo = Float.parseFloat(p[3]);
                            boolean rmov = "1".equals(p[4]);
                            float rvida = Float.parseFloat(p[5]);
                            float rvidaMax = Float.parseFloat(p[6]);
                            String rnave = p[7];
                            float rdespY = Float.parseFloat(p[8]);
                            float rescala = Float.parseFloat(p[9]);
                            float ralpha = Float.parseFloat(p[10]);
                            boolean rvisible = "1".equals(p[11]);
                            int rmodoShader = Integer.parseInt(p[12]);
                            float rintShader = Float.parseFloat(p[13]);
                            boolean rmatrizAegis = "1".equals(p[14]);
                            float rdistKairax = Float.parseFloat(p[15]);
                            boolean rprepReb = "1".equals(p[16]);
                            boolean rOculto = p.length >= 21 && "1".equals(p[17]);
                            boolean rSenelo = p.length >= 21 && "1".equals(p[18]);
                            float rSeneloX = p.length >= 21 ? Float.parseFloat(p[19]) : 0f;
                            float rSeneloY = p.length >= 21 ? Float.parseFloat(p[20]) : 0f;

                            estadoRemoto.actualizarRed(
                                rx, ry, rangulo, rmov, rvida, rvidaMax, rnave,
                                rdespY, rescala, ralpha, rvisible,
                                rmodoShader, rintShader, rmatrizAegis,
                                rdistKairax, rprepReb, rOculto, rSenelo,
                                rSeneloX, rSeneloY
                            );
                            obtenerOCrearAliadoVisual(idOrigen, rnave);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.NAVE:
                    if (estadoRemoto != null && p.length >= 2) {
                        estadoRemoto.nave = p[1];
                        obtenerOCrearAliadoVisual(idOrigen, p[1]);
                    }
                    break;

                case ProtocoloRed.CHECKPOINT_ALCANZADO:
                    if (p.length >= 4 && !ConfiguracionJuego.esCompetitivo()) {
                        try {
                            int ordenCp = Integer.parseInt(p[1]);
                            float cpX = Float.parseFloat(p[2]);
                            float cpY = Float.parseFloat(p[3]);

                            if (ordenCp > ultimoOrdenCheckpointSincronizado) {
                                ultimoOrdenCheckpointSincronizado = ordenCp;
                                if (gestorCheckpoints != null) {
                                    gestorCheckpoints.seleccionarPorOrden(ordenCp);
                                }
                            }

                            if (ordenCp == CHECKPOINT_TELEPORT_FINAL
                                    && !teleportCheckpoint5Ejecutado
                                    && red.isEsHost()) {
                                teleportCheckpoint5Ejecutado = true;
                                red.enviar(ProtocoloRed.teleportCheckpoint(ordenCp, cpX, cpY));
                                teletransportarJugadorLocalACheckpoint(cpX, cpY);
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.TELEPORT_CHECKPOINT:
                    if (p.length >= 4 && !ConfiguracionJuego.esCompetitivo()) {
                        try {
                            int ordenCp = Integer.parseInt(p[1]);
                            float cpX = Float.parseFloat(p[2]);
                            float cpY = Float.parseFloat(p[3]);

                            if (ordenCp > ultimoOrdenCheckpointSincronizado) {
                                ultimoOrdenCheckpointSincronizado = ordenCp;
                                if (gestorCheckpoints != null) {
                                    gestorCheckpoints.seleccionarPorOrden(ordenCp);
                                }
                            }

                            teleportCheckpoint5Ejecutado = true;
                            teletransportarJugadorLocalACheckpoint(cpX, cpY);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.DISPARO:
                    if (p.length >= 11) {
                        try {
                            float dx = Float.parseFloat(p[1]);
                            float dy = Float.parseFloat(p[2]);
                            float dirX = Float.parseFloat(p[3]);
                            float dirY = Float.parseFloat(p[4]);
                            float vel = Float.parseFloat(p[5]);
                            float tam = Float.parseFloat(p[6]);
                            float danio = Float.parseFloat(p[7]);
                            boolean esExplosivo = "1".equals(p[8]);
                            boolean usarSpriteAliado = "1".equals(p[9]);
                            boolean atraviesa = "1".equals(p[10]);

                            dirDisparoRemotoTemp.set(dirX, dirY).nor();

                            String objetivoId = p.length >= 13 ? p[12] : "";
                            float giro = p.length >= 14 ? Float.parseFloat(p[13]) : 0f;
                            Enemigo objetivoDirigido = objetivoId.isEmpty() ? null : buscarEnemigoPorId(objetivoId);
                            if (objetivoDirigido != null && giro > 0f && !esExplosivo) {
                                gestorProyectiles.dispararDirigido(
                                    dx, dy, dirDisparoRemotoTemp, vel, tam, danio,
                                    1100f, atraviesa, objetivoDirigido, giro
                                );
                            } else if (esExplosivo) {
                                gestorProyectiles.dispararExplosivo(
                                    dx, dy, dirDisparoRemotoTemp, false, vel, tam,
                                    danio, false, 1100f, atraviesa, 35f, 85f, usarSpriteAliado
                                );
                            } else {
                                gestorProyectiles.disparar(
                                    dx, dy, dirDisparoRemotoTemp, false, vel, tam,
                                    danio, false, 1100f, atraviesa, usarSpriteAliado
                                );
                            }
                            String naveDisparo = p.length >= 12 ? p[11] : "KAIRAX";
                            GestorSonido.reproducir(
                                "SERAPHM12".equals(naveDisparo)
                                    ? GestorProyectiles.SONIDO_DISPARO_SERAPH
                                    : GestorProyectiles.SONIDO_DISPARO_KAIRAX,
                                0.55f,
                                1.0f
                            );
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.HABILIDAD:
                    if (p.length >= 7) {
                        try {
                            String naveHab = p[1];
                            String accion = p[2];
                            float x1 = Float.parseFloat(p[3]);
                            float y1 = Float.parseFloat(p[4]);
                            float x2 = Float.parseFloat(p[5]);
                            float y2 = Float.parseFloat(p[6]);

                            if ("MELEE".equals(accion)) {
                                Vector2 origenMelee = new Vector2(x1, y1);
                                Vector2 finMelee = new Vector2(x1, y1).mulAdd(
                                    new Vector2(x2, y2).nor(), 48f
                                );
                                efectosDestello.add(new EfectoDestello(origenMelee, finMelee));
                            } else if ("KAIRAX".equals(naveHab)) {
                                if ("DESTELLO".equals(accion)) {
                                    efectosDestello.add(new EfectoDestello(
                                        new Vector2(x1, y1),
                                        new Vector2(x2, y2)
                                    ));
                                } else if ("REBOBINADO".equals(accion)) {
                                    Array<Vector2> recRemoto = new Array<>(false, 2);
                                    recRemoto.add(new Vector2(x1, y1));
                                    recRemoto.add(new Vector2(x2, y2));
                                    efectosRebobinado.add(new EfectoRebobinado(
                                        recRemoto,
                                        new Vector2(x2, y2)
                                    ));
                                } else if ("Q".equals(accion)) {
                                    if (estadoRemoto != null) {
                                        estadoRemoto.tiempoDistorsionKairax = 6.0f
                                            + Math.max(0, red.getCantidadJugadores() - 1) * 1.0f;
                                    }
                                    if (camaraJuego != null) {
                                        camaraJuego.agregarTemblor(0.35f);
                                    }
                                }
                            } else if ("AEGIS09".equals(naveHab)) {
                                if ("Q".equals(accion) || "Q_IMPACTO".equals(accion)) {
                                    if ("Q_IMPACTO".equals(accion)) {
                                        registrarExplosionLimitada(new Vector2(x1, y1));
                                        if (idOrigen > 0) {
                                            obtenerOCrearAliadoVisual(idOrigen, "AEGIS09").iniciarImpactoQAegis(x1, y1);
                                        }
                                        if (red.isEsHost() && idOrigen > 0) {
                                            aplicarOndaQRemotaAegis(x1, y1);
                                        }
                                        if (camaraJuego != null) camaraJuego.agregarTemblor(0.65f);
                                    }
                                } else {
                                    Vector2 inicioAegis = new Vector2(x1, y1);
                                    Vector2 finAegis = new Vector2(x1, y1).mulAdd(
                                        new Vector2(x2, y2).nor(), 70f
                                    );
                                    efectosDestello.add(new EfectoDestello(inicioAegis, finAegis));
                                }
                            } else if ("SERAPHM12".equals(naveHab)) {
                                Vector2 inicio = new Vector2(x1, y1);
                                Vector2 fin = new Vector2(x1, y1).mulAdd(
                                    new Vector2(x2, y2).nor(), "SHIFT".equals(accion) ? 115f : 42f
                                );
                                if ("SHIFT".equals(accion)) {
                                    efectosDestello.add(new EfectoDestello(inicio, fin));
                                } else {
                                    registrarExplosionLimitada(inicio);
                                }
                            }
                            reproducirAudioHabilidadRemota(naveHab, accion);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ZONA_TRIGGER:
                    if (p.length >= 2 && !red.isEsHost()) {
                        gestorEncuentros.activarZona(p[1]);
                    }
                    break;

                case ProtocoloRed.ENEMIGO_SPAWN:
                    if (p.length >= 5 && !red.isEsHost()) {
                        try {
                            String idEnemigo = p[1];
                            String tipoEnemigo = p[2];
                            float ex = Float.parseFloat(p[3]);
                            float ey = Float.parseFloat(p[4]);
                            int tipoLista = p.length >= 6 ? Integer.parseInt(p[5]) : 0;
                            gestorEncuentros.agregarEnemigoRemoto(
                                idEnemigo, tipoEnemigo, ex, ey, tipoLista
                            );
                            objetivosPosicionEnemigos.put(
                                idEnemigo, new Vector2(ex, ey)
                            );
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ENEMIGO_DANIO_SOLICITADO:
                    if (red.isEsHost() && p.length >= 3) {
                        try {
                            float danio = Float.parseFloat(p[2]);
                            if (danio > 0f && danio <= 100000f) {
                                if ("NUCLEO_PRINCIPAL".equals(p[1])) {
                                    if (nucleo != null && !nucleoDestruido) {
                                        nucleo.recibirDanio(danio);
                                    }
                                } else {
                                    Enemigo objetivo = buscarEnemigoPorId(p[1]);
                                    if (objetivo != null && objetivo.estaActiva()) {
                                        if (p.length >= 5) {
                                            float empujeX = Float.parseFloat(p[3]);
                                            float empujeY = Float.parseFloat(p[4]);
                                            if (empujeX != 0f || empujeY != 0f) {
                                                objetivo.recibirDanio(danio, new Vector2(empujeX, empujeY));
                                            } else {
                                                objetivo.recibirDanio(danio);
                                            }
                                        } else {
                                            objetivo.recibirDanio(danio);
                                        }
                                    }
                                }
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ENEMIGO_EMPUJE_SOLICITADO:
                    if (red.isEsHost() && p.length >= 4) {
                        try {
                            Enemigo objetivo = buscarEnemigoPorId(p[1]);
                            if (objetivo != null && objetivo.estaActiva()) {
                                objetivo.recibirEmpujeAegisSinRed(new Vector2(
                                    Float.parseFloat(p[2]), Float.parseFloat(p[3])
                                ));
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ENEMIGO_ESTADO:
                    if (!red.isEsHost() && p.length >= 4) {
                        try {
                            float vida = Float.parseFloat(p[2]);
                            boolean activo = "1".equals(p[3]);
                            aplicarEstadoEnemigoRemoto(p[1], vida, activo);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ENEMIGO_POSICION:
                    if (!red.isEsHost() && p.length >= 4) {
                        try {
                            String idEnemigo = p[1];
                            float x = Float.parseFloat(p[2]);
                            float y = Float.parseFloat(p[3]);
                            Vector2 objetivo = objetivosPosicionEnemigos.get(idEnemigo);
                            if (objetivo == null) {
                                objetivo = new Vector2(x, y);
                                objetivosPosicionEnemigos.put(idEnemigo, objetivo);
                            } else {
                                objetivo.set(x, y);
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ENEMIGO_PROYECTILES:
                    if (!red.isEsHost() && p.length >= 2) {
                        gestorProyectiles.reemplazarProyectilesEnemigos(p[1], proyectilesEnemigosImpactadosLocal);
                    }
                    break;

                case ProtocoloRed.ENEMIGO_PROYECTIL_IMPACTO:
                    if (red.isEsHost() && p.length >= 2) {
                        String idImpactado = p[1];
                        Array<Proyectil> activos = gestorProyectiles.getProyectiles();
                        for (int i = 0; i < activos.size; i++) {
                            Proyectil bala = activos.get(i);
                            if (bala != null && idImpactado.equals(bala.getIdRed())) {
                                bala.destruir();
                                break;
                            }
                        }
                    }
                    break;

                case ProtocoloRed.PUERTAS_ESTADO:
                    if (!red.isEsHost() && p.length >= 2) {
                        escenario.aplicarEstadoPuertas(p[1]);
                    }
                    break;

                case ProtocoloRed.ENEMIGO_DANIO:
                    if (p.length >= 6) {
                        try {
                            int idx = Integer.parseInt(p[1]);
                            int tipoLista = Integer.parseInt(p[2]);
                            float ex = Float.parseFloat(p[3]);
                            float ey = Float.parseFloat(p[4]);
                            int danio = Integer.parseInt(p[5]);
                            aplicarDanioEnemigoRemoto(idx, tipoLista, ex, ey, danio);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.ENEMIGO_MUERTE:
                    if (p.length >= 5) {
                        try {
                            int idx = Integer.parseInt(p[1]);
                            int tipoLista = Integer.parseInt(p[2]);
                            float ex = Float.parseFloat(p[3]);
                            float ey = Float.parseFloat(p[4]);
                            aplicarMuerteEnemigoRemoto(idx, tipoLista, ex, ey);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.NUCLEO:
                    if (p.length >= 4) {
                        try {
                            boolean activado = "1".equals(p[1]);
                            int vidaNucleo = Integer.parseInt(p[2]);
                            boolean destruido = "1".equals(p[3]);
                            aplicarEstadoNucleoRemoto(activado, vidaNucleo, destruido);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.JUGADOR_CAIDO:
                    if (estadoRemoto != null && p.length >= 2) {
                        boolean caidoAhora = "1".equals(p[1]);
                        if (caidoAhora && !estadoRemoto.caido && camaraJuego != null) {
                            camaraJuego.agregarTemblor(0.55f);
                        }
                        estadoRemoto.caido = caidoAhora;
                    }
                    break;

                case ProtocoloRed.REAPARECER_COOP:
                    if (p.length >= 3) {
                        try {
                            float spawnX = Float.parseFloat(p[1]);
                            float spawnY = Float.parseFloat(p[2]);
                            revivirJugadorLocalEn(spawnX, spawnY);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;

                case ProtocoloRed.SALIR:
                    if (idOrigen == 1 || !red.isModoOnline()) {
                        red.cerrar();
                    } else if (idOrigen > 1) {
                        mapaRemotos.remove(idOrigen);
                        AliadoRemoto visualSalido = aliadosRemotos.remove(idOrigen);
                        if (visualSalido != null) {
                            visualSalido.dispose();
                        }
                    }
                    break;

                default:
                    break;
            }
        }

        aliadosRemotos.entrySet().removeIf(entry -> {
            if (!mapaRemotos.containsKey(entry.getKey())) {
                entry.getValue().dispose();
                return true;
            }
            return false;
        });

        for (Map.Entry<Integer, EstadoJugadorRemoto> entry : mapaRemotos.entrySet()) {
            EstadoJugadorRemoto r = entry.getValue();
            AliadoRemoto visual = obtenerOCrearAliadoVisual(entry.getKey(), r.nave);
            visual.actualizar(delta, r);
        }

        if (red.isEsHost()) {
            temporizadorNucleoRed += delta;
            if (temporizadorNucleoRed >= 0.15f) {
                temporizadorNucleoRed = 0f;
                int vidaNuc = (nucleo != null) ? (int) nucleo.getSalud().getVidaActual() : 0;
                red.enviar(ProtocoloRed.nucleo(
                    isEncuentroNucleoActivado(),
                    vidaNuc,
                    nucleoDestruido
                ));
            }
        }

        temporizadorEnvioRed += delta;
        if (temporizadorEnvioRed >= 0.033f) {
            temporizadorEnvioRed = 0f;

            float anguloLocal = jugador.getDireccion().angleDeg() - 90f;
            boolean moviendoLocal = controladorJugador.getDireccionMovimiento().len2() > 0.01f;

            int modoShiftAegis = 0;
            float intShiftAegis = 0f;
            boolean matrizAegis = false;
            float distKairax = 0f;
            boolean prepRebKairax = false;
            boolean ocultoAEnemigos = jugador instanceof OcultableAEnemigos
                && ((OcultableAEnemigos) jugador).estaOcultaAEnemigos();
            boolean seraphSeneloActivo = false;
            float seraphSeneloX = 0f;
            float seraphSeneloY = 0f;

            if (jugador instanceof Aegis09) {
                Aegis09 aegis = (Aegis09) jugador;
                modoShiftAegis = aegis.getModoShaderShift();
                intShiftAegis = aegis.getIntensidadShaderShift();
                matrizAegis = aegis.estaEActiva();
            } else if (jugador instanceof Kairax) {
                Kairax kairax = (Kairax) jugador;
                distKairax = kairax.getTiempoDistorsionRestante();
                prepRebKairax = kairax.estaPreparandoRebobinado();
            } else if (jugador instanceof Seraphm12) {
                com.secretprotocol.naves.seraphm12.HabilidadShiftSeraphm12 shift =
                    ((Seraphm12) jugador).getHabilidadShift();
                if (shift != null && shift.estaActivo()) {
                    seraphSeneloActivo = true;
                    seraphSeneloX = shift.getPosicionCentro().x;
                    seraphSeneloY = shift.getPosicionCentro().y;
                }
            }

            red.enviar(ProtocoloRed.estado(
                jugador.getPosicion().x,
                jugador.getPosicion().y,
                anguloLocal,
                moviendoLocal,
                jugador.getSalud().getVidaActual(),
                jugador.getSalud().getVidaMaxima(),
                ConfiguracionJuego.naveSeleccionada,
                jugador.getDesplazamientoVisualY(),
                jugador.getEscalaVisual(),
                jugador.getAlphaVisual(),
                jugador.debeDibujarNave(),
                modoShiftAegis,
                intShiftAegis,
                matrizAegis,
                distKairax,
                prepRebKairax,
                ocultoAEnemigos,
                seraphSeneloActivo,
                seraphSeneloX,
                seraphSeneloY
            ));
        }
    }

    private void enviarPosicionesEnemigos(GestorRed red) {
        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (enemigo != null && enemigo.estaActiva()
                    && enemigo.getIdRed() != null) {
                Vector2 pos = enemigo.getPosicion();
                red.enviar(ProtocoloRed.enemigoPosicion(
                    enemigo.getIdRed(), pos.x, pos.y
                ));
            }
        }

        Array<Enemigo> asalto = gestorEncuentros.getEnemigosAsalto();
        for (int i = 0; i < asalto.size; i++) {
            Enemigo enemigo = asalto.get(i);
            if (enemigo != null && enemigo.estaActiva()
                    && enemigo.getIdRed() != null) {
                Vector2 pos = enemigo.getPosicion();
                red.enviar(ProtocoloRed.enemigoPosicion(
                    enemigo.getIdRed(), pos.x, pos.y
                ));
            }
        }
    }

    public void actualizarReaparicionCooperativa(float delta) {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer()) return;
        gestionarReaparicionCooperativa(delta, red, red.getMapaRemotos());
    }

    private void gestionarReaparicionCooperativa(
            float delta,
            GestorRed red,
            Map<Integer, EstadoJugadorRemoto> mapaRemotos) {

        boolean localCaido = jugador.getSalud().getVidaActual() <= 0f;

        if (localCaido != estadoCaidoEnviado) {
            estadoCaidoEnviado = localCaido;
            red.enviar(ProtocoloRed.jugadorCaido(localCaido));
        }

        EstadoJugadorRemoto aliadoVivo = null;
        for (EstadoJugadorRemoto r : mapaRemotos.values()) {
            if (r.conectado && r.inicializado && !r.caido) {
                aliadoVivo = r;
                break;
            }
        }

        if (localCaido && aliadoVivo != null) {
            temporizadorRespawnCoop += delta;
            if (temporizadorRespawnCoop >= TIEMPO_RESPAWN_COOP) {
                temporizadorRespawnCoop = 0f;

                DatosCheckpoint cp = getCheckpointActual();
                if (cp != null) {
                    teletransportarJugadorLocalACheckpoint(
                        cp.getSpawnX(),
                        cp.getSpawnY()
                    );
                } else {
                    revivirJugadorLocalEn(
                        aliadoVivo.posicionActual.x,
                        aliadoVivo.posicionActual.y
                    );
                }

                red.enviar(ProtocoloRed.reaparecerCoop(
                    jugador.getPosicion().x,
                    jugador.getPosicion().y
                ));
                red.enviar(ProtocoloRed.jugadorCaido(false));
            }
        } else {
            temporizadorRespawnCoop = 0f;
        }
    }

    private void revivirJugadorLocalEn(float x, float y) {
        jugador.getPosicion().set(x, y);
        jugador.getVelocidad().setZero();
        jugador.getSalud().curar((int) jugador.getSalud().getVidaMaxima());
        jugador.getArmadura().actualizar(999f, true);
        jugador.activa = true;
        estadoCaidoEnviado = false;
    }

    private Enemigo buscarEnemigoPorId(String idRed) {
        if (idRed == null || idRed.isEmpty()) return null;
        if ("NUCLEO_PRINCIPAL".equals(idRed)) return nucleo;

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (enemigo != null && idRed.equals(enemigo.getIdRed())) return enemigo;
        }

        Array<Enemigo> asalto = gestorEncuentros.getEnemigosAsalto();
        for (int i = 0; i < asalto.size; i++) {
            Enemigo enemigo = asalto.get(i);
            if (enemigo != null && idRed.equals(enemigo.getIdRed())) return enemigo;
        }
        return null;
    }

    private void aplicarEstadoEnemigoRemoto(String idRed, float vida, boolean activo) {
        Enemigo enemigo = buscarEnemigoPorId(idRed);
        if (enemigo == null) return;

        boolean estabaActivo = enemigo.estaActiva();
        enemigo.sincronizarEstadoRed(vida, activo);
        if (!activo) {
            objetivosPosicionEnemigos.remove(idRed);
        }
        if (estabaActivo && !enemigo.estaActiva()) {
            registrarImpactoLimitado(enemigo.getCentro(), true);
        } else if (estabaActivo) {
            registrarImpactoLimitado(enemigo.getCentro(), false);
        }
    }

    private Enemigo buscarEnemigoPorIndiceOCercania(int indice, int tipoLista, float x, float y) {
        Array<Enemigo> lista = (tipoLista == 1)
            ? gestorEncuentros.getEnemigosAsalto()
            : enemigos;

        if (indice >= 0 && indice < lista.size) {
            Enemigo candidato = lista.get(indice);
            if (candidato != null && candidato.estaActiva()
                    && candidato.getPosicion().dst2(x, y) < 600f * 600f) {
                return candidato;
            }
        }

        Enemigo masCercano = null;
        float mejorDist2 = 1500f * 1500f;
        for (int i = 0; i < lista.size; i++) {
            Enemigo e = lista.get(i);
            if (e == null || !e.estaActiva()) continue;
            float d2 = e.getPosicion().dst2(x, y);
            if (d2 < mejorDist2) {
                mejorDist2 = d2;
                masCercano = e;
            }
        }
        return masCercano;
    }

    private void aplicarDanioEnemigoRemoto(int indice, int tipoLista, float x, float y, int danio) {
        Enemigo objetivo = buscarEnemigoPorIndiceOCercania(indice, tipoLista, x, y);
        if (objetivo != null && objetivo.estaActiva()) {
            objetivo.recibirDanio(danio);
            registrarImpactoLimitado(objetivo.getCentro(), !objetivo.estaActiva());
        }
    }

    private void aplicarMuerteEnemigoRemoto(int indice, int tipoLista, float x, float y) {
        Enemigo objetivo = buscarEnemigoPorIndiceOCercania(indice, tipoLista, x, y);
        if (objetivo != null && objetivo.estaActiva()) {
            objetivo.recibirDanio(999999);
            registrarImpactoLimitado(objetivo.getCentro(), true);
        }
    }

    private void aplicarEstadoNucleoRemoto(boolean activado, int vidaNucleo, boolean destruido) {
        if (activado) {
            gestorEncuentros.activarEncuentroNucleoRemoto();
        }
        if (destruido && !nucleoDestruido) {
            if (nucleo != null) {
                nucleo.disposeTextura();
                nucleo = null;
            }
            nucleoDestruido = true;
            gestorEncuentros.finalizarAsaltoNucleo();
            return;
        }

        if (nucleo != null && !nucleoDestruido && activado) {
            nucleo.getSalud().restaurarVida(Math.max(0, vidaNucleo));
        }
    }

    private void actualizarNucleo(
            float delta,
            CamaraJuego camaraJuego) {

        if (nucleo == null || nucleoDestruido) {
            return;
        }

        if (!gestorEncuentros.isEncuentroNucleoActivado()) {
            return;
        }

        nucleo.actualizar(
            delta,
            jugador,
            gestorProyectiles,
            escenario
        );

        if (nucleo.estaMuriendo() && !asaltoDetenido) {

            asaltoDetenido = true;

            gestorEncuentros.finalizarAsaltoNucleo();
            camaraJuego.agregarTemblor(0.5f);
        }

        if (!nucleo.estaActiva()) {

            nucleo.disposeTextura();

            nucleo = null;
            nucleoDestruido = true;

            GestorRed red = GestorRed.obtener();
            if (red.esSesionMultiplayer()) {
                red.enviar(ProtocoloRed.nucleo(true, 0, true));
            }
        }
    }

    private void reconstruirListaEnemigos(
            boolean incluirNucleo) {

        enemigosColision.clear();

        enemigosColision.addAll(enemigos);

        Array<Enemigo> enemigosAsalto =
            gestorEncuentros.getEnemigosAsalto();

        enemigosColision.addAll(enemigosAsalto);

        if (incluirNucleo
                && nucleo != null
                && !nucleoDestruido
                && gestorEncuentros.isEncuentroNucleoActivado()
                && nucleo.estaActiva()) {

            enemigosColision.add(nucleo);
        }
    }

    private void actualizarListaColisiones() {
        reconstruirListaEnemigos(true);
    }

    private void actualizarEfectosDestello(float delta) {

        if (jugador instanceof Kairax) {

            Kairax kairax = (Kairax) jugador;

            if (kairax.consumirEventoDestello()) {

                Vector2 orig = kairax.getOrigenDestello();
                Vector2 dest = kairax.getDestinoDestello();
                efectosDestello.add(new EfectoDestello(orig, dest));

                if (GestorRed.obtener().esSesionMultiplayer()) {
                    GestorRed.obtener().enviar(ProtocoloRed.habilidad(
                        "KAIRAX", "DESTELLO", orig.x, orig.y, dest.x, dest.y
                    ));
                }
            }
        }

        for (int i = efectosDestello.size - 1; i >= 0; i--) {

            EfectoDestello efecto = efectosDestello.get(i);

            efecto.actualizar(delta);

            if (!efecto.estaActivo()) {
                efectosDestello.removeIndex(i);
            }
        }
    }

    private void actualizarEfectosRebobinado(float delta) {

        if (jugador instanceof Kairax) {

            Kairax kairax = (Kairax) jugador;

            if (kairax.consumirEventoRebobinado()) {

                Array<Vector2> rec = kairax.getRecorridoRebobinado();
                Vector2 posImp = kairax.getPosicionRebobinado();
                efectosRebobinado.add(new EfectoRebobinado(rec, posImp));

                if (GestorRed.obtener().esSesionMultiplayer() && rec.size > 0) {
                    Vector2 orig = rec.first();
                    GestorRed.obtener().enviar(ProtocoloRed.habilidad(
                        "KAIRAX", "REBOBINADO", orig.x, orig.y, posImp.x, posImp.y
                    ));
                }
            }
        }

        for (int i = efectosRebobinado.size - 1; i >= 0; i--) {

            EfectoRebobinado efecto = efectosRebobinado.get(i);

            efecto.actualizar(delta);

            if (!efecto.estaActivo()) {
                efectosRebobinado.removeIndex(i);
            }
        }
    }

    private void actualizarEnemigos(
            float delta,
            float factorTiempoEnemigos,
            CamaraJuego camaraJuego) {

        float deltaEnemigos = delta * factorTiempoEnemigos;

        Array<Enemigo> enemigosAsalto =
            gestorEncuentros.getEnemigosAsalto();

        GestorRed red = GestorRed.obtener();
        boolean clienteRemoto = red.esSesionMultiplayer() && !red.isEsHost();

        for (int i = enemigos.size - 1; i >= 0; i--) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo instanceof EnemigoMegaArtillero
                    && enemigo.estaActiva()) {

                jefeMegaArtilleroAparecido = true;

                if (!musicaJefeActivada) {
                    musicaJefeActivada = true;
                    GestorMusica.obtener().activarFaseFinal();
                }
            }

            if (clienteRemoto) {
                enemigo.actualizarVisualRemoto(deltaEnemigos);
                aplicarInterpolacionEnemigo(enemigo, delta);
            } else {
                enemigo.actualizar(
                    deltaEnemigos,
                    seleccionarObjetivoIA(enemigo, red),
                    gestorProyectiles,
                    escenario
                );
            }
        }

        for (int i = enemigosAsalto.size - 1; i >= 0; i--) {
            Enemigo enemigo = enemigosAsalto.get(i);
            if (clienteRemoto) {
                enemigo.actualizarVisualRemoto(deltaEnemigos);
                aplicarInterpolacionEnemigo(enemigo, delta);
            } else {
                enemigo.actualizar(
                    deltaEnemigos,
                    seleccionarObjetivoIA(enemigo, red),
                    gestorProyectiles,
                    escenario
                );
            }
        }

        if (!clienteRemoto) {
            separarEnemigosDelNucleo(enemigosAsalto);
        }

        reconstruirListaEnemigos(true);

        for (int i = enemigosColision.size - 1; !clienteRemoto && i >= 0; i--) {

            Enemigo enemigo = enemigosColision.get(i);

            if (enemigo.consumirExplosionChoqueAegis()) {

                enemigo.aplicarExplosionChoqueAegis(enemigosColision);

                registrarExplosionLimitada(
                    enemigo.getPosicionExplosionChoqueAegis()
                );

                if (camaraJuego != null) {
                    camaraJuego.agregarTemblor(0.32f);
                }
            }
        }

        sistemaExplosiones.resolver(
            enemigosColision,
            jugador,
            gestorProyectiles,
            efectosExplosion,
            camaraJuego
        );

        while (efectosExplosion.size > MAX_EXPLOSIONES_SIMULTANEAS) {
            efectosExplosion.removeIndex(0);
        }

        limpiarEnemigos(enemigos, 0, camaraJuego);
        limpiarEnemigos(enemigosAsalto, 1, camaraJuego);

        if (jefeMegaArtilleroAparecido
                && !jefeMegaArtilleroDerrotado
                && obtenerMegaArtilleroActivo() == null) {

            jefeMegaArtilleroDerrotado = true;
        }
    }

    private void aplicarOndaQRemotaAegis(float x, float y) {
        float radio = 320f;
        float radio2 = radio * radio;
        for (int i = 0; i < enemigosColision.size; i++) {
            Enemigo enemigo = enemigosColision.get(i);
            if (enemigo == null || !enemigo.estaActiva()) continue;
            vectorTempAegis.set(enemigo.getCentro()).sub(x, y);
            if (vectorTempAegis.len2() <= radio2) {
                if (vectorTempAegis.isZero()) vectorTempAegis.set(1f, 0f);
                enemigo.recibirEmpujeAegis(vectorTempAegis.nor());
            }
        }
        Array<Proyectil> proyectiles = gestorProyectiles.getProyectiles();
        for (int i = 0; i < proyectiles.size; i++) {
            Proyectil proyectil = proyectiles.get(i);
            if (proyectil == null || proyectil.isDestruido() || !proyectil.isEsEnemigo()) continue;
            float px = proyectil.getPosicion().x + proyectil.getTamanio() * 0.5f;
            float py = proyectil.getPosicion().y + proyectil.getTamanio() * 0.5f;
            float dx = px - x;
            float dy = py - y;
            if (dx * dx + dy * dy <= radio2) {
                proyectil.repeler(vectorTempAegis.set(x, y), 2600f);
            }
        }
    }

    private void registrarProyectilesEnemigosImpactadosLocal() {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer() || red.isEsHost()) return;
        Array<Proyectil> lista = gestorProyectiles.getProyectiles();
        for (int i = 0; i < lista.size; i++) {
            Proyectil p = lista.get(i);
            if (p == null || !p.isEsEnemigo() || p.getIdRed() == null) continue;
            if (p.isDestruido() || p.isDetonacionPendiente()) {
                if (proyectilesEnemigosImpactadosLocal.add(p.getIdRed())) {
                    red.enviar(ProtocoloRed.enemigoProyectilImpacto(p.getIdRed()));
                }
            }
        }
    }

    private ObjetivoEnemigo seleccionarObjetivoIA(Enemigo enemigo, GestorRed red) {
        ObjetivoEnemigo mejor = jugador;
        float mejorDistancia = jugador.isDestruida()
            ? Float.POSITIVE_INFINITY
            : enemigo.getCentro().dst2(jugador.getCentro());

        if (red != null && red.esSesionMultiplayer() && red.isEsHost()) {
            for (EstadoJugadorRemoto remoto : red.getMapaRemotos().values()) {
                if (remoto == null || !remoto.conectado || !remoto.inicializado
                        || remoto.caido || remoto.vidaActual <= 0f) continue;
                float objetivoX = remoto.seraphSeneloActivo
                    ? remoto.seraphSeneloX
                    : remoto.posicionActual.x + TAMANIO_NAVE / 2f;
                float objetivoY = remoto.seraphSeneloActivo
                    ? remoto.seraphSeneloY
                    : remoto.posicionActual.y + TAMANIO_NAVE / 2f;
                ObjetivoRemoto candidato = new ObjetivoRemoto(
                    objetivoX, objetivoY, false, remoto.ocultoAEnemigos
                );
                float distancia = enemigo.getCentro().dst2(candidato.getCentro());
                if (distancia < mejorDistancia) {
                    mejorDistancia = distancia;
                    mejor = candidato;
                }
            }
        }
        return mejor;
    }

    private String serializarProyectilesEnemigos() {
        StringBuilder sb = new StringBuilder();
        Array<Proyectil> lista = gestorProyectiles.getProyectiles();
        for (int i = 0; i < lista.size; i++) {
            Proyectil p = lista.get(i);
            if (p == null || !p.isEsEnemigo() || p.isDestruido()) continue;
            if (p.getIdRed() == null) {
                p.setIdRed("BALA_ENEMIGA_" + siguienteIdProyectilEnemigo++);
            }
            if (sb.length() > 0) sb.append(';');
            sb.append(p.getIdRed()).append(',').append(String.format(Locale.US,
                "%.2f,%.2f,%.4f,%.4f,%.2f,%.2f,%.2f,%d,%.2f,%.2f,%d,%d,%d",
                p.getPosicion().x, p.getPosicion().y,
                p.getDireccion().x, p.getDireccion().y,
                p.getVelocidad(), p.getTamanio(), p.getDanio(),
                p.isExplosivo() ? 1 : 0, p.getDanioExplosion(), p.getRadioExplosion(),
                p.isDestructiblePorJugador() ? 1 : 0,
                p.isAtraviesaProyectiles() ? 1 : 0,
                p.isDetonacionPendiente() ? 1 : 0
            ));
        }
        return sb.toString();
    }

    private void reproducirAudioHabilidadRemota(String nave, String accion) {
        if ("KAIRAX".equals(nave)) {
            if ("Q".equals(accion)) GestorSonido.reproducir("kairax_q", 0.8f, 1f);
            else if ("REBOBINADO".equals(accion)) GestorSonido.reproducir("kairax_e", 0.8f, 1f);
            else if ("DESTELLO".equals(accion)) GestorSonido.reproducir("kairax_shift", 0.8f, 1f);
        } else if ("AEGIS09".equals(nave)) {
            if ("Q".equals(accion)) GestorSonido.reproducir("aegis_q_deploy", 0.8f, 1f);
            else if ("Q_IMPACTO".equals(accion)) GestorSonido.reproducir("aegis_q_impact", 0.9f, 1f);
            else if ("E".equals(accion)) GestorSonido.reproducir("aegis_e_hum", 0.6f, 1f);
            else if ("SHIFT".equals(accion)) GestorSonido.reproducir("aegis_shift_drop", 0.8f, 1f);
        }
    }

    private void aplicarInterpolacionEnemigo(Enemigo enemigo, float delta) {
        if (enemigo == null || enemigo.getIdRed() == null) {
            return;
        }

        Vector2 objetivo = objetivosPosicionEnemigos.get(enemigo.getIdRed());
        if (objetivo == null) {
            return;
        }

        float alpha = 1f - (float) Math.exp(-12f * Math.max(0f, delta));
        enemigo.interpolarPosicionRemota(objetivo.x, objetivo.y, alpha);
    }

    private EnemigoMegaArtillero obtenerMegaArtilleroActivo() {

        for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo instanceof EnemigoMegaArtillero
                    && enemigo.estaActiva()) {
                return (EnemigoMegaArtillero) enemigo;
            }
        }

        return null;
    }

    private void separarEnemigosDelNucleo(Array<Enemigo> enemigosAsalto) {

        if (nucleo == null
                || nucleoDestruido
                || !gestorEncuentros.isEncuentroNucleoActivado()
                || !nucleo.estaActiva()
                || nucleo.estaMuriendo()) {
            return;
        }

        separarListaDelNucleo(enemigos);
        separarListaDelNucleo(enemigosAsalto);
    }

    private void separarListaDelNucleo(Array<Enemigo> lista) {

        float nx = nucleo.getPosicion().x;
        float ny = nucleo.getPosicion().y;
        float nw = nucleo.getAncho();
        float nh = nucleo.getAlto();
        float ncx = nx + nw * 0.5f;
        float ncy = ny + nh * 0.5f;

        for (int i = 0; i < lista.size; i++) {

            Enemigo enemigo = lista.get(i);

            if (enemigo == null || enemigo == nucleo || !enemigo.estaActiva()) {
                continue;
            }

            float ex = enemigo.getPosicion().x;
            float ey = enemigo.getPosicion().y;
            float ew = enemigo.getAncho();
            float eh = enemigo.getAlto();

            float solapeX = Math.min(ex + ew, nx + nw) - Math.max(ex, nx);
            float solapeY = Math.min(ey + eh, ny + nh) - Math.max(ey, ny);

            if (solapeX <= 0f || solapeY <= 0f) {
                continue;
            }

            float ecx = ex + ew * 0.5f;
            float ecy = ey + eh * 0.5f;
            float radio = Math.max(ew, eh) * 0.5f;

            float dirX = (ecx < ncx) ? -1f : 1f;
            float dirY = (ecy < ncy) ? -1f : 1f;

            if (solapeX < solapeY) {

                float nuevoX = ex + dirX * solapeX;

                if (escenario.cabe(nuevoX + ew * 0.5f, ecy, radio)) {
                    enemigo.getPosicion().x = nuevoX;
                } else {
                    float nuevoY = ey + dirY * solapeY;
                    if (escenario.cabe(ecx, nuevoY + eh * 0.5f, radio)) {
                        enemigo.getPosicion().y = nuevoY;
                    }
                }

            } else {

                float nuevoY = ey + dirY * solapeY;

                if (escenario.cabe(ecx, nuevoY + eh * 0.5f, radio)) {
                    enemigo.getPosicion().y = nuevoY;
                } else {
                    float nuevoX = ex + dirX * solapeX;
                    if (escenario.cabe(nuevoX + ew * 0.5f, ecy, radio)) {
                        enemigo.getPosicion().x = nuevoX;
                    }
                }
            }
        }
    }

    private void limpiarEnemigos(
            Array<Enemigo> lista,
            int tipoLista,
            CamaraJuego camaraJuego) {

        GestorRed red = GestorRed.obtener();
        boolean enCoop = red.esSesionMultiplayer();

        for (int i = lista.size - 1; i >= 0; i--) {

            Enemigo enemigo = lista.get(i);

            boolean huboImpacto = enemigo.consumirImpacto();
            if (huboImpacto) {
                boolean golpeFinal = !enemigo.estaActiva();
                if (estaEnCamara(enemigo.getPosicion().x, enemigo.getPosicion().y, enemigo.getAncho(), enemigo.getAlto())) {
                    registrarImpactoLimitado(enemigo.getCentro(), golpeFinal);
                }

                if (enCoop && enemigo.getIdRed() != null) {
                    if (red.isEsHost()) {
                        red.enviar(ProtocoloRed.enemigoEstado(
                            enemigo.getIdRed(),
                            enemigo.getSalud().getVidaActual(),
                            enemigo.estaActiva()
                        ));
                    } else {
                        float danioSolicitado = enemigo.consumirDanioPendienteRed();
                        if (danioSolicitado > 0f) {
                            red.enviar(ProtocoloRed.enemigoDanioSolicitado(
                                enemigo.getIdRed(), danioSolicitado
                            ));
                        }
                    }
                }
            }

            if (!enemigo.estaActiva()) {

                if (enCoop && red.isEsHost() && enemigo.getIdRed() != null && !huboImpacto) {
                    red.enviar(ProtocoloRed.enemigoEstado(enemigo.getIdRed(), 0f, false));
                }

                if (enemigo instanceof EnemigoMegaArtillero) {

                    registrarExplosionLimitada(enemigo.getCentro());

                    if (camaraJuego != null) {
                        camaraJuego.agregarTemblor(0.55f);
                    }
                }

                enemigo.disposeTextura();
                lista.removeIndex(i);
            }
        }
    }

    private void actualizarExplosiones(float delta) {

        for (int i = efectosExplosion.size - 1; i >= 0; i--) {

            EfectoExplosion explosion = efectosExplosion.get(i);

            explosion.actualizar(delta);

            if (!explosion.estaActivo()) {
                efectosExplosion.removeIndex(i);
            }
        }
    }

    private void actualizarEfectosImpacto(float delta) {

        for (int i = efectosImpacto.size - 1; i >= 0; i--) {

            EfectoImpacto efecto = efectosImpacto.get(i);

            efecto.actualizar(delta);

            if (!efecto.estaActivo()) {
                efectosImpacto.removeIndex(i);
            }
        }
    }

    public void dibujarSprites(SpriteBatch batch) {

        for (int i = 0; i < efectosExplosion.size; i++) {
            efectosExplosion.get(i).dibujar(batch);
        }

        if (nucleo != null
                && !nucleoDestruido
                && gestorEncuentros.isEncuentroNucleoActivado()
                && nucleo.estaActiva()
                && estaEnCamara(nucleo.getPosicion().x, nucleo.getPosicion().y, nucleo.getAncho(), nucleo.getAlto())) {

            nucleo.dibujar(batch);
        }

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo e = enemigos.get(i);
            if (estaEnCamara(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto())) {
                e.dibujar(batch);
            }
        }

        Array<Enemigo> enemigosAsalto =
            gestorEncuentros.getEnemigosAsalto();

        for (int i = 0; i < enemigosAsalto.size; i++) {
            Enemigo e = enemigosAsalto.get(i);
            if (estaEnCamara(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto())) {
                e.dibujar(batch);
            }
        }

        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer()) {
            for (Map.Entry<Integer, EstadoJugadorRemoto> entry : red.getMapaRemotos().entrySet()) {
                AliadoRemoto visual = aliadosRemotos.get(entry.getKey());
                if (visual != null) {
                    visual.dibujar(batch, entry.getValue(), fontAliado);
                }
            }
        }

        gestorProyectiles.dibujarSprites(batch, vistaCamaraTemp);
    }

    public void dibujarBarraVidaNucleoUI(
            SpriteBatch batch,
            OrthographicCamera camaraUI,
            float alpha) {

        if (batch == null || camaraUI == null) {
            return;
        }

        if (nucleo != null
                && !nucleoDestruido
                && gestorEncuentros.isEncuentroNucleoActivado()) {

            nucleo.dibujarBarraVidaUI(batch, camaraUI, alpha);
            return;
        }

        EnemigoMegaArtillero megaArtillero = obtenerMegaArtilleroActivo();

        if (megaArtillero != null) {
            megaArtillero.dibujarBarraVidaUI(batch, camaraUI, alpha);
        }
    }

    public void dibujarFilled(ShapeRenderer shapeRenderer) {

        Array<Enemigo> enemigosAsalto =
            gestorEncuentros.getEnemigosAsalto();

        for (int i = 0; i < enemigos.size; i++) {
            Enemigo e = enemigos.get(i);
            if (estaEnCamara(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto())) {
                e.dibujarSombra(shapeRenderer);
            }
        }

        for (int i = 0; i < enemigosAsalto.size; i++) {
            Enemigo e = enemigosAsalto.get(i);
            if (estaEnCamara(e.getPosicion().x, e.getPosicion().y, e.getAncho(), e.getAlto())) {
                e.dibujarSombra(shapeRenderer);
            }
        }

        for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);
            if (!estaEnCamara(enemigo.getPosicion().x, enemigo.getPosicion().y, enemigo.getAncho(), enemigo.getAlto())) {
                continue;
            }

            enemigo.dibujar(shapeRenderer);

            if (enemigo.estaDestellando() && !enemigo.usaSprite()) {

                shapeRenderer.setColor(1f, 1f, 1f, 1f);

                shapeRenderer.rect(
                    enemigo.getPosicion().x,
                    enemigo.getPosicion().y,
                    enemigo.getAncho(),
                    enemigo.getAlto()
                );
            }
        }

        for (int i = 0; i < enemigosAsalto.size; i++) {

            Enemigo enemigo = enemigosAsalto.get(i);
            if (!estaEnCamara(enemigo.getPosicion().x, enemigo.getPosicion().y, enemigo.getAncho(), enemigo.getAlto())) {
                continue;
            }

            enemigo.dibujar(shapeRenderer);

            if (enemigo.estaDestellando() && !enemigo.usaSprite()) {

                shapeRenderer.setColor(1f, 1f, 1f, 1f);

                shapeRenderer.rect(
                    enemigo.getPosicion().x,
                    enemigo.getPosicion().y,
                    enemigo.getAncho(),
                    enemigo.getAlto()
                );
            }
        }

        if (GestorRed.obtener().esSesionMultiplayer()) {
            for (Map.Entry<Integer, EstadoJugadorRemoto> entry : GestorRed.obtener().getMapaRemotos().entrySet()) {
                AliadoRemoto visual = aliadosRemotos.get(entry.getKey());
                if (visual != null) {
                    visual.dibujarEfectosFilled(shapeRenderer, entry.getValue());
                }
            }
        }

        Array<Proyectil> proyectiles =
            gestorProyectiles.getProyectiles();

        for (int i = 0; i < proyectiles.size; i++) {
            Proyectil p = proyectiles.get(i);
            if (estaPuntoEnCamara(p.getPosicion().x, p.getPosicion().y, p.getTamanio() + 40f)) {
                p.dibujar(shapeRenderer);
            }
        }
    }

    public void dibujarLine(ShapeRenderer shapeRenderer) {

        for (int i = 0; i < efectosExplosion.size; i++) {
            efectosExplosion.get(i).dibujar(shapeRenderer);
        }

        for (int i = 0; i < efectosImpacto.size; i++) {
            efectosImpacto.get(i).dibujar(shapeRenderer);
        }

        gestorEncuentros.dibujarIndicadores(shapeRenderer);

        efectoMelee.dibujar(shapeRenderer);

        if (GestorRed.obtener().esSesionMultiplayer()) {
            for (Map.Entry<Integer, EstadoJugadorRemoto> entry : GestorRed.obtener().getMapaRemotos().entrySet()) {
                AliadoRemoto visual = aliadosRemotos.get(entry.getKey());
                if (visual != null) {
                    visual.dibujarEfectosLine(shapeRenderer, entry.getValue());
                }
            }
        }
    }

    public Nave getJugador() {
        return jugador;
    }

    public ControladorJugador getControladorJugador() {
        return controladorJugador;
    }

    public float getTiempoDistorsionTemporalGlobal() {
        float maxTiempo = 0f;
        if (jugador instanceof Kairax) {
            maxTiempo = Math.max(maxTiempo, ((Kairax) jugador).getTiempoDistorsionRestante());
        }
        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer()) {
            for (EstadoJugadorRemoto r : red.getMapaRemotos().values()) {
                if (r.conectado && r.tiempoDistorsionKairax > maxTiempo) {
                    maxTiempo = r.tiempoDistorsionKairax;
                }
            }
        }
        return maxTiempo;
    }

    public EfectoDestello getEfectoDestelloActivo() {

        for (int i = efectosDestello.size - 1; i >= 0; i--) {

            EfectoDestello efecto = efectosDestello.get(i);

            if (efecto.estaActivo()) {
                return efecto;
            }
        }

        return null;
    }

    public EfectoRebobinado getEfectoRebobinadoActivo() {

        for (int i = efectosRebobinado.size - 1; i >= 0; i--) {

            EfectoRebobinado efecto = efectosRebobinado.get(i);

            if (efecto.estaActivo()) {
                return efecto;
            }
        }

        return null;
    }

    public boolean isNucleoDestruido() {
        return nucleoDestruido || jefeMegaArtilleroDerrotado;
    }

    public boolean isJefeMegaArtilleroDerrotado() {
        return jefeMegaArtilleroDerrotado;
    }

    public boolean isEncuentroNucleoActivado() {
        return gestorEncuentros != null
            && gestorEncuentros.isEncuentroNucleoActivado();
    }

    public boolean isJugadorMuerto() {
        if (jugador == null) return false;
        return jugador.getSalud().getVidaActual() <= 0f;
    }

    public boolean estanTodosLosJugadoresMuertos() {
        if (!isJugadorMuerto()) {
            return false;
        }

        GestorRed red = GestorRed.obtener();
        if (red.esSesionMultiplayer()) {
            for (EstadoJugadorRemoto r : red.getMapaRemotos().values()) {
                if (r.conectado && !r.caido) {
                    return false;
                }
            }
        }

        return true;
    }

    public DatosCheckpoint getCheckpointActual() {

        if (ConfiguracionJuego.esCompetitivo()) {
            return null;
        }

        return gestorCheckpoints != null
            ? gestorCheckpoints.getCheckpointActual()
            : null;
    }

    public void dispose() {

        for (int i = 0; i < enemigos.size; i++) {
            enemigos.get(i).disposeTextura();
        }

        gestorEncuentros.dispose();

        if (nucleo != null) {
            nucleo.disposeTextura();
        }

        EfectoExplosion.liberarTexturas();

        gestorProyectiles.dispose();

        jugador.dispose();

        for (AliadoRemoto visual : aliadosRemotos.values()) {
            visual.dispose();
        }
        aliadosRemotos.clear();

        if (fontAliado != null) {
            fontAliado.dispose();
        }
    }
}