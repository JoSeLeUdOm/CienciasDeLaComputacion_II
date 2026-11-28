package modelos;

import algoritmos.AristaCorte;
import algoritmos.EnvolventeConvexa;
import algoritmos.FlujoMaximo;
import algoritmos.ParNodos;
import algoritmos.Punto;
import algoritmos.ResultadoFlujo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Análisis del recinto: integra la envolvente convexa y el flujo máximo.
 *
 * <p>Equivale al módulo {@code modelos/analisis.py}. Relación entre los dos
 * algoritmos:</p>
 * <ol>
 *   <li>Monotone Chain convierte cada grupo de captación en un polígono (zona de
 *       influencia) con área, centroide y los nodos del plano que contiene.</li>
 *   <li>La red de circulación se construye con los caminos físicos (no con las
 *       envolventes) y Dinic calcula el flujo máximo y el corte mínimo.</li>
 *   <li>Se cruzan ambos resultados: cuánto flujo entra por los accesos de cada
 *       zona, qué tan usada está su capacidad y qué cuellos de botella caen
 *       dentro de cada polígono.</li>
 * </ol>
 */
public final class Analisis {

    /** Clase de utilidades: no se instancia. */
    private Analisis() {
    }

    // ------------------------------------------------------- zonas de influencia

    /**
     * Aplica Monotone Chain a cada grupo de captación del recinto.
     * Reproduce {@code calcular_zonas_influencia}.
     *
     * @param recinto recinto evaluado
     * @return las zonas de influencia calculadas
     */
    public static List<ZonaInfluencia> calcularZonasInfluencia(Recinto recinto) {
        Map<String, Punto> coords = recinto.coordenadas();
        List<ZonaInfluencia> zonas = new ArrayList<>();
        for (GrupoCaptacion g : recinto.getGrupos()) {
            List<Punto> puntos = new ArrayList<>();
            for (String i : g.getPuntos()) {
                puntos.add(coords.get(i));
            }
            List<Punto> vertices = EnvolventeConvexa.envolventeConvexa(puntos);
            // Para cada coordenada, se guarda el primer id del grupo que la ocupa
            // (equivale a id_por_coord.setdefault del original).
            Map<Punto, String> idPorCoord = new LinkedHashMap<>();
            for (String i : g.getPuntos()) {
                idPorCoord.putIfAbsent(coords.get(i), i);
            }
            List<String> etiquetas = EnvolventeConvexa.clasificarPuntos(puntos, vertices);
            List<String> verticesIds = new ArrayList<>();
            for (Punto v : vertices) {
                verticesIds.add(idPorCoord.get(v));
            }
            // clasificacion: id del punto del grupo -> etiqueta (zip de g.puntos y etiquetas)
            Map<String, String> clasificacion = new LinkedHashMap<>();
            for (int k = 0; k < g.getPuntos().size(); k++) {
                clasificacion.put(g.getPuntos().get(k), etiquetas.get(k));
            }
            Set<String> miembros = new HashSet<>(g.getPuntos());
            // Nodos dentro del polígono que no pertenecen al grupo.
            List<String> contenidosIds = new ArrayList<>();
            for (Map.Entry<String, Punto> entrada : coords.entrySet()) {
                String i = entrada.getKey();
                if (!miembros.contains(i) && EnvolventeConvexa.puntoEnPoligono(entrada.getValue(), vertices)) {
                    contenidosIds.add(i);
                }
            }
            // Accesos del grupo.
            List<String> accesosIds = new ArrayList<>();
            for (String i : g.getPuntos()) {
                if (recinto.getNodos().get(i).getTipo().equals(Red.TIPO_ACCESO)) {
                    accesosIds.add(i);
                }
            }
            Punto centroide = vertices.isEmpty() ? new Punto(0.0, 0.0)
                    : EnvolventeConvexa.centroidePoligono(vertices);
            zonas.add(new ZonaInfluencia(g.getId(), g.getNombre(), new ArrayList<>(g.getPuntos()),
                    puntos, vertices, verticesIds, EnvolventeConvexa.segmentosEnvolvente(vertices),
                    clasificacion, EnvolventeConvexa.areaPoligono(vertices), centroide,
                    contenidosIds, accesosIds));
        }
        return zonas;
    }

    // ------------------------------------------------------------------- flujo

    /**
     * Clasifica una arista del corte como cuello de tipo "acceso" o "camino".
     * Reproduce {@code _clasificar_cuello}.
     */
    private static Cuello clasificarCuello(Recinto recinto, String origen, String destino,
                                           double capacidad, double flujo) {
        if (origen.equals(Red.FUENTE)) {
            return new Cuello(origen, destino, capacidad, flujo, "acceso", destino);
        }
        if (destino.equals(Red.SUMIDERO)) {
            return new Cuello(origen, destino, capacidad, flujo, "acceso", origen);
        }
        return new Cuello(origen, destino, capacidad, flujo, "camino", origen + "-" + destino);
    }

    /**
     * Aristas del corte mínimo como cuellos, de menor a mayor capacidad.
     * Reproduce {@code identificar_cuellos}.
     *
     * @param recinto recinto evaluado
     * @param flujo   resultado del flujo máximo
     * @return los cuellos de botella ordenados
     */
    public static List<Cuello> identificarCuellos(Recinto recinto, ResultadoFlujo flujo) {
        List<Cuello> cuellos = new ArrayList<>();
        for (AristaCorte arista : flujo.getAristasCorte()) {
            cuellos.add(clasificarCuello(recinto, arista.getOrigen(), arista.getDestino(),
                    arista.getCapacidad(), flujo.flujoDe(arista.getOrigen(), arista.getDestino())));
        }
        // Orden por (capacidad, origen, destino), igual que la clave de Python.
        cuellos.sort(Comparator.comparingDouble(Cuello::getCapacidad)
                .thenComparing(Cuello::getOrigen)
                .thenComparing(Cuello::getDestino));
        return cuellos;
    }

    /**
     * Flujo neto de cada camino: flujo(a-&gt;b) - flujo(b-&gt;a), con signo.
     * Reproduce {@code flujo_neto_por_camino}.
     *
     * @param recinto recinto evaluado
     * @param flujo   resultado del flujo máximo
     * @return mapa de (origen, destino) -> flujo neto
     */
    public static Map<ParNodos, Double> flujoNetoPorCamino(Recinto recinto, ResultadoFlujo flujo) {
        Map<ParNodos, Double> neto = new LinkedHashMap<>();
        for (Camino c : recinto.getCaminos()) {
            double valor = flujo.flujoDe(c.getOrigen(), c.getDestino())
                    - flujo.flujoDe(c.getDestino(), c.getOrigen());
            neto.put(new ParNodos(c.getOrigen(), c.getDestino()), valor);
        }
        return neto;
    }

    /**
     * Caminos con mayor flujo neto. Reproduce {@code caminos_mas_utilizados}.
     *
     * @param analisis resultado del análisis
     * @param cantidad número máximo de caminos a devolver
     * @return la lista de caminos más utilizados
     */
    public static List<CaminoUtilizado> caminosMasUtilizados(ResultadoAnalisis analisis, int cantidad) {
        List<CaminoUtilizado> filas = new ArrayList<>();
        for (Camino c : analisis.getRecinto().getCaminos()) {
            double f = Math.abs(analisis.getFlujoPorCamino()
                    .getOrDefault(new ParNodos(c.getOrigen(), c.getDestino()), 0.0));
            filas.add(new CaminoUtilizado(c, f, analisis.getRecinto().capacidadCamino(c)));
        }
        // Orden descendente por flujo (igual que sorted con clave -t[1]).
        filas.sort(Comparator.comparingDouble(CaminoUtilizado::getFlujo).reversed());
        return filas.subList(0, Math.min(cantidad, filas.size()));
    }

    /**
     * Variante con 6 caminos por defecto (igual que el valor por defecto de Python).
     *
     * @param analisis resultado del análisis
     * @return la lista de los 6 caminos más utilizados
     */
    public static List<CaminoUtilizado> caminosMasUtilizados(ResultadoAnalisis analisis) {
        return caminosMasUtilizados(analisis, 6);
    }

    // -------------------------------------------------------------- integración

    /**
     * Completa cada zona con el flujo que atraviesa sus accesos y los cuellos de
     * botella ubicados dentro de su polígono. Reproduce {@code integrar_zonas_y_flujo}.
     *
     * @param recinto recinto evaluado
     * @param zonas   zonas de influencia a completar
     * @param flujo   resultado del flujo máximo
     * @param cuellos cuellos de botella
     * @param modo    modo de análisis
     */
    public static void integrarZonasYFlujo(Recinto recinto, List<ZonaInfluencia> zonas,
                                           ResultadoFlujo flujo, List<Cuello> cuellos, String modo) {
        Map<String, Punto> coords = recinto.coordenadas();
        Map<String, Double> capacidades = Red.capacidadesAccesos(recinto, modo);
        for (ZonaInfluencia z : zonas) {
            for (String a : z.getAccesosIds()) {
                if (!capacidades.containsKey(a)) {
                    continue; // el acceso no participa en este modo
                }
                double contribucion = modo.equals("ingreso")
                        ? flujo.flujoDe(Red.FUENTE, a)
                        : flujo.flujoDe(a, Red.SUMIDERO);
                z.setFlujoAccesos(z.getFlujoAccesos() + contribucion);
                z.setCapacidadAccesos(z.getCapacidadAccesos() + capacidades.get(a));
            }
            z.setParticipacion(flujo.getValor() > 0 ? z.getFlujoAccesos() / flujo.getValor() : 0.0);
            z.setUtilizacion(z.getCapacidadAccesos() > 0
                    ? z.getFlujoAccesos() / z.getCapacidadAccesos() : 0.0);
            for (Cuello c : cuellos) {
                if (!c.getTipo().equals("camino")) {
                    continue;
                }
                Punto origen = coords.get(c.getOrigen());
                Punto destino = coords.get(c.getDestino());
                Punto puntoMedio = new Punto((origen.getX() + destino.getX()) / 2,
                        (origen.getY() + destino.getY()) / 2);
                if (EnvolventeConvexa.puntoEnPoligono(puntoMedio, z.getVertices())) {
                    z.getCuellosDentro().add(c.getElemento());
                }
            }
        }
    }

    /**
     * Ejecuta todo el análisis: zonas, flujo máximo, verificación cruzada,
     * cuellos de botella e integración espacial. Reproduce {@code analizar}.
     *
     * @param recinto   recinto a analizar
     * @param modo      "ingreso" o "evacuacion"
     * @param algoritmo "dinic" o "edmonds_karp"
     * @return el resultado completo del análisis
     * @throws IllegalArgumentException si el algoritmo es desconocido
     */
    public static ResultadoAnalisis analizar(Recinto recinto, String modo, String algoritmo) {
        if (!FlujoMaximo.ALGORITMOS.contains(algoritmo)) {
            throw new IllegalArgumentException("algoritmo desconocido: " + algoritmo
                    + " (use " + FlujoMaximo.ALGORITMOS + ")");
        }
        recinto.validar();
        List<ZonaInfluencia> zonas = calcularZonasInfluencia(recinto);
        ResultadoFlujo flujo = FlujoMaximo.calcularFlujoMaximo(Red.construirRed(recinto, modo),
                Red.FUENTE, Red.SUMIDERO, algoritmo);
        String otro = algoritmo.equals("dinic") ? "edmonds_karp" : "dinic";
        double verificacion = FlujoMaximo.calcularFlujoMaximo(Red.construirRed(recinto, modo),
                Red.FUENTE, Red.SUMIDERO, otro).getValor();
        List<Cuello> cuellos = identificarCuellos(recinto, flujo);
        integrarZonasYFlujo(recinto, zonas, flujo, cuellos, modo);
        return new ResultadoAnalisis(recinto, modo, algoritmo, zonas, flujo, verificacion, cuellos,
                Red.capacidadesAccesos(recinto, modo), flujoNetoPorCamino(recinto, flujo));
    }

    /**
     * Variante con modo "ingreso" y algoritmo "dinic" por defecto.
     *
     * @param recinto recinto a analizar
     * @return el resultado del análisis
     */
    public static ResultadoAnalisis analizar(Recinto recinto) {
        return analizar(recinto, "ingreso", "dinic");
    }
}
