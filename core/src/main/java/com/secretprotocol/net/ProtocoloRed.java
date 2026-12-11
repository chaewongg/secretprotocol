package com.secretprotocol.net;

import java.util.Locale;

public final class ProtocoloRed {

    public static final int PUERTO_DEFECTO = 7777;

    public static final String HOLA = "HOLA";
    public static final String NAVE = "NAVE";
    public static final String LISTO = "LISTO";
    public static final String INICIO = "INICIO";
    public static final String INICIAR = "INICIO";
    public static final String ESTADO = "ESTADO";
    public static final String DISPARO = "DISPARO";
    public static final String HABILIDAD = "HABILIDAD";
    public static final String ZONA_TRIGGER = "ZONA_TRIGGER";
    public static final String CHECKPOINT_ALCANZADO = "CHECKPOINT_ALCANZADO";
    public static final String TELEPORT_CHECKPOINT = "TELEPORT_CHECKPOINT";
    public static final String ENEMIGO_SPAWN = "ENEMIGO_SPAWN";
    public static final String ENEMIGO_DANIO_SOLICITADO = "ENEMIGO_DANIO_SOLICITADO";
    public static final String ENEMIGO_EMPUJE_SOLICITADO = "ENEMIGO_EMPUJE_SOLICITADO";
    public static final String ENEMIGO_ESTADO = "ENEMIGO_ESTADO";
    public static final String ENEMIGO_POSICION = "ENEMIGO_POSICION";
    public static final String ENEMIGO_PROYECTILES = "ENEMIGO_PROYECTILES";
    public static final String ENEMIGO_PROYECTIL_IMPACTO = "ENEMIGO_PROYECTIL_IMPACTO";
    public static final String PUERTAS_ESTADO = "PUERTAS_ESTADO";
    public static final String ENEMIGO_DANIO = "ENEMIGO_DANIO";
    public static final String ENEMIGO_MUERTE = "ENEMIGO_MUERTE";
    public static final String NUCLEO = "NUCLEO";
    public static final String JUGADOR_CAIDO = "JUGADOR_CAIDO";
    public static final String REAPARECER_COOP = "REAPARECER_COOP";
    public static final String CHAT = "CHAT";
    public static final String SALIR = "SALIR";

    private ProtocoloRed() {}

    public static String hola(String nickname, String nave) {
        return HOLA + "|" + limpiar(nickname) + "|" + limpiar(nave);
    }

    public static String nave(String nave) {
        return NAVE + "|" + limpiar(nave);
    }

    public static String listo(boolean listo) {
        return LISTO + "|" + (listo ? "1" : "0");
    }

    public static String inicio(String mapa) {
        return INICIO + "|" + limpiar(mapa);
    }

    public static String iniciar(String mapa, int dificultad, boolean competitivo) {
        return INICIO + "|" + limpiar(mapa) + "|" + dificultad + "|" + (competitivo ? "1" : "0");
    }

    public static String chat(String nickname, String nave, String texto) {
        String msgLimpio = limpiar(texto);
        if (msgLimpio.length() > 140) {
            msgLimpio = msgLimpio.substring(0, 140);
        }
        return CHAT + "|" + limpiar(nickname) + "|" + limpiar(nave) + "|" + msgLimpio;
    }

    public static String checkpointAlcanzado(int indiceCheckpoint, float x, float y) {
        return String.format(Locale.US, "%s|%d|%.1f|%.1f", CHECKPOINT_ALCANZADO, indiceCheckpoint, x, y);
    }

    public static String teleportCheckpoint(int indiceCheckpoint, float x, float y) {
        return String.format(Locale.US, "%s|%d|%.1f|%.1f", TELEPORT_CHECKPOINT, indiceCheckpoint, x, y);
    }

    public static String estado(
            float x,
            float y,
            float angulo,
            boolean moviendo,
            float vida,
            float vidaMax,
            String nave,
            float despY,
            float escala,
            float alpha,
            boolean visible,
            int modoShaderAegis,
            float intensidadShaderAegis,
            boolean matrizAegisActiva,
            float tiempoDistorsionKairax,
            boolean preparandoRebobinadoKairax,
            boolean ocultoAEnemigos,
            boolean seraphSeneloActivo,
            float seraphSeneloX,
            float seraphSeneloY) {

        return String.format(
            Locale.US,
            "%s|%.1f|%.1f|%.1f|%s|%.0f|%.0f|%s|%.1f|%.2f|%.2f|%s|%d|%.2f|%s|%.2f|%s|%s|%s|%.1f|%.1f",
            ESTADO,
            x,
            y,
            angulo,
            moviendo ? "1" : "0",
            vida,
            vidaMax,
            limpiar(nave),
            despY,
            escala,
            alpha,
            visible ? "1" : "0",
            modoShaderAegis,
            intensidadShaderAegis,
            matrizAegisActiva ? "1" : "0",
            tiempoDistorsionKairax,
            preparandoRebobinadoKairax ? "1" : "0",
            ocultoAEnemigos ? "1" : "0",
            seraphSeneloActivo ? "1" : "0",
            seraphSeneloX,
            seraphSeneloY
        );
    }

    public static String disparo(
            float x,
            float y,
            float dirX,
            float dirY,
            float velocidad,
            float tamanio,
            float danio,
            boolean explosivo,
            boolean usarSpriteAliado,
            boolean atraviesaProyectiles,
            String nave,
            String objetivoId,
            float velocidadGiro) {

        return String.format(
            Locale.US,
            "%s|%.1f|%.1f|%.3f|%.3f|%.1f|%.1f|%.1f|%s|%s|%s|%s|%s|%.2f",
            DISPARO,
            x,
            y,
            dirX,
            dirY,
            velocidad,
            tamanio,
            danio,
            explosivo ? "1" : "0",
            usarSpriteAliado ? "1" : "0",
            atraviesaProyectiles ? "1" : "0",
            limpiar(nave),
            limpiar(objetivoId),
            velocidadGiro
        );
    }

    public static String habilidad(String nave, String accion, float x1, float y1, float x2, float y2) {
        return String.format(
            Locale.US,
            "%s|%s|%s|%.1f|%.1f|%.1f|%.1f",
            HABILIDAD,
            limpiar(nave),
            limpiar(accion),
            x1,
            y1,
            x2,
            y2
        );
    }

    public static String zonaTrigger(String nombreZona) {
        return ZONA_TRIGGER + "|" + limpiar(nombreZona);
    }

    public static String enemigoSpawn(String id, String tipo, float x, float y) {
        return enemigoSpawn(id, tipo, x, y, 0);
    }

    public static String enemigoSpawn(String id, String tipo, float x, float y, int tipoLista) {
        return String.format(
            Locale.US,
            "%s|%s|%s|%.2f|%.2f|%d",
            ENEMIGO_SPAWN, limpiar(id), limpiar(tipo), x, y, tipoLista
        );
    }

    public static String enemigoDanioSolicitado(String id, float danio) {
        return enemigoDanioSolicitado(id, danio, 0f, 0f);
    }

    public static String enemigoDanioSolicitado(String id, float danio, float empujeX, float empujeY) {
        return String.format(Locale.US, "%s|%s|%.3f|%.3f|%.3f",
            ENEMIGO_DANIO_SOLICITADO, limpiar(id), danio, empujeX, empujeY);
    }

    public static String enemigoEmpujeSolicitado(String id, float x, float y) {
        return String.format(Locale.US, "%s|%s|%.4f|%.4f",
            ENEMIGO_EMPUJE_SOLICITADO, limpiar(id), x, y);
    }

    public static String enemigoEstado(String id, float vida, boolean activo) {
        return String.format(Locale.US, "%s|%s|%.3f|%s", ENEMIGO_ESTADO, limpiar(id), vida, activo ? "1" : "0");
    }

    public static String enemigoPosicion(String id, float x, float y) {
        return String.format(Locale.US, "%s|%s|%.2f|%.2f", ENEMIGO_POSICION, limpiar(id), x, y);
    }

    public static String enemigoProyectiles(String snapshot) {
        return ENEMIGO_PROYECTILES + "|" + (snapshot == null ? "" : snapshot);
    }

    public static String enemigoProyectilImpacto(String id) {
        return ENEMIGO_PROYECTIL_IMPACTO + "|" + limpiar(id);
    }

    public static String puertasEstado(String snapshot) {
        return PUERTAS_ESTADO + "|" + (snapshot == null ? "" : snapshot);
    }

    public static String enemigoDanio(int indice, int tipoLista, float x, float y, int danio) {
        return String.format(Locale.US, "%s|%d|%d|%.1f|%.1f|%d", ENEMIGO_DANIO, indice, tipoLista, x, y, danio);
    }

    public static String enemigoMuerte(int indice, int tipoLista, float x, float y) {
        return String.format(Locale.US, "%s|%d|%d|%.1f|%.1f", ENEMIGO_MUERTE, indice, tipoLista, x, y);
    }

    public static String nucleo(boolean activado, int vida, boolean destruido) {
        return NUCLEO + "|" + (activado ? "1" : "0") + "|" + vida + "|" + (destruido ? "1" : "0");
    }

    public static String jugadorCaido(boolean caido) {
        return JUGADOR_CAIDO + "|" + (caido ? "1" : "0");
    }

    public static String reaparecerCoop(float x, float y) {
        return String.format(Locale.US, "%s|%.1f|%.1f", REAPARECER_COOP, x, y);
    }

    public static int extraerIdOrigen(String mensaje) {
        if (mensaje == null || !mensaje.startsWith("DE|")) {
            return -1;
        }
        int segundoSep = mensaje.indexOf('|', 3);
        if (segundoSep < 0) {
            return -1;
        }
        try {
            return Integer.parseInt(mensaje.substring(3, segundoSep));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String[] dividir(String mensaje) {
        if (mensaje == null || mensaje.isEmpty()) {
            return new String[0];
        }
        if (mensaje.startsWith("DE|")) {
            int segundoSep = mensaje.indexOf('|', 3);
            if (segundoSep >= 0) {
                mensaje = mensaje.substring(segundoSep + 1);
            }
        }
        return mensaje.split("\\|");
    }

    private static String limpiar(String texto) {
        if (texto == null) return "";
        return texto.replace("|", "").replace("\n", "").replace("\r", "").trim();
    }
}