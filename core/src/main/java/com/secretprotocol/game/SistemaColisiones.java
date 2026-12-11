package com.secretprotocol.game;
import com.secretprotocol.naves.Nave;


import com.badlogic.gdx.utils.Array;

/**
 * Coordina los distintos sistemas de colisiones del juego.
 */
public class SistemaColisiones {

    private final ColisionesProyectiles colisionesProyectiles;
    private final ColisionesMelee colisionesMelee;
    private final ColisionesContacto colisionesContacto;

    public SistemaColisiones() {
        colisionesProyectiles = new ColisionesProyectiles();
        colisionesMelee = new ColisionesMelee();
        colisionesContacto = new ColisionesContacto();
    }

    public void actualizar(
            GestorProyectiles gestorProyectiles,
            Array<Enemigo> enemigos,
            Nave jugador,
            Escenario escenario) {

        Array<Proyectil> proyectiles =
            gestorProyectiles.getProyectiles();

        colisionesProyectiles.actualizar(
            proyectiles,
            enemigos,
            jugador
        );

        colisionesMelee.actualizar(
            proyectiles,
            enemigos,
            jugador
        );

        colisionesContacto.actualizar(
            enemigos,
            jugador,
            escenario
        );
    }
}





