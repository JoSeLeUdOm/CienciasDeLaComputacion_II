package modelos;

import algoritmos.RedFlujo;
import util.Json;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Constantes y funciones de nivel de módulo del recinto y de su red de flujo.
 *
 * <p>Reúne lo que en {@code modelos/red.py} eran constantes y funciones sueltas
 * (lectura/escritura del recinto en JSON, construcción de la red de flujo y
 * cálculo de las capacidades de los accesos). Al no tener estado, se expone de
 * forma estática.</p>
 */
public final class Red {

    /** Nodo artificial fuente de la red de flujo. */
    public static final String FUENTE = "__FUENTE__";
    /** Nodo artificial sumidero de la red de flujo. */
    public static final String SUMIDERO = "__SUMIDERO__";

    /** Tipo de nodo: acceso (entrada/salida). */
    public static final String TIPO_ACCESO = "acceso";
    /** Tipo de nodo: zona interna. */
    public static final String TIPO_ZONA = "zona";
    /** Tipo de nodo: intersección o punto de conexión. */
    public static final String TIPO_CAMINO = "camino";

    /** Funciones válidas de un acceso. */
    public static final String[] FUNCIONES_ACCESO = {"entrada", "salida", "mixta"};
    /** Modos de análisis válidos. */
    public static final String[] MODOS = {"ingreso", "evacuacion"};
    /** Tasa de circulación por defecto (personas/s por metro; supuesto del dataset). */
    public static final double TASA_POR_DEFECTO = 1.1;

    /** Clase de utilidades: no se instancia. */
    private Red() {
    }

    // --------------------------------------------------------------- lectura / JSON

    /**
     * Lee la tasa D de los metadatos. Acepta el formato nuevo (p/s·m) o el
     * antiguo (p/min·m del dataset anterior). Reproduce {@code _leer_tasa}.
     *
     * @param meta metadatos del archivo
     * @return la tasa de circulación D
     */
    @SuppressWarnings("unchecked")
    private static double leerTasa(Map<String, Object> meta) {
        if (meta.containsKey("tasa_p_s_m")) {
            return Json.aDouble(meta.get("tasa_p_s_m"));
        }
        Object factor = meta.get("factor_capacidad");
        if (factor instanceof Map) {
            Object antigua = ((Map<String, Object>) factor).get("densidad_flujo_p_min_m");
            if (antigua != null) {
                return Json.aDouble(antigua) / 60.0;
            }
        }
        return TASA_POR_DEFECTO;
    }

    /** @return el valor de texto de la clave, o el valor por defecto si falta. */
    private static String texto(Map<String, Object> mapa, String clave, String porDefecto) {
        Object valor = mapa.get(clave);
        return (valor != null) ? valor.toString() : porDefecto;
    }

    /**
     * Construye un recinto a partir de la estructura JSON ya analizada.
     * Reproduce {@code recinto_desde_diccionario}.
     *
     * @param datos estructura JSON del recinto (mapa raíz)
     * @return el recinto construido y validado
     * @throws ErrorRecinto si faltan campos o los datos son inválidos
     */
    @SuppressWarnings("unchecked")
    public static Recinto recintoDesdeDiccionario(Map<String, Object> datos) {
        try {
            Map<String, Object> meta = (Map<String, Object>) exigir(datos, "meta");
            String nombre = meta.containsKey("nombre") ? texto(meta, "nombre", "Recinto")
                    : texto(meta, "name", "Recinto");
            Recinto recinto = new Recinto(nombre, leerTasa(meta), meta);

            for (Object elemento : (List<Object>) exigir(datos, "accesos")) {
                Map<String, Object> a = (Map<String, Object>) elemento;
                String modalidad = a.containsKey("modalidad") ? texto(a, "modalidad", "")
                        : texto(a, "tipo", "");
                recinto.agregarNodo(new Nodo(texto(a, "id", ""), Json.aDouble(exigir(a, "x")),
                        Json.aDouble(exigir(a, "y")), Red.TIPO_ACCESO, texto(a, "nombre", ""),
                        texto(a, "funcion", "mixta"), modalidad, 0));
            }
            for (Object elemento : (List<Object>) exigir(datos, "zonas_internas")) {
                Map<String, Object> z = (Map<String, Object>) elemento;
                int aforo = z.get("aforo") != null ? Json.aInt(z.get("aforo")) : 0;
                recinto.agregarNodo(new Nodo(texto(z, "id", ""), Json.aDouble(exigir(z, "x")),
                        Json.aDouble(exigir(z, "y")), Red.TIPO_ZONA, texto(z, "nombre", ""),
                        "", "", aforo));
            }
            for (Object elemento : (List<Object>) exigir(datos, "nodos_camino")) {
                Map<String, Object> c = (Map<String, Object>) elemento;
                recinto.agregarNodo(new Nodo(texto(c, "id", ""), Json.aDouble(exigir(c, "x")),
                        Json.aDouble(exigir(c, "y")), Red.TIPO_CAMINO, texto(c, "nombre", ""),
                        "", "", 0));
            }
            for (Object elemento : (List<Object>) exigir(datos, "caminos")) {
                Map<String, Object> c = (Map<String, Object>) elemento;
                recinto.agregarCamino(texto(c, "de", ""), texto(c, "a", ""),
                        Json.aDouble(exigir(c, "ancho_util_m")), texto(c, "nota", ""));
            }
            Object grupos = datos.get("grupos_captacion");
            if (grupos instanceof Map) {
                Object lista = ((Map<String, Object>) grupos).get("grupos");
                if (lista instanceof List) {
                    for (Object elemento : (List<Object>) lista) {
                        Map<String, Object> g = (Map<String, Object>) elemento;
                        List<String> puntos = new ArrayList<>();
                        for (Object p : (List<Object>) exigir(g, "puntos")) {
                            puntos.add(p.toString());
                        }
                        String idGrupo = texto(g, "id", "");
                        recinto.getGrupos().add(new GrupoCaptacion(idGrupo,
                                texto(g, "nombre", idGrupo), puntos));
                    }
                }
            }
            recinto.validar();
            return recinto;
        } catch (ErrorRecinto exc) {
            throw exc;
        } catch (ClassCastException | NullPointerException exc) {
            throw new ErrorRecinto("datos del recinto inválidos: " + exc.getMessage());
        }
    }

    /** Devuelve el valor de la clave o lanza ErrorRecinto si falta (como el KeyError de Python). */
    private static Object exigir(Map<String, Object> mapa, String clave) {
        if (!mapa.containsKey(clave)) {
            throw new ErrorRecinto("falta el campo '" + clave + "' en el archivo del recinto");
        }
        return mapa.get(clave);
    }

    /**
     * Lee y valida un recinto desde un archivo JSON. Reproduce {@code cargar_recinto}.
     *
     * @param ruta ruta del archivo JSON
     * @return el recinto cargado
     * @throws ErrorRecinto si el archivo no existe o el JSON es inválido
     */
    @SuppressWarnings("unchecked")
    public static Recinto cargarRecinto(Path ruta) {
        String contenido;
        try {
            contenido = Files.readString(ruta, StandardCharsets.UTF_8);
        } catch (NoSuchFileException exc) {
            throw new ErrorRecinto("no existe el archivo: " + ruta);
        } catch (IOException exc) {
            throw new UncheckedIOException(exc);
        }
        Object datos;
        try {
            datos = Json.parse(contenido);
        } catch (RuntimeException exc) {
            throw new ErrorRecinto("JSON inválido en " + ruta.getFileName() + ": " + exc.getMessage());
        }
        if (!(datos instanceof Map)) {
            throw new ErrorRecinto("el archivo del recinto debe contener un objeto JSON");
        }
        return recintoDesdeDiccionario((Map<String, Object>) datos);
    }

    /**
     * Convierte un recinto a su estructura JSON. Reproduce {@code recinto_a_diccionario}.
     *
     * @param recinto recinto a serializar
     * @return la estructura JSON equivalente
     */
    public static Map<String, Object> recintoADiccionario(Recinto recinto) {
        Map<String, Object> meta = new LinkedHashMap<>(recinto.getMeta());
        meta.put("nombre", recinto.getNombre());
        meta.put("tasa_p_s_m", recinto.getTasa());
        meta.remove("factor_capacidad");

        List<Object> accesos = new ArrayList<>();
        for (Nodo n : recinto.accesos()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", n.getId());
            m.put("nombre", n.getNombre());
            m.put("x", n.getX());
            m.put("y", n.getY());
            m.put("modalidad", n.getModalidad());
            m.put("funcion", n.getFuncion());
            accesos.add(m);
        }
        List<Object> zonas = new ArrayList<>();
        for (Nodo n : recinto.zonas()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", n.getId());
            m.put("nombre", n.getNombre());
            m.put("x", n.getX());
            m.put("y", n.getY());
            m.put("aforo", n.getAforo());
            zonas.add(m);
        }
        List<Object> nodosCamino = new ArrayList<>();
        for (Nodo n : recinto.intersecciones()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", n.getId());
            m.put("x", n.getX());
            m.put("y", n.getY());
            nodosCamino.add(m);
        }
        List<Object> caminos = new ArrayList<>();
        for (Camino c : recinto.getCaminos()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("de", c.getOrigen());
            m.put("a", c.getDestino());
            m.put("ancho_util_m", c.getAnchoM());
            m.put("nota", c.getNota());
            caminos.add(m);
        }
        List<Object> grupos = new ArrayList<>();
        for (GrupoCaptacion g : recinto.getGrupos()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", g.getId());
            m.put("nombre", g.getNombre());
            m.put("puntos", new ArrayList<Object>(g.getPuntos()));
            grupos.add(m);
        }
        Map<String, Object> contenedorGrupos = new LinkedHashMap<>();
        contenedorGrupos.put("grupos", grupos);

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("meta", meta);
        resultado.put("accesos", accesos);
        resultado.put("zonas_internas", zonas);
        resultado.put("nodos_camino", nodosCamino);
        resultado.put("caminos", caminos);
        resultado.put("grupos_captacion", contenedorGrupos);
        return resultado;
    }

    /**
     * Guarda el recinto en un archivo JSON. Reproduce {@code guardar_recinto}.
     *
     * @param recinto recinto a guardar
     * @param ruta    ruta de destino
     */
    public static void guardarRecinto(Recinto recinto, Path ruta) {
        try {
            Files.writeString(ruta, Json.dumps(recintoADiccionario(recinto)), StandardCharsets.UTF_8);
        } catch (IOException exc) {
            throw new UncheckedIOException(exc);
        }
    }

    // ------------------------------------------------------------- red de flujo

    /**
     * Accesos que inyectan (ingreso) o reciben (evacuación) el flujo.
     * Reproduce {@code accesos_origen}.
     *
     * @param recinto recinto evaluado
     * @param modo    "ingreso" o "evacuacion"
     * @return las entradas (ingreso) o las salidas (evacuación)
     */
    public static List<Nodo> accesosOrigen(Recinto recinto, String modo) {
        return modo.equals("ingreso") ? recinto.entradas() : recinto.salidas();
    }

    /**
     * Construye la red de flujo a partir de los caminos físicos del recinto.
     *
     * <ul>
     *   <li>ingreso: FUENTE -&gt; entradas -&gt; caminos -&gt; zonas -&gt; SUMIDERO</li>
     *   <li>evacuacion: FUENTE -&gt; zonas -&gt; caminos -&gt; salidas -&gt; SUMIDERO</li>
     * </ul>
     *
     * <p>Cada camino se modela en ambos sentidos con capacidad C = A x D. La
     * puerta limita el flujo a la suma de las capacidades de sus caminos.</p>
     *
     * @param recinto recinto de origen
     * @param modo    "ingreso" o "evacuacion"
     * @return la red de flujo construida
     * @throws IllegalArgumentException si el modo es desconocido
     */
    public static RedFlujo construirRed(Recinto recinto, String modo) {
        if (!(modo.equals("ingreso") || modo.equals("evacuacion"))) {
            throw new IllegalArgumentException("modo desconocido: " + modo
                    + " (use ingreso, evacuacion)");
        }
        RedFlujo red = new RedFlujo();
        red.agregarNodo(FUENTE);
        red.agregarNodo(SUMIDERO);
        for (String n : recinto.getNodos().keySet()) {
            red.agregarNodo(n);
        }
        for (Camino c : recinto.getCaminos()) {
            double cap = recinto.capacidadCamino(c);
            red.agregarArista(c.getOrigen(), c.getDestino(), cap);
            red.agregarArista(c.getDestino(), c.getOrigen(), cap);
        }
        for (Nodo acceso : accesosOrigen(recinto, modo)) {
            double cap = recinto.capacidadAcceso(acceso.getId());
            if (modo.equals("ingreso")) {
                red.agregarArista(FUENTE, acceso.getId(), cap);
            } else {
                red.agregarArista(acceso.getId(), SUMIDERO, cap);
            }
        }
        for (Nodo zona : recinto.zonas()) {
            if (modo.equals("ingreso")) {
                red.agregarArista(zona.getId(), SUMIDERO, RedFlujo.INFINITO);
            } else {
                red.agregarArista(FUENTE, zona.getId(), RedFlujo.INFINITO);
            }
        }
        return red;
    }

    /**
     * Capacidad física de cada acceso que participa en el modo indicado.
     * Reproduce {@code capacidades_accesos}.
     *
     * @param recinto recinto evaluado
     * @param modo    "ingreso" o "evacuacion"
     * @return mapa de id de acceso -> capacidad
     */
    public static Map<String, Double> capacidadesAccesos(Recinto recinto, String modo) {
        Map<String, Double> resultado = new LinkedHashMap<>();
        for (Nodo a : accesosOrigen(recinto, modo)) {
            resultado.put(a.getId(), recinto.capacidadAcceso(a.getId()));
        }
        return resultado;
    }
}
