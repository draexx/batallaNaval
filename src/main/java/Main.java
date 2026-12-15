import clases.barco.Lancha;
import clases.barco.Patrulla;
import clases.barco.Portaaviones;
import clases.barco.Submarino;
import clases.campobatalla.CampoBatalla;
import clases.coordenada.Coordenada;
import clases.pc.JugadorPC;

import java.util.Scanner;

/**
 * Clase principal para ejecutar el juego de Batalla Naval.
 * Modos: 1) Humano vs PC, 2) Humano vs Humano.
 */
public class Main {

    private static final int DIMENSION = 10;

    public static void main(String[] args) {
        Scanner t = new Scanner(System.in);

        int modo = pedirModo(t);
        boolean dosHumanos = modo == 2;

        CampoBatalla campoJugador1 = new CampoBatalla(DIMENSION);
        CampoBatalla campoJugador2 = new CampoBatalla(DIMENSION);
        desplegarFlota(campoJugador1);
        desplegarFlota(campoJugador2);
        JugadorPC pc = new JugadorPC();

        System.out.println("\nBarcos desplegados. ¡Comienza la batalla!");

        int turno = 0; // 0 = Jugador 1 (siempre humano), 1 = Jugador 2 (humano o PC)
        while (true) {
            boolean esPC = !dosHumanos && turno == 1;
            CampoBatalla propio = turno == 0 ? campoJugador1 : campoJugador2;
            CampoBatalla rival = turno == 0 ? campoJugador2 : campoJugador1;
            String nombreJugador = esPC ? "PC" : (turno == 0 ? "Jugador 1" : "Jugador 2");

            System.out.println("\n--- Turno de " + nombreJugador + " ---");
            System.out.println("Barcos enemigos hundidos: " + rival.getBarcosHundidos()
                    + " de " + rival.getBarcosEnCampo().size());
            System.out.println(propio.dibujarTablero(true));

            Coordenada disparo;
            if (esPC) {
                disparo = pc.elegirDisparo(rival);
                System.out.println("El PC dispara a: " + disparo);
            } else {
                disparo = pedirCoordenada(t, rival.getDimension());
            }

            rival.disparar(disparo);

            if (rival.todosHundidos()) {
                System.out.println("\n¡" + nombreJugador + " gana! Todos los barcos enemigos han sido hundidos.");
                break;
            }
            turno = (turno + 1) % 2;
        }

        t.close();
    }

    private static int pedirModo(Scanner t) {
        int modo;
        do {
            System.out.println("Seleccione el modo de juego:");
            System.out.println("1) Humano vs PC");
            System.out.println("2) Humano vs Humano");
            System.out.print("Opción: ");
            modo = t.nextInt();
        } while (modo != 1 && modo != 2);
        return modo;
    }

    private static Coordenada pedirCoordenada(Scanner t, int dimension) {
        while (true) {
            System.out.print("Ingrese coordenada (ej: B7): ");
            String entrada = t.next().trim().toUpperCase();

            // Letra de columna (A en adelante) + número de fila (1 en adelante)
            if (entrada.matches("[A-Z][0-9]{1,2}")) {
                int x = entrada.charAt(0) - 'A';
                int y;
                try {
                    y = Integer.parseInt(entrada.substring(1)) - 1;
                } catch (NumberFormatException e) {
                    y = -1;
                }
                if (x >= 0 && x < dimension && y >= 0 && y < dimension) {
                    return new Coordenada(x, y);
                }
            }
            System.out.println("Coordenada inválida. Use letra de columna (A-" + (char) ('A' + dimension - 1)
                    + ") y número de fila (1-" + dimension + "), ej: B7.");
        }
    }

    private static void desplegarFlota(CampoBatalla campo) {
        campo.agregarBarco(new Portaaviones(true));
        campo.agregarBarco(new Submarino(false));
        campo.agregarBarco(new Patrulla(true));
        campo.agregarBarco(new Lancha(false));
    }
}
