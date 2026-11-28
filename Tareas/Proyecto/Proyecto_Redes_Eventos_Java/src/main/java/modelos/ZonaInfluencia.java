package modelos;

import algoritmos.Punto;
import algoritmos.Segmento;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Zona de influencia de un grupo de accesos, definida por su envolvente convexa.
 *
 * <p>Equivale a la dataclass {@code ZonaInfluencia} de {@code modelos/analisis.py}.
 * Reúne la geometría del grupo (puntos, vértices, segmentos, área, centroide) y
 * los resultados de su integración con el flujo (flujo que entra por sus
 * accesos, participación en el total, utilización y cuellos de botella
 * ubicados dentro del polígono).</p>
 */
public final class ZonaInfluencia {

    /** Identificador del grupo de captación. */
    private final String grupoId;
    /** Nombre descriptivo del grupo. */
    private final String nombre;
    /** Ids de los puntos del grupo. */
    private final List<String> puntosIds;
    /** Coordenadas de los puntos del grupo. */
    private final List<Punto> puntos;
    /** Vértices de la envolvente convexa (antihorario). */
    private final List<Punto> vertices;
    /** Ids de los vértices de la envolvente. */
    private final List<String> verticesIds;
    /** Segmentos (lados) del polígono. */
    private final List<Segmento> segmentos;
    /** Clasificación de cada punto del grupo: id -> vertice/borde/interior. */
    private final Map<String, String> clasificacion;
    /** Área del polígono (m²). */
    private final double area;
    /** Centroide del polígono. */
    private final Punto centroide;
    /** Nodos dentro del polígono que no pertenecen al grupo. */
    private final List<String> contenidosIds;
    /** Ids de los accesos del grupo. */
    private final List<String> accesosIds;

    // Campos que se completan al integrar con el flujo:
    /** Capacidad total de los accesos del grupo. */
    private double capacidadAccesos = 0.0;
    /** Flujo que entra por los accesos del grupo. */
    private double flujoAccesos = 0.0;
    /** Fracción del flujo total que corresponde a esta zona. */
    private double participacion = 0.0;
    /** Flujo dividido entre la capacidad de los accesos del grupo. */
    private double utilizacion = 0.0;
    /** Cuellos de botella ubicados dentro del polígono. */
    private final List<String> cuellosDentro = new ArrayList<>();

    /**
     * Crea una zona de influencia con su geometría.
     *
     * @param grupoId       id del grupo
     * @param nombre        nombre del grupo
     * @param puntosIds     ids de los puntos del grupo
     * @param puntos        coordenadas de los puntos del grupo
     * @param vertices      vértices de la envolvente
     * @param verticesIds   ids de los vértices
     * @param segmentos     segmentos del polígono
     * @param clasificacion clasificación de cada punto del grupo
     * @param area          área del polígono
     * @param centroide     centroide del polígono
     * @param contenidosIds nodos ajenos al grupo dentro del polígono
     * @param accesosIds    ids de los accesos del grupo
     */
    public ZonaInfluencia(String grupoId, String nombre, List<String> puntosIds, List<Punto> puntos,
                          List<Punto> vertices, List<String> verticesIds, List<Segmento> segmentos,
                          Map<String, String> clasificacion, double area, Punto centroide,
                          List<String> contenidosIds, List<String> accesosIds) {
        this.grupoId = grupoId;
        this.nombre = nombre;
        this.puntosIds = puntosIds;
        this.puntos = puntos;
        this.vertices = vertices;
        this.verticesIds = verticesIds;
        this.segmentos = segmentos;
        this.clasificacion = clasificacion;
        this.area = area;
        this.centroide = centroide;
        this.contenidosIds = contenidosIds;
        this.accesosIds = accesosIds;
    }

    /** @return el id del grupo. */
    public String getGrupoId() {
        return grupoId;
    }

    /** @return el nombre del grupo. */
    public String getNombre() {
        return nombre;
    }

    /** @return los ids de los puntos del grupo. */
    public List<String> getPuntosIds() {
        return puntosIds;
    }

    /** @return las coordenadas de los puntos del grupo. */
    public List<Punto> getPuntos() {
        return puntos;
    }

    /** @return los vértices de la envolvente. */
    public List<Punto> getVertices() {
        return vertices;
    }

    /** @return los ids de los vértices. */
    public List<String> getVerticesIds() {
        return verticesIds;
    }

    /** @return los segmentos del polígono. */
    public List<Segmento> getSegmentos() {
        return segmentos;
    }

    /** @return la clasificación de cada punto del grupo. */
    public Map<String, String> getClasificacion() {
        return clasificacion;
    }

    /** @return el área del polígono. */
    public double getArea() {
        return area;
    }

    /** @return el centroide del polígono. */
    public Punto getCentroide() {
        return centroide;
    }

    /** @return los nodos ajenos al grupo dentro del polígono. */
    public List<String> getContenidosIds() {
        return contenidosIds;
    }

    /** @return los ids de los accesos del grupo. */
    public List<String> getAccesosIds() {
        return accesosIds;
    }

    /** @return la capacidad total de los accesos del grupo. */
    public double getCapacidadAccesos() {
        return capacidadAccesos;
    }

    /**
     * Fija la capacidad total de los accesos.
     *
     * @param capacidadAccesos nueva capacidad
     */
    public void setCapacidadAccesos(double capacidadAccesos) {
        this.capacidadAccesos = capacidadAccesos;
    }

    /** @return el flujo que entra por los accesos del grupo. */
    public double getFlujoAccesos() {
        return flujoAccesos;
    }

    /**
     * Fija el flujo que entra por los accesos.
     *
     * @param flujoAccesos nuevo flujo
     */
    public void setFlujoAccesos(double flujoAccesos) {
        this.flujoAccesos = flujoAccesos;
    }

    /** @return la fracción del flujo total de esta zona. */
    public double getParticipacion() {
        return participacion;
    }

    /**
     * Fija la participación de la zona en el flujo total.
     *
     * @param participacion nueva participación
     */
    public void setParticipacion(double participacion) {
        this.participacion = participacion;
    }

    /** @return la utilización (flujo / capacidad de accesos). */
    public double getUtilizacion() {
        return utilizacion;
    }

    /**
     * Fija la utilización de la zona.
     *
     * @param utilizacion nueva utilización
     */
    public void setUtilizacion(double utilizacion) {
        this.utilizacion = utilizacion;
    }

    /** @return los cuellos de botella dentro del polígono. */
    public List<String> getCuellosDentro() {
        return cuellosDentro;
    }
}
