package com.secretprotocol.game;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import java.util.Locale;

public class LectorOleadasTiled {

    // ------------------------------------------------------------
    // DATOS DE CADA PUNTO DE APARICIÓN
    // ------------------------------------------------------------

    public static class DatosSpawn {

        public TipoEnemigo tipo;

        public int oleada;
        public int cantidadTotal;
        public int cantidadGenerada;

        public float intervalo;
        public float temporizador;

        public boolean activado;

        public float x;
        public float y;

        public String zona;
        public boolean zonaDisparada;

        public String nombre;
        public String despuesDe;

        public final Array<Enemigo> generados =
            new Array<>(false, 16);

        public DatosSpawn(
                TipoEnemigo tipo,
                int oleada,
                int cantidad,
                float intervalo,
                float x,
                float y) {

            this.tipo = tipo;

            this.oleada = oleada;
            this.cantidadTotal = cantidad;
            this.cantidadGenerada = 0;

            this.intervalo = intervalo;
            this.temporizador = 0f;

            this.activado = false;

            this.x = x;
            this.y = y;

            this.zona = null;
            this.zonaDisparada = false;

            this.nombre = null;
            this.despuesDe = null;
        }
    }

    // ------------------------------------------------------------
    // CARGA PRINCIPAL
    // ------------------------------------------------------------

    public static Array<DatosSpawn> cargarSpawnsDesdeMapa(
            TiledMap mapa,
            String nombreCapa) {

        Array<DatosSpawn> listaSpawns =
            new Array<>(false, 64);

        if (mapa == null) {
            System.out.println(
                "Aviso: no se puede cargar spawns. El mapa es null."
            );

            return listaSpawns;
        }

        if (nombreCapa == null || nombreCapa.isEmpty()) {
            System.out.println(
                "Aviso: nombre de capa de spawns inválido."
            );

            return listaSpawns;
        }

        MapLayer capa = mapa.getLayers().get(nombreCapa);

        if (capa == null) {

            System.out.println(
                "Aviso: no se encontró la capa de objetos '"
                + nombreCapa + "'."
            );

            return listaSpawns;
        }

        int objetosLeidos = 0;
        int objetosIgnorados = 0;

        for (MapObject objeto : capa.getObjects()) {

            DatosSpawn datos = leerSpawn(objeto);

            if (datos == null) {
                objetosIgnorados++;
                continue;
            }

            listaSpawns.add(datos);
            objetosLeidos++;
        }

        System.out.println(
            "Spawns cargados: " + objetosLeidos
            + " | Objetos ignorados: " + objetosIgnorados
        );

        validarNombresDuplicados(listaSpawns);

        return listaSpawns;
    }

    // ------------------------------------------------------------
    // LEER UN OBJETO
    // ------------------------------------------------------------

    private static DatosSpawn leerSpawn(MapObject objeto) {

        if (objeto == null) {
            return null;
        }

        float x;
        float y;

        // Los rectángulos utilizan directamente su geometría.
        if (objeto instanceof RectangleMapObject) {

            Rectangle rectangulo =
                ((RectangleMapObject) objeto).getRectangle();

            x = rectangulo.x;
            y = rectangulo.y;

        } else {

            // Para puntos y otros objetos se utilizan las
            // coordenadas proporcionadas por Tiled.
            x = obtenerFloat(objeto, "x", Float.NaN);
            y = obtenerFloat(objeto, "y", Float.NaN);
        }

        if (Float.isNaN(x) || Float.isNaN(y)) {

            System.out.println(
                "Aviso: objeto '" + objeto.getName()
                + "' ignorado. No tiene coordenadas válidas."
            );

            return null;
        }

        // --------------------------------------------------------
        // PROPIEDADES
        // --------------------------------------------------------

        String tipoTexto = obtenerTexto(
            objeto, "tipo", "ARTILLERO"
        );

        String nombre = normalizarTexto(
            objeto.getName()
        );

        String zona = normalizarTexto(
            obtenerTexto(objeto, "zona", "")
        );

        String despuesDe = normalizarTexto(
            obtenerTexto(objeto, "despuesDe", "")
        );

        int oleada = obtenerEntero(
            objeto, "oleada", 1
        );

        int cantidad = obtenerEntero(
            objeto, "cantidad", 1
        );

        float intervalo = obtenerFloat(
            objeto, "intervalo", 0.3f
        );

        // --------------------------------------------------------
        // VALIDAR CANTIDAD
        // --------------------------------------------------------

        if (cantidad <= 0) {

            System.out.println(
                "Aviso: spawn '" + nombre
                + "' ignorado. cantidad debe ser mayor que cero."
            );

            return null;
        }

        // --------------------------------------------------------
        // VALIDAR INTERVALO
        // --------------------------------------------------------

        if (intervalo < 0f) {

            System.out.println(
                "Aviso: spawn '" + nombre
                + "' tiene un intervalo negativo. Se usará 0."
            );

            intervalo = 0f;
        }

        // --------------------------------------------------------
        // VALIDAR TIPO DE ENEMIGO
        // --------------------------------------------------------

        TipoEnemigo tipo;

        try {

            tipo = TipoEnemigo.valueOf(
                tipoTexto.toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException e) {

            System.out.println(
                "Aviso: spawn '" + nombre
                + "' ignorado. Tipo de enemigo desconocido: '"
                + tipoTexto + "'."
            );

            return null;
        }

        // --------------------------------------------------------
        // CONSTRUIR DATOS
        // --------------------------------------------------------

        DatosSpawn datos = new DatosSpawn(
            tipo,
            oleada,
            cantidad,
            intervalo,
            x,
            y
        );

        datos.nombre = nombre;
        datos.zona = zona;
        datos.despuesDe = despuesDe;

        System.out.println(
            "Spawn cargado: "
            + (nombre == null ? "(sin nombre)" : nombre)
            + " | Tipo: " + tipo
            + " | Cantidad: " + cantidad
            + " | Oleada: " + oleada
            + " | Posición: " + x + ", " + y
            + " | Zona: " + mostrarNulo(zona)
            + " | Después de: " + mostrarNulo(despuesDe)
        );

        return datos;
    }

    // ------------------------------------------------------------
    // LECTURA SEGURA DE PROPIEDADES
    // ------------------------------------------------------------

    private static String obtenerTexto(
            MapObject objeto,
            String propiedad,
            String valorPredeterminado) {

        Object valor = objeto.getProperties().get(propiedad);

        if (valor == null) {
            return valorPredeterminado;
        }

        return String.valueOf(valor).trim();
    }

    private static int obtenerEntero(
            MapObject objeto,
            String propiedad,
            int valorPredeterminado) {

        Object valor = objeto.getProperties().get(propiedad);

        if (valor instanceof Number) {
            return ((Number) valor).intValue();
        }

        if (valor != null) {

            try {
                return Integer.parseInt(
                    String.valueOf(valor).trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                    "Aviso: propiedad '" + propiedad
                    + "' inválida en objeto '"
                    + objeto.getName()
                    + "'. Se utilizará " + valorPredeterminado + "."
                );
            }
        }

        return valorPredeterminado;
    }

    private static float obtenerFloat(
            MapObject objeto,
            String propiedad,
            float valorPredeterminado) {

        Object valor = objeto.getProperties().get(propiedad);

        if (valor instanceof Number) {
            return ((Number) valor).floatValue();
        }

        if (valor != null) {

            try {
                return Float.parseFloat(
                    String.valueOf(valor).trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                    "Aviso: propiedad '" + propiedad
                    + "' inválida en objeto '"
                    + objeto.getName()
                    + "'. Se utilizará " + valorPredeterminado + "."
                );
            }
        }

        return valorPredeterminado;
    }

    private static String normalizarTexto(String texto) {

        if (texto == null) {
            return null;
        }

        texto = texto.trim();

        return texto.isEmpty() ? null : texto;
    }

    private static String mostrarNulo(String texto) {
        return texto == null ? "(ninguno)" : texto;
    }

    // ------------------------------------------------------------
    // VALIDAR NOMBRES REPETIDOS
    // ------------------------------------------------------------

    private static void validarNombresDuplicados(
            Array<DatosSpawn> spawns) {

        for (int i = 0; i < spawns.size; i++) {

            DatosSpawn actual = spawns.get(i);

            if (actual.nombre == null) {
                continue;
            }

            for (int j = i + 1; j < spawns.size; j++) {

                DatosSpawn otro = spawns.get(j);

                if (actual.nombre.equals(otro.nombre)) {

                    System.out.println(
                        "Información: el nombre '"
                        + actual.nombre
                        + "' aparece en varios spawns. "
                        + "Se tratarán como un mismo grupo."
                    );

                    break;
                }
            }
        }
    }
}
