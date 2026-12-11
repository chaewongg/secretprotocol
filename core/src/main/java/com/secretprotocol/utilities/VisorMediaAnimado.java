package com.secretprotocol.utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.ObjectMap;

public class VisorMediaAnimado extends Actor {

    private static class MediaCacheada {
        Texture texturaEstatica;
        GifAnimation animacionGif;
        float anchoOriginal = 320f;
        float altoOriginal = 180f;

        void dispose() {
            if (texturaEstatica != null) {
                texturaEstatica.dispose();
                texturaEstatica = null;
            }
            if (animacionGif != null) {
                animacionGif.dispose();
                animacionGif = null;
            }
        }
    }

    private static final ObjectMap<String, MediaCacheada> CACHE_MEDIA = new ObjectMap<>();

    private String rutaArchivo;
    private MediaCacheada mediaActual;
    private final TextureRegion regionTemporal = new TextureRegion();

    public VisorMediaAnimado(String rutaArchivo, float x, float y, float ancho, float alto) {
        setBounds(x, y, ancho, alto);
        cargarArchivo(rutaArchivo);
    }

    public void cargarArchivo(String ruta) {
        if (ruta != null && ruta.equals(this.rutaArchivo) && this.mediaActual != null) {
            return;
        }

        this.rutaArchivo = ruta;

        if (ruta == null || ruta.isEmpty()) {
            this.mediaActual = crearPlaceholder();
            ajustarProporcionActor();
            return;
        }

        MediaCacheada cacheada = CACHE_MEDIA.get(ruta);
        if (cacheada != null) {
            this.mediaActual = cacheada;
            if (this.mediaActual.animacionGif != null) {
                this.mediaActual.animacionGif.reiniciar();
            }
            ajustarProporcionActor();
            return;
        }

        FileHandle archivo = resolverArchivoInternal(ruta);
        if (archivo == null || !archivo.exists()) {
            Gdx.app.error("VisorMediaAnimado", "No se encontró el recurso: " + ruta);
            this.mediaActual = crearPlaceholder();
            ajustarProporcionActor();
            return;
        }

        MediaCacheada nueva = null;
        if (archivo.name().toLowerCase().endsWith(".gif")) {
            nueva = cargarGifAnimado(archivo);
        }
        if (nueva == null) {
            nueva = cargarImagenEstatica(archivo);
        }

        CACHE_MEDIA.put(ruta, nueva);
        this.mediaActual = nueva;
        ajustarProporcionActor();
    }

    private FileHandle resolverArchivoInternal(String ruta) {
        FileHandle directo = Gdx.files.internal(ruta);
        if (directo.exists()) {
            return directo;
        }

        int ultimaBarra = ruta.lastIndexOf('/');
        String carpeta = ultimaBarra >= 0 ? ruta.substring(0, ultimaBarra + 1) : "";
        String nombre = ultimaBarra >= 0 ? ruta.substring(ultimaBarra + 1) : ruta;

        FileHandle enMinusculas = Gdx.files.internal(carpeta + nombre.toLowerCase());
        if (enMinusculas.exists()) {
            return enMinusculas;
        }

        int punto = nombre.lastIndexOf('.');
        if (punto > 0) {
            String base = nombre.substring(0, punto);
            String ext = nombre.substring(punto);
            FileHandle baseMayus = Gdx.files.internal(carpeta + base.toUpperCase() + ext.toLowerCase());
            if (baseMayus.exists()) {
                return baseMayus;
            }
        }

        return directo;
    }

    private void ajustarProporcionActor() {
        if (mediaActual != null && mediaActual.anchoOriginal > 0 && mediaActual.altoOriginal > 0 && getWidth() > 0) {
            float ratio = mediaActual.anchoOriginal / mediaActual.altoOriginal;
            setHeight(Math.round(getWidth() / ratio));
        }
    }

    public float getAspectRatio() {
        if (mediaActual != null && mediaActual.altoOriginal > 0) {
            return mediaActual.anchoOriginal / mediaActual.altoOriginal;
        }
        return 1f;
    }

    private MediaCacheada cargarImagenEstatica(FileHandle archivo) {
        try {
            Texture tex = new Texture(archivo);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            MediaCacheada media = new MediaCacheada();
            media.texturaEstatica = tex;
            media.anchoOriginal = tex.getWidth();
            media.altoOriginal = tex.getHeight();
            return media;
        } catch (Exception e) {
            Gdx.app.error("VisorMediaAnimado", "Error cargando imagen estática: " + archivo.path(), e);
            return crearPlaceholder();
        }
    }

    private MediaCacheada cargarGifAnimado(FileHandle archivo) {
        try {
            GifAnimation gif = new GifAnimation(archivo.path(), true);
            Texture primerFrame = gif.obtenerFotogramaActual();
            primerFrame.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

            MediaCacheada media = new MediaCacheada();
            media.animacionGif = gif;
            media.anchoOriginal = primerFrame.getWidth();
            media.altoOriginal = primerFrame.getHeight();
            return media;
        } catch (Exception e) {
            Gdx.app.error("VisorMediaAnimado", "Error cargando GIF animado: " + archivo.path(), e);
            return null;
        }
    }

    private MediaCacheada crearPlaceholder() {
        Pixmap pm = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pm.setColor(0.12f, 0.22f, 0.32f, 0.85f);
        pm.fill();
        MediaCacheada media = new MediaCacheada();
        media.texturaEstatica = new Texture(pm);
        pm.dispose();
        media.anchoOriginal = 320f;
        media.altoOriginal = 180f;
        return media;
    }

    public String getRutaArchivo() {
        return rutaArchivo != null ? rutaArchivo : "";
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (mediaActual != null && mediaActual.animacionGif != null) {
            float deltaSeguro = Math.min(delta, 1f / 20f);
            mediaActual.animacionGif.actualizar(deltaSeguro);
            Texture frame = mediaActual.animacionGif.obtenerFotogramaActual();
            if (frame != null) {
                frame.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Color c = getColor();
        batch.setColor(c.r, c.g, c.b, c.a * parentAlpha);

        Texture texturaADibujar = null;
        if (mediaActual != null) {
            if (mediaActual.animacionGif != null) {
                texturaADibujar = mediaActual.animacionGif.obtenerFotogramaActual();
            } else if (mediaActual.texturaEstatica != null) {
                texturaADibujar = mediaActual.texturaEstatica;
            }
        }

        if (texturaADibujar != null) {
            regionTemporal.setRegion(texturaADibujar);
            float imgW = regionTemporal.getRegionWidth();
            float imgH = regionTemporal.getRegionHeight();
            float scale = Math.min(getWidth() / imgW, getHeight() / imgH);
            float drawW = imgW * scale;
            float drawH = imgH * scale;
            float drawX = getX() + (getWidth() - drawW) * 0.5f;
            float drawY = getY() + (getHeight() - drawH) * 0.5f;

            batch.draw(regionTemporal, drawX, drawY, drawW, drawH);
        }

        batch.setColor(Color.WHITE);
    }

    public void liberarRecursos() {
        mediaActual = null;
        rutaArchivo = null;
    }

    public static void limpiarCacheGlobal() {
        for (MediaCacheada media : CACHE_MEDIA.values()) {
            if (media != null) {
                media.dispose();
            }
        }
        CACHE_MEDIA.clear();
    }
}