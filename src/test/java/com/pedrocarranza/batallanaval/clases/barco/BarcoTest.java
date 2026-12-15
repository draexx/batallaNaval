package com.pedrocarranza.batallanaval.clases.barco;

import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BarcoTest {

    private static final int DIMENSION = 10;

    @Test
    void lanchaTieneTamanioYResistenciaUnos() {
        Lancha lancha = new Lancha(true);
        assertEquals(1, lancha.getTamanio());
        assertEquals(1, lancha.getResistencia());
        assertEquals("Lancha", lancha.getTipo());
    }

    @Test
    void generarCoordenadasProduceCoordenadasDentroDelTablero() {
        for (int i = 0; i < 50; i++) {
            Portaaviones portaaviones = new Portaaviones(true);
            portaaviones.generarCoordenadas(DIMENSION);

            Coordenada[] coords = portaaviones.getCoordenadas();
            assertEquals(4, coords.length);
            for (Coordenada c : coords) {
                assertNotNull(c);
                assertTrue(c.getPosX() >= 0 && c.getPosX() < DIMENSION);
                assertTrue(c.getPosY() >= 0 && c.getPosY() < DIMENSION);
            }
        }
    }

    @Test
    void barcoHorizontalMantieneLaMismaFila() {
        for (int i = 0; i < 20; i++) {
            Submarino submarino = new Submarino(true); // horizontal
            submarino.generarCoordenadas(DIMENSION);

            int y = submarino.getCoordenadas()[0].getPosY();
            for (Coordenada c : submarino.getCoordenadas()) {
                assertEquals(y, c.getPosY());
            }
        }
    }

    @Test
    void verificarDisparoImpactaSoloEnCoordenadasDelBarco() {
        Lancha lancha = new Lancha(true);
        lancha.generarCoordenadas(DIMENSION);

        Coordenada enBarco = lancha.getCoordenadas()[0];
        Coordenada fueraDelBarco;
        do {
            fueraDelBarco = new Coordenada((enBarco.getPosX() + 1) % DIMENSION, enBarco.getPosY());
        } while (lancha.fueImpactadoEn(fueraDelBarco) || fueraDelBarco.equals(enBarco));

        assertTrue(lancha.verificarDisparo(enBarco));
        assertFalse(lancha.verificarDisparo(fueraDelBarco));
    }

    @Test
    void resistenciaDisminuyeConCadaImpacto() {
        Patrulla patrulla = new Patrulla(true);
        patrulla.generarCoordenadas(DIMENSION);

        assertEquals(2, patrulla.getResistencia());
        patrulla.verificarDisparo(patrulla.getCoordenadas()[0]);
        assertEquals(1, patrulla.getResistencia());
        patrulla.verificarDisparo(patrulla.getCoordenadas()[1]);
        assertEquals(0, patrulla.getResistencia());
        assertTrue(patrulla.verificarHundimiento());
    }

    @Test
    void lanchaSeHundeConUnSoloImpacto() {
        Lancha lancha = new Lancha(false);
        lancha.generarCoordenadas(DIMENSION);

        assertFalse(lancha.verificarHundimiento());
        lancha.verificarDisparo(lancha.getCoordenadas()[0]);
        assertTrue(lancha.verificarHundimiento());
    }
}
