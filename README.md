# Batalla Naval

[![Codacy Badge](https://app.codacy.com/project/badge/Grade/30c54f580c47462aafdc2cf41469adea)](https://app.codacy.com/gh/draexx/batallaNaval/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)
<a href="https://codeclimate.com/github/draexx/batallaNaval/maintainability"><img src="https://api.codeclimate.com/v1/badges/da78d80d0ad72896b86f/maintainability" /></a>

Juego de **Batalla Naval** implementado en Java con Programación Orientada a Objetos. Disponible en **versión de consola** y **versión gráfica con JavaFX**. El objetivo es hundir todos los barcos del oponente en un tablero de 10x10.

## Características

- Tablero 10x10 con flota aleatoria: Portaaviones (4), Submarino (3), Patrulla (2) y Lancha (1)
- Despliegue sin superposición de barcos
- Modos de juego: **Humano vs PC** (IA con estrategia *hunt/target*) y **Humano vs Humano**
- Coordenadas estilo Battleship (letra de columna A-J + fila 1-10, ej: `B7`)
- Pantalla limpia por turno, estadísticas de partida (disparos, aciertos, precisión) y menú de revancha
- Interfaz gráfica JavaFX con tableros clickeables y panel de registro de disparos
- Arquitectura con interfaz (`InterfazBarco`) y polimorfismo: el campo de batalla trabaja contra el contrato, no contra clases concretas
- 22 tests unitarios con JUnit 5

## Descripción del Juego

Los jugadores disparan a coordenadas del tablero rival. El juego informa si el disparo fue "Agua", "Tocado" o si un barco ha sido "Hundido". El juego termina cuando todos los barcos han sido hundidos.

### Modos de juego

1. **Humano vs PC**: el jugador humano se enfrenta a una IA que dispara al azar y luego prioriza celdas adyacentes a los impactos.
2. **Humano vs Humano**: dos jugadores alternan turnos. En consola comparten pantalla con pausa entre turnos; cada uno ve únicamente su propio tablero con sus barcos.

## Cómo Compilar

El proyecto usa **Maven**. Requiere JDK 11+ y Maven 3.9+.

```bash
mvn compile
```

Los archivos compilados quedan en `target/classes`.

## Cómo Ejecutar

### Consola

```bash
java -cp target/classes com.pedrocarranza.batallanaval.Main
```

El juego pedirá la coordenada de cada disparo (ej: `B7`). Cada turno se muestra tu tablero con los ejes de coordenadas.

### Interfaz gráfica (JavaFX)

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
src/main/java/com/pedrocarranza/batallanaval/
  Main.java                  Entrada de la versión de consola
  ui/BatallaNavalApp.java    Interfaz gráfica JavaFX
  clases/
    barco/                   Barco (abstract) y tipos: Portaaviones, Submarino, Patrulla, Lancha
    campobatalla/            CampoBatalla: estado del tablero y disparos
    coordenada/              Coordenada (notación A1-J10)
    disparo/                 DisparoResultado: resultado tipado de cada disparo
    flota/                   Flota: composición de la flota estándar
    interfazbarcos/          InterfazBarco: contrato del barco
    pc/                      JugadorPC: IA hunt/target
    tablero/                 TableroRenderer: renderizado ASCII del campo
src/test/java/               Tests unitarios (JUnit 5)
pom.xml                      Configuración de Maven
```

## Licencia

[MIT](LICENSE)

## Contacto

Proyecto desarrollado como trabajo de Programación Orientada a Objetos. Para consultas o sugerencias: [github.com/draexx](https://github.com/draexx)
