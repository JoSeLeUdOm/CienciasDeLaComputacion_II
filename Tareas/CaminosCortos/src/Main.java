// Programa de caminos mas cortos.
// Al ejecutar muestra: el grafo, y los resultados de Dijkstra y Bellman-Ford.
public class Main {

    // Nodo de inicio para ambos algoritmos
    static final String INICIO = "A";

    public static void main(String[] args) {
        Grafo grafo = new Grafo();
        Algoritmo_Dijkstra dijkstra = new Algoritmo_Dijkstra(grafo);
        BellmanFord bellmanFord = new BellmanFord(grafo);

        // 1. Representacion del grafo (nodos, aristas y matriz de adyacencia)
        grafo.ver();
        grafo.mostrarMatriz();

        // 2. Resultado de Dijkstra
        dijkstra.ejecutar(INICIO);

        // 3. Resultado de Bellman-Ford
        bellmanFord.ejecutar(INICIO);
    }
}
