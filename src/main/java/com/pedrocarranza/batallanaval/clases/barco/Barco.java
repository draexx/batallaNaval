package com.pedrocarranza.batallanaval.clases.barco;

import com.pedrocarranza.batallanaval.clases.coordenada.Coordenada;
import com.pedrocarranza.batallanaval.clases.interfazbarcos.InterfazBarco;
import java.util.Random;

public abstract class Barco implements InterfazBarco {

    protected Integer tamanio;
    protected Integer resistencia;
    protected boolean direccion; // true para horizontal, false para vertical
    protected Coordenada[] coordenadas;
    protected boolean[] partesImpactadas;

    private static final Random RANDOM = new Random();

    public Barco(Integer tamanio, boolean direccion) {
        this.tamanio = tamanio;
        this.direccion = direccion;
        this.coordenadas = new Coordenada[tamanio];
        this.partesImpactadas = new boolean[tamanio];
        this.resistencia = tamanio; // La resistencia inicial es igual al tamaño
    }

    public boolean isDireccion() {
        return direccion;
    }

    public Integer getTamanio() {
        return tamanio;
    }

    @Override
    public Integer getResistencia() {
        return resistencia;
    }

    @Override
    public Coordenada[] getCoordenadas() {
        return coordenadas;
    }

    // Este método debe ser llamado después de que el barco es creado por una subclase.
    // Opcionalmente, podría ser llamado desde el constructor de CampoBatalla al agregar el barco.
    @Override
    public void generarCoordenadas(int dimensionMaximaCampo) {
        int startPos;
        // Asegura que el barco quepa completamente dentro del tablero
        if (direccion) { // Horizontal
            // La coordenada X puede ir de 0 a dimensionMaximaCampo - tamaño
            startPos = RANDOM.nextInt(dimensionMaximaCampo - tamanio + 1);
            int fixedY = RANDOM.nextInt(dimensionMaximaCampo);
            for (int i = 0; i < tamanio; i++) {
                coordenadas[i] = new Coordenada(startPos + i, fixedY);
            }
        } else { // Vertical
            // La coordenada Y puede ir de 0 a dimensionMaximaCampo - tamaño
            startPos = RANDOM.nextInt(dimensionMaximaCampo - tamanio + 1);
            int fixedX = RANDOM.nextInt(dimensionMaximaCampo);
            for (int i = 0; i < tamanio; i++) {
                coordenadas[i] = new Coordenada(fixedX, startPos + i);
            }
        }
    }

    @Override
    public boolean verificarDisparo(Coordenada disparo) {
        for (int i = 0; i < this.getCoordenadas().length; i++) {
            if (this.getCoordenadas()[i] != null && this.getCoordenadas()[i].equals(disparo)) {
                if (!partesImpactadas[i]) {
                    this.partesImpactadas[i] = true;
                    this.resistencia--;
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean fueImpactadoEn(Coordenada disparo) {
        for (int i = 0; i < this.getCoordenadas().length; i++) {
            if (this.getCoordenadas()[i] != null && this.getCoordenadas()[i].equals(disparo)) {
                return partesImpactadas[i];
            }
        }
        return false;
    }

    @Override
    public boolean verificarHundimiento() {
        return this.resistencia <= 0;
    }

    // Método para obtener el nombre del tipo de barco, útil para mensajes.
    // Las subclases pueden sobrescribirlo.
    @Override
    public String getTipo() {
        return "Barco Genérico";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getTipo()).append(" de tamaño ").append(tamanio);
        sb.append(" en [");
        for (int i = 0; i < coordenadas.length; i++) {
            if (coordenadas[i] != null) {
                sb.append(coordenadas[i].toString());
            } else {
                sb.append("N/A");
            }
            if (i < coordenadas.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("], Dirección: ").append(direccion ? "Horizontal" : "Vertical");
        sb.append(", Resistencia: ").append(resistencia);
        return sb.toString();
    }
}
