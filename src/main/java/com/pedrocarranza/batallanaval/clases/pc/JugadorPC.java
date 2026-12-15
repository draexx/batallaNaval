package com.pedrocarranza.batallanaval.clases.pc;

import com.pedrocarranza.batallanaval.clases.campobatalla.CampoBatalla;
import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;
import com.pedrocarranza.batallanaval.clases.interfazbarcos.InterfazBarco;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Inteligencia artificial del jugador controlado por la computadora.
 * Usa estrategia "hunt/target": dispara al azar hasta encontrar un barco
 * y luego prioriza las celdas adyacentes a los impactos sin resolver.
 */
public class JugadorPC {

    private final Random random = new Random();

    /**
     * Elige la próxima coordenada a disparar sobre el campo rival.
     * Nunca repite una coordenada ya disparada.
     * @param objetivo campo de batalla enemigo
     * @return coordenada elegida dentro de los límites del tablero
     */
    public Coordenada elegirDisparo(CampoBatalla objetivo) {
        Set<Coordenada> disparados = objetivo.getDisparosRealizados();
        int dimension = objetivo.getDimension();

        // Modo "target": celdas vecinas de impactos de barcos aún no hundidos
        List<Coordenada> bases = new ArrayList<>();
        for (InterfazBarco barco : objetivo.getBarcosEnCampo()) {
            if (barco.verificarHundimiento()) {
                continue;
            }
            for (Coordenada c : barco.getCoordenadas()) {
                if (c != null && barco.fueImpactadoEn(c)) {
                    bases.add(c);
                }
            }
        }
        Collections.shuffle(bases, random);
        for (Coordenada base : bases) {
            List<Coordenada> vecinos = vecinosDe(base, dimension);
            Collections.shuffle(vecinos, random);
            for (Coordenada v : vecinos) {
                if (!disparados.contains(v)) {
                    return v;
                }
            }
        }

        // Modo "hunt": cualquier celda no disparada al azar
        List<Coordenada> libres = new ArrayList<>();
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                Coordenada c = new Coordenada(x, y);
                if (!disparados.contains(c)) {
                    libres.add(c);
                }
            }
        }
        return libres.get(random.nextInt(libres.size()));
    }

    private List<Coordenada> vecinosDe(Coordenada c, int dimension) {
        List<Coordenada> vecinos = new ArrayList<>();
        agregarSiValida(vecinos, c.getPosX() - 1, c.getPosY(), dimension);
        agregarSiValida(vecinos, c.getPosX() + 1, c.getPosY(), dimension);
        agregarSiValida(vecinos, c.getPosX(), c.getPosY() - 1, dimension);
        agregarSiValida(vecinos, c.getPosX(), c.getPosY() + 1, dimension);
        return vecinos;
    }

    private void agregarSiValida(List<Coordenada> lista, int x, int y, int dimension) {
        if (x >= 0 && x < dimension && y >= 0 && y < dimension) {
            lista.add(new Coordenada(x, y));
        }
    }
}
