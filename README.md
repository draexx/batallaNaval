# Batalla Naval

[![Codacy Badge](https://app.codacy.com/project/badge/Grade/30c54f580c47462aafdc2cf41469adea)](https://app.codacy.com/gh/draexx/batallaNaval/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)
<a href="https://codeclimate.com/github/draexx/batallaNaval/maintainability"><img src="https://api.codeclimate.com/v1/badges/da78d80d0ad72896b86f/maintainability" /></a>

Este es un sencillo juego de Batalla Naval implementado en Java, ejecutado en la consola. El objetivo es hundir todos los barcos del oponente (en este caso, barcos colocados aleatoriamente en un tablero).

## Descripción del Juego

El juego se desarrolla en un tablero de 10x10. Se despliegan varios tipos de barcos:
* Portaaviones (tamaño 4)
* Submarino (tamaño 3)
* Patrulla (tamaño 2)
* Lancha (tamaño 1)

Los jugadores introducen coordenadas en formato letra+número (columna A-J, fila 1-10, ej: `B7`) para disparar a los barcos. El juego informa si el disparo fue "Agua", "Tocado" o si un barco ha sido "Hundido". El juego termina cuando todos los barcos han sido hundidos.

## Modos de juego

Al iniciar, se puede elegir entre:

1. **Humano vs PC**: el jugador humano se enfrenta a una IA con estrategia *hunt/target* (dispara al azar y luego prioriza celdas adyacentes a los impactos).
2. **Humano vs Humano**: dos jugadores alternan turnos en la misma consola con pantalla limpia entre turnos. Cada uno ve únicamente su propio tablero con sus barcos.

Al finalizar cada partida se muestra un resumen con el ganador y estadísticas por jugador (disparos, aciertos y precisión), y un menú para revancha, cambio de modo o salida.

## Cómo Compilar

El proyecto usa **Maven**. Requiere JDK 11+ y Maven 3.9+.

Si Maven no está en tu PATH, en esta máquina está instalado en `~/tools/apache-maven-3.9.16/bin`:

```bash
export PATH="$HOME/tools/apache-maven-3.9.16/bin:$PATH"
```

Compilar el proyecto:

```bash
mvn compile
```

Los archivos compilados quedan en `target/classes`.

## Cómo Ejecutar

```bash
java -cp target/classes Main
```

El juego te pedirá la coordenada de cada disparo (ej: `B7`). Cada turno se muestra tu tablero con los ejes de coordenadas.

## Ejecutar versión gráfica (JavaFX)

```bash
mvn exec:java
```

Se abre una ventana con dos tableros: **Tu flota** (tus barcos visibles en verde) y **Aguas enemigas** (clic en una celda para disparar). El PC responde automáticamente. Colores: azul = agua, blanco = disparo al agua, rojo = impacto.

## Tests

El proyecto incluye tests unitarios con JUnit 5:

```bash
mvn test
```

## Estructura del proyecto

```
src/main/java/     Código fuente
src/test/java/     Tests unitarios (JUnit 5)
pom.xml            Configuración de Maven
```

## Nota Importante

* **Superposición de Barcos:** Los barcos se generan aleatoriamente pero `CampoBatalla.agregarBarco()` reintenta la generación hasta que no se superpongan con los barcos ya desplegados.

## Contribuir

¡Las contribuciones son bienvenidas! Si deseas mejorar el juego, por favor considera hacer un fork del repositorio y enviar un Pull Request. Algunas áreas de mejora podrían ser:
* Implementar una interfaz gráfica.
* Mejorar la IA del PC (paridad, disparos en cruz, etc.).
