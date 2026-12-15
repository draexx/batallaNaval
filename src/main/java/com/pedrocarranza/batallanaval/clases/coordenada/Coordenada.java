package com.pedrocarranza.batallanaval.clases.coordenada;

//import java.util.Objects;

public class Coordenada {
    
    private Integer posX;

    private Integer posY;

    /**
     * Metodo que recibe 2 parametros, estos recibiran como argumentos "x" y "y"
     * de una coordenada
     * @param posX posicion en X
     * @param posY posicion en Y
     */
    public Coordenada(Integer posX, Integer posY) {
        this.posX = posX;
        this.posY = posY;
    }

    /**
     * Metodo que devuelve la posicion X
     * @return Entero que equivale a la posicion X
     */
    public Integer getPosX() {
        return posX;
    }

    /**
     * Metodo que recibe un valor entero para asignar valor a la coordenada X
     * @param posX valor entero que se asignara a la posicion X
     */
    public void setPosX(Integer posX) {
        this.posX = posX;
    }

    public Integer getPosY() {
        return posY;
    }

    public void setPosY(Integer posY) {
        this.posY = posY;
    }

    /**
     * Representación legible de la coordenada en notación de Battleship:
     * letra de columna (A, B, C...) + número de fila (1, 2, 3...).
     * Ejemplo: posX=1, posY=6 → "B7"
     */
    @Override
    public String toString() {
        return "" + (char) ('A' + posX) + (posY + 1);
    }

    @Override
    public boolean equals(Object coordenada) {
        return (coordenada instanceof Coordenada) && (((Coordenada) coordenada).getPosX()
                == this.posX && ((Coordenada) coordenada).getPosY() == this.posY);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(posX, posY);
    }
}
