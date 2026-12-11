package com.secretprotocol.game;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class GestorCheckpoints {

    private static final String NOMBRE_CAPA = "checkpoints";
    private static final String PROP_ORDEN = "orden";

    private final Array<DatosCheckpoint> checkpoints = new Array<>();
    private DatosCheckpoint checkpointActual = null;

    public GestorCheckpoints(TiledMap mapa) {
        cargarDesdeMapa(mapa);
    }

    private void cargarDesdeMapa(TiledMap mapa) {
        if (mapa == null) {
            return;
        }
        MapLayer capa = mapa.getLayers().get(NOMBRE_CAPA);
        if (capa == null) {
            return;
        }

        for (MapObject objeto : capa.getObjects()) {
            if (objeto instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) objeto).getRectangle();
                int orden = objeto.getProperties().get(PROP_ORDEN, 0, Integer.class);
                float centroX = rect.x + rect.width * 0.5f;
                float centroY = rect.y + rect.height * 0.5f;
                checkpoints.add(new DatosCheckpoint(orden, centroX, centroY, new Rectangle(rect)));
            }
        }

        checkpoints.sort((a, b) -> Integer.compare(a.getOrden(), b.getOrden()));
    }

    /**
     * Comprueba si la posición del jugador activa un checkpoint más avanzado.
     * @return true si se activó un nuevo checkpoint en este frame.
     */
    public boolean actualizar(Vector2 posicionJugador) {
        if (posicionJugador == null) {
            return false;
        }
        int ordenActual = (checkpointActual != null) ? checkpointActual.getOrden() : Integer.MIN_VALUE;

        for (DatosCheckpoint cp : checkpoints) {
            if (cp.getOrden() > ordenActual && cp.getZona().contains(posicionJugador.x, posicionJugador.y)) {
                checkpointActual = cp;
                return true;
            }
        }
        return false;
    }

    public void seleccionarPorOrden(int orden) {
        for (DatosCheckpoint cp : checkpoints) {
            if (cp.getOrden() == orden) {
                checkpointActual = cp;
                return;
            }
        }
    }

    public DatosCheckpoint getCheckpointActual() {
        return checkpointActual;
    }

    public int getOrdenActual() {
        return (checkpointActual != null) ? checkpointActual.getOrden() : -1;
    }
}
