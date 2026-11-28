package algoritmos;

/**
 * Punto del plano en dos dimensiones con coordenadas de tipo {@code double}.
 *
 * <p>Reemplaza a la tupla {@code Punto = Tuple[float, float]} del proyecto en
 * Python. Es inmutable y define igualdad y orden por valor (primero {@code x},
 * luego {@code y}), lo que permite usarlo como clave en conjuntos y mapas y
 * ordenarlo igual que {@code sorted(set(puntos))} de Python.</p>
 */
public final class Punto implements Comparable<Punto> {

    /** Coordenada horizontal (en metros en el contexto del recinto). */
    private final double x;
    /** Coordenada vertical (en metros en el contexto del recinto). */
    private final double y;

    /**
     * Crea un punto a partir de sus dos coordenadas.
     *
     * @param x coordenada horizontal
     * @param y coordenada vertical
     */
    public Punto(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** @return la coordenada horizontal del punto. */
    public double getX() {
        return x;
    }

    /** @return la coordenada vertical del punto. */
    public double getY() {
        return y;
    }

    /**
     * Distancia euclidiana entre este punto y otro.
     * Equivale a {@code math.dist(a, b)} de Python.
     *
     * @param otro punto de destino
     * @return distancia entre ambos puntos
     */
    public double distancia(Punto otro) {
        double dx = this.x - otro.x;
        double dy = this.y - otro.y;
        return Math.hypot(dx, dy);
    }

    /**
     * Igualdad por valor: dos puntos son iguales si comparten ambas coordenadas.
     * Imprescindible para que los puntos funcionen como elementos de conjuntos
     * (como el {@code set(puntos)} de Python).
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Punto)) {
            return false;
        }
        Punto otro = (Punto) objeto;
        return Double.compare(this.x, otro.x) == 0 && Double.compare(this.y, otro.y) == 0;
    }

    /** Código hash coherente con {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        long bitsX = Double.doubleToLongBits(x);
        long bitsY = Double.doubleToLongBits(y);
        int resultado = (int) (bitsX ^ (bitsX >>> 32));
        resultado = 31 * resultado + (int) (bitsY ^ (bitsY >>> 32));
        return resultado;
    }

    /**
     * Orden lexicográfico por {@code (x, y)}, igual que el orden natural de las
     * tuplas en Python. Se usa para ordenar los puntos antes de construir la
     * envolvente convexa.
     */
    @Override
    public int compareTo(Punto otro) {
        int comparacionX = Double.compare(this.x, otro.x);
        if (comparacionX != 0) {
            return comparacionX;
        }
        return Double.compare(this.y, otro.y);
    }

    /** Representación textual legible del punto. */
    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
