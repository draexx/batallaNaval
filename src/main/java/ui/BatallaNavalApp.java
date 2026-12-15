package ui;

import clases.barco.Lancha;
import clases.barco.Patrulla;
import clases.barco.Portaaviones;
import clases.barco.Submarino;
import clases.campobatalla.CampoBatalla;
import clases.coordenada.Coordenada;
import clases.disparo.DisparoResultado;
import clases.interfazbarcos.InterfazBarco;
import clases.pc.JugadorPC;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Interfaz gráfica JavaFX del juego de Batalla Naval (Humano vs PC).
 * El modelo de juego (CampoBatalla, InterfazBarco, JugadorPC) no cambia:
 * la vista solo traduce clicks en Coordenadas y pinta los resultados.
 */
public class BatallaNavalApp extends Application {

    private static final int DIMENSION = 10;
    private static final int CELDA = 36;

    private static final Color AGUA = Color.rgb(70, 130, 180);       // azul mar
    private static final Color AGUA_DISPARADA = Color.rgb(220, 235, 245);
    private static final Color BARCO_PROPIO = Color.rgb(60, 140, 80); // verde
    private static final Color IMPACTO = Color.rgb(200, 60, 50);      // rojo
    private static final Color OCULTO = Color.rgb(40, 40, 55);        // agua enemiga sin descubrir

    private CampoBatalla campoPropio;
    private CampoBatalla campoRival;
    private JugadorPC pc;

    private Button[][] botonesPropio;
    private Button[][] botonesRival;
    private Label estadoLabel;
    private TextArea logArea;

    private boolean turnoPC = false;
    private boolean juegoTerminado = false;

    @Override
    public void start(Stage stage) {
        campoPropio = new CampoBatalla(DIMENSION);
        campoRival = new CampoBatalla(DIMENSION);
        desplegarFlota(campoPropio);
        desplegarFlota(campoRival);
        pc = new JugadorPC();

        botonesPropio = crearTablero(campoPropio, false);
        botonesRival = crearTablero(campoRival, true);

        VBox tableroPropio = armarGrilla(botonesPropio, "Tu flota");
        VBox tableroRival = armarGrilla(botonesRival, "Aguas enemigas (clic para disparar)");
        refrescarTableroPropio();

        estadoLabel = new Label("Tu turno: elegí una celda del tablero enemigo");
        estadoLabel.setFont(Font.font(14));

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(5);
        logArea.setStyle("-fx-font-family: monospace;");

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #1e2430;");

        HBox tableros = new HBox(40);
        tableros.setAlignment(Pos.CENTER);
        tableros.getChildren().addAll(tableroPropio, tableroRival);

        root.getChildren().addAll(tableros, estadoLabel, logArea);

        Scene scene = new Scene(root);
        stage.setTitle("Batalla Naval");
        stage.setScene(scene);
        stage.show();
    }

    private VBox armarGrilla(Button[][] botones, String titulo) {
        GridPane grid = new GridPane();
        grid.setHgap(3);
        grid.setVgap(3);
        grid.setAlignment(Pos.CENTER);

        // Ejes: letras arriba, números a la izquierda
        for (int j = 0; j < DIMENSION; j++) {
            Label col = new Label(String.valueOf((char) ('A' + j)));
            col.setTextFill(Color.WHITE);
            grid.add(col, j + 1, 0);
        }
        for (int i = 0; i < DIMENSION; i++) {
            Label fila = new Label(String.valueOf(i + 1));
            fila.setTextFill(Color.WHITE);
            grid.add(fila, 0, i + 1);
        }
        for (int i = 0; i < DIMENSION; i++) {
            for (int j = 0; j < DIMENSION; j++) {
                grid.add(botones[i][j], j + 1, i + 1);
            }
        }

        VBox contenedor = new VBox(8, tituloLabel(titulo), grid);
        contenedor.setAlignment(Pos.CENTER);
        return contenedor;
    }

    private Label tituloLabel(String texto) {
        Label l = new Label(texto);
        l.setTextFill(Color.WHITE);
        l.setFont(Font.font(13));
        return l;
    }

    private Button[][] crearTablero(CampoBatalla campo, boolean esRival) {
        Button[][] botones = new Button[DIMENSION][DIMENSION];
        for (int y = 0; y < DIMENSION; y++) {
            for (int x = 0; x < DIMENSION; x++) {
                final int fx = x;
                final int fy = y;
                Button b = new Button();
                b.setMinSize(CELDA, CELDA);
                b.setMaxSize(CELDA, CELDA);
                b.setStyle("-fx-background-color: " + colorHex(esRival ? OCULTO : AGUA) + ";"
                        + "-fx-background-radius: 4;");
                if (esRival) {
                    b.setOnAction(e -> disparoJugador(fx, fy));
                }
                botones[y][x] = b;
            }
        }
        return botones;
    }

    private void disparoJugador(int x, int y) {
        if (turnoPC || juegoTerminado) {
            return;
        }
        Coordenada c = new Coordenada(x, y);
        if (campoRival.getDisparosRealizados().contains(c)) {
            return;
        }

        DisparoResultado resultado = campoRival.disparar(c);
        actualizarCeldaRival(x, y);
        agregarLog("Tú → " + nombreCoordenada(x, y) + ": " + resultado.getMensaje());
        estadoLabel.setText(mensajeEstado(resultado));

        if (campoRival.todosHundidos()) {
            finDeJuego("¡Ganaste!");
            return;
        }

        turnoPC = true;
        deshabilitarTableroRival(true);
        PauseTransition pausa = new PauseTransition(Duration.millis(800));
        pausa.setOnFinished(e -> turnoComputadora());
        pausa.play();
    }

    private void turnoComputadora() {
        Coordenada c = pc.elegirDisparo(campoPropio);
        DisparoResultado resultado = campoPropio.disparar(c);
        agregarLog("PC → " + nombreCoordenada(c.getPosX(), c.getPosY()) + ": " + resultado.getMensaje());

        refrescarTableroPropio();
        estadoLabel.setText("PC disparó a " + nombreCoordenada(c.getPosX(), c.getPosY())
                + " — " + mensajeEstado(resultado));
        turnoPC = false;
        deshabilitarTableroRival(false);

        if (campoPropio.todosHundidos()) {
            finDeJuego("El PC ganó. ¡Inténtalo de nuevo!");
        }
    }

    private void agregarLog(String linea) {
        logArea.appendText(linea.replace("\n", " / ") + "\n");
    }

    private String mensajeEstado(DisparoResultado resultado) {
        switch (resultado.getTipo()) {
            case TOCADO:
                return "¡Tocado!";
            case HUNDIDO:
                return "¡" + resultado.getBarco().getTipo() + " hundido!";
            case AGUA:
                return "Agua";
            default:
                return resultado.getMensaje();
        }
    }

    private void finDeJuego(String mensaje) {
        juegoTerminado = true;
        deshabilitarTableroRival(true);
        estadoLabel.setText(mensaje);
        estadoLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 18;");
    }

    private void actualizarCeldaRival(int x, int y) {
        Button b = botonesRival[y][x];
        Coordenada c = new Coordenada(x, y);
        if (campoRival.esImpacto(c)) {
            b.setStyle("-fx-background-color: " + colorHex(IMPACTO) + ";-fx-background-radius: 4;");
        } else {
            b.setStyle("-fx-background-color: " + colorHex(AGUA_DISPARADA) + ";-fx-background-radius: 4;");
        }
        b.setDisable(true);
    }

    private void refrescarTableroPropio() {
        for (int y = 0; y < DIMENSION; y++) {
            for (int x = 0; x < DIMENSION; x++) {
                Coordenada c = new Coordenada(x, y);
                Button b = botonesPropio[y][x];
                boolean esBarco = esCeldaDeBarco(campoPropio, c);
                boolean impactado = false;
                for (InterfazBarco barco : campoPropio.getBarcosEnCampo()) {
                    if (barco.fueImpactadoEn(c)) {
                        impactado = true;
                        break;
                    }
                }
                boolean aguaDisparada = campoPropio.getDisparosRealizados().contains(c) && !impactado;

                Color color;
                if (impactado) {
                    color = IMPACTO;
                } else if (esBarco) {
                    color = BARCO_PROPIO;
                } else if (aguaDisparada) {
                    color = AGUA_DISPARADA;
                } else {
                    color = AGUA;
                }
                b.setStyle("-fx-background-color: " + colorHex(color) + ";-fx-background-radius: 4;");
            }
        }
    }

    private void deshabilitarTableroRival(boolean deshabilitar) {
        for (int y = 0; y < DIMENSION; y++) {
            for (int x = 0; x < DIMENSION; x++) {
                botonesRival[y][x].setDisable(deshabilitar
                        || campoRival.getDisparosRealizados().contains(new Coordenada(x, y)));
            }
        }
    }

    private boolean esCeldaDeBarco(CampoBatalla campo, Coordenada c) {
        for (InterfazBarco barco : campo.getBarcosEnCampo()) {
            for (Coordenada bc : barco.getCoordenadas()) {
                if (bc != null && bc.equals(c)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String nombreCoordenada(int x, int y) {
        return "" + (char) ('A' + x) + (y + 1);
    }

    private String colorHex(Color c) {
        return String.format("#%02x%02x%02x",
                (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255));
    }

    private void desplegarFlota(CampoBatalla campo) {
        campo.agregarBarco(new Portaaviones(true));
        campo.agregarBarco(new Submarino(false));
        campo.agregarBarco(new Patrulla(true));
        campo.agregarBarco(new Lancha(false));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
