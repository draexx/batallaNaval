package com.pedrocarranza.batallanaval.clases.campobatalla;

import com.pedrocarranza.batallanaval.clases.barco.Lancha;
import com.pedrocarranza.batallanaval.clases.barco.Patrulla;
import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;
import com.pedrocarranza.batallanaval.clases.disparo.DisparoResultado;
import com.pedrocarranza.batallanaval.clases.interfazbarcos.InterfazBarco;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CampoBatallaTest {

    private static final int DIMENSION = 10;

    @Test
    void agregarBarcoLoRegistraEnElCampo() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        campo.agregarBarco(new Patrulla(true));

        assertEquals(1, campo.getBarcosEnCampo().size());
    }

    @Test
    void losBarcosNoSeSuperponen() {
        for (int intento = 0; intento < 20; intento++) {
            CampoBatalla campo = new CampoBatalla(DIMENSION);
            campo.agregarBarco(new com.pedrocarranza.batallanaval.clases.barco.Portaaviones(true));
            campo.agregarBarco(new com.pedrocarranza.batallanaval.clases.barco.Submarino(false));
            campo.agregarBarco(new Patrulla(true));
            campo.agregarBarco(new Lancha(false));

            Set<Coordenada> ocupadas = new HashSet<>();
            for (InterfazBarco barco : campo.getBarcosEnCampo()) {
                for (Coordenada c : barco.getCoordenadas()) {
                    assertTrue(ocupadas.add(c),
                            "Coordenada duplicada entre barcos: " + c);
                }
            }
        }
    }

    @Test
    void disparoRepetidoNoSeCuentaDosVeces() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        Coordenada agua = new Coordenada(0, 0);

        campo.disparar(agua);
        campo.disparar(agua);

        assertEquals(1, campo.getDisparosRealizados().size());
        assertEquals(agua, campo.getUltimoDisparo());
    }

    @Test
    void todosHundidosEsFalseSinBarcos() {
        assertFalse(new CampoBatalla(DIMENSION).todosHundidos());
    }

    @Test
    void todosHundidosEsTrueCuandoTodosLosBarcosCayeron() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        campo.agregarBarco(new Lancha(true));
        campo.agregarBarco(new Lancha(false));

        assertFalse(campo.todosHundidos());

        for (InterfazBarco barco : campo.getBarcosEnCampo()) {
            campo.disparar(barco.getCoordenadas()[0]);
        }

        assertTrue(campo.todosHundidos());
        assertEquals(2, campo.getBarcosHundidos());
    }

    @Test
    void dispararDevuelveElTipoDeResultadoCorrecto() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        campo.agregarBarco(new Lancha(true)); // 1 celda

        Coordenada enBarco = campo.getBarcosEnCampo().get(0).getCoordenadas()[0];

        // Agua: buscar celda fuera del barco
        Coordenada agua = null;
        for (int x = 0; x < DIMENSION && agua == null; x++) {
            for (int y = 0; y < DIMENSION; y++) {
                Coordenada c = new Coordenada(x, y);
                if (!c.equals(enBarco)) {
                    agua = c;
                    break;
                }
            }
        }

        assertEquals(DisparoResultado.Tipo.AGUA, campo.disparar(agua).getTipo());
        assertEquals(DisparoResultado.Tipo.HUNDIDO, campo.disparar(enBarco).getTipo());
        assertEquals(DisparoResultado.Tipo.REPETIDO, campo.disparar(agua).getTipo());
    }

    @Test
    void getAciertosCuentaSoloImpactos() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        campo.agregarBarco(new Patrulla(true)); // 2 celdas de barco

        Set<Coordenada> delBarco = new HashSet<>();
        for (Coordenada c : campo.getBarcosEnCampo().get(0).getCoordenadas()) {
            delBarco.add(c);
        }

        // Un impacto seguro
        campo.disparar(delBarco.iterator().next());

        // Dos disparos al agua (coordenadas fuera del barco)
        int agua = 0;
        for (int x = 0; x < DIMENSION && agua < 2; x++) {
            for (int y = 0; y < DIMENSION && agua < 2; y++) {
                Coordenada c = new Coordenada(x, y);
                if (!delBarco.contains(c)) {
                    campo.disparar(c);
                    agua++;
                }
            }
        }

        assertEquals(3, campo.getDisparosRealizados().size());
        assertEquals(1, campo.getAciertos());
    }

    @Test
    void dispararEnAguaNoHundeNada() {
        CampoBatalla campo = new CampoBatalla(DIMENSION);
        campo.agregarBarco(new Patrulla(true));

        // Buscar una coordenada sin barco
        Set<Coordenada> delBarco = new HashSet<>();
        for (Coordenada c : campo.getBarcosEnCampo().get(0).getCoordenadas()) {
            delBarco.add(c);
        }
        Coordenada agua = null;
        for (int x = 0; x < DIMENSION && agua == null; x++) {
            for (int y = 0; y < DIMENSION; y++) {
                Coordenada c = new Coordenada(x, y);
                if (!delBarco.contains(c)) {
                    agua = c;
                    break;
                }
            }
        }

        campo.disparar(agua);
        assertEquals(0, campo.getBarcosHundidos());
        assertFalse(campo.todosHundidos());
    }
}
