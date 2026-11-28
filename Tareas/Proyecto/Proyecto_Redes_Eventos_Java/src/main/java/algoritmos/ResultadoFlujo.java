package algoritmos;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Resultado completo de un cálculo de flujo máximo.
 *
 * <p>Equivale a la dataclass {@code ResultadoFlujo} de
 * {@code algoritmos/flujo_maximo.py}: agrupa el valor del flujo, el algoritmo
 * usado, el flujo y el residual de cada arista original, y el corte mínimo.</p>
 */
public final class ResultadoFlujo {

    /** Valor del flujo máximo. */
    private final double valor;
    /** Nombre del algoritmo usado ("dinic" o "edmonds_karp"). */
    private final String algoritmo;
    /** Flujo de cada arista original. */
    private final Map<ParNodos, Double> flujos;
    /** Capacidad residual de cada arista original. */
    private final Map<ParNodos, Double> residuales;
    /** Conjunto S de nodos del lado de la fuente en el corte mínimo. */
    private final Set<String> nodosCorte;
    /** Aristas del corte mínimo. */
    private final List<AristaCorte> aristasCorte;

    /**
     * Crea el resultado del flujo máximo.
     *
     * @param valor        valor del flujo máximo
     * @param algoritmo    algoritmo usado
     * @param flujos       flujo por arista original
     * @param residuales   capacidad residual por arista original
     * @param nodosCorte   conjunto S del corte mínimo
     * @param aristasCorte aristas del corte mínimo
     */
    public ResultadoFlujo(double valor, String algoritmo, Map<ParNodos, Double> flujos,
                          Map<ParNodos, Double> residuales, Set<String> nodosCorte,
                          List<AristaCorte> aristasCorte) {
        this.valor = valor;
        this.algoritmo = algoritmo;
        this.flujos = flujos;
        this.residuales = residuales;
        this.nodosCorte = nodosCorte;
        this.aristasCorte = aristasCorte;
    }

    /** @return el valor del flujo máximo. */
    public double getValor() {
        return valor;
    }

    /** @return el nombre del algoritmo usado. */
    public String getAlgoritmo() {
        return algoritmo;
    }

    /** @return el flujo de cada arista original. */
    public Map<ParNodos, Double> getFlujos() {
        return flujos;
    }

    /** @return la capacidad residual de cada arista original. */
    public Map<ParNodos, Double> getResiduales() {
        return residuales;
    }

    /** @return el conjunto S de nodos del corte mínimo. */
    public Set<String> getNodosCorte() {
        return nodosCorte;
    }

    /** @return las aristas del corte mínimo. */
    public List<AristaCorte> getAristasCorte() {
        return aristasCorte;
    }

    /**
     * Devuelve el flujo de la arista {@code (u, v)}, o {@code 0.0} si no existe.
     * Reemplaza a {@code flujos.get((u, v), 0.0)} de Python.
     *
     * @param origen  nodo de origen
     * @param destino nodo de destino
     * @return el flujo de la arista, o 0 si no aparece
     */
    public double flujoDe(String origen, String destino) {
        return flujos.getOrDefault(new ParNodos(origen, destino), 0.0);
    }
}
