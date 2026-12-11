package com.secretprotocol.utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectSet;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class EditorLayoutF5 {

    public static class DatosElemento {
        public String id;
        public float x;
        public float y;
        public float ancho;
        public float alto;
        public String rutaFuente = "HUD/HealthBar/unispace_bd.ttf";
        public int tamanoFuente = 28;
        public boolean modificado = false;

        public DatosElemento() {}

        public DatosElemento(String id, float x, float y, float ancho, float alto) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.ancho = ancho;
            this.alto = alto;
        }
    }

    private static EditorLayoutF5 instancia;

    public static EditorLayoutF5 obtener() {
        if (instancia == null) {
            instancia = new EditorLayoutF5();
        }
        return instancia;
    }

    private static final String ARCHIVO_PERSISTENCIA = "editor_layout_f5.json";

    private boolean activo = false;
    private String pantallaActual = "Global";
    private Stage ultimoStage = null;
    private int ultimoFrameTeclaF5 = -1;

    private final ObjectMap<String, DatosElemento> elementosManuales = new ObjectMap<>();
    private final ObjectMap<String, BitmapFont> cacheFuentes = new ObjectMap<>();
    private final Array<String> rutasFuentesDisponibles = new Array<>();
    private final ObjectSet<Actor> actoresModificados = new ObjectSet<>();
    private final ObjectSet<Actor> actoresCreadosLibres = new ObjectSet<>();
    private final ObjectMap<Actor, Integer> tamanoFuentePorActor = new ObjectMap<>();
    private final ObjectMap<Actor, String> rutaFuentePorActor = new ObjectMap<>();
    private int contadorTextosLibres = 1;

    private Actor actorSeleccionado = null;
    private String idManualSeleccionado = null;
    private String rutaFuenteActual = "HUD/HealthBar/unispace_bd.ttf";
    private int tamanoFuenteActual = 28;

    private boolean arrastrandoMover = false;
    private boolean arrastrandoRedimensionar = false;
    private final Vector2 offsetArrastre = new Vector2();
    private final Vector2 tamInicialResize = new Vector2();
    private final Vector2 mouseInicialResize = new Vector2();

    // Modo edición de texto en vivo
    private boolean editandoTexto = false;
    private final StringBuilder bufferTexto = new StringBuilder();
    private InputProcessor inputProcessorPrevio = null;

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batchOverlay;
    private final Vector3 tmpVec3 = new Vector3();
    private final Vector2 tmpVec2 = new Vector2();

    private final Rectangle rectPanel = new Rectangle();
    private final Rectangle rectBtnFuente = new Rectangle();
    private final Rectangle rectBtnTamMenos = new Rectangle();
    private final Rectangle rectBtnTamMas = new Rectangle();
    private final Rectangle rectBtnEditarTexto = new Rectangle();
    private final Rectangle rectBtnNuevoTexto = new Rectangle();
    private final Rectangle rectBtnCopiar = new Rectangle();
    private final Rectangle rectBtnGuardar = new Rectangle();
    private final Rectangle rectBtnReset = new Rectangle();

    private String mensajeEstado = "F5: Cerrar | [T] Editar Texto | [N] +Texto | GUARDAR: Parchea .java e imprime consola";

    private EditorLayoutF5() {
        this.shapeRenderer = new ShapeRenderer();
        this.batchOverlay = new SpriteBatch();
        escanearFuentesEnAssets();
        cargarDesdeDisco();
    }

    public boolean estaActivo() {
        return activo;
    }

    public void alternar() {
        if (editandoTexto) {
            cancelarEdicionTexto();
        }
        activo = !activo;
        arrastrandoMover = false;
        arrastrandoRedimensionar = false;
        if (activo) {
            mensajeEstado = "ACTIVO - Clic: Seleccionar | [T]: Editar texto | [N]: +Texto libre";
            imprimirEnConsola("Editor F5 ACTIVADO en pantalla: " + pantallaActual);
        } else {
            imprimirEnConsola("Editor F5 DESACTIVADO.");
        }
    }

    private void verificarTeclaF5() {
        int frameActual = (int) Gdx.graphics.getFrameId();
        if (frameActual != ultimoFrameTeclaF5 && Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            ultimoFrameTeclaF5 = frameActual;
            alternar();
        }
    }

    private void sincronizarBloqueoStage(Stage stage) {
        if (stage == null) return;
        Group root = stage.getRoot();
        if (activo) {
            if (root.getTouchable() != Touchable.disabled) {
                stage.cancelTouchFocus();
                stage.setKeyboardFocus(null);
                root.setTouchable(Touchable.disabled);
            }
        } else {
            if (root.getTouchable() == Touchable.disabled) {
                root.setTouchable(Touchable.childrenOnly);
            }
        }
    }

    public DatosElemento obtenerElementoHUD(String clave, float xDefault, float yDefault, float wDefault, float hDefault) {
        DatosElemento datos = elementosManuales.get(clave);
        if (datos == null) {
            datos = new DatosElemento(clave, xDefault, yDefault, wDefault, hDefault);
            elementosManuales.put(clave, datos);
        } else if (!datos.modificado) {
            datos.x = xDefault;
            datos.y = yDefault;
            datos.ancho = wDefault;
            datos.alto = hDefault;
        }
        return datos;
    }

    public BitmapFont obtenerFuente(String rutaTtf, int tamanoPx) {
        int tamSeguro = Math.max(8, Math.min(140, tamanoPx));
        String key = rutaTtf + "#" + tamSeguro;
        BitmapFont font = cacheFuentes.get(key);
        if (font == null) {
            font = generarFuenteInterna(rutaTtf, tamSeguro);
            cacheFuentes.put(key, font);
        }
        return font;
    }

    public void actualizarYDibujarEnStage(String nombreScreen, Stage stage, float delta) {
        if (!nombreScreen.equals(this.pantallaActual)) {
            this.pantallaActual = nombreScreen;
            this.actorSeleccionado = null;
            this.idManualSeleccionado = null;
            this.actoresModificados.clear();
            this.actoresCreadosLibres.clear();
            this.tamanoFuentePorActor.clear();
            this.rutaFuentePorActor.clear();
        }
        this.ultimoStage = stage;
        verificarTeclaF5();
        sincronizarBloqueoStage(stage);
        if (!activo || stage == null) return;

        OrthographicCamera cam = (OrthographicCamera) stage.getViewport().getCamera();
        if (!editandoTexto) {
            procesarInputEditor(stage, cam);
        }
        dibujarOverlayEditor(stage, cam, true);
    }

    public void actualizarYDibujarEnHUD(OrthographicCamera camaraUI, float delta) {
        this.pantallaActual = "HUD_Partida";
        verificarTeclaF5();
        if (!activo || camaraUI == null) return;

        if (!editandoTexto) {
            procesarInputEditor(null, camaraUI);
        }
        dibujarOverlayEditor(null, camaraUI, false);
    }

    // =========================================================================
    // EDICIÓN DE TEXTO EN VIVO Y CREACIÓN DE TEXTO LIBRE
    // =========================================================================

    private void iniciarEdicionTextoSeleccionado() {
        if (!(actorSeleccionado instanceof Label) && !(actorSeleccionado instanceof TextButton)) {
            mensajeEstado = "Selecciona un Label o TextButton para editar su texto";
            return;
        }

        String textoActual = "";
        if (actorSeleccionado instanceof Label) {
            textoActual = ((Label) actorSeleccionado).getText().toString();
        } else if (actorSeleccionado instanceof TextButton) {
            textoActual = ((TextButton) actorSeleccionado).getText().toString();
        }

        bufferTexto.setLength(0);
        bufferTexto.append(textoActual.replace("\n", "\\n"));
        editandoTexto = true;
        mensajeEstado = "ESCRIBIENDO TEXTO -> [ENTER] Confirmar | [ESC] Cancelar | Usa \\n para salto de linea";

        inputProcessorPrevio = Gdx.input.getInputProcessor();
        InputAdapter capturadorTeclado = new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (!editandoTexto) return false;
                if (character == '\r' || character == '\n') {
                    confirmarEdicionTexto();
                    return true;
                }
                if (character == '\b') {
                    if (bufferTexto.length() > 0) {
                        bufferTexto.deleteCharAt(bufferTexto.length() - 1);
                    }
                    return true;
                }
                if (character >= 32 && character != 127) {
                    bufferTexto.append(character);
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (!editandoTexto) return false;
                if (keycode == Input.Keys.ESCAPE) {
                    cancelarEdicionTexto();
                    return true;
                }
                if (keycode == Input.Keys.ENTER || keycode == Input.Keys.NUMPAD_ENTER) {
                    confirmarEdicionTexto();
                    return true;
                }
                return true;
            }
        };

        Gdx.input.setInputProcessor(new InputMultiplexer(capturadorTeclado));
    }

    private void confirmarEdicionTexto() {
        String nuevoTexto = bufferTexto.toString().replace("\\n", "\n");
        if (actorSeleccionado instanceof Label) {
            ((Label) actorSeleccionado).setText(nuevoTexto);
            actoresModificados.add(actorSeleccionado);
        } else if (actorSeleccionado instanceof TextButton) {
            ((TextButton) actorSeleccionado).setText(nuevoTexto);
            actoresModificados.add(actorSeleccionado);
        }

        String nombre = obtenerNombreActor(actorSeleccionado);
        imprimirEnConsola("Texto actualizado [" + nombre + "] -> \"" + nuevoTexto.replace("\n", "\\n") + "\"");
        mensajeEstado = "Texto actualizado en " + nombre;
        cerrarCapturaTexto();
    }

    private void cancelarEdicionTexto() {
        mensajeEstado = "Edición de texto cancelada";
        cerrarCapturaTexto();
    }

    private void cerrarCapturaTexto() {
        editandoTexto = false;
        if (inputProcessorPrevio != null) {
            Gdx.input.setInputProcessor(inputProcessorPrevio);
            inputProcessorPrevio = null;
        }
    }

    private void crearTextoLibreEnStage(Stage stage, OrthographicCamera cam) {
        if (stage == null) {
            mensajeEstado = "Texto libre disponible en pantallas con Stage (Menú, Selección, etc.)";
            return;
        }

        String idNuevo = "TEXTO_LIBRE_" + contadorTextosLibres++;
        BitmapFont fuente = obtenerFuente(rutaFuenteActual, tamanoFuenteActual);
        Label.LabelStyle estilo = new Label.LabelStyle(fuente, Color.WHITE);
        Label nuevoLabel = new Label("Nuevo Texto " + (contadorTextosLibres - 1), estilo);
        nuevoLabel.setName(idNuevo);

        Group contenedor = buscarContenedorPrincipal(stage);
        float w = 420f;
        float h = 54f;
        float cx = cam.position.x - w * 0.5f;
        float cy = cam.position.y - h * 0.5f;

        Vector2 posLocal = contenedor.stageToLocalCoordinates(new Vector2(cx, cy));
        nuevoLabel.setBounds(Math.round(posLocal.x), Math.round(posLocal.y), w, h);

        contenedor.addActor(nuevoLabel);
        actoresCreadosLibres.add(nuevoLabel);
        actoresModificados.add(nuevoLabel);
        tamanoFuentePorActor.put(nuevoLabel, tamanoFuenteActual);
        rutaFuentePorActor.put(nuevoLabel, rutaFuenteActual);

        actorSeleccionado = nuevoLabel;
        idManualSeleccionado = null;

        imprimirEnConsola("Creado texto libre: " + idNuevo + " en (" + nuevoLabel.getX() + ", " + nuevoLabel.getY() + ")");
        iniciarEdicionTextoSeleccionado();
    }

    private Group buscarContenedorPrincipal(Stage stage) {
        for (Actor a : stage.getRoot().getChildren()) {
            if (a instanceof Group && a.getWidth() >= 1280f) {
                return (Group) a;
            }
        }
        return stage.getRoot();
    }

    // =========================================================================
    // INPUT PRINCIPAL DEL EDITOR
    // =========================================================================

    private void procesarInputEditor(Stage stage, OrthographicCamera cam) {
        float escala = cam.viewportHeight / 720f;
        float tamManija = 16f * escala;

        if (stage != null) {
            tmpVec2.set(Gdx.input.getX(), Gdx.input.getY());
            stage.screenToStageCoordinates(tmpVec2);
        } else {
            tmpVec3.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            cam.unproject(tmpVec3);
            tmpVec2.set(tmpVec3.x, tmpVec3.y);
        }
        float mx = tmpVec2.x;
        float my = tmpVec2.y;

        boolean ctrl = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);
        boolean shift = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        float paso = shift ? 10f : 1f;

        if (ctrl && Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            guardarYParchearJava();
            copiarCodigoAlPortapapeles();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.T)) {
            iniciarEdicionTextoSeleccionado();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            crearTextoLibreEnStage(stage, cam);
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB) && rutasFuentesDisponibles.size > 0) {
            cambiarSiguienteTipografia();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.PLUS) || Gdx.input.isKeyJustPressed(Input.Keys.EQUALS)) {
            cambiarTamanoFuente(2);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.MINUS)) {
            cambiarTamanoFuente(-2);
        }

        if (tieneSeleccion()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) moverSeleccion(-paso, 0f);
            if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) moverSeleccion(paso, 0f);
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) moverSeleccion(0f, paso);
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) moverSeleccion(0f, -paso);

            if (Gdx.input.isKeyJustPressed(Input.Keys.D)) redimensionarSeleccion(paso, 0f);
            if (Gdx.input.isKeyJustPressed(Input.Keys.A)) redimensionarSeleccion(-paso, 0f);
            if (Gdx.input.isKeyJustPressed(Input.Keys.W)) redimensionarSeleccion(0f, paso);
            if (Gdx.input.isKeyJustPressed(Input.Keys.S) && !ctrl) redimensionarSeleccion(0f, -paso);
        }

        if (Gdx.input.justTouched() && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (manejarClicPanel(mx, my, stage, cam)) {
                return;
            }

            Rectangle boundsActual = getBoundsStageSeleccionActual();
            if (boundsActual != null) {
                Rectangle manija = new Rectangle(
                    boundsActual.x + boundsActual.width - tamManija,
                    boundsActual.y,
                    tamManija * 1.5f,
                    tamManija * 1.5f
                );
                if (manija.contains(mx, my)) {
                    arrastrandoRedimensionar = true;
                    mouseInicialResize.set(mx, my);
                    tamInicialResize.set(boundsActual.width, boundsActual.height);
                    return;
                }
            }

            String hitManual = buscarElementoManualEn(mx, my);
            if (hitManual != null) {
                idManualSeleccionado = hitManual;
                actorSeleccionado = null;
                DatosElemento d = elementosManuales.get(hitManual);
                rutaFuenteActual = d.rutaFuente;
                tamanoFuenteActual = d.tamanoFuente;
                arrastrandoMover = true;
                offsetArrastre.set(mx - d.x, my - d.y);
                mensajeEstado = "HUD: " + hitManual;
                return;
            }

            if (stage != null) {
                Actor hitActor = buscarActorEditable(stage.getRoot(), mx, my);
                if (hitActor != null) {
                    actorSeleccionado = hitActor;
                    idManualSeleccionado = null;
                    if (tamanoFuentePorActor.containsKey(hitActor)) {
                        tamanoFuenteActual = tamanoFuentePorActor.get(hitActor);
                    }
                    if (rutaFuentePorActor.containsKey(hitActor)) {
                        rutaFuenteActual = rutaFuentePorActor.get(hitActor);
                    }
                    Vector2 posStage = hitActor.localToStageCoordinates(new Vector2(0f, 0f));
                    arrastrandoMover = true;
                    offsetArrastre.set(mx - posStage.x, my - posStage.y);
                    mensajeEstado = "Actor: " + obtenerNombreActor(hitActor) + " ([T] editar texto)";
                    return;
                }
            }

            actorSeleccionado = null;
            idManualSeleccionado = null;
        }

        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (arrastrandoMover && tieneSeleccion()) {
                establecerPosicionStageSeleccion(mx - offsetArrastre.x, my - offsetArrastre.y);
            } else if (arrastrandoRedimensionar && tieneSeleccion()) {
                float nuevoW = Math.max(10f, tamInicialResize.x + (mx - mouseInicialResize.x));
                float nuevoH = Math.max(10f, tamInicialResize.y + (my - mouseInicialResize.y));
                establecerTamanoSeleccion(nuevoW, nuevoH);
            }
        } else {
            arrastrandoMover = false;
            arrastrandoRedimensionar = false;
        }
    }

    private boolean manejarClicPanel(float mx, float my, Stage stage, OrthographicCamera cam) {
        if (!rectPanel.contains(mx, my)) return false;

        if (rectBtnFuente.contains(mx, my)) {
            cambiarSiguienteTipografia();
            return true;
        }
        if (rectBtnTamMenos.contains(mx, my)) {
            cambiarTamanoFuente(-2);
            return true;
        }
        if (rectBtnTamMas.contains(mx, my)) {
            cambiarTamanoFuente(2);
            return true;
        }
        if (rectBtnEditarTexto.contains(mx, my)) {
            iniciarEdicionTextoSeleccionado();
            return true;
        }
        if (rectBtnNuevoTexto.contains(mx, my)) {
            crearTextoLibreEnStage(stage, cam);
            return true;
        }
        if (rectBtnCopiar.contains(mx, my)) {
            copiarCodigoAlPortapapeles();
            return true;
        }
        if (rectBtnGuardar.contains(mx, my)) {
            guardarYParchearJava();
            return true;
        }
        if (rectBtnReset.contains(mx, my)) {
            resetearTodo();
            return true;
        }
        return true;
    }

    private Actor buscarActorEditable(Group grupo, float stageX, float stageY) {
        Array<Actor> hijos = grupo.getChildren();
        for (int i = hijos.size - 1; i >= 0; i--) {
            Actor hijo = hijos.get(i);
            if (!hijo.isVisible()) continue;

            if (hijo instanceof Group && !(hijo instanceof TextButton)) {
                Actor profundo = buscarActorEditable((Group) hijo, stageX, stageY);
                if (profundo != null) return profundo;
            }

            Vector2 pos = hijo.localToStageCoordinates(new Vector2(0f, 0f));
            if (stageX >= pos.x && stageX <= pos.x + hijo.getWidth()
                && stageY >= pos.y && stageY <= pos.y + hijo.getHeight()) {
                return hijo;
            }
        }
        return null;
    }

    private String buscarElementoManualEn(float x, float y) {
        for (ObjectMap.Entry<String, DatosElemento> entry : elementosManuales.entries()) {
            DatosElemento d = entry.value;
            if (x >= d.x && x <= d.x + d.ancho && y >= d.y && y <= d.y + d.alto) {
                return entry.key;
            }
        }
        return null;
    }

    private boolean tieneSeleccion() {
        return actorSeleccionado != null || idManualSeleccionado != null;
    }

    private Rectangle getBoundsStageSeleccionActual() {
        if (idManualSeleccionado != null) {
            DatosElemento d = elementosManuales.get(idManualSeleccionado);
            if (d != null) return new Rectangle(d.x, d.y, d.ancho, d.alto);
        }
        if (actorSeleccionado != null) {
            Vector2 pos = actorSeleccionado.localToStageCoordinates(new Vector2(0f, 0f));
            return new Rectangle(pos.x, pos.y, actorSeleccionado.getWidth(), actorSeleccionado.getHeight());
        }
        return null;
    }

    private void moverSeleccion(float dx, float dy) {
        Rectangle r = getBoundsStageSeleccionActual();
        if (r != null) establecerPosicionStageSeleccion(r.x + dx, r.y + dy);
    }

    private void redimensionarSeleccion(float dw, float dh) {
        Rectangle r = getBoundsStageSeleccionActual();
        if (r != null) establecerTamanoSeleccion(Math.max(10f, r.width + dw), Math.max(10f, r.height + dh));
    }

    private void establecerPosicionStageSeleccion(float stageX, float stageY) {
        if (idManualSeleccionado != null) {
            DatosElemento d = elementosManuales.get(idManualSeleccionado);
            if (d != null) {
                d.x = Math.round(stageX);
                d.y = Math.round(stageY);
                d.modificado = true;
            }
            return;
        }

        if (actorSeleccionado != null) {
            actorSeleccionado.clearActions();
            actoresModificados.add(actorSeleccionado);
            if (actorSeleccionado.getParent() != null) {
                Vector2 local = actorSeleccionado.getParent().stageToLocalCoordinates(new Vector2(stageX, stageY));
                actorSeleccionado.setPosition(Math.round(local.x), Math.round(local.y));
            } else {
                actorSeleccionado.setPosition(Math.round(stageX), Math.round(stageY));
            }
        }
    }

    private void establecerTamanoSeleccion(float w, float h) {
        float rw = Math.round(w);
        float rh = Math.round(h);

        if (idManualSeleccionado != null) {
            DatosElemento d = elementosManuales.get(idManualSeleccionado);
            if (d != null) {
                d.ancho = rw;
                d.alto = rh;
                d.modificado = true;
            }
            return;
        }

        if (actorSeleccionado != null) {
            actoresModificados.add(actorSeleccionado);
            actorSeleccionado.setSize(rw, rh);
        }
    }

    private void cambiarSiguienteTipografia() {
        if (rutasFuentesDisponibles.size == 0) return;
        int idx = rutasFuentesDisponibles.indexOf(rutaFuenteActual, false);
        idx = (idx + 1) % rutasFuentesDisponibles.size;
        rutaFuenteActual = rutasFuentesDisponibles.get(idx);
        aplicarTipografiaASeleccion();
    }

    private void cambiarTamanoFuente(int deltaTam) {
        tamanoFuenteActual = Math.max(8, Math.min(140, tamanoFuenteActual + deltaTam));
        aplicarTipografiaASeleccion();
    }

    private void aplicarTipografiaASeleccion() {
        BitmapFont nuevaFuente = obtenerFuente(rutaFuenteActual, tamanoFuenteActual);

        if (idManualSeleccionado != null) {
            DatosElemento d = elementosManuales.get(idManualSeleccionado);
            if (d != null) {
                d.rutaFuente = rutaFuenteActual;
                d.tamanoFuente = tamanoFuenteActual;
                d.modificado = true;
            }
            mensajeEstado = "Fuente HUD: " + nombreCortoFuente(rutaFuenteActual) + " (" + tamanoFuenteActual + "px)";
            return;
        }

        if (actorSeleccionado instanceof Label) {
            Label lbl = (Label) actorSeleccionado;
            Label.LabelStyle estilo = new Label.LabelStyle(lbl.getStyle());
            estilo.font = nuevaFuente;
            lbl.setStyle(estilo);
            lbl.invalidateHierarchy();
            actoresModificados.add(actorSeleccionado);
            tamanoFuentePorActor.put(actorSeleccionado, tamanoFuenteActual);
            rutaFuentePorActor.put(actorSeleccionado, rutaFuenteActual);
        } else if (actorSeleccionado instanceof TextButton) {
            TextButton btn = (TextButton) actorSeleccionado;
            TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle(btn.getStyle());
            estilo.font = nuevaFuente;
            btn.setStyle(estilo);
            btn.invalidateHierarchy();
            actoresModificados.add(actorSeleccionado);
            tamanoFuentePorActor.put(actorSeleccionado, tamanoFuenteActual);
            rutaFuentePorActor.put(actorSeleccionado, rutaFuenteActual);
        }

        mensajeEstado = "Fuente: " + nombreCortoFuente(rutaFuenteActual) + " (" + tamanoFuenteActual + "px)";
    }

    // =========================================================================
    // RENDER DEL OVERLAY DEL EDITOR
    // =========================================================================

    private void dibujarOverlayEditor(Stage stage, OrthographicCamera cam, boolean dibujarHUDEnEstePaso) {
        float escala = cam.viewportHeight / 720f;
        int tamFuentePanel = Math.max(12, Math.round(14f * escala));
        BitmapFont fuentePanel = obtenerFuente("HUD/HealthBar/unispace_bd.ttf", tamFuentePanel);

        float camLeft = cam.position.x - cam.viewportWidth * 0.5f;
        float camBottom = cam.position.y - cam.viewportHeight * 0.5f;
        float camW = cam.viewportWidth;
        float camH = cam.viewportHeight;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(cam.combined);

        float altoPanel = 76f * escala;
        rectPanel.set(camLeft, camBottom + camH - altoPanel, camW, altoPanel);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.03f, 0.06f, 0.11f, 0.94f);
        shapeRenderer.rect(rectPanel.x, rectPanel.y, rectPanel.width, rectPanel.height);

        float by = rectPanel.y + 10f * escala;
        float bh = 28f * escala;
        float bx = camLeft + 12f * escala;

        rectBtnFuente.set(bx, by, 210f * escala, bh); bx += 218f * escala;
        rectBtnTamMenos.set(bx, by, 36f * escala, bh); bx += 42f * escala;
        rectBtnTamMas.set(bx, by, 36f * escala, bh); bx += 46f * escala;
        rectBtnEditarTexto.set(bx, by, 145f * escala, bh); bx += 153f * escala;
        rectBtnNuevoTexto.set(bx, by, 115f * escala, bh); bx += 123f * escala;
        rectBtnCopiar.set(bx, by, 135f * escala, bh); bx += 143f * escala;
        rectBtnGuardar.set(bx, by, 155f * escala, bh); bx += 163f * escala;
        rectBtnReset.set(bx, by, 80f * escala, bh);

        dibujarBotonShape(rectBtnFuente, new Color(0.12f, 0.25f, 0.42f, 1f));
        dibujarBotonShape(rectBtnTamMenos, new Color(0.18f, 0.22f, 0.30f, 1f));
        dibujarBotonShape(rectBtnTamMas, new Color(0.18f, 0.22f, 0.30f, 1f));
        dibujarBotonShape(rectBtnEditarTexto, new Color(0.45f, 0.32f, 0.10f, 1f));
        dibujarBotonShape(rectBtnNuevoTexto, new Color(0.32f, 0.18f, 0.48f, 1f));
        dibujarBotonShape(rectBtnCopiar, new Color(0.10f, 0.42f, 0.35f, 1f));
        dibujarBotonShape(rectBtnGuardar, new Color(0.14f, 0.48f, 0.22f, 1f));
        dibujarBotonShape(rectBtnReset, new Color(0.45f, 0.14f, 0.16f, 1f));

        // Caja de edición de texto flotante si está escribiendo
        float cajaTextoX = camLeft + camW * 0.2f;
        float cajaTextoY = rectPanel.y - 54f * escala;
        float cajaTextoW = camW * 0.6f;
        float cajaTextoH = 44f * escala;
        if (editandoTexto) {
            shapeRenderer.setColor(0.05f, 0.09f, 0.16f, 0.96f);
            shapeRenderer.rect(cajaTextoX, cajaTextoY, cajaTextoW, cajaTextoH);
        }

        Rectangle sel = getBoundsStageSeleccionActual();
        if (sel != null) {
            float tamManija = 16f * escala;
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.rect(sel.x + sel.width - tamManija, sel.y, tamManija, tamManija);
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        if (editandoTexto) {
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.rect(cajaTextoX, cajaTextoY, cajaTextoW, cajaTextoH);
        }

        if (dibujarHUDEnEstePaso || stage == null) {
            for (ObjectMap.Entry<String, DatosElemento> entry : elementosManuales.entries()) {
                DatosElemento d = entry.value;
                boolean esSel = entry.key.equals(idManualSeleccionado);
                shapeRenderer.setColor(esSel ? Color.YELLOW : new Color(0.2f, 0.95f, 0.65f, 0.65f));
                shapeRenderer.rect(d.x, d.y, d.ancho, d.alto);
            }
        }

        if (stage != null) {
            dibujarContornosGrupo(stage.getRoot());
        }

        if (sel != null) {
            shapeRenderer.setColor(Color.YELLOW);
            shapeRenderer.rect(sel.x - 1f, sel.y - 1f, sel.width + 2f, sel.height + 2f);
        }
        shapeRenderer.end();

        batchOverlay.setProjectionMatrix(cam.combined);
        batchOverlay.begin();

        fuentePanel.setColor(Color.CYAN);
        String infoSel = construirTextoInfoSeleccion();
        fuentePanel.draw(
            batchOverlay,
            "[EDITOR F5 - " + pantallaActual + "]  " + infoSel,
            camLeft + 12f * escala,
            rectPanel.y + altoPanel - 9f * escala
        );

        float textOffsetY = 20f * escala;
        fuentePanel.setColor(Color.WHITE);
        fuentePanel.draw(batchOverlay, "Fuente: " + nombreCortoFuente(rutaFuenteActual), rectBtnFuente.x + 8f * escala, rectBtnFuente.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "A-", rectBtnTamMenos.x + 9f * escala, rectBtnTamMenos.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "A+", rectBtnTamMas.x + 8f * escala, rectBtnTamMas.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "EDITAR [T]", rectBtnEditarTexto.x + 12f * escala, rectBtnEditarTexto.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "+TEXTO [N]", rectBtnNuevoTexto.x + 10f * escala, rectBtnNuevoTexto.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "COPIAR", rectBtnCopiar.x + 18f * escala, rectBtnCopiar.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "GUARDAR .JAVA", rectBtnGuardar.x + 10f * escala, rectBtnGuardar.y + textOffsetY);
        fuentePanel.draw(batchOverlay, "RESET", rectBtnReset.x + 14f * escala, rectBtnReset.y + textOffsetY);

        fuentePanel.setColor(Color.LIGHT_GRAY);
        fuentePanel.draw(
            batchOverlay,
            mensajeEstado,
            rectBtnReset.x + rectBtnReset.width + 10f * escala,
            rectBtnReset.y + textOffsetY
        );

        if (editandoTexto) {
            fuentePanel.setColor(Color.YELLOW);
            fuentePanel.draw(
                batchOverlay,
                "Texto: " + bufferTexto.toString() + "_",
                cajaTextoX + 14f * escala,
                cajaTextoY + 29f * escala
            );
        }

        batchOverlay.end();
    }

    private void dibujarBotonShape(Rectangle r, Color c) {
        shapeRenderer.setColor(c);
        shapeRenderer.rect(r.x, r.y, r.width, r.height);
    }

    private void dibujarContornosGrupo(Group grupo) {
        for (Actor hijo : grupo.getChildren()) {
            if (!hijo.isVisible()) continue;
            if (hijo instanceof Group && !(hijo instanceof TextButton)) {
                dibujarContornosGrupo((Group) hijo);
            }
            Vector2 pos = hijo.localToStageCoordinates(new Vector2(0f, 0f));
            boolean esSel = (hijo == actorSeleccionado);
            shapeRenderer.setColor(esSel ? Color.YELLOW : new Color(0f, 0.85f, 1f, 0.35f));
            shapeRenderer.rect(pos.x, pos.y, hijo.getWidth(), hijo.getHeight());
        }
    }

    private String construirTextoInfoSeleccion() {
        if (idManualSeleccionado != null) {
            DatosElemento d = elementosManuales.get(idManualSeleccionado);
            return String.format(
                Locale.US,
                "%s -> X: %.1ff | Y: %.1ff | W: %.1ff | H: %.1ff | Fuente: %dpx",
                idManualSeleccionado, d.x, d.y, d.ancho, d.alto, d.tamanoFuente
            );
        }
        if (actorSeleccionado != null) {
            int tamMostrado = tamanoFuentePorActor.get(actorSeleccionado, tamanoFuenteActual);
            return String.format(
                Locale.US,
                "%s -> X: %.1ff | Y: %.1ff | W: %.1ff | H: %.1ff | Fuente: %dpx",
                obtenerNombreActor(actorSeleccionado),
                actorSeleccionado.getX(),
                actorSeleccionado.getY(),
                actorSeleccionado.getWidth(),
                actorSeleccionado.getHeight(),
                tamMostrado
            );
        }
        return "Clic en elemento | [T] Editar texto | [N] Nuevo texto libre";
    }

    private String obtenerNombreActor(Actor actor) {
        if (actor == null) return "null";
        if (actor.getName() != null && !actor.getName().isEmpty()) return actor.getName();
        if (actor instanceof TextButton) return "Btn[" + ((TextButton) actor).getText() + "]";
        if (actor instanceof Label) {
            String t = ((Label) actor).getText().toString().replace("\n", " ");
            if (t.length() > 18) t = t.substring(0, 18) + "...";
            return "Label[" + t + "]";
        }
        return actor.getClass().getSimpleName();
    }

    // =========================================================================
    // IMPRESIÓN EN CONSOLA, GUARDADO EN DISCO Y PARCHEO DIRECTO EN .JAVA
    // =========================================================================

    private void imprimirEnConsola(String texto) {
        System.out.println("[EditorLayoutF5] " + texto);
        if (Gdx.app != null) {
            Gdx.app.log("EditorLayoutF5", texto);
        }
    }

    private String generarCodigoConstantes() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n// =========================================================================\n");
        sb.append("// VALORES EXPORTADOS DESDE EDITOR F5 (").append(pantallaActual).append(")\n");
        sb.append("// =========================================================================\n");

        ObjectSet<Actor> aExportar = new ObjectSet<>(actoresModificados);
        if (actorSeleccionado != null) {
            aExportar.add(actorSeleccionado);
        }

        for (Actor actor : aExportar) {
            String nombre = obtenerNombreActor(actor);
            String constante = nombre.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
            boolean esNuevo = actoresCreadosLibres.contains(actor);

            sb.append("// ").append(esNuevo ? "[NUEVO TEXTO LIBRE] " : "").append(nombre).append("\n");
            sb.append(String.format(Locale.US, "private static final float POS_%s_X = %.1ff;\n", constante, actor.getX()));
            sb.append(String.format(Locale.US, "private static final float POS_%s_Y = %.1ff;\n", constante, actor.getY()));
            sb.append(String.format(Locale.US, "private static final float ANCHO_%s = %.1ff;\n", constante, actor.getWidth()));
            sb.append(String.format(Locale.US, "private static final float ALTO_%s = %.1ff;\n", constante, actor.getHeight()));

            String textoActor = null;
            if (actor instanceof Label) {
                textoActor = ((Label) actor).getText().toString();
            } else if (actor instanceof TextButton) {
                textoActor = ((TextButton) actor).getText().toString();
            }
            if (textoActor != null) {
                String escapado = textoActor.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
                sb.append(String.format(Locale.US, "private static final String TEXTO_%s = \"%s\";\n", constante, escapado));
            }

            if (rutaFuentePorActor.containsKey(actor)) {
                sb.append(String.format(Locale.US, "private static final String FUENTE_%s = \"%s\";\n", constante, rutaFuentePorActor.get(actor)));
            }
            if (tamanoFuentePorActor.containsKey(actor)) {
                sb.append(String.format(Locale.US, "private static final int TAMANO_FUENTE_%s = %d;\n", constante, tamanoFuentePorActor.get(actor)));
            }

            if (esNuevo) {
                sb.append(String.format(
                    Locale.US,
                    "// Instanciacion sugerida:\n// Label lbl%s = crearEtiqueta(TEXTO_%s, Color.WHITE, POS_%s_X, POS_%s_Y, ANCHO_%s, ALTO_%s);\n// rootUI.addActor(lbl%s);\n",
                    constante, constante, constante, constante, constante, constante, constante
                ));
            }
            sb.append("\n");
        }

        for (ObjectMap.Entry<String, DatosElemento> entry : elementosManuales.entries()) {
            DatosElemento d = entry.value;
            if (!d.modificado && !entry.key.equals(idManualSeleccionado)) continue;
            String c = d.id.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
            sb.append(String.format(Locale.US, "// HUD: %s\n", d.id));
            sb.append(String.format(Locale.US, "private static final float POS_%s_X = %.1ff;\n", c, d.x));
            sb.append(String.format(Locale.US, "private static final float POS_%s_Y = %.1ff;\n", c, d.y));
            sb.append(String.format(Locale.US, "private static final float ANCHO_%s = %.1ff;\n", c, d.ancho));
            sb.append(String.format(Locale.US, "private static final float ALTO_%s = %.1ff;\n", c, d.alto));
            sb.append(String.format(Locale.US, "private static final String FUENTE_%s = \"%s\";\n", c, d.rutaFuente));
            sb.append(String.format(Locale.US, "private static final int TAMANO_FUENTE_%s = %d;\n\n", c, d.tamanoFuente));
        }

        return sb.toString();
    }

    public void guardarYParchearJava() {
        guardarEnDisco();
        String codigoExportado = generarCodigoConstantes();
        System.out.println(codigoExportado);

        int constantesActualizadas = aplicarCambiosEnArchivosJava();
        if (constantesActualizadas > 0) {
            mensajeEstado = "OK: " + constantesActualizadas + " elementos actualizados en .java (y en consola)";
        } else {
            mensajeEstado = "Impreso en consola y guardado en JSON (sin constantes previas en .java)";
        }
    }

    private int aplicarCambiosEnArchivosJava() {
        int totalCambios = 0;

        if (ultimoStage != null && pantallaActual != null) {
            String archivoJava = pantallaActual.endsWith(".java") ? pantallaActual : pantallaActual + ".java";
            Path rutaJava = localizarArchivoJava(archivoJava);
            if (rutaJava != null) {
                totalCambios += parchearActoresEnArchivo(rutaJava, ultimoStage.getRoot());
            }

            if ("JuegoScreen".equals(pantallaActual)) {
                String[] overlays = {
                    "OverlayPausa.java",
                    "AvisoNucleo.java",
                    "SecuenciaInicio.java",
                    "SecuenciaMuerte.java"
                };
                for (String ov : overlays) {
                    Path rutaOv = localizarArchivoJava(ov);
                    if (rutaOv != null) {
                        totalCambios += parchearActoresEnArchivo(rutaOv, ultimoStage.getRoot());
                    }
                }
            }
        }

        Path rutaHud = localizarArchivoJava("NuevoHUD.java");
        if (rutaHud != null) {
            try {
                String contenido = new String(Files.readAllBytes(rutaHud), StandardCharsets.UTF_8);
                String original = contenido;

                for (ObjectMap.Entry<String, DatosElemento> entry : elementosManuales.entries()) {
                    DatosElemento d = entry.value;
                    if (!d.modificado) continue;
                    String c = d.id.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
                    contenido = reemplazarConstanteFloat(contenido, "POS_" + c + "_X", d.x);
                    contenido = reemplazarConstanteFloat(contenido, "POS_" + c + "_Y", d.y);
                    contenido = reemplazarConstanteFloat(contenido, "ANCHO_" + c, d.ancho);
                    contenido = reemplazarConstanteFloat(contenido, "ALTO_" + c, d.alto);
                    contenido = reemplazarConstanteString(contenido, "FUENTE_" + c, d.rutaFuente);
                    contenido = reemplazarConstanteInt(contenido, "TAMANO_FUENTE_" + c, d.tamanoFuente);
                }

                if (!contenido.equals(original)) {
                    Files.write(rutaHud, contenido.getBytes(StandardCharsets.UTF_8));
                    totalCambios++;
                    imprimirEnConsola("Archivo parcheado: " + rutaHud.toAbsolutePath());
                }
            } catch (Exception e) {
                Gdx.app.error("EditorLayoutF5", "Error parcheando NuevoHUD.java", e);
            }
        }

        return totalCambios;
    }

    private int parchearActoresEnArchivo(Path rutaJava, Group root) {
        try {
            String contenido = new String(Files.readAllBytes(rutaJava), StandardCharsets.UTF_8);
            String original = contenido;
            int reemplazos = 0;

            Array<Actor> todos = new Array<>();
            recolectarActoresConNombre(root, todos);

            for (Actor actor : todos) {
                String nombre = actor.getName();
                if (nombre == null || nombre.isEmpty()) continue;

                String c = nombre.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");

                String antes = contenido;
                contenido = reemplazarConstanteFloat(contenido, "POS_" + c + "_X", actor.getX());
                contenido = reemplazarConstanteFloat(contenido, "POS_" + c + "_Y", actor.getY());
                contenido = reemplazarConstanteFloat(contenido, "ANCHO_" + c, actor.getWidth());
                contenido = reemplazarConstanteFloat(contenido, "ALTO_" + c, actor.getHeight());

                if (actor instanceof Label) {
                    contenido = reemplazarConstanteString(contenido, "TEXTO_" + c, ((Label) actor).getText().toString());
                } else if (actor instanceof TextButton) {
                    contenido = reemplazarConstanteString(contenido, "TEXTO_" + c, ((TextButton) actor).getText().toString());
                }

                if (rutaFuentePorActor.containsKey(actor)) {
                    contenido = reemplazarConstanteString(contenido, "FUENTE_" + c, rutaFuentePorActor.get(actor));
                }
                if (tamanoFuentePorActor.containsKey(actor)) {
                    contenido = reemplazarConstanteInt(contenido, "TAMANO_FUENTE_" + c, tamanoFuentePorActor.get(actor));
                }

                if (!contenido.equals(antes)) {
                    reemplazos++;
                }
            }

            if (!contenido.equals(original)) {
                Files.write(rutaJava, contenido.getBytes(StandardCharsets.UTF_8));
                imprimirEnConsola("Guardado directo en: " + rutaJava.toAbsolutePath() + " (" + reemplazos + " elementos)");
            }
            return reemplazos;
        } catch (Exception e) {
            Gdx.app.error("EditorLayoutF5", "No se pudo escribir en " + rutaJava, e);
            return 0;
        }
    }

    private void recolectarActoresConNombre(Group grupo, Array<Actor> salida) {
        for (Actor hijo : grupo.getChildren()) {
            if (!hijo.isVisible()) continue;
            if (hijo.getName() != null && !hijo.getName().isEmpty()) {
                salida.add(hijo);
            }
            if (hijo instanceof Group && !(hijo instanceof TextButton)) {
                recolectarActoresConNombre((Group) hijo, salida);
            }
        }
    }

    private String reemplazarConstanteFloat(String codigo, String nombreConstante, float nuevoValor) {
        String regex = "(private\\s+static\\s+final\\s+float\\s+" + Pattern.quote(nombreConstante) + "\\s*=\\s*)([^;]+)(;)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(codigo);
        if (matcher.find()) {
            String valorFormateado = String.format(Locale.US, "%.1ff", nuevoValor);
            return matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + valorFormateado + matcher.group(3)));
        }
        return codigo;
    }

    private String reemplazarConstanteInt(String codigo, String nombreConstante, int nuevoValor) {
        String regex = "(private\\s+static\\s+final\\s+int\\s+" + Pattern.quote(nombreConstante) + "\\s*=\\s*)([^;]+)(;)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(codigo);
        if (matcher.find()) {
            return matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + nuevoValor + matcher.group(3)));
        }
        return codigo;
    }

    private String reemplazarConstanteString(String codigo, String nombreConstante, String nuevoTexto) {
        String regex = "(private\\s+static\\s+final\\s+String\\s+" + Pattern.quote(nombreConstante) + "\\s*=\\s*\")([^\"]*)(\";)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(codigo);
        if (matcher.find()) {
            String textoEscapado = nuevoTexto.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
            return matcher.replaceFirst(Matcher.quoteReplacement(matcher.group(1) + textoEscapado + matcher.group(3)));
        }
        return codigo;
    }

    private Path localizarArchivoJava(String nombreArchivo) {
        Path raiz = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        Path[] candidatosRaiz = new Path[] {
            raiz,
            raiz.getParent() != null ? raiz.getParent() : raiz,
            (raiz.getParent() != null && raiz.getParent().getParent() != null) ? raiz.getParent().getParent() : raiz
        };

        for (Path base : candidatosRaiz) {
            if (base == null || !Files.exists(base)) continue;
            try (Stream<Path> stream = Files.walk(base, 12)) {
                Path encontrado = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equals(nombreArchivo))
                    .findFirst()
                    .orElse(null);
                if (encontrado != null) {
                    return encontrado;
                }
            } catch (Exception ignored) {
            }
        }
        imprimirEnConsola("No se encontró el archivo fuente: " + nombreArchivo + " desde " + raiz);
        return null;
    }

    public void guardarEnDisco() {
        try {
            Json json = new Json();
            json.setOutputType(JsonWriter.OutputType.json);
            FileHandle fh = Gdx.files.local(ARCHIVO_PERSISTENCIA);
            fh.writeString(json.prettyPrint(elementosManuales), false, "UTF-8");
        } catch (Exception e) {
            mensajeEstado = "Error al guardar JSON: " + e.getMessage();
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarDesdeDisco() {
        try {
            FileHandle fh = Gdx.files.local(ARCHIVO_PERSISTENCIA);
            if (!fh.exists()) return;
            Json json = new Json();
            ObjectMap<String, DatosElemento> cargados = json.fromJson(ObjectMap.class, DatosElemento.class, fh);
            if (cargados != null) {
                elementosManuales.putAll(cargados);
            }
        } catch (Exception ignored) {
        }
    }

    public void copiarCodigoAlPortapapeles() {
        String resultado = generarCodigoConstantes();
        Gdx.app.getClipboard().setContents(resultado);
        System.out.println(resultado);
        mensajeEstado = "¡Constantes copiadas al portapapeles e impresas en consola!";
    }

    private void resetearTodo() {
        for (DatosElemento d : elementosManuales.values()) {
            d.modificado = false;
        }
        actoresModificados.clear();
        tamanoFuentePorActor.clear();
        rutaFuentePorActor.clear();
        FileHandle fh = Gdx.files.local(ARCHIVO_PERSISTENCIA);
        if (fh.exists()) fh.delete();
        imprimirEnConsola("Ajustes del editor reseteados.");
        mensajeEstado = "Ajustes HUD reseteados";
    }

    private void escanearFuentesEnAssets() {
        rutasFuentesDisponibles.clear();
        buscarTtfRecursivo(Gdx.files.internal(""));
        if (rutasFuentesDisponibles.size == 0) {
            rutasFuentesDisponibles.add("HUD/HealthBar/unispace_bd.ttf");
        }
    }

    private void buscarTtfRecursivo(FileHandle dir) {
        if (dir == null || !dir.exists()) return;
        FileHandle[] lista = dir.list();
        if (lista == null) return;
        for (FileHandle f : lista) {
            if (f.isDirectory()) {
                buscarTtfRecursivo(f);
            } else if (f.extension().equalsIgnoreCase("ttf") || f.extension().equalsIgnoreCase("otf")) {
                rutasFuentesDisponibles.add(f.path());
            }
        }
    }

    private String nombreCortoFuente(String ruta) {
        if (ruta == null) return "default";
        int idx = ruta.lastIndexOf('/');
        return (idx >= 0) ? ruta.substring(idx + 1) : ruta;
    }

    private BitmapFont generarFuenteInterna(String ruta, int tamano) {
        try {
            FileHandle fh = Gdx.files.internal(ruta);
            if (fh.exists()) {
                FreeTypeFontGenerator gen = new FreeTypeFontGenerator(fh);
                FreeTypeFontParameter param = new FreeTypeFontParameter();
                param.size = tamano;
                param.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿ÁÉÍÓÚáéíóúÑñ";
                param.magFilter = Texture.TextureFilter.Linear;
                param.minFilter = Texture.TextureFilter.Linear;
                BitmapFont font = gen.generateFont(param);
                gen.dispose();
                return font;
            }
        } catch (Exception ignored) {
        }
        return new BitmapFont();
    }

    public void dispose() {
        shapeRenderer.dispose();
        batchOverlay.dispose();
        for (BitmapFont f : cacheFuentes.values()) {
            f.dispose();
        }
        cacheFuentes.clear();
    }
}
