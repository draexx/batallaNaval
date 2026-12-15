package com.pedrocarranza.batallanaval.clases.flota;

import com.pedrocarranza.batallanaval.clases.barco.Lancha;
import com.pedrocarranza.batallanaval.clases.barco.Patrulla;
import com.pedrocarranza.batallanaval.clases.barco.Portaaviones;
import com.pedrocarranza.batallanaval.clases.barco.Submarino;
import com.pedrocarranza.batallanaval.clases.campobatalla.CampoBatalla;

/**
 * Composición de la flota estándar del juego.
 * Regla de dominio compartida por todas las vistas (consola, GUI)
 * y futuros dominios (aéreo, terrestre).
 */
public class Flota {

    /**
     * Despliega la flota estándar en el campo indicado.
     * @param campo campo de batalla donde ubicar los barcos
     */
    public static void desplegarEstandar(CampoBatalla campo) {
        campo.agregarBarco(new Portaaviones(true));
        campo.agregarBarco(new Submarino(false));
        campo.agregarBarco(new Patrulla(true));
        campo.agregarBarco(new Lancha(false));
    }
}
