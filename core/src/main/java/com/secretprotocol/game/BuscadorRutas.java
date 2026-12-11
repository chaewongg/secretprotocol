package com.secretprotocol.game;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class BuscadorRutas {

    private static final float TAMANIO_CELDA = 32f;
    private static final int RADIO_BUSQUEDA = 6;

    private static final int[][] DIRECCIONES = {
        { 1, 0 },
        { -1, 0 },
        { 0, 1 },
        { 0, -1 },
        { 1, 1 },
        { 1, -1 },
        { -1, 1 },
        { -1, -1 }
    };

    private static class Nodo {

        private final int x;
        private final int y;

        private final float costo;
        private final float estimacion;

        private final Nodo padre;

        public Nodo(int x, int y, float costo,
                    float estimacion, Nodo padre) {

            this.x = x;
            this.y = y;
            this.costo = costo;
            this.estimacion = estimacion;
            this.padre = padre;
        }

        public float getCostoTotal() {
            return costo + estimacion;
        }
    }

    public Array<Vector2> calcularRuta(
            Vector2 inicio,
            Vector2 destino,
            Escenario escenario,
            float radio) {

        Array<Vector2> ruta = new Array<>();

        int anchoCeldas = (int) Math.ceil(
            escenario.getAncho() / TAMANIO_CELDA
        );

        int altoCeldas = (int) Math.ceil(
            escenario.getAlto() / TAMANIO_CELDA
        );

        int inicioX = convertirACelda(inicio.x);
        int inicioY = convertirACelda(inicio.y);

        int destinoX = convertirACelda(destino.x);
        int destinoY = convertirACelda(destino.y);

        int[] celdaInicio = buscarCeldaTransitable(
            inicioX, inicioY, escenario, radio,
            anchoCeldas, altoCeldas
        );

        int[] celdaDestino = buscarCeldaTransitable(
            destinoX, destinoY, escenario, radio,
            anchoCeldas, altoCeldas
        );

        if (celdaInicio == null || celdaDestino == null) {
            return ruta;
        }

        inicioX = celdaInicio[0];
        inicioY = celdaInicio[1];

        destinoX = celdaDestino[0];
        destinoY = celdaDestino[1];

        PriorityQueue<Nodo> abiertos = new PriorityQueue<>(
            (a, b) -> Float.compare(
                a.getCostoTotal(),
                b.getCostoTotal()
            )
        );

        Map<Long, Nodo> mejoresNodos = new HashMap<>();
        Set<Long> cerrados = new HashSet<>();

        Nodo nodoInicial = new Nodo(
            inicioX,
            inicioY,
            0f,
            calcularHeuristica(
                inicioX, inicioY,
                destinoX, destinoY
            ),
            null
        );

        abiertos.add(nodoInicial);
        mejoresNodos.put(clave(inicioX, inicioY), nodoInicial);

        while (!abiertos.isEmpty()) {

            Nodo actual = abiertos.poll();

            long claveActual = clave(actual.x, actual.y);

            Nodo mejorNodo = mejoresNodos.get(claveActual);

            if (mejorNodo != actual) {
                continue;
            }

            if (actual.x == destinoX && actual.y == destinoY) {
                return reconstruirRuta(actual);
            }

            cerrados.add(claveActual);

            for (int[] direccion : DIRECCIONES) {

                int nuevoX = actual.x + direccion[0];
                int nuevoY = actual.y + direccion[1];

                if (nuevoX < 0 || nuevoY < 0
                        || nuevoX >= anchoCeldas
                        || nuevoY >= altoCeldas) {
                    continue;
                }

                long nuevaClave = clave(nuevoX, nuevoY);

                if (cerrados.contains(nuevaClave)) {
                    continue;
                }

                if (!esCeldaTransitable(
                        nuevoX, nuevoY, escenario, radio)) {
                    continue;
                }

                boolean diagonal =
                    direccion[0] != 0 && direccion[1] != 0;

                // Evita atravesar esquinas de las paredes.
                if (diagonal) {

                    if (!esCeldaTransitable(
                            actual.x + direccion[0],
                            actual.y,
                            escenario,
                            radio)) {
                        continue;
                    }

                    if (!esCeldaTransitable(
                            actual.x,
                            actual.y + direccion[1],
                            escenario,
                            radio)) {
                        continue;
                    }
                }

                float costoMovimiento = diagonal
                    ? 1.41421356f
                    : 1f;

                float nuevoCosto = actual.costo + costoMovimiento;

                Nodo nodoAnterior = mejoresNodos.get(nuevaClave);

                if (nodoAnterior != null
                        && nuevoCosto >= nodoAnterior.costo) {
                    continue;
                }

                Nodo siguiente = new Nodo(
                    nuevoX,
                    nuevoY,
                    nuevoCosto,
                    calcularHeuristica(
                        nuevoX, nuevoY,
                        destinoX, destinoY
                    ),
                    actual
                );

                mejoresNodos.put(nuevaClave, siguiente);
                abiertos.add(siguiente);
            }
        }

        return ruta;
    }

    private int[] buscarCeldaTransitable(
            int centroX,
            int centroY,
            Escenario escenario,
            float radio,
            int anchoCeldas,
            int altoCeldas) {

        int[] mejorCelda = null;
        int menorDistancia = Integer.MAX_VALUE;

        for (int desplazamientoY = -RADIO_BUSQUEDA;
             desplazamientoY <= RADIO_BUSQUEDA;
             desplazamientoY++) {

            for (int desplazamientoX = -RADIO_BUSQUEDA;
                 desplazamientoX <= RADIO_BUSQUEDA;
                 desplazamientoX++) {

                int x = centroX + desplazamientoX;
                int y = centroY + desplazamientoY;

                if (x < 0 || y < 0
                        || x >= anchoCeldas
                        || y >= altoCeldas) {
                    continue;
                }

                if (!esCeldaTransitable(x, y, escenario, radio)) {
                    continue;
                }

                int distancia =
                    desplazamientoX * desplazamientoX
                    + desplazamientoY * desplazamientoY;

                if (distancia < menorDistancia) {
                    menorDistancia = distancia;
                    mejorCelda = new int[] { x, y };
                }
            }
        }

        return mejorCelda;
    }

    private boolean esCeldaTransitable(
            int x,
            int y,
            Escenario escenario,
            float radio) {

        float centroX = (x + 0.5f) * TAMANIO_CELDA;
        float centroY = (y + 0.5f) * TAMANIO_CELDA;

        return escenario.cabe(centroX, centroY, radio);
    }

    private int convertirACelda(float coordenada) {
        return (int) Math.floor(coordenada / TAMANIO_CELDA);
    }

    private long clave(int x, int y) {
        return ((long) x << 32) | (y & 0xFFFFFFFFL);
    }

    private float calcularHeuristica(
            int x1, int y1,
            int x2, int y2) {

        int diferenciaX = Math.abs(x1 - x2);
        int diferenciaY = Math.abs(y1 - y2);

        int diagonal = Math.min(diferenciaX, diferenciaY);
        int recto = Math.max(diferenciaX, diferenciaY) - diagonal;

        return diagonal * 1.41421356f + recto;
    }

    private Array<Vector2> reconstruirRuta(Nodo destino) {

        Array<Nodo> nodos = new Array<>();

        Nodo actual = destino;

        while (actual != null) {
            nodos.add(actual);
            actual = actual.padre;
        }

        Array<Vector2> ruta = new Array<>();

        for (int i = nodos.size - 1; i >= 0; i--) {

            Nodo nodo = nodos.get(i);

            float x = (nodo.x + 0.5f) * TAMANIO_CELDA;
            float y = (nodo.y + 0.5f) * TAMANIO_CELDA;

            ruta.add(new Vector2(x, y));
        }

        return ruta;
    }
}
