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
 * Al finalizar cada partida se muestran estadísticas y un menú
 * para revancha, cambio de modo o salida.
 */
public class Main {

    private static final int DIMENSION = 10;

    public static void main(String[] args) {
        Scanner t = new Scanner(System.in);
        int modo = pedirModo(t);

        while (true) {
            jugarPartida(t, modo);

            int opcion = menuPostPartida(t);
            if (opcion == 0) {
                break;
            } else if (opcion == 2) {
                modo = pedirModo(t);
            }
            // opcion == 1: revancha con el mismo modo
        }

        System.out.println("\nGracias por jugar. ¡Hasta la próxima!");
        t.close();
    }

    private static void jugarPartida(Scanner t, int modo) {
        boolean dosHumanos = modo == 2;

        CampoBatalla campoJugador1 = new CampoBatalla(DIMENSION);
        CampoBatalla campoJugador2 = new CampoBatalla(DIMENSION);
        desplegarFlota(campoJugador1);
        desplegarFlota(campoJugador2);
        JugadorPC pc = new JugadorPC();

        String nombreJugador1 = "Jugador 1";
        String nombreJugador2 = dosHumanos ? "Jugador 2" : "PC";
        String ganador = null;

        int turno = 0; // 0 = Jugador 1 (siempre humano), 1 = Jugador 2 (humano o PC)
        while (ganador == null) {
            boolean esPC = !dosHumanos && turno == 1;
            CampoBatalla propio = turno == 0 ? campoJugador1 : campoJugador2;
            CampoBatalla rival = turno == 0 ? campoJugador2 : campoJugador1;
            String nombreJugador = esPC ? nombreJugador2 : (turno == 0 ? nombreJugador1 : nombreJugador2);

            limpiarPantalla();
            System.out.println("--- Turno de " + nombreJugador + " ---");
            System.out.println("Barcos enemigos hundidos: " + rival.getBarcosHundidos()
                    + " de " + rival.getBarcosEnCampo().size());
            System.out.println(propio.dibujarTablero(true));

            Coordenada disparo;
            if (esPC) {
                disparo = pc.elegirDisparo(rival);
                System.out.println("El PC dispara a: " + disparo);
            } else {
                disparo = pedirCoordenada(t, rival.getDimension());
                System.out.println("Disparando a: " + disparo);
            }

            System.out.println(rival.disparar(disparo).getMensaje());

            if (rival.todosHundidos()) {
                ganador = nombreJugador;
            }

            if (dosHumanos && ganador == null) {
                System.out.print("\nPresione Enter para pasar el turno...");
                t.nextLine(); // espera el Enter del usuario
            }
            turno = (turno + 1) % 2;
        }

        mostrarResultados(campoJugador1, campoJugador2, nombreJugador1, nombreJugador2, ganador);
    }

    private static void mostrarResultados(CampoBatalla campo1, CampoBatalla campo2,
                                          String nombre1, String nombre2, String ganador) {
        limpiarPantalla();
        System.out.println("========================================");
        System.out.println("           ¡PARTIDA FINALIZADA!");
        System.out.println("========================================");
        System.out.println("Ganador: " + ganador);
        System.out.println();
        imprimirEstadisticas(nombre1, campo2); // disparos del jugador 1 = recibidos por campo2
        imprimirEstadisticas(nombre2, campo1);
    }

    private static void imprimirEstadisticas(String nombre, CampoBatalla campoDisparado) {
        int disparos = campoDisparado.getDisparosRealizados().size();
        int aciertos = campoDisparado.getAciertos();
        double precision = disparos == 0 ? 0 : (100.0 * aciertos / disparos);
        System.out.printf("%s: %d disparos, %d aciertos (%.0f%% de precisión)%n",
                nombre, disparos, aciertos, precision);
    }

    private static int menuPostPartida(Scanner t) {
        int opcion;
        do {
            System.out.println("\n--- Menú ---");
            System.out.println("1) Revancha (mismo modo)");
            System.out.println("2) Cambiar modo de juego");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            opcion = leerEntero(t);
        } while (opcion < 0 || opcion > 2);
        return opcion;
    }

    private static int leerEntero(Scanner t) {
        while (true) {
            String entrada = t.next().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.print("Ingrese un número válido: ");
            }
        }
    }

    private static void limpiarPantalla() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static int pedirModo(Scanner t) {
        int modo;
        do {
            limpiarPantalla();
            System.out.println("Seleccione el modo de juego:");
            System.out.println("1) Humano vs PC");
            System.out.println("2) Humano vs Humano");
            System.out.print("Opción: ");
            modo = leerEntero(t);
        } while (modo != 1 && modo != 2);
        return modo;
    }

    private static Coordenada pedirCoordenada(Scanner t, int dimension) {
        while (true) {
            System.out.print("Ingrese coordenada (ej: B7): ");
            String entrada = t.next().trim().toUpperCase();
            t.nextLine(); // consume el resto de la línea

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
