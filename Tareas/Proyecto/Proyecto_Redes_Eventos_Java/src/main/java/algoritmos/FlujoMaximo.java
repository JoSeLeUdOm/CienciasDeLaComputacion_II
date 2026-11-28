package algoritmos;

import java.util.Arrays;
import java.util.List;

/**
 * Funciones de alto nivel para el cálculo de flujo máximo.
 *
 * <p>Reúne las piezas sueltas que en {@code algoritmos/flujo_maximo.py} eran
 * funciones a nivel de módulo: la lista de algoritmos válidos y la función
 * {@code calcular_flujo_maximo}. Al no tener estado, se expone de forma
 * estática.</p>
 */
public final class FlujoMaximo {

    /** Algoritmos disponibles (equivale a la tupla ALGORITMOS). */
    public static final List<String> ALGORITMOS = Arrays.asList("dinic", "edmonds_karp");

    /** Clase de utilidades: no se instancia. */
    private FlujoMaximo() {
    }

    /**
     * Ejecuta el algoritmo elegido y devuelve el valor del flujo, los flujos y
     * residuales por arista y el corte mínimo.
     *
     * @param red       red de flujo
     * @param fuente    nodo fuente
     * @param sumidero  nodo sumidero
     * @param algoritmo "dinic" o "edmonds_karp"
     * @return el resultado completo del flujo máximo
     * @throws IllegalArgumentException si el algoritmo es desconocido
     */
    public static ResultadoFlujo calcularFlujoMaximo(RedFlujo red, String fuente, String sumidero,
                                                     String algoritmo) {
        double valor;
        if ("dinic".equals(algoritmo)) {
            valor = red.dinic(fuente, sumidero);
        } else if ("edmonds_karp".equals(algoritmo)) {
            valor = red.edmondsKarp(fuente, sumidero);
        } else {
            throw new IllegalArgumentException(
                    "algoritmo desconocido: " + algoritmo + " (use " + ALGORITMOS + ")");
        }
        CorteMinimo corte = red.corteMinimo(fuente);
        return new ResultadoFlujo(valor, algoritmo, red.flujosPorArista(),
                red.capacidadesResiduales(), corte.getNodos(), corte.getAristas());
    }

    /**
     * Variante con el algoritmo "dinic" por defecto.
     *
     * @param red      red de flujo
     * @param fuente   nodo fuente
     * @param sumidero nodo sumidero
     * @return el resultado del flujo máximo con Dinic
     */
    public static ResultadoFlujo calcularFlujoMaximo(RedFlujo red, String fuente, String sumidero) {
        return calcularFlujoMaximo(red, fuente, sumidero, "dinic");
    }
}
