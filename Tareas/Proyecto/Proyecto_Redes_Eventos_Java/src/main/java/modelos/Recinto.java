package modelos;

import algoritmos.Punto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plano del recinto: nodos, caminos, grupos de captación y tasa de circulación D.
 *
 * <p>Equivale a la clase {@code Recinto} de {@code modelos/red.py}. El recinto
 * es un plano 2D con nodos (accesos, zonas internas, intersecciones) unidos por
 * caminos con un ancho útil. La capacidad de cada camino se estima con el
 * modelo simplificado</p>
 *
 * <pre>    C = A x D</pre>
 *
 * <p>donde C es la capacidad (personas/segundo), A el ancho útil (m) y D la tasa
 * de circulación por metro de ancho. Es una estimación teórica; no predice el
 * comportamiento real de las personas. La red de flujo se construye solo a
 * partir de los caminos físicos: las envolventes convexas no intervienen en la
 * conectividad.</p>
 */
public final class Recinto {

    /** Nombre del recinto. */
    private String nombre;
    /** Tasa de circulación D (personas/s por metro de ancho). Mutable (se ajusta en la interfaz). */
    private double tasa;
    /** Metadatos originales del archivo JSON (se preservan al reescribir). */
    private Map<String, Object> meta;
    /** Nodos del recinto indexados por id, en orden de inserción. */
    private final Map<String, Nodo> nodos = new LinkedHashMap<>();
    /** Caminos físicos del recinto. */
    private final List<Camino> caminos = new ArrayList<>();
    /** Grupos de captación (definen las zonas de influencia). */
    private final List<GrupoCaptacion> grupos = new ArrayList<>();

    /**
     * Crea un recinto con nombre, tasa y metadatos.
     *
     * @param nombre nombre del recinto
     * @param tasa   tasa de circulación D
     * @param meta   metadatos del archivo (puede ser {@code null})
     */
    public Recinto(String nombre, double tasa, Map<String, Object> meta) {
        this.nombre = nombre;
        this.tasa = tasa;
        this.meta = (meta != null) ? meta : new LinkedHashMap<>();
    }

    /** Crea un recinto vacío con los valores por defecto. */
    public Recinto() {
        this("Recinto", Red.TASA_POR_DEFECTO, new LinkedHashMap<>());
    }

    // ----------------------------------------------------------------- acceso directo

    /** @return el nombre del recinto. */
    public String getNombre() {
        return nombre;
    }

    /**
     * Fija el nombre del recinto.
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return la tasa de circulación D. */
    public double getTasa() {
        return tasa;
    }

    /**
     * Fija la tasa de circulación D (recalcula todas las capacidades).
     *
     * @param tasa nueva tasa
     */
    public void setTasa(double tasa) {
        this.tasa = tasa;
    }

    /** @return los metadatos del recinto. */
    public Map<String, Object> getMeta() {
        return meta;
    }

    /** @return el mapa de nodos (id -> nodo), en orden de inserción. */
    public Map<String, Nodo> getNodos() {
        return nodos;
    }

    /** @return la lista de caminos del recinto. */
    public List<Camino> getCaminos() {
        return caminos;
    }

    /** @return la lista de grupos de captación. */
    public List<GrupoCaptacion> getGrupos() {
        return grupos;
    }

    // ----------------------------------------------------------------- consultas

    /**
     * Nodos de un tipo concreto, en orden de inserción.
     *
     * @param tipo tipo buscado ("acceso", "zona" o "camino")
     * @return la lista de nodos de ese tipo
     */
    public List<Nodo> nodosDeTipo(String tipo) {
        List<Nodo> resultado = new ArrayList<>();
        for (Nodo n : nodos.values()) {
            if (n.getTipo().equals(tipo)) {
                resultado.add(n);
            }
        }
        return resultado;
    }

    /** @return los accesos (entradas/salidas) del recinto. */
    public List<Nodo> accesos() {
        return nodosDeTipo(Red.TIPO_ACCESO);
    }

    /** @return las zonas internas del recinto. */
    public List<Nodo> zonas() {
        return nodosDeTipo(Red.TIPO_ZONA);
    }

    /** @return las intersecciones (nodos de camino) del recinto. */
    public List<Nodo> intersecciones() {
        return nodosDeTipo(Red.TIPO_CAMINO);
    }

    /**
     * Accesos que permiten ingresar (función "entrada" o "mixta").
     *
     * @return la lista de entradas
     */
    public List<Nodo> entradas() {
        List<Nodo> resultado = new ArrayList<>();
        for (Nodo a : accesos()) {
            if (a.getFuncion().equals("entrada") || a.getFuncion().equals("mixta")) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Accesos que permiten salir (función "salida" o "mixta").
     *
     * @return la lista de salidas
     */
    public List<Nodo> salidas() {
        List<Nodo> resultado = new ArrayList<>();
        for (Nodo a : accesos()) {
            if (a.getFuncion().equals("salida") || a.getFuncion().equals("mixta")) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Coordenadas de todos los nodos (id -> punto).
     *
     * @return el mapa de coordenadas
     */
    public Map<String, Punto> coordenadas() {
        Map<String, Punto> coords = new LinkedHashMap<>();
        for (Map.Entry<String, Nodo> entrada : nodos.entrySet()) {
            coords.put(entrada.getKey(), entrada.getValue().coordenadas());
        }
        return coords;
    }

    /**
     * Nombre legible de un nodo para los informes, incluyendo FUENTE/SUMIDERO.
     *
     * @param idNodo id del nodo (o FUENTE/SUMIDERO)
     * @return el nombre a mostrar
     */
    public String nombreDe(String idNodo) {
        if (idNodo.equals(Red.FUENTE)) {
            return "FUENTE";
        }
        if (idNodo.equals(Red.SUMIDERO)) {
            return "SUMIDERO";
        }
        Nodo n = nodos.get(idNodo);
        if (n != null && n.getNombre() != null && !n.getNombre().isEmpty()) {
            return idNodo + " (" + n.getNombre() + ")";
        }
        return idNodo;
    }

    /**
     * Busca el camino (no dirigido) entre dos nodos.
     *
     * @param a un extremo
     * @param b el otro extremo
     * @return el camino encontrado, o {@code null} si no existe
     */
    public Camino buscarCamino(String a, String b) {
        for (Camino c : caminos) {
            if ((c.getOrigen().equals(a) && c.getDestino().equals(b))
                    || (c.getOrigen().equals(b) && c.getDestino().equals(a))) {
                return c;
            }
        }
        return null;
    }

    /**
     * Capacidad de un camino: C = A x D, en personas/segundo.
     *
     * @param camino camino evaluado
     * @return su capacidad
     */
    public double capacidadCamino(Camino camino) {
        return camino.getAnchoM() * tasa;
    }

    /**
     * Capacidad equivalente a un ancho dado: ancho x D.
     *
     * @param anchoM ancho en metros
     * @return la capacidad correspondiente
     */
    public double capacidadPorAncho(double anchoM) {
        return anchoM * tasa;
    }

    /**
     * Suma de las capacidades de todos los caminos.
     *
     * @return la capacidad total de los caminos
     */
    public double capacidadTotalCaminos() {
        double total = 0.0;
        for (Camino c : caminos) {
            total += capacidadCamino(c);
        }
        return total;
    }

    /**
     * Capacidad de un acceso: suma de las capacidades de los caminos conectados.
     *
     * @param idAcceso id del acceso
     * @return la capacidad del acceso
     */
    public double capacidadAcceso(String idAcceso) {
        double total = 0.0;
        for (Camino c : caminos) {
            if (idAcceso.equals(c.getOrigen()) || idAcceso.equals(c.getDestino())) {
                total += capacidadCamino(c);
            }
        }
        return total;
    }

    // ------------------------------------------------------------- modificaciones

    /**
     * Agrega un nodo al recinto.
     *
     * @param nodo nodo a agregar
     * @throws ErrorRecinto si ya existe un nodo con el mismo id
     */
    public void agregarNodo(Nodo nodo) {
        if (nodos.containsKey(nodo.getId())) {
            throw new ErrorRecinto("el nodo " + nodo.getId() + " ya existe");
        }
        nodos.put(nodo.getId(), nodo);
    }

    /**
     * Agrega un camino entre dos nodos existentes.
     *
     * @param origen  nodo de origen
     * @param destino nodo de destino
     * @param anchoM  ancho útil en metros (debe ser positivo)
     * @param nota    nota descriptiva
     * @return el camino creado
     * @throws ErrorRecinto si los nodos no existen, coinciden, el ancho es
     *                      inválido o el camino ya existe
     */
    public Camino agregarCamino(String origen, String destino, double anchoM, String nota) {
        if (!nodos.containsKey(origen)) {
            throw new ErrorRecinto("el nodo " + origen + " no existe");
        }
        if (!nodos.containsKey(destino)) {
            throw new ErrorRecinto("el nodo " + destino + " no existe");
        }
        if (origen.equals(destino)) {
            throw new ErrorRecinto("un camino no puede unir un nodo consigo mismo");
        }
        if (!(Double.isFinite(anchoM) && anchoM > 0)) {
            throw new ErrorRecinto("el ancho debe ser un número positivo (recibido " + anchoM + ")");
        }
        if (buscarCamino(origen, destino) != null) {
            throw new ErrorRecinto("ya existe un camino entre " + origen + " y " + destino);
        }
        Camino camino = new Camino(origen, destino, anchoM, nota);
        caminos.add(camino);
        return camino;
    }

    /**
     * Copia profunda del recinto (equivale a {@code copy.deepcopy}). Se usa para
     * crear escenarios sin alterar el recinto base.
     *
     * @return una copia independiente del recinto
     */
    public Recinto copiar() {
        Recinto copia = new Recinto(nombre, tasa, new LinkedHashMap<>(meta));
        for (Nodo n : nodos.values()) {
            copia.nodos.put(n.getId(), n.copiar());
        }
        for (Camino c : caminos) {
            copia.caminos.add(c.copiar());
        }
        for (GrupoCaptacion g : grupos) {
            copia.grupos.add(g.copiar());
        }
        return copia;
    }

    // ---------------------------------------------------------------- validación

    /**
     * Valida la coherencia de los datos del recinto.
     *
     * @throws ErrorRecinto si los datos son inconsistentes
     */
    public void validar() {
        if (!(Double.isFinite(tasa) && tasa > 0)) {
            throw new ErrorRecinto("la tasa D debe ser positiva (recibida " + tasa + ")");
        }
        if (accesos().isEmpty()) {
            throw new ErrorRecinto("el recinto no tiene accesos");
        }
        if (zonas().isEmpty()) {
            throw new ErrorRecinto("el recinto no tiene zonas internas");
        }
        for (Nodo n : nodos.values()) {
            if (!(Double.isFinite(n.getX()) && Double.isFinite(n.getY()))) {
                throw new ErrorRecinto("coordenadas inválidas en " + n.getId());
            }
            if (n.getTipo().equals(Red.TIPO_ACCESO) && !esFuncionValida(n.getFuncion())) {
                throw new ErrorRecinto("función de acceso inválida en " + n.getId() + ": " + n.getFuncion());
            }
        }
        List<java.util.Set<String>> vistos = new ArrayList<>();
        for (Camino c : caminos) {
            for (String extremo : new String[] {c.getOrigen(), c.getDestino()}) {
                if (!nodos.containsKey(extremo)) {
                    throw new ErrorRecinto("el camino " + c.getOrigen() + "-" + c.getDestino()
                            + " usa un nodo inexistente: " + extremo);
                }
            }
            if (c.getOrigen().equals(c.getDestino())) {
                throw new ErrorRecinto("camino de un nodo a sí mismo: " + c.getOrigen());
            }
            if (!(Double.isFinite(c.getAnchoM()) && c.getAnchoM() > 0)) {
                throw new ErrorRecinto("ancho inválido en el camino " + c.getOrigen() + "-"
                        + c.getDestino() + ": " + c.getAnchoM());
            }
            java.util.Set<String> clave = c.clave();
            if (vistos.contains(clave)) {
                throw new ErrorRecinto("camino duplicado entre " + c.getOrigen() + " y " + c.getDestino());
            }
            vistos.add(clave);
        }
        for (GrupoCaptacion g : grupos) {
            for (String p : g.getPuntos()) {
                if (!nodos.containsKey(p)) {
                    throw new ErrorRecinto("el grupo " + g.getId() + " usa un nodo inexistente: " + p);
                }
            }
        }
    }

    /** @return {@code true} si la función de acceso es "entrada", "salida" o "mixta". */
    private static boolean esFuncionValida(String funcion) {
        for (String f : Red.FUNCIONES_ACCESO) {
            if (f.equals(funcion)) {
                return true;
            }
        }
        return false;
    }
}
