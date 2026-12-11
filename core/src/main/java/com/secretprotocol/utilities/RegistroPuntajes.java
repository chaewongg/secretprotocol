package com.secretprotocol.utilities;

public class RegistroPuntajes implements Comparable<RegistroPuntajes> {

    public String nickname;
    public int puntaje;
    public String nave;
    public String mapa;
    public int enemigosEliminados;
    public boolean nucleoDestruido;

    public RegistroPuntajes() {
    }

    public RegistroPuntajes(
        String nickname,
        int puntaje,
        String nave,
        String mapa,
        int enemigosEliminados,
        boolean nucleoDestruido
    ) {
        this.nickname = nickname;
        this.puntaje = puntaje;
        this.nave = nave;
        this.mapa = mapa;
        this.enemigosEliminados = enemigosEliminados;
        this.nucleoDestruido = nucleoDestruido;
    }

    @Override
    public int compareTo(RegistroPuntajes otro) {
        return Integer.compare(otro.puntaje, this.puntaje);
    }
}