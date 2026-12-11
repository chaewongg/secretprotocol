package com.secretprotocol.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;

public class GestorLeaderboard {

    private static final String ARCHIVO_LEADERBOARD = "leaderboard.json";
    private static final int MAX_REGISTROS = 10;

    private static final Json json = new Json();

    @SuppressWarnings("unchecked")
    public static Array<RegistroPuntajes> cargarRegistros() {
        FileHandle archivo = Gdx.files.local(ARCHIVO_LEADERBOARD);
        if (!archivo.exists()) {
            return new Array<>();
        }

        try {
            Array<RegistroPuntajes> lista = json.fromJson(
                Array.class,
                RegistroPuntajes.class,
                archivo
            );
            if (lista == null) {
                return new Array<>();
            }
            lista.sort();
            return lista;
        } catch (Exception e) {
            Gdx.app.error("GestorLeaderboard", "Error al leer leaderboard.json", e);
            return new Array<>();
        }
    }

    public static void registrarPuntaje(RegistroPuntajes nuevo) {
        if (nuevo == null) {
            return;
        }

        Array<RegistroPuntajes> registros = cargarRegistros();
        registros.add(nuevo);
        registros.sort();

        while (registros.size > MAX_REGISTROS) {
            registros.pop();
        }

        FileHandle archivo = Gdx.files.local(ARCHIVO_LEADERBOARD);
        archivo.writeString(json.prettyPrint(registros), false, "UTF-8");
    }
}