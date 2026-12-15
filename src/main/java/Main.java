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
        int corX;
        int corY;
        do {
            System.out.print("Ingrese coordenada X para el disparo: ");
            corX = t.nextInt();
            System.out.print("Ingrese coordenada Y para el disparo: ");
            corY = t.nextInt();

            if (corX < 0 || corX >= dimension || corY < 0 || corY >= dimension) {
                System.out.println("Coordenadas fuera de los límites del tablero. Inténtelo de nuevo.");
            }
        } while (corX < 0 || corX >= dimension || corY < 0 || corY >= dimension);
        return new Coordenada(corX, corY);
    }

    private static void desplegarFlota(CampoBatalla campo) {
        campo.agregarBarco(new Portaaviones(true));
        campo.agregarBarco(new Submarino(false));
        campo.agregarBarco(new Patrulla(true));
        campo.agregarBarco(new Lancha(false));
    }
}
