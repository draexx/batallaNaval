package com.pedrocarranza.batallanaval.clases.tablero;

import com.pedrocarranza.batallanaval.clases.campobatalla.CampoBatalla;
import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;
import com.pedrocarranza.batallanaval.clases.interfazbarcos.InterfazBarco;

/**
 * Renderiza un CampoBatalla como tablero ASCII con ejes de coordenadas.
 * Separado de la lógica del campo para mantener cada clase con una sola responsabilidad.
 */
public class TableroRenderer {

    private static final char AGUA = '~';
    private static final char BARCO = 'B';
    private static final char IMPACTO = 'X';
    private static final char AGUA_DISPARADA = 'O';

    private final CampoBatalla campo;

    public TableroRenderer(CampoBatalla campo) {
        this.campo = campo;
    }

    /**
     * @param mostrarBarcos true para revelar los barcos, false para ocultarlos
     * @return representación de texto del tablero con ejes
     */
    public String dibujar(boolean mostrarBarcos) {
        char[][] tablero = inicializarTablero();
        if (mostrarBarcos) {
            colocarBarcos(tablero);
        }
        marcarDisparos(tablero);
        return convertirTableroAString(tablero);
    }

    private char[][] inicializarTablero() {
        int dimension = campo.getDimension();
        char[][] tablero = new char[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                tablero[i][j] = AGUA;
            }
        }
        return tablero;
    }

    private void colocarBarcos(char[][] tablero) {
        for (InterfazBarco barco : campo.getBarcosEnCampo()) {
            for (Coordenada c : barco.getCoordenadas()) {
                if (c != null) {
                    tablero[c.getPosY()][c.getPosX()] = BARCO;
                }
            }
        }
    }

    private void marcarDisparos(char[][] tablero) {
        for (Coordenada disparo : campo.getDisparosRealizados()) {
            if (campo.esImpacto(disparo)) {
                tablero[disparo.getPosY()][disparo.getPosX()] = IMPACTO;
            } else {
                tablero[disparo.getPosY()][disparo.getPosX()] = AGUA_DISPARADA;
            }
        }
    }

    private String convertirTableroAString(char[][] tablero) {
        int dimension = campo.getDimension();
        StringBuilder sb = new StringBuilder();
        sb.append("    ");
        for (int j = 0; j < dimension; j++) {
            sb.append((char) ('A' + j)).append(' ');
        }
        sb.append("\n");
        for (int i = 0; i < dimension; i++) {
            sb.append(String.format("%3d ", i + 1));
            for (int j = 0; j < dimension; j++) {
                sb.append(tablero[i][j]).append(' ');
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
