import java.util.ArrayList;

// Guarda los nodos y aristas, y tiene las operaciones de agregar, eliminar y modificar
public class Grafo {

    public static final int INF = Integer.MAX_VALUE;

    ArrayList<String> nodos = new ArrayList<>();
    ArrayList<Arista> aristas = new ArrayList<>();

    public Grafo() {
        cargarDatos();
    }

    // Datos de prueba cargados en el codigo
    private void cargarDatos() {
        nodos.add("A");
        nodos.add("B");
        nodos.add("C");
        nodos.add("D");
        nodos.add("E");

        aristas.add(new Arista("A", "B", 4));
        aristas.add(new Arista("A", "C", 2));
        aristas.add(new Arista("B", "C", 5));
        aristas.add(new Arista("B", "D", 10));
        aristas.add(new Arista("C", "E", 3));
        aristas.add(new Arista("E", "D", 4));
        aristas.add(new Arista("D", "A", 7));
    }

    public void ver() {
        System.out.println("\nNodos: " + nodos);
        System.out.println("Aristas:");
        if (aristas.isEmpty()) {
            System.out.println("  (no hay aristas)");
        }
        for (int i = 0; i < aristas.size(); i++) {
            Arista a = aristas.get(i);
            System.out.println("  " + (i + 1) + ". " + a.origen + " -> " + a.destino + " (peso " + a.peso + ")");
        }
    }

    // ---------- Agregar ----------

    public boolean agregarNodo(String nombre) {
        if (nombre.isEmpty() || nodos.contains(nombre)) {
            return false;
        }
        nodos.add(nombre);
        return true;
    }

    public boolean agregarArista(String origen, String destino, int peso) {
        if (!nodos.contains(origen) || !nodos.contains(destino)) {
            return false;
        }
        if (buscarArista(origen, destino) != null) {
            return false;
        }
        aristas.add(new Arista(origen, destino, peso));
        return true;
    }

    // ---------- Eliminar ----------

    public boolean eliminarNodo(String nombre) {
        if (!nodos.contains(nombre)) {
            return false;
        }
        nodos.remove(nombre);
        // tambien se borran las aristas que usaban ese nodo
        for (int i = aristas.size() - 1; i >= 0; i--) {
            Arista a = aristas.get(i);
            if (a.origen.equals(nombre) || a.destino.equals(nombre)) {
                aristas.remove(i);
            }
        }
        return true;
    }

    public boolean eliminarArista(String origen, String destino) {
        Arista a = buscarArista(origen, destino);
        if (a == null) {
            return false;
        }
        aristas.remove(a);
        return true;
    }

    // ---------- Modificar ----------

    public boolean modificarArista(String origen, String destino, int nuevoPeso) {
        Arista a = buscarArista(origen, destino);
        if (a == null) {
            return false;
        }
        a.peso = nuevoPeso;
        return true;
    }

    public Arista buscarArista(String origen, String destino) {
        for (Arista a : aristas) {
            if (a.origen.equals(origen) && a.destino.equals(destino)) {
                return a;
            }
        }
        return null;
    }

    // ---------- Matriz de adyacencia (compartida por los algoritmos) ----------

    // Construye la matriz de adyacencia a partir de los nodos y aristas actuales.
    // Un valor INF indica que no hay conexion directa entre dos nodos distintos.
    // La diagonal (de un nodo a si mismo) es 0.
    public int[][] matrizAdyacencia() {
        int n = nodos.size();
        int[][] m = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                m[i][j] = (i == j) ? 0 : INF;
            }
        }
        for (Arista a : aristas) {
            int u = nodos.indexOf(a.origen);
            int v = nodos.indexOf(a.destino);
            if (u != -1 && v != -1) {
                m[u][v] = a.peso;
            }
        }
        return m;
    }

    // Imprime la matriz de adyacencia de forma legible.
    public void mostrarMatriz() {
        int[][] m = matrizAdyacencia();
        int n = nodos.size();

        System.out.println("\n--- Matriz de adyacencia ---");
        System.out.print("     ");
        for (int j = 0; j < n; j++) {
            System.out.printf("%6s", nodos.get(j));
        }
        System.out.println();

        for (int i = 0; i < n; i++) {
            System.out.printf("%4s ", nodos.get(i));
            for (int j = 0; j < n; j++) {
                if (m[i][j] == INF) {
                    System.out.printf("%6s", "INF");
                } else {
                    System.out.printf("%6d", m[i][j]);
                }
            }
            System.out.println();
        }
    }

    // ---------- Mostrar resultados de los algoritmos ----------

    public void mostrarResultados(int s, int[] dist, int[] previo) {
        for (int i = 0; i < nodos.size(); i++) {
            if (i == s) {
                continue;
            }
            if (dist[i] == INF) {
                System.out.println(nodos.get(s) + " -> " + nodos.get(i) + ": no hay camino");
            } else {
                System.out.println(nodos.get(s) + " -> " + nodos.get(i) + ": distancia " + dist[i]
                        + ", camino: " + armarCamino(i, previo));
            }
        }
    }

    private String armarCamino(int destino, int[] previo) {
        if (previo[destino] == -1) {
            return nodos.get(destino);
        }
        return armarCamino(previo[destino], previo) + " -> " + nodos.get(destino);
    }
}
