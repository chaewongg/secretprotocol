package com.secretprotocol.utilities;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

public class ConfiguracionJuego {

    public enum ModoJuego {
        AVENTURA,
        COMPETITIVO
    }

    public static final String MAPA_1 = "levels/NewLevel/Map 5K.tmx";
    public static final String MAPA_2 = "levels/Level2/Map 2.tmx";

    public static final String MAPA_POR_DEFECTO = MAPA_1;

    public static final String[] MAPAS_DISPONIBLES = {
        MAPA_1,
        MAPA_2
    };

    private static final String MUSICA_NIVEL_1_BASE =
        "music/Lemonade/Lemonade (Instrumental).ogg";
    private static final String MUSICA_NIVEL_1_EXTRA =
        "music/Lemonade/Lemonade (Acapella).ogg";

    private static final String MUSICA_NIVEL_2_BASE =
        "music/FIRESTARTER/FIRESTARTER (Instrumental).ogg";
    private static final String MUSICA_NIVEL_2_EXTRA =
        "music/FIRESTARTER/FIRESTARTER (Acapella).ogg";

    public static float volumenMusica = 1.0f;
    public static boolean vsync = true;
    public static boolean pantallaCompleta = false;
    public static boolean modoDebug = false;

    // Identificador de la nave elegida ("KAIRAX", "AEGIS09" o "SERAPHM12")
    public static String naveSeleccionada = "KAIRAX";

    // Configuración de modo y partida competitiva
    public static ModoJuego modoJuego = ModoJuego.AVENTURA;
    public static String mapaSeleccionado = MAPA_POR_DEFECTO;
    public static String nicknameJugador = "PILOTO";

    public static void alternarModoDebug() {
        modoDebug = !modoDebug;
    }

    public static void aplicar() {
        Gdx.graphics.setVSync(vsync);
        if (Gdx.app.getType() == Application.ApplicationType.Desktop) {
            if (pantallaCompleta) {
                Graphics.DisplayMode mode = Gdx.graphics.getDisplayMode();
                Gdx.graphics.setFullscreenMode(mode);
            } else {
                Gdx.graphics.setWindowedMode(1280, 720);
            }
        }
    }

    public static void seleccionarModoAventura() {
        modoJuego = ModoJuego.AVENTURA;
        mapaSeleccionado = MAPA_POR_DEFECTO;
    }

    public static void seleccionarModoCompetitivo(String nickname) {
        modoJuego = ModoJuego.COMPETITIVO;
        String limpio = nickname != null ? nickname.trim() : "";
        nicknameJugador = limpio.isEmpty() ? "PILOTO" : limpio;
        seleccionarMapaAleatorio();
    }

    public static void seleccionarMapaPorIndice(int indice) {
        if (MAPAS_DISPONIBLES == null || MAPAS_DISPONIBLES.length == 0) {
            mapaSeleccionado = MAPA_POR_DEFECTO;
            return;
        }
        int seguro = MathUtils.clamp(indice, 0, MAPAS_DISPONIBLES.length - 1);
        mapaSeleccionado = MAPAS_DISPONIBLES[seguro];
    }

    public static int getIndiceMapaActual() {
        String actual = obtenerMapaActual();
        for (int i = 0; i < MAPAS_DISPONIBLES.length; i++) {
            if (MAPAS_DISPONIBLES[i] != null && MAPAS_DISPONIBLES[i].equals(actual)) {
                return i;
            }
        }
        return 0;
    }

    public static boolean tieneSiguienteMapa() {
        int siguiente = getIndiceMapaActual() + 1;
        return siguiente < MAPAS_DISPONIBLES.length
            && Gdx.files.internal(MAPAS_DISPONIBLES[siguiente]).exists();
    }

    public static boolean avanzarAlSiguienteMapa() {
        if (!tieneSiguienteMapa()) {
            return false;
        }
        seleccionarMapaPorIndice(getIndiceMapaActual() + 1);
        return true;
    }

    public static void seleccionarMapaAleatorio() {
        if (MAPAS_DISPONIBLES == null || MAPAS_DISPONIBLES.length == 0) {
            mapaSeleccionado = MAPA_POR_DEFECTO;
            return;
        }

        Array<String> validos = new Array<>(MAPAS_DISPONIBLES.length);
        for (String ruta : MAPAS_DISPONIBLES) {
            if (ruta != null && Gdx.files.internal(ruta).exists()) {
                validos.add(ruta);
            }
        }

        if (validos.size == 0) {
            mapaSeleccionado = MAPA_POR_DEFECTO;
            return;
        }

        mapaSeleccionado = validos.random();
    }

    public static String obtenerMapaActual() {
        if (mapaSeleccionado != null && Gdx.files.internal(mapaSeleccionado).exists()) {
            return mapaSeleccionado;
        }
        return MAPA_POR_DEFECTO;
    }

    public static String obtenerMusicaBaseActual() {
        if (getIndiceMapaActual() >= 1 && Gdx.files.internal(MUSICA_NIVEL_2_BASE).exists()) {
            return MUSICA_NIVEL_2_BASE;
        }
        return MUSICA_NIVEL_1_BASE;
    }

    public static String obtenerMusicaExtraActual() {
        if (getIndiceMapaActual() >= 1 && Gdx.files.internal(MUSICA_NIVEL_2_EXTRA).exists()) {
            return MUSICA_NIVEL_2_EXTRA;
        }
        return MUSICA_NIVEL_1_EXTRA;
    }

    public static boolean esCompetitivo() {
        return modoJuego == ModoJuego.COMPETITIVO;
    }

    public static String getNombreMapaCorto() {
        String actual = obtenerMapaActual();
        int barra = actual.lastIndexOf('/');
        String nombre = barra >= 0 ? actual.substring(barra + 1) : actual;
        if (nombre.endsWith(".tmx")) {
            nombre = nombre.substring(0, nombre.length() - 4);
        }
        return nombre.toUpperCase();
    }
}