# Planificación de redes temporales para eventos masivos (versión Java)

Migración a **Java** del proyecto original escrito en Python. Representa un
recinto de eventos, delimita las **zonas de influencia** de sus accesos con la
**envolvente convexa (Monotone Chain)** y calcula la **capacidad máxima de
circulación** con **flujo máximo (Dinic)**, identificando los cuellos de botella
mediante el **corte mínimo**. Permite simular modificaciones y comparar escenarios.

Es un proyecto académico: ambos algoritmos están implementados a mano, sin
librerías que los resuelvan. La lógica de negocio, el flujo de ejecución y el
comportamiento son idénticos a los del proyecto en Python; el reporte de texto
que genera el modo consola coincide carácter a carácter con el del original.

## Decisiones de la migración

| Aspecto | Python (original) | Java (esta versión) |
|---|---|---|
| Versión del lenguaje | Python 3 | **Java 17 (LTS)** |
| Gestor de dependencias / construcción | pip + `requirements.txt` | **Maven** (`pom.xml`) |
| Dependencias externas | matplotlib | **ninguna** (solo el JDK estándar) |
| Interfaz gráfica | Tkinter | **Swing** (incluido en el JDK) |
| Gráficos | matplotlib | **Java2D** (`Graphics2D`) + `ImageIO` para PNG |
| Lectura/escritura JSON | módulo `json` | parser JSON propio (`util.Json`), sin dependencias |
| Pruebas | `unittest` | — (no se migraron las pruebas; ver nota más abajo) |

Se eligió Java 17 por ser una versión LTS ampliamente disponible. Se evitaron
dependencias externas a propósito, para que el proyecto compile y se ejecute solo
con el JDK y los plugins estándar de Maven: Swing y Java2D cubren lo que en Python
hacían Tkinter y matplotlib, y un parser JSON propio reemplaza al módulo `json`.

### Conservación de nombres

Se conservaron los nombres de clases, métodos y variables en español del
proyecto original, adaptados solo a la convención de Java: **PascalCase** para
clases (`RedFlujo`, `EnvolventeConvexa`, `Recinto`) y **camelCase** para métodos
y variables (`envolventeConvexa`, `capacidadCamino`, `flujoMaximo`). Las palabras
en español se mantienen exactas (`construirCadenaInferior`, `identificarCuellos`,
`porcentajeMejora`, etc.).

## Requisitos

- **JDK 17 o superior** (el proyecto fija el nivel de lenguaje/bytecode en 17).
- **Maven 3.8+**.

## Compilación y ejecución

```bash
# Compilar (validación de sintaxis y tipos)
mvn compile

# Interfaz gráfica (Swing)
mvn exec:java

# Modo consola: genera reporte.txt y las figuras PNG en la carpeta salidas/
mvn exec:java -Dexec.args="--consola"

# Variantes
mvn exec:java -Dexec.args="--datos otro_recinto.json"
mvn exec:java -Dexec.args="--consola --modo evacuacion --algoritmo edmonds_karp --salida salidas"
```

También se puede ejecutar directamente con las clases compiladas:

```bash
mvn compile
java -cp target/classes launcher.Main --consola --salida salidas
```

## Estructura

```
Proyecto_Redes_Eventos_Java/
├── pom.xml                                  # configuración Maven (Java 17, sin dependencias externas)
├── datos/recinto.json                       # dataset de ejemplo "Recinto Festival Ribera"
└── src/main/
    ├── java/
    │   ├── launcher/Main.java               # punto de entrada: interfaz o modo consola
    │   ├── interfaz/                         # ventana Swing y diálogo de simulación (solo vista)
    │   │   ├── VentanaPrincipal.java
    │   │   ├── DialogoSimulacion.java
    │   │   ├── PanelGrafico.java
    │   │   └── (Parametros, OpcionesSimulacion, OpcionEtiquetada, DatosModificacion)
    │   ├── controladores/
    │   │   ├── ButtonHandler.java            # eventos, validación, orquestación
    │   │   └── ReporteConsola.java           # modo --consola
    │   ├── algoritmos/
    │   │   ├── EnvolventeConvexa.java        # Monotone Chain + utilidades geométricas
    │   │   ├── RedFlujo.java, FlujoMaximo.java  # Dinic, Edmonds-Karp, red residual, corte mínimo
    │   │   └── (Punto, Segmento, Arista, ParNodos, AristaCorte, CorteMinimo, ResultadoFlujo)
    │   ├── modelos/
    │   │   ├── Red.java, Recinto.java         # nodos, caminos, JSON, construcción de la red
    │   │   ├── Analisis.java                  # integra envolventes + flujo (zonas de influencia)
    │   │   ├── Escenarios.java                # modificaciones, propuestas y comparación
    │   │   └── (Nodo, Camino, GrupoCaptacion, ZonaInfluencia, Cuello, Propuesta, ...)
    │   ├── visualizacion/
    │   │   ├── Graficos.java, Lienzo.java     # figuras Java2D (plano, envolventes, flujo, ...)
    │   │   └── Informes.java                  # texto de resultados
    │   └── util/
    │       ├── Json.java                      # parser/serializador JSON mínimo
    │       ├── Formato.java                   # formatos numéricos equivalentes a los de Python
    │       └── Par.java
    └── resources/datos/recinto.json          # copia del dataset empaquetada en el classpath
```

## Modelo de capacidades

```
C = A × D
```

- **C**: capacidad estimada del camino (personas/segundo).
- **A**: ancho útil del camino (m).
- **D**: tasa de circulación por metro de ancho: **1.1 personas/s·m** (≈ 66 p/min por metro).

Es una estimación teórica, no una predicción del comportamiento humano.

## Algoritmos

- **Monotone Chain** (`EnvolventeConvexa`): ordenar y quitar duplicados → cadena
  inferior → cadena superior → unir. O(n log n). Devuelve los vértices en sentido
  antihorario; los puntos colineales sobre un borde no son vértices.
- **Flujo máximo** (`RedFlujo` / `FlujoMaximo`): **Dinic** como algoritmo
  principal y **Edmonds-Karp** como verificación cruzada (en cada análisis se
  calculan ambos y se comprueba que coincidan). El **corte mínimo** son las
  aristas originales que salen del conjunto de nodos alcanzables desde la fuente
  en la red residual.

## Resultados del dataset de ejemplo

Idénticos a los del proyecto en Python:

- Flujo máximo de ingreso: **22.55 p/s (1 353 p/min)**; Dinic y Edmonds-Karp coinciden.
- Modo evacuación: **26.95 p/s (1 617 p/min)**.
- Propuestas sobre el corte mínimo: ampliar el paso más estrecho a 5 m → **+14.6 %**;
  ampliar todo el corte a 5 m → **+65.9 %**.

## Nota sobre las pruebas

El proyecto original incluye 58 pruebas con `unittest`. No se migraron a JUnit en
esta entrega porque la instrucción pedía conservar la lógica de negocio y validar
mediante compilación; la equivalencia de comportamiento se verificó comparando el
`reporte.txt` generado por el modo consola, que coincide carácter a carácter con
el del proyecto en Python. Migrar las pruebas a JUnit sería la extensión natural.
```
