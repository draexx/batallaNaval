package com.pedrocarranza.batallanaval.clases.pc;

import com.pedrocarranza.batallanaval.clases.barco.Lancha;
import com.pedrocarranza.batallanaval.clases.barco.Patrulla;
import com.pedrocarranza.batallanaval.clases.barco.Portaaviones;
import com.pedrocarranza.batallanaval.clases.barco.Submarino;
import com.pedrocarranza.batallanaval.clases.campobatalla.CampoBatalla;
import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JugadorPCTest {

    private static final int DIMENSION = 10;

    private CampoBatalla campoConFlota() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        campo.agregarBarco(new Portaaviones(true));
        campo.agregarBarco(new Submarino(false));
        campo.agregarBarco(new Patrulla(true));
        campo.agregarBarco(new Lancha(false));
        return campo;
    }

    @Test
    void elegirDisparoDevuelveCoordenadaDentroDelTablero() {
        JugadorPC pc = new JugadorPC();
        CampoBatalla campo = campoConFlota();

        for (int i = 0; i < 50; i++) {
            Coordenada c = pc.elegirDisparo(campo);
            assertTrue(c.getPosX() >= 0 && c.getPosX() < DIMENSION);
            assertTrue(c.getPosY() >= 0 && c.getPosY() < DIMENSION);
            campo.disparar(c);
        }
    }

    @Test
    void elegirDisparoNuncaRepiteCoordenadas() {
        JugadorPC pc = new JugadorPC();
        CampoBatalla campo = campoConFlota();
        Set<Coordenada> elegidas = new HashSet<>();

        // Disparar a todas las celdas del tablero
        for (int i = 0; i < DIMENSION * DIMENSION; i++) {
            Coordenada c = pc.elegirDisparo(campo);
            assertTrue(elegidas.add(c), "El PC repitió la coordenada " + c);
            campo.disparar(c);
        }
    }

    @Test
    void elPCDerribaTodaLaFlotaEnMenosDe100Disparos() {
        JugadorPC pc = new JugadorPC();
        CampoBatalla campo = campoConFlota();

        int disparos = 0;
        while (!campo.todosHundidos() && disparos < DIMENSION * DIMENSION) {
            campo.disparar(pc.elegirDisparo(campo));
            disparos++;
        }

        assertTrue(campo.todosHundidos(), "El PC no logró hundir la flota");
        assertEquals(4, campo.getBarcosHundidos());
    }
}
