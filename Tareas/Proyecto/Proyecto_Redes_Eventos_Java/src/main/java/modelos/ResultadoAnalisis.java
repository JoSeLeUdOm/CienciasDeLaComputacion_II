package modelos;

import algoritmos.ParNodos;
import algoritmos.ResultadoFlujo;

import java.util.List;
import java.util.Map;

/**
 * Resultado completo del análisis del recinto: zonas de influencia, flujo
 * máximo, verificación cruzada, cuellos de botella e integración espacial.
 *
 * <p>Equivale a la dataclass {@code ResultadoAnalisis} de
 * {@code modelos/analisis.py}.</p>
 */
public final class ResultadoAnalisis {

    /** Recinto analizado. */
    private final Recinto recinto;
    /** Modo de análisis ("ingreso" o "evacuacion"). */
    private final String modo;
    /** Algoritmo usado ("dinic" o "edmonds_karp"). */
    private final String algoritmo;
    /** Zonas de influencia calculadas. */
    private final List<ZonaInfluencia> zonas;
    /** Resultado del flujo máximo. */
    private final ResultadoFlujo flujo;
    /** Valor del flujo calculado con el otro algoritmo (verificación cruzada). */
    private final double flujoVerificacion;
    /** Cuellos de botella del corte mínimo. */
    private final List<Cuello> cuellos;
    /** Capacidad física de cada acceso que participa. */
    private final Map<String, Double> capacidadesAccesos;
    /** Flujo neto por camino (el signo indica el sentido origen -> destino). */
    private final Map<ParNodos, Double> flujoPorCamino;

    /**
     * Crea el resultado del análisis.
     *
     * @param recinto            recinto analizado
     * @param modo               modo de análisis
     * @param algoritmo          algoritmo usado
     * @param zonas              zonas de influencia
     * @param flujo              resultado del flujo máximo
     * @param flujoVerificacion  flujo con el otro algoritmo
     * @param cuellos            cuellos de botella
     * @param capacidadesAccesos capacidad de los accesos participantes
     * @param flujoPorCamino     flujo neto por camino
     */
    public ResultadoAnalisis(Recinto recinto, String modo, String algoritmo,
                             List<ZonaInfluencia> zonas, ResultadoFlujo flujo, double flujoVerificacion,
                             List<Cuello> cuellos, Map<String, Double> capacidadesAccesos,
                             Map<ParNodos, Double> flujoPorCamino) {
        this.recinto = recinto;
        this.modo = modo;
        this.algoritmo = algoritmo;
        this.zonas = zonas;
        this.flujo = flujo;
        this.flujoVerificacion = flujoVerificacion;
        this.cuellos = cuellos;
        this.capacidadesAccesos = capacidadesAccesos;
        this.flujoPorCamino = flujoPorCamino;
    }

    /** @return el recinto analizado. */
    public Recinto getRecinto() {
        return recinto;
    }

    /** @return el modo de análisis. */
    public String getModo() {
        return modo;
    }

    /** @return el algoritmo usado. */
    public String getAlgoritmo() {
        return algoritmo;
    }

    /** @return las zonas de influencia. */
    public List<ZonaInfluencia> getZonas() {
        return zonas;
    }

    /** @return el resultado del flujo máximo. */
    public ResultadoFlujo getFlujo() {
        return flujo;
    }

    /** @return el flujo con el otro algoritmo. */
    public double getFlujoVerificacion() {
        return flujoVerificacion;
    }

    /** @return los cuellos de botella. */
    public List<Cuello> getCuellos() {
        return cuellos;
    }

    /** @return la capacidad de los accesos participantes. */
    public Map<String, Double> getCapacidadesAccesos() {
        return capacidadesAccesos;
    }

    /** @return el flujo neto por camino. */
    public Map<ParNodos, Double> getFlujoPorCamino() {
        return flujoPorCamino;
    }

    /**
     * Valor del flujo máximo (equivale a la propiedad {@code valor}).
     *
     * @return el valor del flujo máximo
     */
    public double getValor() {
        return flujo.getValor();
    }

    /**
     * Indica si ambos algoritmos (principal y verificación) coinciden.
     * Equivale a la propiedad {@code algoritmos_coinciden}.
     *
     * @return {@code true} si los valores coinciden dentro de la tolerancia
     */
    public boolean algoritmosCoinciden() {
        return Math.abs(flujo.getValor() - flujoVerificacion) < 1e-6;
    }
}
