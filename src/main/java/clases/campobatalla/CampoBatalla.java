package clases.campobatalla;

import clases.disparo.DisparoResultado;
import clases.interfazbarcos.InterfazBarco;
import clases.coordenada.Coordenada;

import java.util.ArrayList;
import java.util.HashSet; // Importar HashSet
import java.util.Set;     // Importar Set

public class CampoBatalla {
    private Coordenada ultimoDisparo; // Renombrado para mayor claridad

    // private Coordenada coordenadas; // Atributo no utilizado, eliminado.

    private ArrayList<InterfazBarco> barcosEnCampo;

    private Integer dimension = 10; // Dimensión por defecto del campo de batalla, inicializada.

    private Set<Coordenada> disparosRealizados; // Cambiado a Set<Coordenada>

    // Constantes para la representación del tablero
    private static final char AGUA = '~';
    private static final char BARCO = 'B';
    private static final char IMPACTO = 'X';
    private static final char AGUA_DISPARADA = 'O';


    /**
     * Constructores de la clase
     */
    public CampoBatalla() {
        barcosEnCampo = new ArrayList<InterfazBarco>();
        disparosRealizados = new HashSet<Coordenada>();
        // this.dimension ya está inicializada a 10
    }

    public CampoBatalla(Integer dimension){
        this.dimension = dimension; // Establecer la dimensión
        barcosEnCampo = new ArrayList<InterfazBarco>();
        disparosRealizados = new HashSet<Coordenada>();
    }

    /**
     * Metodo que devuelve los disparos realizados
     * @return Conjunto de disparos Realizados
     */
    public Set<Coordenada> getDisparosRealizados() {
        return disparosRealizados;
    }

    /**
     * Metodo para asignar el conjunto de disparos realizados (generalmente no necesario si se gestiona internamente)
     * @param disparosRealizados de tipo Set
     */
    public void setDisparosRealizados(Set<Coordenada> disparosRealizados) {
        this.disparosRealizados = disparosRealizados;
    }

    public Coordenada getUltimoDisparo() {
        return ultimoDisparo;
    }

    public void setUltimoDisparo(Coordenada ultimoDisparo) {
        this.ultimoDisparo = ultimoDisparo;
    }

    public ArrayList<InterfazBarco> getBarcosEnCampo() {
        return barcosEnCampo;
    }

    public void setBarcosEnCampo(ArrayList<InterfazBarco> barcosEnCampo) {
        this.barcosEnCampo = barcosEnCampo;
    }

    public Integer getDimension() {
        if (this.dimension == null) { // Asegurar que dimensión tenga un valor
            this.dimension = 10; // Valor por defecto si no se estableció
        }
        return dimension;
    }

    public void setDimension(Integer dimension) {
        this.dimension = dimension;
    }

    // Eliminado getCoordenadas y setCoordenadas (atributo 'coordenadas' fue eliminado)

    /**
     * Metodo para agregar barcos en campo.
     * El barco ya debe tener sus coordenadas generadas antes de ser agregado,
     * o se generan aquí.
     * Se reintenta la generación hasta que el barco no se superponga
     * con los barcos ya desplegados.
     * @param barco parametro de tipo InterfazBarco para agregar al campo
     */
    public void agregarBarco(InterfazBarco barco){
        do {
            barco.generarCoordenadas(this.getDimension());
        } while (seSuperpone(barco));
        this.barcosEnCampo.add(barco);
    }

    /**
     * Verifica si alguna coordenada del barco coincide con la de otro barco
     * ya desplegado en el campo.
     * @param barco barco a verificar
     * @return true si hay superposición, false en caso contrario
     */
    private boolean seSuperpone(InterfazBarco barco){
        for (Coordenada c : barco.getCoordenadas()) {
            if (c == null) {
                continue;
            }
            for (InterfazBarco otro : barcosEnCampo) {
                for (Coordenada oc : otro.getCoordenadas()) {
                    if (oc != null && oc.equals(c)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Procesa un disparo sobre el campo de batalla.
     * @param coordenadaDisparo coordenada objetivo
     * @return DisparoResultado con el tipo de resultado y el mensaje a mostrar
     */
    public DisparoResultado disparar(Coordenada coordenadaDisparo) {
        this.setUltimoDisparo(coordenadaDisparo); // Guardar el último disparo

        if (disparosRealizados.contains(coordenadaDisparo)) {
            return new DisparoResultado(DisparoResultado.Tipo.REPETIDO,
                    "Disparo repetido en " + coordenadaDisparo + ". Intenta de nuevo.", null);
        }

        disparosRealizados.add(coordenadaDisparo);

        for (InterfazBarco barco : barcosEnCampo) {
            if (barco.verificarDisparo(coordenadaDisparo)) {
                String tocado = "¡Tocado en " + coordenadaDisparo
                        + "! Resistencia restante: " + barco.getResistencia();
                if (barco.verificarHundimiento()) {
                    return new DisparoResultado(DisparoResultado.Tipo.HUNDIDO,
                            tocado + "\n¡" + barco.getTipo() + " hundido!", barco);
                }
                return new DisparoResultado(DisparoResultado.Tipo.TOCADO, tocado, barco);
            }
        }

        return new DisparoResultado(DisparoResultado.Tipo.AGUA,
                "Agua. Ningún barco impactado en " + coordenadaDisparo, null);
    }

    public void mostrarBarcos(){ // Renombrado barcosEnCampo
        for (InterfazBarco barco : barcosEnCampo){ // Uso de for-each y tipo Barco
            System.out.println(barco.toString()); // Llamada explícita a toString() por claridad
        }
    }

    /**
     * Verifica si todos los barcos en el campo de batalla han sido hundidos.
     * @return true si todos los barcos están hundidos, false en caso contrario.
     */
    public boolean todosHundidos() {
        if (barcosEnCampo.isEmpty()) {
            return false; // No hay barcos, así que no pueden estar todos hundidos.
        }
        for (InterfazBarco barco : barcosEnCampo) {
            if (!barco.verificarHundimiento()) {
                return false; // Si al menos un barco no está hundido, entonces no todos están hundidos.
            }
        }
        return true; // Todos los barcos están hundidos.
    }

    /**
     * Metodo que devuelve el numero de disparos que impactaron un barco
     * @return cantidad de aciertos recibidos en este campo
     */
    public int getAciertos() {
        int aciertos = 0;
        for (Coordenada disparo : disparosRealizados) {
            if (esImpacto(disparo)) {
                aciertos++;
            }
        }
        return aciertos;
    }

    /**
     * Metodo que devuelve el numero de barcos hundidos
     * @return el numero de barcos hundidos
     */
    public int getBarcosHundidos() {
        int barcosHundidos = 0;
        for (InterfazBarco barco : barcosEnCampo) {
            if (barco.verificarHundimiento()) {
                barcosHundidos++;
            }
        }
        return barcosHundidos;
    }

    public String dibujarTablero(boolean mostrarBarcos) {
        char[][] tablero = inicializarTablero();
        
        if (mostrarBarcos) {
            colocarBarcos(tablero);
        }
        
        marcarDisparos(tablero);
        
        return convertirTableroAString(tablero);
    }

    private char[][] inicializarTablero() {
        char[][] tablero = new char[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                tablero[i][j] = AGUA;
            }
        }
        return tablero;
    }

    private void colocarBarcos(char[][] tablero) {
        for (InterfazBarco barco : barcosEnCampo) {
            for (Coordenada c : barco.getCoordenadas()) {
                if (c != null) {
                    tablero[c.getPosY()][c.getPosX()] = BARCO;
                }
            }
        }
    }

    private void marcarDisparos(char[][] tablero) {
        for (Coordenada disparo : disparosRealizados) {
            if (esImpacto(disparo)) {
                tablero[disparo.getPosY()][disparo.getPosX()] = IMPACTO;
            } else {
                tablero[disparo.getPosY()][disparo.getPosX()] = AGUA_DISPARADA;
            }
        }
    }

    /**
     * Indica si una coordenada impactó alguna parte de un barco.
     * @param disparo coordenada a verificar
     * @return true si el disparo impactó un barco
     */
    public boolean esImpacto(Coordenada disparo) {
        for (InterfazBarco barco : barcosEnCampo) {
            if (barco.fueImpactadoEn(disparo)) {
                return true;
            }
        }
        return false;
    }

    private String convertirTableroAString(char[][] tablero) {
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
