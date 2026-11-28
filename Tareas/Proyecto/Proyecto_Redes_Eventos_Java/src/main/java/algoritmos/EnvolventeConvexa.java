package algoritmos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Envolvente convexa por cadena monótona (Monotone Chain, de Andrew).
 *
 * <p>Pasos del algoritmo (O(n log n), dominado por el ordenamiento):</p>
 * <ol>
 *   <li>ordenar los puntos por (x, y) y eliminar duplicados,</li>
 *   <li>construir la cadena inferior de izquierda a derecha,</li>
 *   <li>construir la cadena superior de derecha a izquierda,</li>
 *   <li>unir ambas cadenas.</li>
 * </ol>
 *
 * <p>El resultado son los vértices en sentido antihorario, sin repetir el
 * primero. Los puntos colineales sobre un borde no se consideran vértices.
 * Este módulo no depende del resto del proyecto.</p>
 *
 * <p>Equivale al módulo {@code algoritmos/envolvente_convexa.py}. Al ser un
 * conjunto de utilidades geométricas sin estado, se expone como métodos
 * estáticos.</p>
 */
public final class EnvolventeConvexa {

    /** Tolerancia numérica para comparaciones geométricas (equivale a TOLERANCIA). */
    public static final double TOLERANCIA = 1e-9;

    /** Clase de utilidades: no se instancia. */
    private EnvolventeConvexa() {
    }

    /**
     * Producto cruz (OA x OB): {@code >0} giro antihorario, {@code <0} horario,
     * {@code 0} colineales.
     *
     * @param o vértice de referencia (origen de los dos vectores)
     * @param a extremo del primer vector
     * @param b extremo del segundo vector
     * @return el valor del producto cruz
     */
    public static double productoCruz(Punto o, Punto a, Punto b) {
        return (a.getX() - o.getX()) * (b.getY() - o.getY())
                - (a.getY() - o.getY()) * (b.getX() - o.getX());
    }

    /**
     * Convierte la entrada a una lista de puntos y valida que cada uno sea un
     * par de coordenadas finitas. Reproduce {@code normalizar_puntos}.
     *
     * <p>En Java la entrada ya es {@code List<Punto>}; aquí solo se comprueba
     * que las coordenadas sean finitas (ni infinito ni NaN).</p>
     *
     * @param puntos lista de puntos a validar
     * @return la misma lista de puntos (copia defensiva) ya validada
     * @throws IllegalArgumentException si algún punto tiene coordenadas no finitas
     */
    public static List<Punto> normalizarPuntos(List<Punto> puntos) {
        List<Punto> resultado = new ArrayList<>();
        for (Punto p : puntos) {
            if (!(Double.isFinite(p.getX()) && Double.isFinite(p.getY()))) {
                throw new IllegalArgumentException("punto con coordenadas no finitas: " + p);
            }
            resultado.add(p);
        }
        return resultado;
    }

    /**
     * Ordena por (x, y) y elimina duplicados. Reproduce
     * {@code sorted(set(puntos))} de Python usando un {@link TreeSet} con el
     * orden natural de {@link Punto}.
     *
     * @param puntos puntos a ordenar
     * @return lista ordenada y sin repetidos
     */
    public static List<Punto> ordenarPuntos(List<Punto> puntos) {
        return new ArrayList<>(new TreeSet<>(puntos));
    }

    /**
     * Construye una cadena que solo gira a la izquierda sobre los puntos
     * recibidos (parte compartida por la cadena inferior y la superior).
     *
     * @param puntosOrdenados puntos ya ordenados por los que avanza la cadena
     * @return la cadena resultante
     */
    private static List<Punto> construirCadena(List<Punto> puntosOrdenados) {
        List<Punto> cadena = new ArrayList<>();
        for (Punto p : puntosOrdenados) {
            // Se descartan los últimos puntos mientras el giro no sea antihorario.
            while (cadena.size() >= 2
                    && productoCruz(cadena.get(cadena.size() - 2),
                                    cadena.get(cadena.size() - 1), p) <= 0) {
                cadena.remove(cadena.size() - 1);
            }
            cadena.add(p);
        }
        return cadena;
    }

    /**
     * Parte inferior de la envolvente (recorrido de izquierda a derecha).
     *
     * @param puntosOrdenados puntos ya ordenados
     * @return la cadena inferior
     */
    public static List<Punto> construirCadenaInferior(List<Punto> puntosOrdenados) {
        return construirCadena(puntosOrdenados);
    }

    /**
     * Parte superior de la envolvente (recorrido de derecha a izquierda).
     *
     * @param puntosOrdenados puntos ya ordenados
     * @return la cadena superior
     */
    public static List<Punto> construirCadenaSuperior(List<Punto> puntosOrdenados) {
        List<Punto> invertidos = new ArrayList<>(puntosOrdenados);
        Collections.reverse(invertidos);
        return construirCadena(invertidos);
    }

    /**
     * Une ambas cadenas; el último punto de cada una es el primero de la otra,
     * por lo que se descarta. Reproduce {@code unir_cadenas}.
     *
     * @param inferior cadena inferior
     * @param superior cadena superior
     * @return los vértices de la envolvente en sentido antihorario
     */
    public static List<Punto> unirCadenas(List<Punto> inferior, List<Punto> superior) {
        List<Punto> union = new ArrayList<>();
        union.addAll(inferior.subList(0, inferior.size() - 1));
        union.addAll(superior.subList(0, superior.size() - 1));
        return union;
    }

    /**
     * Vértices de la envolvente convexa en sentido antihorario. Con menos de 3
     * puntos distintos, o todos colineales, devuelve los extremos.
     *
     * @param puntos puntos de entrada
     * @return los vértices de la envolvente convexa
     */
    public static List<Punto> envolventeConvexa(List<Punto> puntos) {
        List<Punto> pts = ordenarPuntos(normalizarPuntos(puntos));
        if (pts.size() <= 2) {
            return pts;
        }
        List<Punto> inferior = construirCadenaInferior(pts);
        List<Punto> superior = construirCadenaSuperior(pts);
        return unirCadenas(inferior, superior);
    }

    // ---------------------------------------------------------------- utilidades

    /**
     * Segmentos que forman el polígono (cerrado si hay 3 o más vértices).
     *
     * @param vertices vértices del polígono
     * @return lista de segmentos que forman sus lados
     */
    public static List<Segmento> segmentosEnvolvente(List<Punto> vertices) {
        int n = vertices.size();
        List<Segmento> segmentos = new ArrayList<>();
        if (n < 2) {
            return segmentos;
        }
        if (n == 2) {
            segmentos.add(new Segmento(vertices.get(0), vertices.get(1)));
            return segmentos;
        }
        for (int i = 0; i < n; i++) {
            segmentos.add(new Segmento(vertices.get(i), vertices.get((i + 1) % n)));
        }
        return segmentos;
    }

    /**
     * Indica si el punto {@code p} está sobre el segmento {@code ab} (con
     * tolerancia numérica).
     *
     * @param p punto a comprobar
     * @param a extremo inicial del segmento
     * @param b extremo final del segmento
     * @return {@code true} si el punto cae sobre el segmento
     */
    public static boolean puntoEnSegmento(Punto p, Punto a, Punto b) {
        if (Math.abs(productoCruz(a, b, p)) > TOLERANCIA * Math.max(1.0, a.distancia(b))) {
            return false;
        }
        return Math.min(a.getX(), b.getX()) - TOLERANCIA <= p.getX()
                && p.getX() <= Math.max(a.getX(), b.getX()) + TOLERANCIA
                && Math.min(a.getY(), b.getY()) - TOLERANCIA <= p.getY()
                && p.getY() <= Math.max(a.getY(), b.getY()) + TOLERANCIA;
    }

    /**
     * Indica si el punto está dentro del polígono o sobre su borde (algoritmo
     * de trazado de rayos). Reproduce {@code punto_en_poligono}.
     *
     * @param p        punto a comprobar
     * @param poligono vértices del polígono
     * @return {@code true} si el punto está dentro o sobre el borde
     */
    public static boolean puntoEnPoligono(Punto p, List<Punto> poligono) {
        int n = poligono.size();
        if (n == 0) {
            return false;
        }
        if (n == 1) {
            return p.equals(poligono.get(0));
        }
        for (Segmento s : segmentosEnvolvente(poligono)) {
            if (puntoEnSegmento(p, s.getA(), s.getB())) {
                return true;
            }
        }
        if (n == 2) {
            return false;
        }
        boolean dentro = false;
        for (int i = 0; i < n; i++) {
            double x1 = poligono.get(i).getX();
            double y1 = poligono.get(i).getY();
            double x2 = poligono.get((i + 1) % n).getX();
            double y2 = poligono.get((i + 1) % n).getY();
            if ((y1 > p.getY()) != (y2 > p.getY())) {
                double xCorte = (x2 - x1) * (p.getY() - y1) / (y2 - y1) + x1;
                if (p.getX() < xCorte) {
                    dentro = !dentro;
                }
            }
        }
        return dentro;
    }

    /**
     * Etiqueta cada punto original respecto de la envolvente: {@code "vertice"},
     * {@code "borde"} (sobre un lado sin ser vértice), {@code "interior"} o
     * {@code "exterior"}. Reproduce {@code clasificar_puntos}.
     *
     * @param puntos   puntos a clasificar (en el mismo orden de entrada)
     * @param vertices vértices de la envolvente
     * @return lista de etiquetas, una por punto de entrada
     */
    public static List<String> clasificarPuntos(List<Punto> puntos, List<Punto> vertices) {
        Set<Punto> conjunto = new HashSet<>(vertices);
        List<Segmento> segmentos = segmentosEnvolvente(vertices);
        List<String> etiquetas = new ArrayList<>();
        for (Punto p : normalizarPuntos(puntos)) {
            if (conjunto.contains(p)) {
                etiquetas.add("vertice");
                continue;
            }
            boolean enBorde = false;
            for (Segmento s : segmentos) {
                if (puntoEnSegmento(p, s.getA(), s.getB())) {
                    enBorde = true;
                    break;
                }
            }
            if (enBorde) {
                etiquetas.add("borde");
            } else if (puntoEnPoligono(p, vertices)) {
                etiquetas.add("interior");
            } else {
                etiquetas.add("exterior");
            }
        }
        return etiquetas;
    }

    /**
     * Área del polígono por la fórmula del cordón (shoelace); {@code 0} si hay
     * menos de 3 vértices. Reproduce {@code area_poligono}.
     *
     * @param poligono vértices del polígono
     * @return el área del polígono
     */
    public static double areaPoligono(List<Punto> poligono) {
        int n = poligono.size();
        if (n < 3) {
            return 0.0;
        }
        double s = 0.0;
        for (int i = 0; i < n; i++) {
            double x1 = poligono.get(i).getX();
            double y1 = poligono.get(i).getY();
            double x2 = poligono.get((i + 1) % n).getX();
            double y2 = poligono.get((i + 1) % n).getY();
            s += x1 * y2 - x2 * y1;
        }
        return Math.abs(s) / 2.0;
    }

    /**
     * Centroide del polígono; promedio de los vértices si es degenerado.
     * Reproduce {@code centroide_poligono}.
     *
     * @param poligono vértices del polígono
     * @return el centroide
     * @throws IllegalArgumentException si el polígono no tiene vértices
     */
    public static Punto centroidePoligono(List<Punto> poligono) {
        int n = poligono.size();
        if (n == 0) {
            throw new IllegalArgumentException("polígono vacío");
        }
        double sumaX = 0.0;
        double sumaY = 0.0;
        for (Punto p : poligono) {
            sumaX += p.getX();
            sumaY += p.getY();
        }
        Punto promedio = new Punto(sumaX / n, sumaY / n);
        if (n < 3) {
            return promedio;
        }
        double a = 0.0;
        double cx = 0.0;
        double cy = 0.0;
        for (int i = 0; i < n; i++) {
            double x1 = poligono.get(i).getX();
            double y1 = poligono.get(i).getY();
            double x2 = poligono.get((i + 1) % n).getX();
            double y2 = poligono.get((i + 1) % n).getY();
            double cruz = x1 * y2 - x2 * y1;
            a += cruz;
            cx += (x1 + x2) * cruz;
            cy += (y1 + y2) * cruz;
        }
        a *= 0.5;
        if (Math.abs(a) < 1e-12) {
            return promedio;
        }
        return new Punto(cx / (6.0 * a), cy / (6.0 * a));
    }
}
