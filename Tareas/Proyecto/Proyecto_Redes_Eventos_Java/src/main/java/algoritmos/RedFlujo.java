package algoritmos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Red dirigida con capacidades sobre la que se calculan el flujo máximo y el
 * corte mínimo. Reemplaza a la clase {@code RedFlujo} de
 * {@code algoritmos/flujo_maximo.py}.
 *
 * <p><b>Algoritmo principal:</b> Dinic. Se eligió porque su idea (niveles por
 * BFS y envío de flujo bloqueante por DFS) sigue siendo fácil de explicar y es
 * más rápido que Edmonds-Karp. <b>Edmonds-Karp</b> (BFS por camino aumentante
 * más corto) se conserva como verificación cruzada independiente: ambos deben
 * dar el mismo valor.</p>
 *
 * <p>Tras calcular el flujo máximo, el corte mínimo se obtiene con los nodos
 * alcanzables desde la fuente en la red residual: las aristas originales que
 * salen de ese conjunto están saturadas y limitan la circulación. El corte
 * mínimo no es único; este método devuelve el más cercano a la fuente.</p>
 */
public final class RedFlujo {

    /** Valor que representa una capacidad infinita (equivale a float("inf")). */
    public static final double INFINITO = Double.POSITIVE_INFINITY;
    /** Umbral numérico para considerar un residual como positivo (equivale a EPSILON). */
    public static final double EPSILON = 1e-9;

    /**
     * Listas de adyacencia: para cada nodo, la lista de sus aristas.
     * Se usa {@link LinkedHashMap} para preservar el orden de inserción de los
     * nodos, igual que el diccionario de Python (ordenado por inserción).
     */
    private final Map<String, List<Arista>> adyacencia = new LinkedHashMap<>();

    // ------------------------------------------------------------ construcción

    /**
     * Agrega un nodo si no existe todavía.
     *
     * @param nodo identificador del nodo
     */
    public void agregarNodo(String nodo) {
        adyacencia.computeIfAbsent(nodo, clave -> new ArrayList<>());
    }

    /**
     * Agrega la arista {@code origen -> destino} con la capacidad dada
     * (se permite {@link #INFINITO}). Crea también su arista inversa.
     *
     * @param origen    nodo de origen
     * @param destino   nodo de destino
     * @param capacidad capacidad de la arista (no negativa)
     * @throws IllegalArgumentException si los nodos coinciden o la capacidad es inválida
     */
    public void agregarArista(String origen, String destino, double capacidad) {
        if (origen.equals(destino)) {
            throw new IllegalArgumentException("arista de un nodo a sí mismo: " + origen);
        }
        if (Double.isNaN(capacidad) || capacidad < 0) {
            throw new IllegalArgumentException(
                    "capacidad inválida en " + origen + "->" + destino + ": " + capacidad);
        }
        agregarNodo(origen);
        agregarNodo(destino);
        // La arista directa guarda, en su campo "inversa", la posición que ocupará
        // la inversa dentro de la adyacencia del destino (y viceversa).
        Arista directa = new Arista(destino, capacidad, adyacencia.get(destino).size(), true);
        Arista inversa = new Arista(origen, 0.0, adyacencia.get(origen).size(), false);
        adyacencia.get(origen).add(directa);
        adyacencia.get(destino).add(inversa);
    }

    /** @return la lista de nodos de la red, en orden de inserción. */
    public List<String> nodos() {
        return new ArrayList<>(adyacencia.keySet());
    }

    /** Reinicia a cero el flujo de todas las aristas. */
    public void restablecerFlujo() {
        for (List<Arista> aristas : adyacencia.values()) {
            for (Arista a : aristas) {
                a.setFlujo(0.0);
            }
        }
    }

    /**
     * Comprueba que la fuente y el sumidero sean distintos y existan en la red.
     *
     * @param fuente   nodo fuente
     * @param sumidero nodo sumidero
     * @throws IllegalArgumentException si los extremos son inválidos
     */
    private void validarExtremos(String fuente, String sumidero) {
        if (fuente.equals(sumidero)) {
            throw new IllegalArgumentException("la fuente y el sumidero deben ser distintos");
        }
        if (!adyacencia.containsKey(fuente)) {
            throw new IllegalArgumentException("el nodo " + fuente + " no existe en la red");
        }
        if (!adyacencia.containsKey(sumidero)) {
            throw new IllegalArgumentException("el nodo " + sumidero + " no existe en la red");
        }
    }

    /**
     * Suma flujo a una arista y lo resta a su inversa (empuje de flujo).
     *
     * @param origen   nodo de origen de la arista
     * @param indice   posición de la arista en la adyacencia del origen
     * @param cantidad cantidad de flujo a enviar
     */
    private void enviar(String origen, int indice, double cantidad) {
        Arista arista = adyacencia.get(origen).get(indice);
        arista.setFlujo(arista.getFlujo() + cantidad);
        Arista inversa = adyacencia.get(arista.getDestino()).get(arista.getInversa());
        inversa.setFlujo(inversa.getFlujo() - cantidad);
    }

    // ------------------------------------------------------------ Edmonds-Karp

    /**
     * Elemento del camino aumentante: un nodo y el índice de la arista tomada.
     * Reemplaza a la tupla {@code (Nodo, int)} del original.
     */
    private static final class PasoCamino {
        private final String nodo;
        private final int indice;

        private PasoCamino(String nodo, int indice) {
            this.nodo = nodo;
            this.indice = indice;
        }
    }

    /**
     * BFS que busca el camino aumentante más corto desde la fuente al sumidero.
     *
     * @param fuente   nodo fuente
     * @param sumidero nodo sumidero
     * @return la lista de pasos del camino, o {@code null} si no hay camino
     */
    private List<PasoCamino> caminoAumentante(String fuente, String sumidero) {
        // padre[v] guarda de qué nodo y por qué arista se llegó a v (null en la fuente).
        Map<String, PasoCamino> padre = new HashMap<>();
        padre.put(fuente, null);
        Deque<String> cola = new ArrayDeque<>();
        cola.add(fuente);
        while (!cola.isEmpty()) {
            String u = cola.poll();
            if (u.equals(sumidero)) {
                break;
            }
            List<Arista> aristas = adyacencia.get(u);
            for (int i = 0; i < aristas.size(); i++) {
                Arista a = aristas.get(i);
                if (a.residual() > EPSILON && !padre.containsKey(a.getDestino())) {
                    padre.put(a.getDestino(), new PasoCamino(u, i));
                    cola.add(a.getDestino());
                }
            }
        }
        if (!padre.containsKey(sumidero)) {
            return null;
        }
        List<PasoCamino> camino = new ArrayList<>();
        String v = sumidero;
        while (padre.get(v) != null) {
            PasoCamino paso = padre.get(v);
            camino.add(paso);
            v = paso.nodo;
        }
        java.util.Collections.reverse(camino);
        return camino;
    }

    /**
     * Calcula el flujo máximo con el algoritmo de Edmonds-Karp.
     *
     * @param fuente   nodo fuente
     * @param sumidero nodo sumidero
     * @return el valor del flujo máximo
     * @throws IllegalArgumentException si hay un camino de capacidad infinita
     */
    public double edmondsKarp(String fuente, String sumidero) {
        validarExtremos(fuente, sumidero);
        restablecerFlujo();
        double total = 0.0;
        while (true) {
            List<PasoCamino> camino = caminoAumentante(fuente, sumidero);
            if (camino == null) {
                return total;
            }
            double cuello = INFINITO;
            for (PasoCamino paso : camino) {
                cuello = Math.min(cuello, adyacencia.get(paso.nodo).get(paso.indice).residual());
            }
            if (cuello == INFINITO) {
                throw new IllegalArgumentException(
                        "flujo no acotado: hay un camino de capacidad infinita");
            }
            for (PasoCamino paso : camino) {
                enviar(paso.nodo, paso.indice, cuello);
            }
            total += cuello;
        }
    }

    // ------------------------------------------------------------------- Dinic

    /**
     * BFS que asigna a cada nodo su nivel (distancia) desde la fuente usando
     * solo aristas con residual positivo.
     *
     * @param fuente   nodo fuente
     * @param sumidero nodo sumidero
     * @return el mapa de niveles, o {@code null} si el sumidero no es alcanzable
     */
    private Map<String, Integer> construirNiveles(String fuente, String sumidero) {
        Map<String, Integer> nivel = new HashMap<>();
        nivel.put(fuente, 0);
        Deque<String> cola = new ArrayDeque<>();
        cola.add(fuente);
        while (!cola.isEmpty()) {
            String u = cola.poll();
            for (Arista a : adyacencia.get(u)) {
                if (a.residual() > EPSILON && !nivel.containsKey(a.getDestino())) {
                    nivel.put(a.getDestino(), nivel.get(u) + 1);
                    cola.add(a.getDestino());
                }
            }
        }
        return nivel.containsKey(sumidero) ? nivel : null;
    }

    /**
     * DFS que envía flujo bloqueante avanzando solo al nivel siguiente.
     *
     * @param u          nodo actual
     * @param sumidero   nodo sumidero
     * @param disponible flujo disponible para enviar por este camino
     * @param nivel      niveles calculados por BFS
     * @param siguiente  índice de la próxima arista a explorar en cada nodo
     * @return el flujo enviado desde {@code u}
     */
    private double enviarBloqueante(String u, String sumidero, double disponible,
                                    Map<String, Integer> nivel, Map<String, Integer> siguiente) {
        if (u.equals(sumidero)) {
            return disponible;
        }
        List<Arista> aristas = adyacencia.get(u);
        while (siguiente.get(u) < aristas.size()) {
            int i = siguiente.get(u);
            Arista a = aristas.get(i);
            Integer nivelDestino = nivel.get(a.getDestino());
            if (a.residual() > EPSILON && nivelDestino != null && nivelDestino == nivel.get(u) + 1) {
                double enviado = enviarBloqueante(a.getDestino(), sumidero,
                        Math.min(disponible, a.residual()), nivel, siguiente);
                if (enviado > EPSILON) {
                    enviar(u, i, enviado);
                    return enviado;
                }
            }
            siguiente.put(u, i + 1);
        }
        return 0.0;
    }

    /**
     * Calcula el flujo máximo con el algoritmo de Dinic.
     *
     * @param fuente   nodo fuente
     * @param sumidero nodo sumidero
     * @return el valor del flujo máximo
     * @throws IllegalArgumentException si hay un camino de capacidad infinita
     */
    public double dinic(String fuente, String sumidero) {
        validarExtremos(fuente, sumidero);
        restablecerFlujo();
        double total = 0.0;
        while (true) {
            Map<String, Integer> nivel = construirNiveles(fuente, sumidero);
            if (nivel == null) {
                return total;
            }
            Map<String, Integer> siguiente = new HashMap<>();
            for (String n : adyacencia.keySet()) {
                siguiente.put(n, 0);
            }
            while (true) {
                double enviado = enviarBloqueante(fuente, sumidero, INFINITO, nivel, siguiente);
                if (enviado <= EPSILON) {
                    break;
                }
                if (enviado == INFINITO) {
                    throw new IllegalArgumentException(
                            "flujo no acotado: hay un camino de capacidad infinita");
                }
                total += enviado;
            }
        }
    }

    // --------------------------------------------------------------- resultados

    /**
     * Nodos alcanzables desde la fuente por aristas con residual positivo.
     *
     * @param fuente nodo fuente
     * @return el conjunto de nodos alcanzables
     */
    public Set<String> alcanzablesResidual(String fuente) {
        Set<String> visto = new HashSet<>();
        visto.add(fuente);
        Deque<String> cola = new ArrayDeque<>();
        cola.add(fuente);
        while (!cola.isEmpty()) {
            String u = cola.poll();
            for (Arista a : adyacencia.get(u)) {
                if (a.residual() > EPSILON && !visto.contains(a.getDestino())) {
                    visto.add(a.getDestino());
                    cola.add(a.getDestino());
                }
            }
        }
        return visto;
    }

    /**
     * Calcula el conjunto S y las aristas originales que salen de S. Debe
     * llamarse después de calcular el flujo máximo.
     *
     * @param fuente nodo fuente
     * @return el corte mínimo (conjunto S y aristas del corte)
     */
    public CorteMinimo corteMinimo(String fuente) {
        Set<String> s = alcanzablesResidual(fuente);
        List<AristaCorte> aristas = new ArrayList<>();
        for (String u : s) {
            for (Arista a : adyacencia.get(u)) {
                if (a.isOriginal() && a.getCapacidad() > EPSILON && !s.contains(a.getDestino())) {
                    aristas.add(new AristaCorte(u, a.getDestino(), a.getCapacidad()));
                }
            }
        }
        return new CorteMinimo(s, aristas);
    }

    /**
     * Flujo de cada arista original, sumando las aristas paralelas.
     *
     * @return mapa de {@code (origen, destino) -> flujo}
     */
    public Map<ParNodos, Double> flujosPorArista() {
        Map<ParNodos, Double> flujos = new HashMap<>();
        for (Map.Entry<String, List<Arista>> entrada : adyacencia.entrySet()) {
            String u = entrada.getKey();
            for (Arista a : entrada.getValue()) {
                if (a.isOriginal()) {
                    ParNodos clave = new ParNodos(u, a.getDestino());
                    flujos.merge(clave, a.getFlujo(), Double::sum);
                }
            }
        }
        return flujos;
    }

    /**
     * Capacidad residual de cada arista original.
     *
     * @return mapa de {@code (origen, destino) -> capacidad residual}
     */
    public Map<ParNodos, Double> capacidadesResiduales() {
        Map<ParNodos, Double> residuales = new HashMap<>();
        for (Map.Entry<String, List<Arista>> entrada : adyacencia.entrySet()) {
            String u = entrada.getKey();
            for (Arista a : entrada.getValue()) {
                if (a.isOriginal()) {
                    ParNodos clave = new ParNodos(u, a.getDestino());
                    residuales.merge(clave, a.residual(), Double::sum);
                }
            }
        }
        return residuales;
    }
}
