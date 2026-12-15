package com.pedrocarranza.batallanaval.clases.interfazbarcos;

import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;

/**
 * Contrato que debe cumplir cualquier barco del campo de batalla.
 * Permite a CampoBatalla trabajar con cualquier implementación
 * sin conocer la clase concreta (polimorfismo).
 */
public interface InterfazBarco {

    /**
     * Genera las coordenadas del barco dentro del tablero.
     * @param dimensionMaximaCampo tamaño del lado del tablero
     */
    void generarCoordenadas(int dimensionMaximaCampo);

    /**
     * @return coordenadas que ocupa el barco
     */
    Coordenada[] getCoordenadas();

    /**
     * Indica si una coordenada impactó una parte del barco.
     */
    boolean fueImpactadoEn(Coordenada disparo);

    /**
     * Registra un disparo sobre el barco.
     * @return true si el disparo impactó el barco
     */
    boolean verificarDisparo(Coordenada disparo);

    /**
     * @return partes del barco que aún no fueron impactadas
     */
    Integer getResistencia();

    /**
     * @return true si el barco fue completamente hundido
     */
    boolean verificarHundimiento();

    /**
     * @return nombre del tipo de barco (Portaaviones, Submarino, etc.)
     */
    String getTipo();
}
