package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapImageLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.secretprotocol.utilities.GestorSonido;

public class Escenario {

    public static final float ESCALA = 1f;

    private static final String[] CAPAS_SUELO = {
        "Capa de patrones 1",
        "Piso"
    };

    private static final String[] CAPAS_SPACE = {
        "space",
        "Space"
    };

    private static final String[] CAPAS_PAREDES = {
        "Paredes",
        "Pared"
    };

    private static final String[] CAPAS_PUERTAS_ANTERIORES = {
        "Puerta",
        "Puerta2"
    };

    private static final String ATRIBUTO_ZONA = "zona";
    private static final String ATRIBUTO_APERTURA = "seAbreDespuesDe";
    private static final String ATRIBUTO_COLISION = "colision";

    private static final float SOMBRA_X = -6f;
    private static final float SOMBRA_Y = -8f;
    private static final float SOMBRA_ALPHA = 0.35f;

    private static final float TEMBLOR_PUERTA = 0.65f;

    private static class Puerta {

        final TiledMapTileLayer capa;
        final String nombre;
        final String zona;
        final String grupoApertura;

        boolean abierta;
        boolean desbloqueada;

        Puerta(TiledMapTileLayer capa, String nombre) {

            this.capa = capa;
            this.nombre = nombre;

            zona = capa.getProperties().get(
                ATRIBUTO_ZONA, "", String.class
            );

            grupoApertura = capa.getProperties().get(
                ATRIBUTO_APERTURA, "", String.class
            );

            if (!zona.isEmpty()) {
                capa.setVisible(false);
            }

            abierta = !capa.isVisible();
            desbloqueada = grupoApertura.isEmpty();
        }
    }

    private final Pixmap mascara;
    private final Texture textura;

    private final TiledMap mapa;
    private final OrthogonalTiledMapRenderer renderizadorMapa;

    private final Array<TiledMapTileLayer> capasColisiones =
        new Array<>(false, 16);

    private final Array<Puerta> puertas =
        new Array<>(false, 16);

    private CamaraJuego camara;

    private int[] capasSpace;
    private final Array<TiledMapImageLayer> capasImagenSpace =
        new Array<>(false, 4);
    private int[] capasSuelo;
    private int[] capasAltas;

    private final float ancho;
    private final float alto;

    private final int anchoTiles;
    private final int altoTiles;

    private final float anchoTile;
    private final float altoTile;

    public Escenario(String archivo) {

        if (archivo.toLowerCase().endsWith(".tmx")) {

            mapa = new TmxMapLoader().load(archivo);

            MapProperties propiedades = mapa.getProperties();

            anchoTiles = propiedades.get("width", Integer.class);
            altoTiles = propiedades.get("height", Integer.class);

            anchoTile = propiedades.get("tilewidth", Integer.class);
            altoTile = propiedades.get("tileheight", Integer.class);

            ancho = anchoTiles * anchoTile * ESCALA;
            alto = altoTiles * altoTile * ESCALA;

            capasSpace = buscarCapas(CAPAS_SPACE);
            cargarCapasImagenSpace();
            capasSuelo = buscarCapas(CAPAS_SUELO);

            cargarCapasColision();
            cargarPuertas();

            capasAltas = construirCapasAltas();

            renderizadorMapa = new OrthogonalTiledMapRenderer(
                mapa, ESCALA
            );

            mascara = null;
            textura = null;

        } else {

            mascara = new Pixmap(Gdx.files.internal(archivo));
            textura = new Texture(mascara);

            ancho = mascara.getWidth() * ESCALA;
            alto = mascara.getHeight() * ESCALA;

            mapa = null;
            renderizadorMapa = null;

            anchoTiles = 0;
            altoTiles = 0;
            anchoTile = 0;
            altoTile = 0;

            capasSpace = new int[0];
            capasSuelo = new int[0];
            capasAltas = new int[0];
        }
    }

    public void setCamara(CamaraJuego camara) {
        this.camara = camara;
    }

    private void notificarMovimientoPuerta(boolean abriendo) {
        if (camara != null) {
            camara.agregarTemblor(TEMBLOR_PUERTA);
        }
        GestorSonido.reproducir(
            abriendo
                ? GestorSonido.SONIDO_PUERTA_ABRIR
                : GestorSonido.SONIDO_PUERTA_CERRAR,
            1.0f,
            1.0f
        );
    }

    private void cargarCapasImagenSpace() {
        for (String nombre : CAPAS_SPACE) {
            MapLayer capa = mapa.getLayers().get(nombre);
            if (capa instanceof TiledMapImageLayer) {
                capasImagenSpace.add((TiledMapImageLayer) capa);
            }
        }
    }

    private void cargarCapasColision() {

        for (int i = 0; i < mapa.getLayers().getCount(); i++) {

            MapLayer capa = mapa.getLayers().get(i);

            if (!(capa instanceof TiledMapTileLayer)) {
                continue;
            }

            TiledMapTileLayer capaTiles =
                (TiledMapTileLayer) capa;

            boolean colisionPorNombre = false;

            for (String nombre : CAPAS_PAREDES) {

                if (nombre.equals(capa.getName())) {
                    colisionPorNombre = true;
                    break;
                }
            }

            String propiedadColision = capa.getProperties().get(
                ATRIBUTO_COLISION, "", String.class
            );

            boolean colisionPorPropiedad =
                "true".equalsIgnoreCase(propiedadColision);

            if (colisionPorNombre || colisionPorPropiedad) {

                capasColisiones.add(capaTiles);

                System.out.println(
                    "Capa de colisión cargada: " + capa.getName()
                );
            }
        }

        if (capasColisiones.size == 0) {

            System.out.println(
                "Aviso: no se encontraron capas de colisión."
            );
        }
    }

    private void cargarPuertas() {

        for (int i = 0; i < mapa.getLayers().getCount(); i++) {

            MapLayer capa = mapa.getLayers().get(i);

            if (!(capa instanceof TiledMapTileLayer)) {
                continue;
            }

            TiledMapTileLayer capaTiles =
                (TiledMapTileLayer) capa;

            String zona = capa.getProperties().get(
                ATRIBUTO_ZONA, "", String.class
            );

            String grupo = capa.getProperties().get(
                ATRIBUTO_APERTURA, "", String.class
            );

            boolean nombreAnterior = false;

            for (String nombre : CAPAS_PUERTAS_ANTERIORES) {

                if (nombre.equals(capa.getName())) {
                    nombreAnterior = true;
                    break;
                }
            }

            if (zona.isEmpty()
                    && grupo.isEmpty()
                    && !nombreAnterior) {
                continue;
            }

            Puerta puerta = new Puerta(
                capaTiles,
                capa.getName()
            );

            puertas.add(puerta);

            if (puerta.zona.isEmpty()) {

                System.out.println(
                    "Aviso: la puerta '" + puerta.nombre
                    + "' no tiene propiedad 'zona'."
                );
            }

            if (puerta.grupoApertura.isEmpty()) {

                System.out.println(
                    "Aviso: la puerta '" + puerta.nombre
                    + "' no tiene propiedad '"
                    + ATRIBUTO_APERTURA + "'."
                );
            }

            System.out.println(
                "Puerta cargada: " + puerta.nombre
                + " | Zona: " + puerta.zona
                + " | Grupo: " + puerta.grupoApertura
            );
        }
    }

    private int[] construirCapasAltas() {

        IntArray indices = new IntArray();

        for (int i = 0; i < capasColisiones.size; i++) {

            TiledMapTileLayer capa = capasColisiones.get(i);

            agregarIndice(indices, obtenerIndice(capa));
        }

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            agregarIndice(
                indices,
                obtenerIndice(puerta.capa)
            );
        }

        return indices.toArray();
    }

    private void agregarIndice(IntArray indices, int indice) {

        if (indice >= 0 && !indices.contains(indice)) {
            indices.add(indice);
        }
    }

    private int obtenerIndice(TiledMapTileLayer objetivo) {

        for (int i = 0; i < mapa.getLayers().getCount(); i++) {

            if (mapa.getLayers().get(i) == objetivo) {
                return i;
            }
        }

        return -1;
    }

    public boolean esTransitable(float x, float y) {

        if (x < 0 || y < 0 || x >= ancho || y >= alto) {
            return false;
        }

        if (mapa != null) {

            int tileX = (int) (x / (anchoTile * ESCALA));
            int tileY = (int) (y / (altoTile * ESCALA));

            if (tileX < 0 || tileY < 0
                    || tileX >= anchoTiles
                    || tileY >= altoTiles) {
                return false;
            }

            for (int i = 0; i < capasColisiones.size; i++) {

                TiledMapTileLayer capa = capasColisiones.get(i);

                if (!capa.isVisible()) {
                    continue;
                }

                if (capa.getCell(tileX, tileY) != null) {
                    return false;
                }
            }

            for (int i = 0; i < puertas.size; i++) {

                Puerta puerta = puertas.get(i);

                if (!puerta.abierta
                        && puerta.capa.isVisible()
                        && puerta.capa.getCell(tileX, tileY) != null) {
                    return false;
                }
            }

            return true;
        }

        int px = (int) (x / ESCALA);
        int py = (int) ((alto - y) / ESCALA);

        if (py >= mascara.getHeight()) {
            py = mascara.getHeight() - 1;
        }

        if (py < 0 || px < 0 || px >= mascara.getWidth()) {
            return false;
        }

        int pixel = mascara.getPixel(px, py);
        int rojo = (pixel >>> 24) & 0xFF;

        return rojo > 127;
    }

    public boolean cabe(float centroX, float centroY, float radio) {

        return esTransitable(centroX - radio, centroY - radio)
            && esTransitable(centroX + radio, centroY - radio)
            && esTransitable(centroX - radio, centroY + radio)
            && esTransitable(centroX + radio, centroY + radio);
    }

    public boolean hayLineaDeVision(Vector2 origen, Vector2 destino) {

        if (origen == null || destino == null) {
            return false;
        }

        float distancia = origen.dst(destino);

        if (distancia == 0f) {
            return esTransitable(origen.x, origen.y);
        }

        float intervalo = mapa != null
            ? Math.min(anchoTile, altoTile) * 0.25f
            : 4f;

        if (intervalo <= 0f) {
            intervalo = 4f;
        }

        int pasos = Math.max(
            1,
            (int) Math.ceil(distancia / intervalo)
        );

        for (int i = 0; i <= pasos; i++) {

            float progreso = (float) i / pasos;

            float x = origen.x + (destino.x - origen.x) * progreso;
            float y = origen.y + (destino.y - origen.y) * progreso;

            if (!esTransitable(x, y)) {
                return false;
            }
        }

        return true;
    }

    public void cerrarPuertasDeZona(String nombreZona) {

        if (mapa == null || nombreZona == null) {
            return;
        }

        boolean cerroAlguna = false;

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            if (!nombreZona.equals(puerta.zona)
                    || !puerta.abierta) {
                continue;
            }

            puerta.abierta = false;
            puerta.capa.setVisible(true);
            cerroAlguna = true;

            System.out.println(
                "Puerta cerrada: " + puerta.nombre
                + " | Zona: " + nombreZona
            );
        }

        if (cerroAlguna) {
            notificarMovimientoPuerta(false);
        }
    }

    public void abrirPuertaSiCorresponde(String grupo) {

        if (mapa == null || grupo == null) {
            return;
        }

        boolean abrioAlguna = false;

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            if (!grupo.equals(puerta.grupoApertura)) {
                continue;
            }

            puerta.desbloqueada = true;

            if (puerta.abierta) {
                continue;
            }

            puerta.abierta = true;
            puerta.capa.setVisible(false);
            abrioAlguna = true;

            System.out.println(
                "Puerta abierta: " + puerta.nombre
                + " | Grupo completado: " + grupo
            );
        }

        if (abrioAlguna) {
            notificarMovimientoPuerta(true);
        }
    }

    public void abrirPuertaDesbloqueada(String nombrePuerta) {

        if (mapa == null || nombrePuerta == null
                || nombrePuerta.isEmpty()) {
            return;
        }

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            if (!nombrePuerta.equals(puerta.nombre)) {
                continue;
            }

            if (!puerta.desbloqueada) {
                return;
            }

            if (puerta.abierta) {
                return;
            }

            puerta.abierta = true;
            puerta.capa.setVisible(false);
            notificarMovimientoPuerta(true);

            System.out.println(
                "Puerta reabierta desde zona de recuperación: "
                + puerta.nombre
            );

            return;
        }
    }

    public void cerrarPuertaDesbloqueada(String nombrePuerta) {

        if (mapa == null || nombrePuerta == null
                || nombrePuerta.isEmpty()) {
            return;
        }

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            if (!nombrePuerta.equals(puerta.nombre)) {
                continue;
            }

            if (!puerta.desbloqueada || !puerta.abierta) {
                return;
            }

            puerta.abierta = false;
            puerta.capa.setVisible(true);
            notificarMovimientoPuerta(false);

            System.out.println(
                "Puerta cerrada al regresar a la habitación: "
                + puerta.nombre
            );

            return;
        }
    }

    public void abrirPuertaRespaldo(String nombrePuerta) {

        if (mapa == null || nombrePuerta == null
                || nombrePuerta.isEmpty()) {
            return;
        }

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            if (!nombrePuerta.equals(puerta.nombre)) {
                continue;
            }

            puerta.desbloqueada = true;

            if (!puerta.abierta) {
                puerta.abierta = true;
                puerta.capa.setVisible(false);
                notificarMovimientoPuerta(true);
            }

            return;
        }
    }

    public void cerrarPuertaRespaldo(String nombrePuerta) {

        if (mapa == null || nombrePuerta == null
                || nombrePuerta.isEmpty()) {
            return;
        }

        for (int i = 0; i < puertas.size; i++) {

            Puerta puerta = puertas.get(i);

            if (!nombrePuerta.equals(puerta.nombre)) {
                continue;
            }

            if (puerta.abierta) {
                puerta.abierta = false;
                puerta.capa.setVisible(true);
                notificarMovimientoPuerta(false);
            }

            return;
        }
    }

    public boolean isPuertaAbierta() {

        for (int i = 0; i < puertas.size; i++) {

            if (!puertas.get(i).abierta) {
                return false;
            }
        }

        return true;
    }

    public int getCantidadPuertas() {
        return puertas.size;
    }

    public int getCantidadCapasColision() {
        return capasColisiones.size;
    }

    public float getAncho() {
        return ancho;
    }

    public float getAlto() {
        return alto;
    }

    public TiledMap getMapa() {
        return mapa;
    }

    public void dibujar(SpriteBatch batch, OrthographicCamera camara) {

        if (mapa != null) {

            renderizadorMapa.setView(camara);

            if (capasSpace.length > 0) {
                renderizadorMapa.render(capasSpace);
            }

            if (capasImagenSpace.size > 0) {
                Batch lote = renderizadorMapa.getBatch();
                lote.begin();
                for (int i = 0; i < capasImagenSpace.size; i++) {
                    TiledMapImageLayer capaImg = capasImagenSpace.get(i);
                    if (capaImg.isVisible()) {
                        renderizadorMapa.renderImageLayer(capaImg);
                    }
                }
                lote.end();
            }

            renderizadorMapa.render(capasSuelo);

            dibujarSombras(camara);

            renderizadorMapa.render(capasAltas);

        } else {

            batch.begin();
            batch.draw(textura, 0, 0, ancho, alto);
            batch.end();
        }
    }

    private int[] buscarCapas(String... nombres) {

        IntArray indices = new IntArray();

        for (String nombre : nombres) {

            int indice = mapa.getLayers().getIndex(nombre);

            if (indice >= 0
                    && mapa.getLayers().get(indice)
                    instanceof TiledMapTileLayer) {

                agregarIndice(indices, indice);
            }
        }

        return indices.toArray();
    }

    private void dibujarSombras(OrthographicCamera camara) {

        Batch lote = renderizadorMapa.getBatch();

        float mitadAncho =
            camara.viewportWidth * camara.zoom / 2f;

        float mitadAlto =
            camara.viewportHeight * camara.zoom / 2f;

        int minX = Math.max(
            0,
            (int) ((camara.position.x - mitadAncho) / anchoTile) - 1
        );

        int maxX = Math.min(
            anchoTiles - 1,
            (int) ((camara.position.x + mitadAncho) / anchoTile) + 2
        );

        int minY = Math.max(
            0,
            (int) ((camara.position.y - mitadAlto) / altoTile) - 1
        );

        int maxY = Math.min(
            altoTiles - 1,
            (int) ((camara.position.y + mitadAlto) / altoTile) + 2
        );

        lote.begin();
        lote.setColor(0f, 0f, 0f, SOMBRA_ALPHA);

        for (int indice : capasAltas) {

            TiledMapTileLayer capa =
                (TiledMapTileLayer) mapa.getLayers().get(indice);

            if (!capa.isVisible()) {
                continue;
            }

            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {

                    TiledMapTileLayer.Cell celda =
                        capa.getCell(x, y);

                    if (celda == null || celda.getTile() == null) {
                        continue;
                    }

                    lote.draw(
                        celda.getTile().getTextureRegion(),
                        x * anchoTile + SOMBRA_X,
                        y * altoTile + SOMBRA_Y,
                        anchoTile,
                        altoTile
                    );
                }
            }
        }

        lote.setColor(1f, 1f, 1f, 1f);
        lote.end();
    }

    public void dibujarParedes(ShapeRenderer shapeRenderer) {
        // Las colisiones se administran mediante las capas de Tiled.
    }

    public void dispose() {

        if (renderizadorMapa != null) {
            renderizadorMapa.dispose();
        }

        if (mapa != null) {
            mapa.dispose();
        }

        if (textura != null) {
            textura.dispose();
        }

        if (mascara != null) {
            mascara.dispose();
        }
    }
    /** Snapshot compacto para que el host sea la única autoridad de puertas. */
    public String serializarEstadoPuertas() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < puertas.size; i++) {
            Puerta puerta = puertas.get(i);
            if (sb.length() > 0) sb.append(';');
            sb.append(puerta.nombre.replace(";", "").replace(":", ""))
              .append(':').append(puerta.abierta ? '1' : '0')
              .append(':').append(puerta.desbloqueada ? '1' : '0');
        }
        return sb.toString();
    }

    /** Aplica en clientes el estado completo de puertas enviado por el host. */
    public void aplicarEstadoPuertas(String snapshot) {
        if (snapshot == null || snapshot.isEmpty()) return;
        boolean abrio = false;
        boolean cerro = false;
        String[] entradas = snapshot.split(";");
        for (String entrada : entradas) {
            String[] campos = entrada.split(":");
            if (campos.length != 3) continue;
            boolean abierta = "1".equals(campos[1]);
            boolean desbloqueada = "1".equals(campos[2]);
            for (int i = 0; i < puertas.size; i++) {
                Puerta puerta = puertas.get(i);
                if (!puerta.nombre.equals(campos[0])) continue;
                if (puerta.abierta != abierta) {
                    if (abierta) abrio = true; else cerro = true;
                    puerta.abierta = abierta;
                    puerta.capa.setVisible(!abierta);
                }
                puerta.desbloqueada = desbloqueada;
                break;
            }
        }
        if (abrio) notificarMovimientoPuerta(true);
        else if (cerro) notificarMovimientoPuerta(false);
    }

}