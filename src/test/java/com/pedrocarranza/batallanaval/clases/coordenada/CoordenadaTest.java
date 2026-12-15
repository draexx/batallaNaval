package com.pedrocarranza.batallanaval.clases.coordenada;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordenadaTest {

    @Test
    void coordenadasIgualesSonEquals() {
        Coordenada a = new Coordenada(3, 4);
        Coordenada b = new Coordenada(3, 4);
        assertEquals(a, b);
    }

    @Test
    void coordenadasDistintasNoSonEquals() {
        assertNotEquals(new Coordenada(1, 2), new Coordenada(2, 1));
        assertNotEquals(new Coordenada(1, 2), new Coordenada(1, 3));
    }

    @Test
    void equalsConObjetoDeOtroTipoDevuelveFalse() {
        assertFalse(new Coordenada(1, 2).equals("no soy coordenada"));
        assertFalse(new Coordenada(1, 2).equals(null));
    }

    @Test
    void hashCodeEsConsistenteConEquals() {
        assertEquals(new Coordenada(5, 6).hashCode(), new Coordenada(5, 6).hashCode());
    }

    @Test
    void gettersYSettersFuncionan() {
        Coordenada c = new Coordenada(1, 2);
        assertEquals(1, c.getPosX());
        assertEquals(2, c.getPosY());

        c.setPosX(9);
        c.setPosY(8);
        assertEquals(9, c.getPosX());
        assertEquals(8, c.getPosY());
    }
}
