package com.pedrocarranza.batallanaval.clases.disparo;

import com.pedrocarranza.batallanaval.clases.interfazbarcos.InterfazBarco;

/**
 * Resultado de un disparo sobre el campo de batalla.
 * Devuelto por CampoBatalla.disparar() para que cada vista
 * (consola, GUI) decida cómo presentar el mensaje.
 */
public class DisparoResultado {

    public enum Tipo {
        AGUA,      // el disparo no impactó ningún barco
        TOCADO,    // impactó una parte de un barco que sigue a flote
        HUNDIDO,   // el disparo hundió un barco
        REPETIDO   // la coordenada ya había sido disparada
    }

    private final Tipo tipo;
    private final String mensaje;
    private final InterfazBarco barco; // null cuando no hay impacto

    public DisparoResultado(Tipo tipo, String mensaje, InterfazBarco barco) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.barco = barco;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public InterfazBarco getBarco() {
        return barco;
    }
}
