package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;


import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class GestorAsaltoNucleo {

    private static final String CAPA_SPAWNS = "spawnsNucleo";

    private static final int MAX_ENEMIGOS_ACTIVOS = 37;
    private static final int ENEMIGOS_POR_TANDA = 5;

    private static final float INTERVALO_INICIAL = 5f;
    private static final float INTERVALO_MINIMO = 2.5f;
    private static final float TIEMPO_ESCALADO = 30f;
    private static final float REDUCCION_INTERVALO = 0.5f;

    private static final float MARGEN_SEGURIDAD = 8f;
    private static final float SEPARACION_ENTIDADES = 20f;

    private static class AparicionPendiente {

        final LectorOleadasTiled.DatosSpawn spawn;
        final IndicadorSpawn indicador;

        AparicionPendiente(
                LectorOleadasTiled.DatosSpawn spawn) {

            this.spawn = spawn;

            indicador = new IndicadorSpawn(
                spawn.x + obtenerAncho(spawn.tipo) / 2f,
                spawn.y + obtenerAlto(spawn.tipo) / 2f
            );
        }
    }

    private final Escenario escenario;

    private final Array<EfectoExplosion> efectosExplosion;

    private final Array<LectorOleadasTiled.DatosSpawn> puntosSpawn;

    private final Array<Enemigo> enemigos =
        new Array<>(false, 16);

    private final Array<AparicionPendiente> pendientes =
        new Array<>(false, 16);

    private final Rectangle areaTemporal = new Rectangle();
    private final Rectangle areaComparacion = new Rectangle();

    private boolean activo;
    private boolean terminado;
    private boolean recursosLiberados;

    private float tiempoEncuentro;
    private float temporizadorTanda;

    private int siguientePunto;

    /**
     * Constructor compatible con la versión anterior.
     */
    public GestorAsaltoNucleo(Escenario escenario) {
        this(escenario, new Array<EfectoExplosion>());
    }

    /**
     * Constructor principal.
     * Recibe el arreglo compartido de explosiones del juego.
     */
    public GestorAsaltoNucleo(
            Escenario escenario,
            Array<EfectoExplosion> efectosExplosion) {

        if (escenario == null) {
            throw new IllegalArgumentException(
                "El escenario del asalto no puede ser null."
            );
        }

        this.escenario = escenario;

        this.efectosExplosion = efectosExplosion != null
            ? efectosExplosion
            : new Array<EfectoExplosion>();

        if (escenario.getMapa() != null) {

            puntosSpawn =
                LectorOleadasTiled.cargarSpawnsDesdeMapa(
                    escenario.getMapa(),
                    CAPA_SPAWNS
                );

        } else {

            puntosSpawn =
                new Array<LectorOleadasTiled.DatosSpawn>();
        }

        if (puntosSpawn.size == 0) {

            System.out.println(
                "Aviso: no hay puntos de aparición válidos "
                + "en la capa '" + CAPA_SPAWNS + "'."
            );
        } else {

            System.out.println(
                "Puntos de aparición del asalto cargados: "
                + puntosSpawn.size
            );
        }
    }

    // ------------------------------------------------------------
    // ACTUALIZACIÓN
    // ------------------------------------------------------------

    public void actualizar(
            float delta,
            boolean encuentroActivado,
            Nave jugador,
            EnemigoNucleo nucleo,
            Array<Enemigo> enemigosNormales) {
        actualizar(delta, encuentroActivado, jugador, nucleo, enemigosNormales, true);
    }

    public void actualizar(
            float delta,
            boolean encuentroActivado,
            Nave jugador,
            EnemigoNucleo nucleo,
            Array<Enemigo> enemigosNormales,
            boolean autoridadSpawns) {

        if (terminado || recursosLiberados || !encuentroActivado) {
            return;
        }

        if (!activo) {

            activo = true;
            temporizadorTanda = 0f;
            tiempoEncuentro = 0f;

            System.out.println(
                "Asalto del núcleo iniciado."
            );
        }

        if (jugador == null
                || nucleo == null
                || !nucleo.estaActiva()) {
            return;
        }

        if (enemigosNormales == null) {
            enemigosNormales = new Array<Enemigo>();
        }

        delta = Math.max(0f, delta);

        if (delta == 0f) {
            return;
        }

        tiempoEncuentro += delta;

        actualizarIndicadores(
            delta,
            jugador,
            nucleo,
            enemigosNormales
        );

        if (autoridadSpawns) {
            temporizadorTanda += delta;

            float intervalo = obtenerIntervaloActual();

            if (temporizadorTanda >= intervalo) {
                temporizadorTanda -= intervalo;
                generarTanda(jugador, nucleo, enemigosNormales);
            }
        }
    }

    // ------------------------------------------------------------
    // ESCALADO DE DIFICULTAD
    // ------------------------------------------------------------

    private float obtenerIntervaloActual() {

        float reduccion =
            (tiempoEncuentro / TIEMPO_ESCALADO)
            * REDUCCION_INTERVALO;

        return Math.max(
            INTERVALO_MINIMO,
            INTERVALO_INICIAL - reduccion
        );
    }

    // ------------------------------------------------------------
    // GENERACIÓN DE TANDAS
    // ------------------------------------------------------------

    private void generarTanda(
            Nave jugador,
            EnemigoNucleo nucleo,
            Array<Enemigo> enemigosNormales) {

        if (puntosSpawn.size == 0) {
            return;
        }

        int ocupados =
            contarEnemigosActivos() + pendientes.size;

        int disponibles =
            MAX_ENEMIGOS_ACTIVOS - ocupados;

        int cantidad = Math.min(
            ENEMIGOS_POR_TANDA,
            disponibles
        );

        if (cantidad <= 0) {
            return;
        }

        int generados = 0;
        int intentos = 0;

        int maxIntentos = puntosSpawn.size * 2;

        while (generados < cantidad
                && intentos < maxIntentos) {

            LectorOleadasTiled.DatosSpawn spawn =
                puntosSpawn.get(siguientePunto);

            siguientePunto =
                (siguientePunto + 1) % puntosSpawn.size;

            intentos++;

            if (!validarAparicion(
                    spawn,
                    null,
                    jugador,
                    nucleo,
                    enemigosNormales)) {
                continue;
            }

            pendientes.add(
                new AparicionPendiente(spawn)
            );

            generados++;
        }
    }

    // ------------------------------------------------------------
    // VALIDACIÓN DE APARICIONES
    // ------------------------------------------------------------

    private boolean validarAparicion(
            LectorOleadasTiled.DatosSpawn spawn,
            AparicionPendiente aparicionIgnorada,
            Nave jugador,
            EnemigoNucleo nucleo,
            Array<Enemigo> enemigosNormales) {

        if (spawn == null || spawn.tipo == null) {
            return false;
        }

        float ancho = obtenerAncho(spawn.tipo);
        float alto = obtenerAlto(spawn.tipo);

        areaTemporal.set(
            spawn.x - MARGEN_SEGURIDAD,
            spawn.y - MARGEN_SEGURIDAD,
            ancho + MARGEN_SEGURIDAD * 2f,
            alto + MARGEN_SEGURIDAD * 2f
        );

        if (!cabeEnEscenario(areaTemporal)) {
            return false;
        }

        // Evitar aparecer encima del jugador.
        if (jugador != null
                && solapaConEntidad(
                    areaTemporal,
                    jugador.getPosicion().x,
                    jugador.getPosicion().y,
                    jugador.getAncho(),
                    jugador.getAlto())) {

            return false;
        }

        // Evitar aparecer encima del núcleo.
        if (nucleo != null
                && nucleo.estaActiva()
                && solapaConEntidad(
                    areaTemporal,
                    nucleo.getPosicion().x,
                    nucleo.getPosicion().y,
                    nucleo.getAncho(),
                    nucleo.getAlto())) {

            return false;
        }

        // Evitar aparecer encima de enemigos de oleadas normales.
        if (enemigosNormales != null) {

            for (int i = 0; i < enemigosNormales.size; i++) {

                Enemigo enemigo = enemigosNormales.get(i);

                if (enemigo == null || !enemigo.estaActiva()) {
                    continue;
                }

                if (solapaConEntidad(
                        areaTemporal,
                        enemigo.getPosicion().x,
                        enemigo.getPosicion().y,
                        enemigo.getAncho(),
                        enemigo.getAlto())) {

                    return false;
                }
            }
        }

        // Evitar aparecer encima de enemigos del propio asalto.
        for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo == null || !enemigo.estaActiva()) {
                continue;
            }

            if (solapaConEntidad(
                    areaTemporal,
                    enemigo.getPosicion().x,
                    enemigo.getPosicion().y,
                    enemigo.getAncho(),
                    enemigo.getAlto())) {

                return false;
            }
        }

        // Evitar que dos indicadores anuncien apariciones
        // en el mismo espacio.
        for (int i = 0; i < pendientes.size; i++) {

            AparicionPendiente pendiente = pendientes.get(i);

            if (pendiente == aparicionIgnorada) {
                continue;
            }

            float otroAncho =
                obtenerAncho(pendiente.spawn.tipo);

            float otroAlto =
                obtenerAlto(pendiente.spawn.tipo);

            if (solapaConEntidad(
                    areaTemporal,
                    pendiente.spawn.x,
                    pendiente.spawn.y,
                    otroAncho,
                    otroAlto)) {

                return false;
            }
        }

        return true;
    }

    /**
     * Comprueba el área completa de aparición.
     * Se revisan esquinas, centros de los lados y centro.
     */
    private boolean cabeEnEscenario(Rectangle area) {

        float izquierda = area.x;
        float derecha = area.x + area.width - 1f;

        float abajo = area.y;
        float arriba = area.y + area.height - 1f;

        float centroX = area.x + area.width / 2f;
        float centroY = area.y + area.height / 2f;

        return escenario.esTransitable(izquierda, abajo)
            && escenario.esTransitable(derecha, abajo)
            && escenario.esTransitable(izquierda, arriba)
            && escenario.esTransitable(derecha, arriba)
            && escenario.esTransitable(centroX, centroY)
            && escenario.esTransitable(centroX, abajo)
            && escenario.esTransitable(centroX, arriba)
            && escenario.esTransitable(izquierda, centroY)
            && escenario.esTransitable(derecha, centroY);
    }

    private boolean solapaConEntidad(
            Rectangle area,
            float x,
            float y,
            float ancho,
            float alto) {

        areaComparacion.set(
            x - SEPARACION_ENTIDADES / 2f,
            y - SEPARACION_ENTIDADES / 2f,
            ancho + SEPARACION_ENTIDADES,
            alto + SEPARACION_ENTIDADES
        );

        return area.overlaps(areaComparacion);
    }

    // ------------------------------------------------------------
    // INDICADORES Y MATERIALIZACIÓN
    // ------------------------------------------------------------

    private void actualizarIndicadores(
            float delta,
            Nave jugador,
            EnemigoNucleo nucleo,
            Array<Enemigo> enemigosNormales) {

        for (int i = pendientes.size - 1; i >= 0; i--) {

            AparicionPendiente pendiente = pendientes.get(i);

            pendiente.indicador.actualizar(delta);

            if (!pendiente.indicador.estaTerminado()) {
                continue;
            }

            // Se vuelve a validar justo antes de materializar.
            // El jugador o los enemigos pudieron ocupar el punto
            // durante la animación del indicador.
            if (!validarAparicion(
                    pendiente.spawn,
                    pendiente,
                    jugador,
                    nucleo,
                    enemigosNormales)) {

                pendientes.removeIndex(i);
                continue;
            }

            // El límite incluye enemigos activos y apariciones
            // que todavía están materializándose.
            if (contarEnemigosActivos() >= MAX_ENEMIGOS_ACTIVOS) {

                pendientes.removeIndex(i);
                continue;
            }

            Enemigo enemigo = CreacionEnemigos.crearEnemigo(
                pendiente.spawn.tipo,
                pendiente.spawn.x,
                pendiente.spawn.y,
                efectosExplosion
            );

            if (enemigo != null) {

                enemigos.add(enemigo);

                System.out.println(
                    "Enemigo del asalto generado: "
                    + pendiente.spawn.tipo
                );
            }

            pendientes.removeIndex(i);
        }
    }

    // ------------------------------------------------------------
    // DIMENSIONES DE ENEMIGOS
    // ------------------------------------------------------------

    private static float obtenerAncho(TipoEnemigo tipo) {

        switch (tipo) {

            case ARTILLERO:
                return 45f;

            case DISPARADOR:
                return 50f;

            case EXPLOSIVO:
                return 60f;

            default:
                return 50f;
        }
    }

    private static float obtenerAlto(TipoEnemigo tipo) {
        return obtenerAncho(tipo);
    }

    // ------------------------------------------------------------
    // CONSULTAS
    // ------------------------------------------------------------

    private int contarEnemigosActivos() {

        int cantidad = 0;

        for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo != null && enemigo.estaActiva()) {
                cantidad++;
            }
        }

        return cantidad;
    }

    // ------------------------------------------------------------
    // DIBUJO
    // ------------------------------------------------------------

    public void dibujarIndicadores(ShapeRenderer renderer) {

        if (renderer == null) {
            return;
        }

        for (int i = 0; i < pendientes.size; i++) {
            pendientes.get(i).indicador.dibujar(renderer);
        }
    }

    // ------------------------------------------------------------
    // ACCESOS
    // ------------------------------------------------------------

    /** Añade a la lista de asalto un enemigo creado desde un spawn autoritativo del host. */
    public void agregarEnemigoRemoto(Enemigo enemigo) {
        if (enemigo != null) {
            enemigos.add(enemigo);
        }
    }

    /**
     * Acceso utilizado por MundoJuego.
     */
    public Array<Enemigo> getEnemigosAsalto() {
        return enemigos;
    }

    /**
     * Conservado para compatibilidad con llamadas anteriores.
     */
    public Array<Enemigo> getEnemigos() {
        return enemigos;
    }

    public boolean estaActivo() {
        return activo && !terminado;
    }

    public boolean estaTerminado() {
        return terminado;
    }

    public int getCantidadEnemigosActivos() {
        return contarEnemigosActivos();
    }

    public int getCantidadAparicionesPendientes() {
        return pendientes.size;
    }

    // ------------------------------------------------------------
    // FINALIZACIÓN
    // ------------------------------------------------------------

    /**
     * Detiene nuevas apariciones, pero conserva los enemigos
     * que siguen vivos para que puedan terminar de combatirse.
     */
    public void finalizar() {

        if (terminado) {
            return;
        }

        terminado = true;
        activo = false;

        pendientes.clear();

        System.out.println(
            "Generación de enemigos del núcleo detenida."
        );
    }

    // ------------------------------------------------------------
    // LIBERACIÓN DE RECURSOS
    // ------------------------------------------------------------

    public void dispose() {

        if (recursosLiberados) {
            return;
        }

        recursosLiberados = true;
        terminado = true;
        activo = false;

        pendientes.clear();

        for (int i = 0; i < enemigos.size; i++) {

            Enemigo enemigo = enemigos.get(i);

            if (enemigo != null) {
                enemigo.disposeTextura();
            }
        }

        enemigos.clear();
    }
}
