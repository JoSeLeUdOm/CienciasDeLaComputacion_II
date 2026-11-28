package algoritmos;

import java.util.List;
import java.util.Set;

/**
 * Resultado del cálculo del corte mínimo.
 *
 * <p>Reemplaza a la tupla {@code (Set[Nodo], List[Tuple[Nodo, Nodo, float]])}
 * que devuelve el método {@code corte_minimo} del proyecto en Python: el
 * conjunto S de nodos alcanzables desde la fuente en la red residual y las
 * aristas originales que salen de ese conjunto.</p>
 */
public final class CorteMinimo {

    /** Conjunto S de nodos alcanzables desde la fuente en la red residual. */
    private final Set<String> nodos;
    /** Aristas originales que salen del conjunto S (aristas del corte). */
    private final List<AristaCorte> aristas;

    /**
     * Crea el resultado del corte mínimo.
     *
     * @param nodos   conjunto S de nodos alcanzables desde la fuente
     * @param aristas aristas originales que salen de S
     */
    public CorteMinimo(Set<String> nodos, List<AristaCorte> aristas) {
        this.nodos = nodos;
        this.aristas = aristas;
    }

    /** @return el conjunto S de nodos alcanzables desde la fuente. */
    public Set<String> getNodos() {
        return nodos;
    }

    /** @return las aristas originales que salen del conjunto S. */
    public List<AristaCorte> getAristas() {
        return aristas;
    }
}
