package com.secretprotocol.utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;

public class GestorMusica {

    private static final float VOLUMEN_BASE = 0.40f;
    private static final float DURACION_TRANSICION = 1.5f;
    private static final float DURACION_FADE_CAPA = 2.3f;

    private static GestorMusica instancia;

    // Música estándar
    private Music musicaActual;
    private Music musicaEntrante;

    private String archivoActual;
    private String archivoEntrante;
    private String musicaMapa;

    // Música por capas
    private Music capaBase;
    private Music capaExtra;

    private String archivoCapaBase;
    private String archivoCapaExtra;

    private boolean modoCapasActivo;
    private boolean faseFinalActiva;

    private float mezclaCapaExtra;

    // Transiciones
    private float tiempoTransicion;
    private float volumenInicialActual;

    // Pausa
    private boolean pausado;
    private float factorPausa = 1f;
    private float duracionFadePausa = 0.22f;

    public static GestorMusica obtener() {
        if (instancia == null) {
            instancia = new GestorMusica();
        }
        return instancia;
    }

    private float getVolumenObjetivo() {
        return VOLUMEN_BASE * MathUtils.clamp(
            ConfiguracionJuego.volumenMusica,
            0f,
            1f
        );
    }

    private float getMultiplicadorPausa() {
        return Interpolation.smooth.apply(
            MathUtils.clamp(factorPausa, 0f, 1f)
        );
    }

    // ------------------------------------------------------------
    // MÚSICA POR CAPAS
    // ------------------------------------------------------------

    public void prepararMusicaPorCapas(
            String rutaCapaBase,
            String rutaCapaExtra) {

        if (rutaCapaBase == null || rutaCapaBase.isEmpty()) {
            return;
        }

        if (modoCapasActivo
                && rutaCapaBase.equals(archivoCapaBase)
                && (
                    (rutaCapaExtra == null && archivoCapaExtra == null)
                    || (rutaCapaExtra != null
                    && rutaCapaExtra.equals(archivoCapaExtra))
                )) {

            pausado = false;
            factorPausa = 1f;
            faseFinalActiva = false;
            mezclaCapaExtra = 0f;

            if (capaBase != null) {
                capaBase.stop();
                capaBase.setPosition(0f);
                capaBase.setVolume(getVolumenObjetivo());
                capaBase.play();
            }

            if (capaExtra != null) {
                capaExtra.stop();
                capaExtra.setPosition(0f);
                capaExtra.setVolume(0f);
                capaExtra.play();
            }

            actualizarVolumen();
            return;
        }

        limpiarMusicaSimple();
        limpiarCapas();

        modoCapasActivo = false;
        faseFinalActiva = false;
        mezclaCapaExtra = 0f;

        pausado = false;
        factorPausa = 1f;

        archivoCapaBase = rutaCapaBase;
        archivoCapaExtra = rutaCapaExtra;

        try {

            capaBase = Gdx.audio.newMusic(
                Gdx.files.internal(rutaCapaBase)
            );

            capaBase.setLooping(true);
            capaBase.setVolume(getVolumenObjetivo());
            capaBase.play();

            modoCapasActivo = true;

            System.out.println(
                "Música base iniciada: " + rutaCapaBase
            );

        } catch (Exception e) {

            System.out.println(
                "Error al iniciar música base: "
                + rutaCapaBase
                + " -> "
                + e.getMessage()
            );

            limpiarCapas();
            modoCapasActivo = false;
            return;
        }

        if (rutaCapaExtra != null && !rutaCapaExtra.isEmpty()) {

            try {

                capaExtra = Gdx.audio.newMusic(
                    Gdx.files.internal(rutaCapaExtra)
                );

                capaExtra.setLooping(true);
                capaExtra.setVolume(0f);

                // Ambas pistas comienzan desde la misma posición.
                capaExtra.setPosition(capaBase.getPosition());
                capaExtra.play();

                System.out.println(
                    "Capa extra iniciada: " + rutaCapaExtra
                );

            } catch (Exception e) {

                System.out.println(
                    "Error al iniciar capa extra: "
                    + rutaCapaExtra
                    + " -> "
                    + e.getMessage()
                );

                if (capaExtra != null) {
                    capaExtra.dispose();
                    capaExtra = null;
                }

                archivoCapaExtra = null;
            }
        }

        actualizarVolumen();
    }

    public void activarFaseFinal() {
        setFaseFinalActiva(true);
    }

    public void desactivarFaseFinal() {
        setFaseFinalActiva(false);
    }

    public void setFaseFinalActiva(boolean activa) {
        faseFinalActiva = activa;
    }

    public boolean isFaseFinalActiva() {
        return faseFinalActiva;
    }

    // ------------------------------------------------------------
    // VOLUMEN
    // ------------------------------------------------------------

    public void actualizarVolumen() {

        float volumenObjetivo = getVolumenObjetivo();
        float multiplicadorPausa = getMultiplicadorPausa();

        if (modoCapasActivo) {

            if (capaBase != null) {
                capaBase.setVolume(
                    volumenObjetivo * multiplicadorPausa
                );
            }

            if (capaExtra != null) {

                float mezcla = Interpolation.smooth.apply(
                    MathUtils.clamp(mezclaCapaExtra, 0f, 1f)
                );

                capaExtra.setVolume(
                    volumenObjetivo * mezcla * multiplicadorPausa
                );
            }

            return;
        }

        if (musicaEntrante == null) {

            if (musicaActual != null) {
                musicaActual.setVolume(
                    volumenObjetivo * multiplicadorPausa
                );
            }

            return;
        }

        float progreso = MathUtils.clamp(
            tiempoTransicion / DURACION_TRANSICION,
            0f,
            1f
        );

        if (musicaActual != null) {
            musicaActual.setVolume(
                volumenInicialActual * (1f - progreso) * multiplicadorPausa
            );
        }

        musicaEntrante.setVolume(
            volumenObjetivo * progreso * multiplicadorPausa
        );
    }

    // ------------------------------------------------------------
    // MÚSICA DE MAPA / JEFE
    // ------------------------------------------------------------

    public void reproducirMusicaMapa(String archivo) {

        musicaMapa = archivo;

        modoCapasActivo = false;
        faseFinalActiva = false;
        mezclaCapaExtra = 0f;

        limpiarCapas();

        if (pausado) {
            reemplazarDesdePausa(archivo);
            return;
        }

        cambiarMusica(archivo);
    }

    public void reproducirMusicaJefe(String archivo) {

        modoCapasActivo = false;
        faseFinalActiva = false;
        mezclaCapaExtra = 0f;

        limpiarCapas();

        cambiarMusica(archivo);
    }

    public void restaurarMusicaMapa() {

        if (musicaMapa == null) {
            return;
        }

        modoCapasActivo = false;
        faseFinalActiva = false;
        mezclaCapaExtra = 0f;

        limpiarCapas();

        cambiarMusica(musicaMapa);
    }

    // ------------------------------------------------------------
    // PAUSA
    // ------------------------------------------------------------

    public void pausarConFade(float duracionSegundos) {

        pausado = true;

        duracionFadePausa = Math.max(
            0.01f,
            duracionSegundos
        );
    }

    public void reanudarConFade(float duracionSegundos) {

        pausado = false;

        duracionFadePausa = Math.max(
            0.01f,
            duracionSegundos
        );

        iniciarSiDetenida(musicaActual);
        iniciarSiDetenida(musicaEntrante);
        iniciarSiDetenida(capaBase);
        iniciarSiDetenida(capaExtra);

        actualizarVolumen();
    }

    private void iniciarSiDetenida(Music pista) {

        if (pista != null && !pista.isPlaying()) {
            pista.play();
        }
    }

    // ------------------------------------------------------------
    // CAMBIOS DE MÚSICA
    // ------------------------------------------------------------

    private void reemplazarDesdePausa(String archivo) {

        limpiarMusicaSimple();

        archivoActual = null;
        archivoEntrante = null;

        pausado = false;
        factorPausa = 1f;

        volumenInicialActual = 0f;

        if (archivo == null || archivo.isEmpty()) {
            return;
        }

        try {

            musicaEntrante = Gdx.audio.newMusic(
                Gdx.files.internal(archivo)
            );

            archivoEntrante = archivo;

            musicaEntrante.setLooping(true);
            musicaEntrante.setVolume(0f);
            musicaEntrante.play();

            tiempoTransicion = 0f;

        } catch (Exception e) {

            System.out.println(
                "Error al reemplazar música: " + e.getMessage()
            );

            musicaEntrante = null;
            archivoEntrante = null;
        }
    }

    private void cambiarMusica(String archivo) {

        if (archivo == null || archivo.isEmpty()) {
            return;
        }

        if (archivo.equals(archivoEntrante)) {
            return;
        }

        if (musicaEntrante == null
                && archivo.equals(archivoActual)) {
            return;
        }

        if (musicaEntrante != null) {

            if (musicaActual != null) {
                musicaActual.stop();
                musicaActual.dispose();
            }

            musicaActual = musicaEntrante;
            archivoActual = archivoEntrante;

            musicaEntrante = null;
            archivoEntrante = null;
        }

        float multiplicadorActual = getMultiplicadorPausa();

        volumenInicialActual =
            musicaActual != null && multiplicadorActual > 0.001f
            ? musicaActual.getVolume() / multiplicadorActual
            : 0f;

        try {

            musicaEntrante = Gdx.audio.newMusic(
                Gdx.files.internal(archivo)
            );

            archivoEntrante = archivo;

            musicaEntrante.setLooping(true);
            musicaEntrante.setVolume(0f);

            if (!pausado || factorPausa > 0.001f) {
                musicaEntrante.play();
            }

            tiempoTransicion = 0f;

        } catch (Exception e) {

            System.out.println(
                "Error al cambiar música: "
                + archivo
                + " -> "
                + e.getMessage()
            );

            musicaEntrante = null;
            archivoEntrante = null;
        }
    }

    // ------------------------------------------------------------
    // ACTUALIZACIÓN
    // ------------------------------------------------------------

    public void actualizar(float delta) {

        if (pausado) {

            factorPausa = Math.max(
                0f,
                factorPausa - delta / duracionFadePausa
            );

        } else {

            factorPausa = Math.min(
                1f,
                factorPausa + delta / duracionFadePausa
            );
        }

        if (pausado && factorPausa <= 0.001f) {

            pausarPistaSiSuena(musicaActual);
            pausarPistaSiSuena(musicaEntrante);
            pausarPistaSiSuena(capaBase);
            pausarPistaSiSuena(capaExtra);

            return;
        }

        // --------------------------------------------------------
        // SISTEMA DE CAPAS
        // --------------------------------------------------------

        if (modoCapasActivo) {

            if (capaExtra != null) {

                float objetivoMezcla =
                    faseFinalActiva ? 1f : 0f;

                float velocidadMezcla =
                    delta / DURACION_FADE_CAPA;

                if (mezclaCapaExtra < objetivoMezcla) {

                    mezclaCapaExtra = Math.min(
                        objetivoMezcla,
                        mezclaCapaExtra + velocidadMezcla
                    );

                } else if (mezclaCapaExtra > objetivoMezcla) {

                    mezclaCapaExtra = Math.max(
                        objetivoMezcla,
                        mezclaCapaExtra - velocidadMezcla
                    );
                }
            }

            actualizarVolumen();
            return;
        }

        // --------------------------------------------------------
        // SISTEMA ESTÁNDAR
        // --------------------------------------------------------

        if (musicaEntrante == null) {
            actualizarVolumen();
            return;
        }

        if (!pausado) {
            tiempoTransicion += delta;
        }

        actualizarVolumen();

        float progreso = MathUtils.clamp(
            tiempoTransicion / DURACION_TRANSICION,
            0f,
            1f
        );

        if (progreso >= 1f) {

            if (musicaActual != null) {
                musicaActual.stop();
                musicaActual.dispose();
            }

            musicaActual = musicaEntrante;
            archivoActual = archivoEntrante;

            musicaEntrante = null;
            archivoEntrante = null;

            actualizarVolumen();
        }
    }

    private void pausarPistaSiSuena(Music pista) {

        if (pista != null && pista.isPlaying()) {
            pista.setVolume(0f);
            pista.pause();
        }
    }

    // ------------------------------------------------------------
    // LIMPIEZA
    // ------------------------------------------------------------

    private void limpiarMusicaSimple() {

        if (musicaActual != null) {
            musicaActual.stop();
            musicaActual.dispose();
            musicaActual = null;
        }

        if (musicaEntrante != null) {
            musicaEntrante.stop();
            musicaEntrante.dispose();
            musicaEntrante = null;
        }

        archivoActual = null;
        archivoEntrante = null;
    }

    private void limpiarCapas() {

        if (capaBase != null) {
            capaBase.stop();
            capaBase.dispose();
            capaBase = null;
        }

        if (capaExtra != null) {
            capaExtra.stop();
            capaExtra.dispose();
            capaExtra = null;
        }

        archivoCapaBase = null;
        archivoCapaExtra = null;
    }

    public void detener() {

        limpiarMusicaSimple();
        limpiarCapas();

        modoCapasActivo = false;
        faseFinalActiva = false;
        mezclaCapaExtra = 0f;

        musicaMapa = null;

        pausado = false;
        factorPausa = 1f;
    }

    public void dispose() {
        detener();
        instancia = null;
    }
}