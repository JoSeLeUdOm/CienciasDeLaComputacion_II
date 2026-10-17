// Algoritmo de Dijkstra: camino minimo desde un nodo (solo pesos positivos).
// Usa la clase Grafo para compartir las mismas reglas de juego que Bellman-Ford.
public class Algoritmo_Dijkstra {

    Grafo grafo;

    public Algoritmo_Dijkstra(Grafo grafo) {
        this.grafo = grafo;
    }

    public void ejecutar(String inicio) {
        int s = grafo.nodos.indexOf(inicio);
        if (s == -1) {
            System.out.println("Ese nodo no existe.");
            return;
        }

        // Dijkstra solo es valido con pesos no negativos.
        // Si hay alguna arista negativa, no se ejecuta y se sugiere Bellman-Ford.
        Arista negativa = buscarAristaNegativa();
        if (negativa != null) {
            System.out.println("\n--- Resultado Dijkstra desde " + inicio + " ---");
            System.out.println("No se puede ejecutar Dijkstra: hay una arista con peso negativo ("
                    + negativa.origen + " -> " + negativa.destino + " con peso " + negativa.peso + ").");
            System.out.println("Dijkstra solo admite pesos no negativos. Usa Bellman-Ford para este grafo.");
            return;
        }

        int n = grafo.nodos.size();
        int[][] graph = grafo.matrizAdyacencia();

        int[] dist = new int[n];
        int[] previo = new int[n];
        boolean[] visitado = new boolean[n];

        for (int i = 0; i < n; i++) {
            dist[i] = Grafo.INF;
            previo[i] = -1;
            visitado[i] = false;
        }
        dist[s] = 0;

        // En cada vuelta se elige el nodo no visitado con menor distancia
        // y se relajan sus vecinos.
        for (int count = 0; count < n - 1; count++) {
            int u = minDistancia(dist, visitado, n);
            if (u == -1) {
                break; // no quedan nodos alcanzables
            }
            visitado[u] = true;

            for (int v = 0; v < n; v++) {
                if (!visitado[v]
                        && graph[u][v] != Grafo.INF
                        && dist[u] != Grafo.INF
                        && dist[u] + graph[u][v] < dist[v]) {
                    dist[v] = dist[u] + graph[u][v];
                    previo[v] = u;
                }
            }
        }

        System.out.println("\n--- Resultado Dijkstra desde " + inicio + " ---");
        grafo.mostrarResultados(s, dist, previo);
    }

    // Busca la primera arista con peso negativo. Devuelve null si todas son >= 0.
    private Arista buscarAristaNegativa() {
        for (Arista a : grafo.aristas) {
            if (a.peso < 0) {
                return a;
            }
        }
        return null;
    }

    // Devuelve el indice del nodo no visitado con la distancia minima.
    private int minDistancia(int[] dist, boolean[] visitado, int n) {
        int min = Grafo.INF;
        int minIndex = -1;
        for (int v = 0; v < n; v++) {
            if (!visitado[v] && dist[v] <= min) {
                min = dist[v];
                minIndex = v;
            }
        }
        return minIndex;
    }
}
