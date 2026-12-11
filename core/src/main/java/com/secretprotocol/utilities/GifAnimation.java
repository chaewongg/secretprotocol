package com.secretprotocol.utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.ObjectMap;

import java.util.ArrayList;
import java.util.List;

/**
 * Carga y reproduce GIF animados como una secuencia de texturas de LibGDX.
 * Compatible con Desktop, Android y TeaVM (Web) mediante decodificación pura sobre Pixmap.
 */
public class GifAnimation {

    private static final float DURACION_POR_DEFECTO = 0.1f;

    private static class DatosGifCacheado {
        final Texture[] frames;
        final float[] duraciones;

        DatosGifCacheado(Texture[] frames, float[] duraciones) {
            this.frames = frames;
            this.duraciones = duraciones;
        }

        void dispose() {
            for (Texture frame : frames) {
                if (frame != null) {
                    frame.dispose();
                }
            }
        }
    }

    private static final ObjectMap<String, DatosGifCacheado> CACHE_GIFS = new ObjectMap<>();

    private final Texture[] frames;
    private final float[] duraciones;
    private final boolean repetir;

    private int frameActual = 0;
    private float tiempoFrame = 0f;
    private boolean terminado = false;

    public GifAnimation(String ruta) {
        this(ruta, true);
    }

    public GifAnimation(String ruta, boolean repetir) {
        this.repetir = repetir;

        DatosGifCacheado datos = CACHE_GIFS.get(ruta);
        if (datos == null) {
            datos = decodificarGif(ruta);
            CACHE_GIFS.put(ruta, datos);
        }

        this.frames = datos.frames;
        this.duraciones = datos.duraciones;
    }

    public void actualizar(float delta) {
        if (terminado || delta <= 0f) {
            return;
        }

        tiempoFrame += delta;

        while (tiempoFrame >= duraciones[frameActual]) {
            tiempoFrame -= duraciones[frameActual];

            if (frameActual == frames.length - 1) {
                if (repetir) {
                    frameActual = 0;
                } else {
                    tiempoFrame = 0f;
                    terminado = true;
                    return;
                }
            } else {
                frameActual++;
            }
        }
    }

    public Texture obtenerFotogramaActual() {
        return frames[frameActual];
    }

    public boolean estaTerminado() {
        return terminado;
    }

    public void reiniciar() {
        frameActual = 0;
        tiempoFrame = 0f;
        terminado = false;
    }

    public void dispose() {
    }

    public static void limpiarCacheGlobal() {
        for (DatosGifCacheado datos : CACHE_GIFS.values()) {
            if (datos != null) {
                datos.dispose();
            }
        }
        CACHE_GIFS.clear();
    }

    // -------------------------------------------------------------------------
    // DECODIFICADOR GIF87a / GIF89a MULTIPLATAFORMA
    // -------------------------------------------------------------------------

    private static DatosGifCacheado decodificarGif(String ruta) {
        List<Texture> texturas = new ArrayList<>();
        List<Float> tiempos = new ArrayList<>();

        try {
            byte[] bytes = Gdx.files.internal(ruta).readBytes();
            DecodificadorGif decodificador = new DecodificadorGif(bytes);
            decodificador.decodificar(texturas, tiempos);

            if (texturas.isEmpty()) {
                throw new GdxRuntimeException("El GIF no contiene fotogramas: " + ruta);
            }
        } catch (Exception e) {
            for (Texture t : texturas) {
                if (t != null) t.dispose();
            }
            throw new GdxRuntimeException("No se pudo cargar la animación GIF: " + ruta, e);
        }

        Texture[] framesArray = texturas.toArray(new Texture[0]);
        float[] duracionesArray = new float[tiempos.size()];
        for (int i = 0; i < tiempos.size(); i++) {
            duracionesArray[i] = tiempos.get(i);
        }

        return new DatosGifCacheado(framesArray, duracionesArray);
    }

    private static final class DecodificadorGif {
        private static final int MAX_STACK_SIZE = 4096;

        private final byte[] data;
        private int pos = 0;

        private int anchoLienzo;
        private int altoLienzo;
        private boolean gctFlag;
        private int gctSize;
        private int bgIndex;
        private int[] gct;

        private int[] lienzoActual;
        private int[] lienzoAnterior;

        // Estado de Graphic Control Extension
        private int disposeMethod = 0;
        private int lastDispose = 0;
        private boolean transparencia = false;
        private int delayCentisegundos = 10;
        private int transIndex = 0;

        private int lastIx, lastIy, lastIw, lastIh;

        private final short[] prefix = new short[MAX_STACK_SIZE];
        private final byte[] suffix = new byte[MAX_STACK_SIZE];
        private final byte[] pixelStack = new byte[MAX_STACK_SIZE + 1];

        DecodificadorGif(byte[] data) {
            this.data = data;
        }

        void decodificar(List<Texture> texturas, List<Float> tiempos) {
            leerCabecera();
            if (gctFlag) {
                gct = leerTablaColor(gctSize);
            }

            lienzoActual = new int[anchoLienzo * altoLienzo];
            lienzoAnterior = new int[anchoLienzo * altoLienzo];

            boolean fin = false;
            while (!fin && pos < data.length) {
                int bloque = leerByte();
                switch (bloque) {
                    case 0x2C: // Separador de imagen
                        leerImagen(texturas, tiempos);
                        break;
                    case 0x21: // Extensión
                        int etiqueta = leerByte();
                        switch (etiqueta) {
                            case 0xF9: // Graphic Control Extension
                                leerGraphicControlExt();
                                break;
                            default:
                                saltarSubBloques();
                                break;
                        }
                        break;
                    case 0x3B: // Trailer (fin de GIF)
                        fin = true;
                        break;
                    case 0x00:
                        break;
                    default:
                        fin = true;
                        break;
                }
            }
        }

        private void leerCabecera() {
            StringBuilder id = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                id.append((char) leerByte());
            }
            if (!id.toString().startsWith("GIF")) {
                throw new GdxRuntimeException("Cabecera GIF inválida");
            }
            anchoLienzo = leerShort();
            altoLienzo = leerShort();
            int packed = leerByte();
            gctFlag = (packed & 0x80) != 0;
            gctSize = 2 << (packed & 0x07);
            bgIndex = leerByte();
            leerByte(); // pixelAspect
        }

        private int[] leerTablaColor(int ncolors) {
            int[] tab = new int[256];
            for (int i = 0; i < ncolors; i++) {
                int r = leerByte();
                int g = leerByte();
                int b = leerByte();
                tab[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
            return tab;
        }

        private void leerGraphicControlExt() {
            leerByte(); // tamaño bloque (4)
            int packed = leerByte();
            disposeMethod = (packed & 0x1C) >> 2;
            if (disposeMethod == 0) {
                disposeMethod = 1;
            }
            transparencia = (packed & 1) != 0;
            delayCentisegundos = leerShort();
            transIndex = leerByte();
            leerByte(); // terminador (0)
        }

        private void leerImagen(List<Texture> texturas, List<Float> tiempos) {
            int ix = leerShort();
            int iy = leerShort();
            int iw = leerShort();
            int ih = leerShort();

            int packed = leerByte();
            boolean lctFlag = (packed & 0x80) != 0;
            boolean interlace = (packed & 0x40) != 0;
            int lctSize = 2 << (packed & 0x07);

            int[] act = lctFlag ? leerTablaColor(lctSize) : gct;
            if (act == null) {
                throw new GdxRuntimeException("GIF sin tabla de colores");
            }

            int colorTransparenteGuardado = 0;
            if (transparencia) {
                colorTransparenteGuardado = act[transIndex];
                act[transIndex] = 0x00000000;
            }

            // Aplicar disposición del fotograma anterior
            if (lastDispose > 0) {
                if (lastDispose == 3) {
                    System.arraycopy(lienzoAnterior, 0, lienzoActual, 0, lienzoActual.length);
                } else if (lastDispose == 2) {
                    int fill = transparencia ? 0x00000000 : (gct != null ? gct[bgIndex] : 0x00000000);
                    for (int y = lastIy; y < lastIy + lastIh && y < altoLienzo; y++) {
                        for (int x = lastIx; x < lastIx + lastIw && x < anchoLienzo; x++) {
                            lienzoActual[y * anchoLienzo + x] = fill;
                        }
                    }
                }
            }

            if (disposeMethod == 3) {
                System.arraycopy(lienzoActual, 0, lienzoAnterior, 0, lienzoActual.length);
            }

            byte[] pixels = decodificarLZW(iw, ih);

            // Volcar píxeles del frame sobre lienzoActual
            int pass = 1;
            int inc = 8;
            int iline = 0;
            for (int i = 0; i < ih; i++) {
                int line = i;
                if (interlace) {
                    if (iline >= ih) {
                        pass++;
                        switch (pass) {
                            case 2: iline = 4; break;
                            case 3: iline = 2; inc = 4; break;
                            case 4: iline = 1; inc = 2; break;
                        }
                    }
                    line = iline;
                    iline += inc;
                }
                line += iy;
                if (line < altoLienzo) {
                    int k = line * anchoLienzo;
                    int dx = k + ix;
                    int dlim = Math.min(dx + iw, k + anchoLienzo);
                    int sx = i * iw;
                    while (dx < dlim) {
                        int index = pixels[sx++] & 0xFF;
                        int c = act[index];
                        if (c != 0) {
                            lienzoActual[dx] = c;
                        }
                        dx++;
                    }
                }
            }

            texturas.add(crearTexturaDesdeARGB(lienzoActual, anchoLienzo, altoLienzo));
            float duracion = delayCentisegundos > 0 ? delayCentisegundos / 100f : DURACION_POR_DEFECTO;
            tiempos.add(Math.max(0.02f, duracion));

            if (transparencia) {
                act[transIndex] = colorTransparenteGuardado;
            }

            lastDispose = disposeMethod;
            lastIx = ix;
            lastIy = iy;
            lastIw = iw;
            lastIh = ih;

            disposeMethod = 0;
            transparencia = false;
            delayCentisegundos = 10;
        }

        private byte[] decodificarLZW(int iw, int ih) {
            int npix = iw * ih;
            byte[] pixels = new byte[npix];

            int dataSize = leerByte();
            int clear = 1 << dataSize;
            int endOfInformation = clear + 1;
            int available = clear + 2;
            int oldCode = -1;
            int codeSize = dataSize + 1;
            int codeMask = (1 << codeSize) - 1;

            for (int code = 0; code < clear; code++) {
                prefix[code] = 0;
                suffix[code] = (byte) code;
            }

            int datum = 0;
            int bits = 0;
            int count = 0;
            int first = 0;
            int top = 0;
            int pi = 0;
            int bi = 0;
            byte[] block = new byte[256];

            int i = 0;
            while (i < npix) {
                if (top == 0) {
                    if (bits < codeSize) {
                        if (count == 0) {
                            count = leerSubBloque(block);
                            if (count <= 0) break;
                            bi = 0;
                        }
                        datum += (block[bi] & 0xFF) << bits;
                        bits += 8;
                        bi++;
                        count--;
                        continue;
                    }

                    int code = datum & codeMask;
                    datum >>= codeSize;
                    bits -= codeSize;

                    if (code > available || code == endOfInformation) {
                        break;
                    }
                    if (code == clear) {
                        codeSize = dataSize + 1;
                        codeMask = (1 << codeSize) - 1;
                        available = clear + 2;
                        oldCode = -1;
                        continue;
                    }
                    if (oldCode == -1) {
                        pixelStack[top++] = suffix[code];
                        oldCode = code;
                        first = code;
                        continue;
                    }

                    int inCode = code;
                    if (code == available) {
                        pixelStack[top++] = (byte) first;
                        code = oldCode;
                    }
                    while (code > clear) {
                        pixelStack[top++] = suffix[code];
                        code = prefix[code];
                    }
                    first = suffix[code] & 0xFF;

                    if (available >= MAX_STACK_SIZE) {
                        pixelStack[top++] = (byte) first;
                        continue;
                    }

                    pixelStack[top++] = (byte) first;
                    prefix[available] = (short) oldCode;
                    suffix[available] = (byte) first;
                    available++;
                    if ((available & codeMask) == 0 && available < MAX_STACK_SIZE) {
                        codeSize++;
                        codeMask += available;
                    }
                    oldCode = inCode;
                }

                top--;
                pixels[pi++] = pixelStack[top];
                i++;
            }

            saltarSubBloques();
            return pixels;
        }

        private Texture crearTexturaDesdeARGB(int[] argb, int ancho, int alto) {
            Pixmap pixmap = new Pixmap(ancho, alto, Pixmap.Format.RGBA8888);
            for (int y = 0; y < alto; y++) {
                int fila = y * ancho;
                for (int x = 0; x < ancho; x++) {
                    int c = argb[fila + x];
                    int rgba = ((c & 0x00FFFFFF) << 8) | ((c >>> 24) & 0xFF);
                    pixmap.drawPixel(x, y, rgba);
                }
            }
            Texture textura = new Texture(pixmap);
            textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            pixmap.dispose();
            return textura;
        }

        private int leerByte() {
            if (pos >= data.length) return 0;
            return data[pos++] & 0xFF;
        }

        private int leerShort() {
            return leerByte() | (leerByte() << 8);
        }

        private int leerSubBloque(byte[] buffer) {
            int n = leerByte();
            if (n > 0) {
                int disponibles = Math.min(n, data.length - pos);
                System.arraycopy(data, pos, buffer, 0, disponibles);
                pos += disponibles;
                return disponibles;
            }
            return 0;
        }

        private void saltarSubBloques() {
            int n;
            do {
                n = leerByte();
                pos = Math.min(pos + n, data.length);
            } while (n > 0 && pos < data.length);
        }
    }
}