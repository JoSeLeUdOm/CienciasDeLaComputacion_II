// Algoritmo de Bellman-Ford: camino minimo desde un nodo (acepta pesos negativos)
public class BellmanFord {

    Grafo grafo;

    public BellmanFord(Grafo grafo) {
        this.grafo = grafo;
    }

    public void ejecutar(String inicio) {
        int s = grafo.nodos.indexOf(inicio);
        if (s == -1) {
            System.out.println("Ese nodo no existe.");
            return;
        }

        int n = grafo.nodos.size();
        int[] dist = new int[n];
        int[] previo = new int[n];

        for (int i = 0; i < n; i++) {
            dist[i] = Grafo.INF;
            previo[i] = -1;
        }
        dist[s] = 0;

        // se repite n-1 veces relajando todas las aristas
        for (int i = 1; i < n; i++) {
            for (Arista a : grafo.aristas) {
                int u = grafo.nodos.indexOf(a.origen);
                int v = grafo.nodos.indexOf(a.destino);
                if (dist[u] != Grafo.INF && dist[u] + a.peso < dist[v]) {
                    dist[v] = dist[u] + a.peso;
                    previo[v] = u;
                }
            }
        }

        // una vuelta mas para detectar ciclos negativos
        for (Arista a : grafo.aristas) {
            int u = grafo.nodos.indexOf(a.origen);
            int v = grafo.nodos.indexOf(a.destino);
            if (dist[u] != Grafo.INF && dist[u] + a.peso < dist[v]) {
                System.out.println("Hay un ciclo de peso negativo, no hay camino minimo definido.");
                return;
            }
        }

        System.out.println("\n--- Resultado Bellman-Ford desde " + inicio + " ---");
        grafo.mostrarResultados(s, dist, previo);
    }
}
