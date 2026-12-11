package com.secretprotocol.utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ObjectMap;

public class GestorSonido {

    public static final String SONIDO_DISPARO_KAIRAX = "disparo_kairax";
    public static final String SONIDO_DISPARO_SERAPH = "disparo_seraphm12";

    public static final String SONIDO_MOTOR_REPOSO = "motor_reposo";
    public static final String SONIDO_MOTOR_ACELERACION = "motor_aceleracion";
    public static final String SONIDO_MOTOR_SOSTENIDO = "motor_sostenido";
    public static final String SONIDO_MOTOR_DESACELERACION = "motor_desaceleracion";

    public static final String SONIDO_EXPLOSION = "explosion";

    public static final String SONIDO_HUD_CONTADOR_PANTALLAS = "hud_contador_pantallas";
    public static final String SONIDO_HUD_COOLDOWN = "hud_cooldown";
    public static final String SONIDO_HUD_HABILIDAD_LISTA = "hud_habilidad_lista";
    public static final String SONIDO_HUD_HABILIDAD_NO_DISPONIBLE = "habilidad_no_disponible";
    public static final String SONIDO_HUD_HEALTHBAR = "hud_healthbar";
    public static final String SONIDO_HUD_PANTALLA_NUCLEO = "hud_pantalla_nucleo";
    public static final String SONIDO_HUD_SPAWN = "hud_spawn";
    public static final String SONIDO_HUD_DANIO_NAVES = "danio_jugador";

    public static final String SONIDO_MENU_CLICK = "menu_click";
    public static final String SONIDO_MENU_HOVER = "menu_hover";
    public static final String SONIDO_MENU_VOLVER = "menu_volver";

    public static final String SONIDO_KAIRAX_SHIFT = "kairax_shift";
    public static final String SONIDO_KAIRAX_E = "kairax_e";
    public static final String SONIDO_KAIRAX_Q = "kairax_q";

    public static final String SONIDO_AEGIS_SHIFT_CARGA = "aegis_shift_carga";
    public static final String SONIDO_AEGIS_SHIFT_DROP = "aegis_shift_drop";
    public static final String SONIDO_AEGIS_E_HUM = "aegis_e_hum";
    public static final String SONIDO_AEGIS_E_ABSORB_1 = "aegis_e_absorb_1";
    public static final String SONIDO_AEGIS_E_ABSORB_2 = "aegis_e_absorb_2";
    public static final String SONIDO_AEGIS_Q_DEPLOY = "aegis_q_deploy";
    public static final String SONIDO_AEGIS_Q_IMPACT = "aegis_q_impact";
    public static final String SONIDO_AEGIS_IMPACTO_ENEMIGO = "aegis_impacto_enemigo";

    public static final String SONIDO_PUERTA_ABRIR = "puerta_abrir";
    public static final String SONIDO_PUERTA_CERRAR = "puerta_cerrar";

    public static final String[] SONIDOS_AEGIS_E_ABSORB = {
        SONIDO_AEGIS_E_ABSORB_1,
        SONIDO_AEGIS_E_ABSORB_2
    };

    public static final String[] SONIDOS_HIT_ENEMIGO = {
        "hit_enemigo_1",
        "hit_enemigo_2",
        "hit_enemigo_3",
        "hit_enemigo_4"
    };

    public static final String[] SONIDOS_FAIL_HIT_ENTORNO = {
        "fail_hit_entorno_1",
        "fail_hit_entorno_2",
        "fail_hit_entorno_3"
    };

    private static final ObjectMap<String, Sound> sonidos = new ObjectMap<>();
    private static float volumenGlobal = 1.0f;
    private static boolean pausado = false;

    public static void cargarRecursos() {
        anadirSonido(
            SONIDO_DISPARO_KAIRAX,
            "sounds/Disparos/Disparo_Kairax.ogg"
        );
        anadirSonido(
            SONIDO_DISPARO_SERAPH,
            "sounds/Disparos/Disparo_Seraphm12.ogg"
        );
        anadirSonido(
            SONIDO_EXPLOSION,
            "sounds/Disparos/Explosion.ogg"
        );

        anadirSonido(SONIDO_HUD_CONTADOR_PANTALLAS, "sounds/HUD/ContadorPantallas.ogg");
        anadirSonido(SONIDO_HUD_COOLDOWN, "sounds/HUD/Cooldown.ogg");
        anadirSonido(SONIDO_HUD_HABILIDAD_LISTA, "sounds/HUD/HabilidadLista.ogg");
        anadirSonido("ulti_lista", "sounds/HUD/HabilidadLista.ogg");
        anadirSonido(SONIDO_HUD_HABILIDAD_NO_DISPONIBLE, "sounds/HUD/HabilidadNoDisponible.ogg");
        anadirSonido(SONIDO_HUD_HEALTHBAR, "sounds/HUD/Healthbar.ogg");
        anadirSonido(SONIDO_HUD_PANTALLA_NUCLEO, "sounds/HUD/PantallaDestruyeNucleo.ogg");
        anadirSonido(SONIDO_HUD_SPAWN, "sounds/HUD/Spawn.ogg");
        anadirSonido(SONIDO_HUD_DANIO_NAVES, "sounds/HUD/DanioNaves.ogg");

        anadirSonido(SONIDO_MENU_CLICK, "sounds/Menu/Click.ogg");
        anadirSonido(SONIDO_MENU_HOVER, "sounds/Menu/Hover.ogg");
        anadirSonido(SONIDO_MENU_VOLVER, "sounds/Menu/Volver.ogg");

        anadirSonido(SONIDO_MOTOR_REPOSO, "sounds/Motor/Motor_Reposo.ogg");
        anadirSonido(SONIDO_MOTOR_ACELERACION, "sounds/Motor/Motor_Aceleracion.ogg");
        anadirSonido(SONIDO_MOTOR_SOSTENIDO, "sounds/Motor/Motor_Sostenido.ogg");
        anadirSonido(SONIDO_MOTOR_DESACELERACION, "sounds/Motor/Motor_Desaceleracion.ogg");

        anadirSonido(SONIDO_KAIRAX_SHIFT, "sounds/Kairax/Shift.ogg");
        anadirSonido(SONIDO_KAIRAX_E, "sounds/Kairax/E.ogg");
        anadirSonido(SONIDO_KAIRAX_Q, "sounds/Kairax/Q.ogg");

        anadirSonido(SONIDO_AEGIS_SHIFT_CARGA, "sounds/Aegis9/ShiftCarga.ogg");
        anadirSonido(SONIDO_AEGIS_SHIFT_DROP, "sounds/Aegis9/ShiftDrop.ogg");
        anadirSonido(SONIDO_AEGIS_E_HUM, "sounds/Aegis9/EHum.ogg");
        anadirSonido(SONIDO_AEGIS_E_ABSORB_1, "sounds/Aegis9/EAbsorb1.ogg");
        anadirSonido(SONIDO_AEGIS_E_ABSORB_2, "sounds/Aegis9/EAbsorb2.ogg");
        anadirSonido(SONIDO_AEGIS_Q_DEPLOY, "sounds/Aegis9/QDeploy.ogg");
        anadirSonido(SONIDO_AEGIS_Q_IMPACT, "sounds/Aegis9/QImpact.ogg");
        anadirSonido(SONIDO_AEGIS_IMPACTO_ENEMIGO, "sounds/Aegis9/ImpactoEnemigoQyShift.ogg");

        anadirSonido(SONIDO_PUERTA_ABRIR, "sounds/Entorno/DoorOpening.ogg");
        anadirSonido(SONIDO_PUERTA_CERRAR, "sounds/Entorno/DoorSlam.ogg");

        for (int i = 0; i < SONIDOS_HIT_ENEMIGO.length; i++) {
            anadirSonido(
                SONIDOS_HIT_ENEMIGO[i],
                "sounds/Enemigos/Hit" + (i + 1) + ".ogg"
            );
        }

        for (int i = 0; i < SONIDOS_FAIL_HIT_ENTORNO.length; i++) {
            anadirSonido(
                SONIDOS_FAIL_HIT_ENTORNO[i],
                "sounds/Entorno/FailHit" + (i + 1) + ".ogg"
            );
        }
    }

    public static void conectarSonidosBoton(Actor boton, final boolean esVolver) {
        if (boton == null) {
            return;
        }
        boton.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                super.enter(event, x, y, pointer, fromActor);
                if (pointer == -1 && fromActor != null && !fromActor.isDescendantOf(boton)) {
                    reproducirMenuHover();
                } else if (pointer == -1 && fromActor == null) {
                    reproducirMenuHover();
                }
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (esVolver) {
                    reproducirMenuVolver();
                } else {
                    reproducirMenuClick();
                }
            }
        });
    }

    public static void reproducirMenuHover() {
        Sound sound = sonidos.get(SONIDO_MENU_HOVER);
        if (sound != null) {
            sound.play(volumenGlobal * 0.45f, MathUtils.random(0.98f, 1.03f), 0f);
        }
    }

    public static void reproducirMenuClick() {
        Sound sound = sonidos.get(SONIDO_MENU_CLICK);
        if (sound != null) {
            sound.play(volumenGlobal * 0.85f, 1.0f, 0f);
        }
    }

    public static void reproducirMenuVolver() {
        Sound sound = sonidos.get(SONIDO_MENU_VOLVER);
        if (sound != null) {
            sound.play(volumenGlobal * 0.85f, 1.0f, 0f);
        }
    }

    public static void anadirSonido(String nombre, String rutaInterna) {
        try {
            if (sonidos.containsKey(nombre)) {
                return;
            }
            if (Gdx.files.internal(rutaInterna).exists()) {
                sonidos.put(
                    nombre,
                    Gdx.audio.newSound(Gdx.files.internal(rutaInterna))
                );
            } else {
                Gdx.app.log(
                    "GestorSonido",
                    "Archivo no encontrado: " + rutaInterna
                );
            }
        } catch (Exception e) {
            Gdx.app.log(
                "GestorSonido",
                "No se pudo cargar el sonido: " + rutaInterna
            );
        }
    }

    public static long reproducir(String nombre) {
        return reproducir(nombre, 1.0f, 1.0f);
    }

    public static long reproducir(String nombre, float volumenExtra, float pitch) {
        if (pausado) {
            return -1L;
        }
        Sound sound = sonidos.get(nombre);
        if (sound != null) {
            return sound.play(volumenGlobal * volumenExtra, pitch, 0f);
        }
        return -1L;
    }

    public static long reproducirAegisAbsorcionAleatoria(float volumenExtra) {
        int indice = MathUtils.random(SONIDOS_AEGIS_E_ABSORB.length - 1);
        float pitchAleatorio = MathUtils.random(0.95f, 1.08f);
        return reproducir(SONIDOS_AEGIS_E_ABSORB[indice], volumenExtra, pitchAleatorio);
    }

    public static long reproducirHitEnemigoAleatorio(float volumenExtra) {
        int indice = MathUtils.random(SONIDOS_HIT_ENEMIGO.length - 1);
        float pitchAleatorio = MathUtils.random(0.95f, 1.06f);
        return reproducir(SONIDOS_HIT_ENEMIGO[indice], volumenExtra, pitchAleatorio);
    }

    public static long reproducirFailHitEntornoAleatorio(float volumenExtra) {
        int indice = MathUtils.random(SONIDOS_FAIL_HIT_ENTORNO.length - 1);
        float pitchAleatorio = MathUtils.random(0.95f, 1.06f);
        return reproducir(SONIDOS_FAIL_HIT_ENTORNO[indice], volumenExtra, pitchAleatorio);
    }

    public static long reproducirExplosion(float volumenExtra) {
        float pitchAleatorio = MathUtils.random(0.94f, 1.06f);
        return reproducir(SONIDO_EXPLOSION, volumenExtra, pitchAleatorio);
    }

    public static long iniciarLoop(String nombre, float volumenExtra, float pitch) {
        Sound sound = sonidos.get(nombre);
        if (sound != null) {
            long id = sound.loop(volumenGlobal * volumenExtra, pitch, 0f);
            if (pausado) {
                sound.pause(id);
            }
            return id;
        }
        return -1L;
    }

    public static void actualizarInstancia(
        String nombre,
        long idInstancia,
        float volumenExtra,
        float pitch
    ) {
        if (idInstancia < 0L) {
            return;
        }
        Sound sound = sonidos.get(nombre);
        if (sound != null) {
            sound.setVolume(idInstancia, volumenGlobal * volumenExtra);
            sound.setPitch(idInstancia, pitch);
        }
    }

    public static void detenerInstancia(String nombre, long idInstancia) {
        if (idInstancia < 0L) {
            return;
        }
        Sound sound = sonidos.get(nombre);
        if (sound != null) {
            sound.stop(idInstancia);
        }
    }

    public static void pausarInstancia(String nombre, long idInstancia) {
        if (idInstancia < 0L) {
            return;
        }
        Sound sound = sonidos.get(nombre);
        if (sound != null) {
            sound.pause(idInstancia);
        }
    }

    public static void reanudarInstancia(String nombre, long idInstancia) {
        if (idInstancia < 0L) {
            return;
        }
        Sound sound = sonidos.get(nombre);
        if (sound != null) {
            sound.resume(idInstancia);
        }
    }

    public static void pausarTodos() {
        pausado = true;
        for (Sound sound : sonidos.values()) {
            if (sound != null) {
                sound.pause();
            }
        }
    }

    public static void reanudarTodos() {
        pausado = false;
        for (Sound sound : sonidos.values()) {
            if (sound != null) {
                sound.resume();
            }
        }
    }

    public static void detenerTodos() {
        pausado = false;
        for (Sound sound : sonidos.values()) {
            if (sound != null) {
                sound.stop();
            }
        }
    }

    public static boolean isPausado() {
        return pausado;
    }

    public static float getVolumenGlobal() {
        return volumenGlobal;
    }

    public static void setVolumenGlobal(float volumen) {
        volumenGlobal = Math.max(0f, Math.min(1f, volumen));
    }

    public static void dispose() {
        pausado = false;
        for (Sound sound : sonidos.values()) {
            if (sound != null) {
                sound.dispose();
            }
        }
        sonidos.clear();
    }
}