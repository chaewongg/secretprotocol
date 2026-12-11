package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;
import com.secretprotocol.net.GestorRed;
import com.secretprotocol.net.ProtocoloRed;
import java.util.HashSet;
import java.util.Set;
import com.secretprotocol.utilities.GestorMusica;


import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class GestorEncuentros {

    private static final String CAPA_SPAWNS = "spawns";
    private static final String CAPA_ZONAS = "zonas";
    private static final float MARGEN_ZONA_PUERTA = 14f;

    private static class ZonaActivacion {
        String nombre;
        Rectangle area;
        boolean usada;
    }

    private static class ZonaActivacionNucleo {
        Rectangle area;
        boolean usada;
    }

    private static class ZonaReapertura {
        String nombrePuerta;
        Rectangle area;
    }

    private static class ZonaCierre {
        String nombrePuerta;
        Rectangle area;
        final Set<String> jugadoresDentro = new HashSet<>();
    }

    private static class AparicionPendiente {
        LectorOleadasTiled.DatosSpawn spawn;
        IndicadorSpawn indicador;

        AparicionPendiente(LectorOleadasTiled.DatosSpawn spawn) {
            this.spawn = spawn;
            this.indicador = new IndicadorSpawn(spawn.x, spawn.y);
        }
    }

    private final Escenario escenario;
    private final Array<Enemigo> enemigos;
    private final Array<EfectoExplosion> efectosExplosion;

    private final Array<LectorOleadasTiled.DatosSpawn> puntosDeSpawn;
    private final Array<ZonaActivacion> zonas = new Array<>(false, 16);

    private final Array<ZonaActivacionNucleo> zonasActivacionNucleo =
        new Array<>(false, 4);

    private final Array<ZonaReapertura> zonasReapertura =
        new Array<>(false, 16);

    private final Array<ZonaCierre> zonasCierre =
        new Array<>(false, 16);

    private final Array<AparicionPendiente> aparicionesPendientes =
        new Array<>(false, 64);

    private final Rectangle areaJugadorTemporal = new Rectangle();

    private final GestorAsaltoNucleo gestorAsaltoNucleo;

    private int oleadaActual;

    private long siguienteIdEnemigoRed = 1L;
    private final Set<String> idsEnemigosRed = new HashSet<>();

    private boolean encuentroNucleoActivado;

    public GestorEncuentros(
            Escenario escenario,
            Array<Enemigo> enemigos,
            Array<EfectoExplosion> efectosExplosion) {

        this.escenario = escenario;
        this.enemigos = enemigos;
        this.efectosExplosion = efectosExplosion;

        puntosDeSpawn = LectorOleadasTiled.cargarSpawnsDesdeMapa(
            escenario.getMapa(),
            CAPA_SPAWNS
        );

        gestorAsaltoNucleo = new GestorAsaltoNucleo(escenario);

        cargarZonas();
        validarDependencias();

        oleadaActual = siguienteOleada(Integer.MIN_VALUE);
    }

    // ----------------------------------------------------
    // ZONAS DE TILED
    // ----------------------------------------------------

    private void cargarZonas() {

        if (escenario.getMapa() == null) {
            return;
        }

        MapLayer capa = escenario.getMapa().getLayers().get(CAPA_ZONAS);

        if (capa == null) {
            return;
        }

        for (MapObject objeto : capa.getObjects()) {

            if (!(objeto instanceof RectangleMapObject)) {
                continue;
            }

            Rectangle area = new Rectangle(
                ((RectangleMapObject) objeto).getRectangle()
            );

            boolean activarNucleo = objeto.getProperties().get(
                "activarNucleo",
                false,
                Boolean.class
            );

            if (activarNucleo) {

                ZonaActivacionNucleo zona =
                    new ZonaActivacionNucleo();

                zona.area = area;

                zonasActivacionNucleo.add(zona);

                System.out.println(
                    "Zona de activación del núcleo cargada."
                );

                continue;
            }

            boolean esReapertura = objeto.getProperties().get(
                "reapertura",
                false,
                Boolean.class
            );

            boolean esCierre = objeto.getProperties().get(
                "cierre",
                false,
                Boolean.class
            );

            if (esReapertura) {

                String nombrePuerta = objeto.getProperties().get(
                    "puerta",
                    "",
                    String.class
                );

                if (nombrePuerta.isEmpty()) {

                    System.out.println(
                        "Aviso: una zona de reapertura no tiene "
                        + "el atributo 'puerta'."
                    );

                    continue;
                }

                ZonaReapertura zona = new ZonaReapertura();

                zona.nombrePuerta = nombrePuerta;
                zona.area = area;

                zonasReapertura.add(zona);

                System.out.println(
                    "Zona de reapertura cargada para la puerta: "
                    + nombrePuerta
                );

                continue;
            }

            if (esCierre) {

                String nombrePuerta = objeto.getProperties().get(
                    "puerta",
                    "",
                    String.class
                );

                if (nombrePuerta.isEmpty()) {

                    System.out.println(
                        "Aviso: una zona de cierre no tiene "
                        + "el atributo 'puerta'."
                    );

                    continue;
                }

                ZonaCierre zona = new ZonaCierre();

                zona.nombrePuerta = nombrePuerta;
                zona.area = area;
                zona.jugadoresDentro.clear();

                zonasCierre.add(zona);

                System.out.println(
                    "Zona de cierre cargada para la puerta: "
                    + nombrePuerta
                );

                continue;
            }

            String nombre = objeto.getProperties().get(
                "zona",
                "",
                String.class
            );

            if (nombre.isEmpty()) {

                System.out.println(
                    "Aviso: hay un rectángulo en '"
                    + CAPA_ZONAS
                    + "' sin el atributo 'zona'."
                );

                continue;
            }

            ZonaActivacion zona = new ZonaActivacion();

            zona.nombre = nombre;
            zona.area = area;

            zonas.add(zona);
        }
    }

    // ----------------------------------------------------
    // ACTIVACIÓN DEL NÚCLEO
    // ----------------------------------------------------

    private void actualizarZonasActivacionNucleo(Nave jugador) {
        if (jugador != null && !jugador.isDestruida()) {
            activarEncuentroNucleoSiDentro(jugador.getCentro());
        }
    }

    /** El host puede activar el encuentro con la posición de cualquier jugador. */
    public boolean activarEncuentroNucleoSiDentro(Vector2 centro) {
        if (encuentroNucleoActivado || centro == null || zonasActivacionNucleo.size == 0) {
            return false;
        }
        for (int i = 0; i < zonasActivacionNucleo.size; i++) {
            ZonaActivacionNucleo zona = zonasActivacionNucleo.get(i);
            if (zona.usada || !zona.area.contains(centro)) continue;
            activarEncuentroNucleoRemoto();
            return true;
        }
        return false;
    }

    /** Aplica la decisión de activación que el host envía al resto de la sala. */
    public void activarEncuentroNucleoRemoto() {
        if (encuentroNucleoActivado) return;
        encuentroNucleoActivado = true;
        for (int i = 0; i < zonasActivacionNucleo.size; i++) {
            zonasActivacionNucleo.get(i).usada = true;
        }
        GestorMusica.obtener().activarFaseFinal();
        System.out.println("Encuentro del núcleo activado por autoridad de sala.");
    }

    public boolean isEncuentroNucleoActivado() {
        return encuentroNucleoActivado;
    }

    public Array<Enemigo> getEnemigosAsalto() {
        return gestorAsaltoNucleo.getEnemigos();
    }

    public void finalizarAsaltoNucleo() {
        gestorAsaltoNucleo.finalizar();
    }

    public void dispose() {
        gestorAsaltoNucleo.dispose();
    }

    // ----------------------------------------------------
    // VALIDAR DEPENDENCIAS
    // ----------------------------------------------------

    private void validarDependencias() {

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (spawn.despuesDe == null) {
                continue;
            }

            if (!existeGrupo(spawn.despuesDe)) {

                System.out.println(
                    "Aviso: un spawn tiene despuesDe='"
                    + spawn.despuesDe
                    + "' pero no existe ningún spawn con ese Nombre. Nunca se activará."
                );

            } else if (spawn.despuesDe.equals(spawn.nombre)) {

                System.out.println(
                    "Aviso: el grupo '" + spawn.despuesDe
                    + "' depende de sí mismo. Nunca se activará."
                );
            }
        }
    }

    // ----------------------------------------------------
    // OLEADAS
    // ----------------------------------------------------

    private boolean usaOleadas(LectorOleadasTiled.DatosSpawn spawn) {
        return spawn.zona == null && spawn.despuesDe == null;
    }

    private int siguienteOleada(int despuesDe) {

        int mejor = Integer.MAX_VALUE;

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (!usaOleadas(spawn)) {
                continue;
            }

            if (spawn.oleada > despuesDe && spawn.oleada < mejor) {
                mejor = spawn.oleada;
            }
        }

        return mejor == Integer.MAX_VALUE ? -1 : mejor;
    }

    private void actualizarOleadas(float delta) {

        if (oleadaActual < 0) {
            return;
        }

        boolean quedanPorSoltar = false;

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (!usaOleadas(spawn)
                    || spawn.oleada != oleadaActual
                    || spawn.cantidadGenerada >= spawn.cantidadTotal) {
                continue;
            }

            quedanPorSoltar = true;
            spawn.activado = true;

            soltarEnemigoSiToca(spawn, delta);
        }

        if (!quedanPorSoltar && enemigos.size == 0
                && !hayAparicionesPendientes()) {
            oleadaActual = siguienteOleada(oleadaActual);
        }
    }

    // ----------------------------------------------------
    // ZONAS Y GRUPOS
    // ----------------------------------------------------

    private void actualizarZonas(Nave jugador) {

        if (zonas.size == 0 || jugador.isDestruida()) {
            return;
        }

        String nombreZona = obtenerZonaEn(jugador.getCentro());
        if (nombreZona != null) {
            activarZona(nombreZona);
        }
    }

    /**
     * Devuelve el nombre de la zona Tiled que contiene el punto indicado.
     * No modifica el estado del encuentro; permite que el host compruebe
     * posiciones de jugadores remotos sin mover artificialmente al jugador local.
     */
    public String obtenerZonaEn(Vector2 centro) {
        if (centro == null) {
            return null;
        }

        for (int i = 0; i < zonas.size; i++) {
            ZonaActivacion zona = zonas.get(i);
            if (!zona.usada && zona.area.contains(centro)) {
                return zona.nombre;
            }
        }
        return null;
    }

    /**
     * Activa una zona por su identificador Tiled. Es idempotente: recibir
     * varias veces el mismo evento no duplica spawns ni vuelve a cerrar puertas.
     *
     * @return true únicamente cuando esta llamada activó la zona por primera vez.
     */
    public boolean activarZona(String nombreZona) {
        if (nombreZona == null || nombreZona.isEmpty()) {
            return false;
        }

        for (int i = 0; i < zonas.size; i++) {
            ZonaActivacion zona = zonas.get(i);
            if (!nombreZona.equals(zona.nombre) || zona.usada) {
                continue;
            }

            zona.usada = true;
            escenario.cerrarPuertasDeZona(zona.nombre);

            for (int j = 0; j < puntosDeSpawn.size; j++) {
                LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(j);
                if (zona.nombre.equals(spawn.zona)) {
                    spawn.zonaDisparada = true;
                }
            }
            return true;
        }
        return false;
    }

    private void actualizarAreaJugador(Vector2 centro) {

        float tamano = MARGEN_ZONA_PUERTA * 2f;

        areaJugadorTemporal.set(
            centro.x - MARGEN_ZONA_PUERTA,
            centro.y - MARGEN_ZONA_PUERTA,
            tamano,
            tamano
        );
    }

    // ----------------------------------------------------
    // REAPERTURA CONTEXTUAL
    // ----------------------------------------------------

    private void actualizarZonasReapertura(Nave jugador) {

        if (zonasReapertura.size == 0 || jugador.isDestruida()) {
            return;
        }

        actualizarAreaJugador(jugador.getCentro());

        for (int i = 0; i < zonasReapertura.size; i++) {

            ZonaReapertura zona = zonasReapertura.get(i);

            if (!zona.area.overlaps(areaJugadorTemporal)) {
                continue;
            }

            escenario.abrirPuertaRespaldo(zona.nombrePuerta);
        }
    }

    // ----------------------------------------------------
    // CIERRE CONTEXTUAL
    // ----------------------------------------------------

    private void actualizarZonasCierre(Nave jugador) {

        if (zonasCierre.size == 0 || jugador.isDestruida()) {
            return;
        }

        actualizarAreaJugador(jugador.getCentro());

        for (int i = 0; i < zonasCierre.size; i++) {

            ZonaCierre zona = zonasCierre.get(i);

            boolean dentro = zona.area.overlaps(areaJugadorTemporal);
            boolean estabaDentro = zona.jugadoresDentro.contains("local");
            if (dentro && !estabaDentro) {
                escenario.cerrarPuertaRespaldo(zona.nombrePuerta);
                zona.jugadoresDentro.add("local");
            } else if (!dentro && estabaDentro) {
                zona.jugadoresDentro.remove("local");
            }
        }
    }

    /** Evalúa zonas de reapertura/cierre para cualquier miembro de la sala. */
    public void actualizarZonasPuertaParaJugador(String idJugador, Vector2 centro, boolean vivo) {
        if (idJugador == null || centro == null) return;
        boolean dentroValido = vivo;
        float tamano = MARGEN_ZONA_PUERTA * 2f;
        areaJugadorTemporal.set(
            centro.x - MARGEN_ZONA_PUERTA,
            centro.y - MARGEN_ZONA_PUERTA,
            tamano,
            tamano
        );

        if (dentroValido) {
            for (int i = 0; i < zonasReapertura.size; i++) {
                ZonaReapertura zona = zonasReapertura.get(i);
                if (zona.area.overlaps(areaJugadorTemporal)) {
                    escenario.abrirPuertaRespaldo(zona.nombrePuerta);
                }
            }
        }

        for (int i = 0; i < zonasCierre.size; i++) {
            ZonaCierre zona = zonasCierre.get(i);
            boolean dentro = dentroValido && zona.area.overlaps(areaJugadorTemporal);
            boolean estabaDentro = zona.jugadoresDentro.contains(idJugador);
            if (dentro && !estabaDentro) {
                escenario.cerrarPuertaRespaldo(zona.nombrePuerta);
                zona.jugadoresDentro.add(idJugador);
            } else if (!dentro && estabaDentro) {
                zona.jugadoresDentro.remove(idJugador);
            }
        }
    }

    // ----------------------------------------------------
    // GRUPOS
    // ----------------------------------------------------

    private boolean existeGrupo(String nombre) {

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            if (nombre.equals(puntosDeSpawn.get(i).nombre)) {
                return true;
            }
        }

        return false;
    }

    private boolean spawnTerminado(LectorOleadasTiled.DatosSpawn spawn) {

        if (spawn.cantidadGenerada < spawn.cantidadTotal) {
            return false;
        }

        for (int i = 0; i < spawn.generados.size; i++) {

            if (spawn.generados.get(i).estaActiva()) {
                return false;
            }
        }

        return true;
    }

    private boolean grupoTerminado(String nombre) {

        boolean existe = false;

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (!nombre.equals(spawn.nombre)) {
                continue;
            }

            existe = true;

            if (!spawnTerminado(spawn)) {
                return false;
            }
        }

        return existe;
    }

    private void actualizarActivaciones() {

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (usaOleadas(spawn) || spawn.activado) {
                continue;
            }

            boolean zonaLista =
                spawn.zona == null || spawn.zonaDisparada;

            boolean grupoListo =
                spawn.despuesDe == null ||
                grupoTerminado(spawn.despuesDe);

            if (zonaLista && grupoListo) {
                spawn.activado = true;
            }
        }
    }

    private void actualizarSpawnsActivados(float delta) {

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (usaOleadas(spawn)
                    || !spawn.activado
                    || spawn.cantidadGenerada >= spawn.cantidadTotal) {
                continue;
            }

            soltarEnemigoSiToca(spawn, delta);
        }
    }

    // ----------------------------------------------------
    // APARICIONES NORMALES
    // ----------------------------------------------------

    private boolean tieneAparicionPendiente(
            LectorOleadasTiled.DatosSpawn spawn) {

        for (int i = 0; i < aparicionesPendientes.size; i++) {

            if (aparicionesPendientes.get(i).spawn == spawn) {
                return true;
            }
        }

        return false;
    }

    private boolean hayAparicionesPendientes() {
        return aparicionesPendientes.size > 0;
    }

    private void soltarEnemigoSiToca(
            LectorOleadasTiled.DatosSpawn spawn,
            float delta) {

        if (tieneAparicionPendiente(spawn)) {
            return;
        }

        spawn.temporizador += delta;

        if (spawn.temporizador >= spawn.intervalo) {

            spawn.temporizador = 0f;

            aparicionesPendientes.add(
                new AparicionPendiente(spawn)
            );
        }
    }

    private void actualizarApariciones(float delta) {

        for (int i = aparicionesPendientes.size - 1; i >= 0; i--) {

            AparicionPendiente aparicion = aparicionesPendientes.get(i);

            aparicion.indicador.actualizar(delta);

            if (!aparicion.indicador.estaTerminado()) {
                continue;
            }

            LectorOleadasTiled.DatosSpawn spawn = aparicion.spawn;

            Enemigo enemigo = CreacionEnemigos.crearEnemigo(
                spawn.tipo,
                spawn.x,
                spawn.y,
                efectosExplosion
            );

            spawn.cantidadGenerada++;
            spawn.generados.add(enemigo);
            enemigos.add(enemigo);

            GestorRed red = GestorRed.obtener();
            if (red.esSesionMultiplayer() && red.isEsHost()) {
                String idRed = "ENEMIGO_" + siguienteIdEnemigoRed++;
                enemigo.setIdRed(idRed);
                idsEnemigosRed.add(idRed);
                red.enviar(ProtocoloRed.enemigoSpawn(
                    idRed, spawn.tipo.name(), spawn.x, spawn.y
                ));
            }

            aparicionesPendientes.removeIndex(i);
        }
    }

    // ----------------------------------------------------
    // PUERTAS
    // ----------------------------------------------------

    private void actualizarPuertas() {

        for (int i = 0; i < puntosDeSpawn.size; i++) {

            LectorOleadasTiled.DatosSpawn spawn = puntosDeSpawn.get(i);

            if (spawn.nombre == null || spawn.nombre.isEmpty()) {
                continue;
            }

            if (grupoTerminado(spawn.nombre)) {
                escenario.abrirPuertaSiCorresponde(spawn.nombre);
            }
        }
    }

    // ----------------------------------------------------
    // ACTUALIZAR
    // ----------------------------------------------------

    public void actualizarAntesDeEnemigos(
            float delta,
            Nave jugador) {

        actualizarAntesDeEnemigos(delta, jugador, null);
    }

    public void actualizarAntesDeEnemigos(
            float delta,
            Nave jugador,
            EnemigoNucleo nucleo) {

        actualizarAntesDeEnemigos(delta, jugador, nucleo, true);
    }

    /**
     * @param detectarZonasJugador false cuando la activación de zonas está
     *                              gobernada por eventos de red del host.
     */
    public void actualizarAntesDeEnemigos(
            float delta,
            Nave jugador,
            EnemigoNucleo nucleo,
            boolean detectarZonasJugador) {

        actualizarAntesDeEnemigos(delta, jugador, nucleo, detectarZonasJugador, true);
    }

    /**
     * @param autoridadSpawns true únicamente en el host (o en modo individual).
     *                         Los clientes reciben las apariciones por ENEMIGO_SPAWN.
     */
    public void actualizarAntesDeEnemigos(
            float delta,
            Nave jugador,
            EnemigoNucleo nucleo,
            boolean detectarZonasJugador,
            boolean autoridadSpawns) {

        if (detectarZonasJugador) {
            actualizarZonasActivacionNucleo(jugador);
        }

        gestorAsaltoNucleo.actualizar(
            delta,
            encuentroNucleoActivado,
            jugador,
            nucleo,
            enemigos,
            autoridadSpawns
        );

        if (autoridadSpawns) {
            publicarNuevosEnemigosAsalto();
        }

        if (detectarZonasJugador) {
            actualizarZonas(jugador);
            actualizarZonasPuertaParaJugador(
                "local", jugador.getCentro(), !jugador.isDestruida()
            );
        }

        if (autoridadSpawns) {
            actualizarActivaciones();
            actualizarApariciones(delta);
            actualizarOleadas(delta);
            actualizarSpawnsActivados(delta);
        }
    }

    private void publicarNuevosEnemigosAsalto() {
        GestorRed red = GestorRed.obtener();
        if (!red.esSesionMultiplayer() || !red.isEsHost()) return;

        Array<Enemigo> lista = gestorAsaltoNucleo.getEnemigos();
        for (int i = 0; i < lista.size; i++) {
            Enemigo enemigo = lista.get(i);
            if (enemigo == null || enemigo.getIdRed() != null) continue;

            String tipo = obtenerTipoEnemigo(enemigo);
            if (tipo == null) continue;

            String id = "ENEMIGO_" + siguienteIdEnemigoRed++;
            enemigo.setIdRed(id);
            idsEnemigosRed.add(id);
            red.enviar(ProtocoloRed.enemigoSpawn(
                id, tipo, enemigo.getPosicion().x, enemigo.getPosicion().y, 1
            ));
        }
    }

    private String obtenerTipoEnemigo(Enemigo enemigo) {
        if (enemigo instanceof EnemigoMegaArtillero) return TipoEnemigo.MEGA_ARTILLERO.name();
        if (enemigo instanceof EnemigoExplosivo) return TipoEnemigo.EXPLOSIVO.name();
        if (enemigo instanceof EnemigoDisparador) return TipoEnemigo.DISPARADOR.name();
        if (enemigo instanceof EnemigoArtillero) return TipoEnemigo.ARTILLERO.name();
        return null;
    }

    /**
     * Crea en este cliente un enemigo anunciado por el host.
     * Los mensajes duplicados se ignoran para evitar enemigos repetidos.
     */
    public boolean agregarEnemigoRemoto(String idRed, String tipoTexto, float x, float y) {
        return agregarEnemigoRemoto(idRed, tipoTexto, x, y, 0);
    }

    public boolean agregarEnemigoRemoto(
            String idRed, String tipoTexto, float x, float y, int tipoLista) {
        if (idRed == null || idRed.isEmpty() || tipoTexto == null || tipoTexto.isEmpty()) {
            return false;
        }
        if (!idsEnemigosRed.add(idRed)) return false;

        try {
            TipoEnemigo tipo = TipoEnemigo.valueOf(tipoTexto);
            Enemigo enemigo = CreacionEnemigos.crearEnemigo(
                tipo, x, y, efectosExplosion
            );
            enemigo.setIdRed(idRed);
            if (tipoLista == 1) {
                gestorAsaltoNucleo.agregarEnemigoRemoto(enemigo);
            } else {
                enemigos.add(enemigo);
            }
            return true;
        } catch (IllegalArgumentException ex) {
            idsEnemigosRed.remove(idRed);
            return false;
        }
    }

    public void actualizarDespuesDeEnemigos() {
        actualizarDespuesDeEnemigos(true);
    }

    public void actualizarDespuesDeEnemigos(boolean autoridadPuertas) {
        if (autoridadPuertas) actualizarPuertas();
    }

    public void dibujarIndicadores(ShapeRenderer shapeRenderer) {

        for (int i = 0; i < aparicionesPendientes.size; i++) {
            aparicionesPendientes.get(i).indicador.dibujar(shapeRenderer);
        }

        gestorAsaltoNucleo.dibujarIndicadores(shapeRenderer);
    }
}
