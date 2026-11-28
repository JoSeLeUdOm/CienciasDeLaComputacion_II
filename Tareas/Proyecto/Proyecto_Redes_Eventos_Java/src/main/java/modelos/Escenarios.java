package modelos;

import util.Formato;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Escenarios: modificaciones del recinto, propuestas y comparación.
 *
 * <p>Equivale al módulo {@code modelos/escenario.py}. Un escenario es una copia
 * del recinto base más el registro de los cambios aplicados. Las modificaciones
 * nunca alteran el recinto base. Después de modificar, se vuelve a ejecutar el
 * análisis y se compara con el escenario original.</p>
 *
 * <pre>Porcentaje de mejora = ((flujo final - flujo inicial) / flujo inicial) x 100</pre>
 */
public final class Escenarios {

    /** Ancho objetivo al ampliar los pasos del corte (m). */
    public static final double ANCHO_PROPUESTA_M = 5.0;
    /** Metros que se suman a los caminos de una puerta saturada. */
    public static final double REFUERZO_ACCESO_M = 2.0;

    /** Clase de utilidades: no se instancia. */
    private Escenarios() {
    }

    /**
     * Crea un escenario a partir de una copia del recinto base.
     * Reproduce {@code crear_escenario}.
     *
     * @param recintoBase recinto base
     * @param nombre      nombre del escenario
     * @return el escenario creado
     */
    public static Escenario crearEscenario(Recinto recintoBase, String nombre) {
        return new Escenario(nombre, recintoBase.copiar());
    }

    /**
     * Variante con el nombre por defecto "Escenario modificado".
     *
     * @param recintoBase recinto base
     * @return el escenario creado
     */
    public static Escenario crearEscenario(Recinto recintoBase) {
        return crearEscenario(recintoBase, "Escenario modificado");
    }

    /** Exige que exista un camino entre a y b. Reproduce {@code _exigir_camino}. */
    private static Camino exigirCamino(Recinto recinto, String a, String b) {
        Camino camino = recinto.buscarCamino(a, b);
        if (camino == null) {
            throw new ErrorRecinto("no existe un camino entre " + a + " y " + b);
        }
        return camino;
    }

    /** Valida que un valor sea un número positivo. Reproduce {@code _validar_positivo}. */
    private static double validarPositivo(double valor, String que) {
        if (!(Double.isFinite(valor) && valor > 0)) {
            throw new ErrorRecinto(que + " debe ser un número positivo (recibido " + valor + ")");
        }
        return valor;
    }

    // ------------------------------------------------ modificaciones estructurales

    /**
     * Cambia el ancho de un camino; su capacidad se recalcula con C = A x D.
     * Reproduce {@code modificar_ancho_camino}.
     *
     * @param esc        escenario a modificar
     * @param a          un extremo del camino
     * @param b          el otro extremo del camino
     * @param anchoNuevoM nuevo ancho en metros
     */
    public static void modificarAnchoCamino(Escenario esc, String a, String b, double anchoNuevoM) {
        anchoNuevoM = validarPositivo(anchoNuevoM, "el ancho");
        Camino camino = exigirCamino(esc.getRecinto(), a, b);
        double anterior = camino.getAnchoM();
        camino.setAnchoM(anchoNuevoM);
        esc.getModificaciones().add("Ancho de " + camino.getOrigen() + "-" + camino.getDestino()
                + ": " + Formato.g(anterior) + " m -> " + Formato.g(anchoNuevoM) + " m");
    }

    /**
     * Fija la capacidad deseada (personas/s) ajustando el ancho equivalente.
     * Reproduce {@code modificar_capacidad_camino}.
     *
     * @param esc         escenario a modificar
     * @param a           un extremo del camino
     * @param b           el otro extremo del camino
     * @param capacidadPs capacidad deseada en personas/segundo
     */
    public static void modificarCapacidadCamino(Escenario esc, String a, String b, double capacidadPs) {
        capacidadPs = validarPositivo(capacidadPs, "la capacidad");
        Camino camino = exigirCamino(esc.getRecinto(), a, b);
        double anterior = esc.getRecinto().capacidadCamino(camino);
        camino.setAnchoM(capacidadPs / esc.getRecinto().getTasa());
        esc.getModificaciones().add(String.format(Locale.US,
                "Capacidad de %s-%s: %.2f -> %.2f p/s (ancho equivalente %.2f m)",
                camino.getOrigen(), camino.getDestino(), anterior, capacidadPs, camino.getAnchoM()));
    }

    /**
     * Agrega un camino nuevo al escenario. Reproduce {@code agregar_camino}.
     *
     * @param esc     escenario a modificar
     * @param origen  nodo de origen
     * @param destino nodo de destino
     * @param anchoM  ancho en metros
     * @param nota    nota (si está vacía se usa una por defecto)
     */
    public static void agregarCamino(Escenario esc, String origen, String destino,
                                     double anchoM, String nota) {
        String notaFinal = (nota != null && !nota.isEmpty()) ? nota : "camino agregado en simulación";
        esc.getRecinto().agregarCamino(origen, destino, validarPositivo(anchoM, "el ancho"), notaFinal);
        esc.getModificaciones().add("Camino nuevo " + origen + "-" + destino
                + " de " + Formato.g(anchoM) + " m");
    }

    /**
     * Variante sin nota de {@link #agregarCamino(Escenario, String, String, double, String)}.
     *
     * @param esc     escenario a modificar
     * @param origen  nodo de origen
     * @param destino nodo de destino
     * @param anchoM  ancho en metros
     */
    public static void agregarCamino(Escenario esc, String origen, String destino, double anchoM) {
        agregarCamino(esc, origen, destino, anchoM, "");
    }

    // --------------------------------------------------- modificaciones espaciales

    /** Intersección más cercana al punto dado, excluyendo un id. Reproduce {@code _punto_mas_cercano}. */
    private static String puntoMasCercano(Recinto recinto, double x, double y, String excluir) {
        String mejor = null;
        double mejorDistancia = Double.POSITIVE_INFINITY;
        for (Nodo n : recinto.intersecciones()) {
            if (n.getId().equals(excluir)) {
                continue;
            }
            double distancia = Math.hypot(n.getX() - x, n.getY() - y);
            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejor = n.getId();
            }
        }
        return mejor;
    }

    /**
     * Cambia la ubicación de una entrada o salida, con reconexión opcional.
     * Reproduce {@code mover_acceso}.
     *
     * <p>Las envolventes se recalculan solas porque los grupos referencian nodos
     * por id. Con {@code reconectar=true}, los caminos que unían el acceso con una
     * intersección pasan a unirlo con la intersección más cercana a la nueva
     * posición (conservan su ancho); si eso duplica un camino se conserva el más ancho.</p>
     *
     * @param esc        escenario a modificar
     * @param idAcceso   id del acceso a mover
     * @param x          nueva coordenada x
     * @param y          nueva coordenada y
     * @param reconectar si se debe reconectar a la intersección más cercana
     */
    public static void moverAcceso(Escenario esc, String idAcceso, double x, double y, boolean reconectar) {
        Recinto recinto = esc.getRecinto();
        Nodo nodo = recinto.getNodos().get(idAcceso);
        if (nodo == null || !nodo.getTipo().equals("acceso")) {
            throw new ErrorRecinto(idAcceso + " no es un acceso del recinto");
        }
        if (!(Double.isFinite(x) && Double.isFinite(y))) {
            throw new ErrorRecinto("las coordenadas deben ser números finitos");
        }
        String anterior = "(" + Formato.g(nodo.getX()) + ", " + Formato.g(nodo.getY()) + ")";
        nodo.setX(x);
        nodo.setY(y);
        StringBuilder texto = new StringBuilder(idAcceso + " movido de " + anterior
                + " a (" + Formato.g(x) + ", " + Formato.g(y) + ")");
        if (reconectar) {
            String destino = puntoMasCercano(recinto, x, y, idAcceso);
            List<String> cambios = new ArrayList<>();
            // Se itera sobre una copia porque la lista de caminos puede modificarse.
            for (Camino camino : new ArrayList<>(recinto.getCaminos())) {
                if (!idAcceso.equals(camino.getOrigen()) && !idAcceso.equals(camino.getDestino())) {
                    continue;
                }
                String otro = camino.getOrigen().equals(idAcceso) ? camino.getDestino() : camino.getOrigen();
                if (!recinto.getNodos().get(otro).getTipo().equals("camino")
                        || otro.equals(destino) || destino == null) {
                    continue;
                }
                Camino existente = recinto.buscarCamino(idAcceso, destino);
                if (existente != null && existente != camino) {
                    existente.setAnchoM(Math.max(existente.getAnchoM(), camino.getAnchoM()));
                    recinto.getCaminos().remove(camino);
                } else {
                    camino.setOrigen(idAcceso);
                    camino.setDestino(destino);
                }
                cambios.add(idAcceso + "-" + otro + " -> " + idAcceso + "-" + destino);
            }
            if (!cambios.isEmpty()) {
                texto.append("; reconectado: ").append(String.join(", ", cambios));
            }
        }
        esc.getModificaciones().add(texto.toString());
    }

    // ------------------------------------------------------------------ propuestas

    /** Construye el cambio de ancho que amplía un cuello al ancho objetivo. */
    private static CambioAncho ampliar(Recinto recinto, Cuello cuello) {
        Camino camino = recinto.buscarCamino(cuello.getOrigen(), cuello.getDestino());
        return new CambioAncho(camino.getOrigen(), camino.getDestino(),
                Math.max(camino.getAnchoM(), ANCHO_PROPUESTA_M));
    }

    /** Construye los cambios que refuerzan los caminos de una puerta saturada. */
    private static List<CambioAncho> reforzar(Recinto recinto, String acceso) {
        List<CambioAncho> cambios = new ArrayList<>();
        for (Camino c : recinto.getCaminos()) {
            if (acceso.equals(c.getOrigen()) || acceso.equals(c.getDestino())) {
                cambios.add(new CambioAncho(c.getOrigen(), c.getDestino(),
                        c.getAnchoM() + REFUERZO_ACCESO_M));
            }
        }
        return cambios;
    }

    /**
     * Genera las propuestas automáticas sobre los cuellos de botella del análisis.
     * Reproduce {@code generar_propuestas}.
     *
     * @param analisis análisis del que se parten los cuellos
     * @return la lista de propuestas
     */
    public static List<Propuesta> generarPropuestas(ResultadoAnalisis analisis) {
        Recinto recinto = analisis.getRecinto();
        List<Cuello> pasos = new ArrayList<>();
        List<Cuello> puertas = new ArrayList<>();
        for (Cuello c : analisis.getCuellos()) {
            if (c.getTipo().equals("camino")) {
                pasos.add(c);
            } else if (c.getTipo().equals("acceso")) {
                puertas.add(c);
            }
        }
        List<Propuesta> propuestas = new ArrayList<>();

        if (!pasos.isEmpty()) {
            Cuello estrecho = pasos.get(0); // el cuello de menor capacidad
            List<CambioAncho> ampliarEstrecho = new ArrayList<>();
            ampliarEstrecho.add(ampliar(recinto, estrecho));
            propuestas.add(new Propuesta("P-ampliar-cuello",
                    "Ampliar el paso " + estrecho.getElemento() + " (el más estrecho del corte) a "
                            + Formato.g(ANCHO_PROPUESTA_M) + " m.", ampliarEstrecho));
            List<CambioAncho> ampliarTodos = new ArrayList<>();
            for (Cuello c : pasos) {
                ampliarTodos.add(ampliar(recinto, c));
            }
            propuestas.add(new Propuesta("P-ampliar-corte-completo",
                    "Ampliar todos los pasos del corte mínimo a " + Formato.g(ANCHO_PROPUESTA_M) + " m.",
                    ampliarTodos));
        }
        if (!puertas.isEmpty()) {
            String acceso = puertas.get(0).getElemento();
            propuestas.add(new Propuesta("P-reforzar-puerta",
                    "Ensanchar " + Formato.g(REFUERZO_ACCESO_M) + " m los caminos de la puerta saturada "
                            + acceso + ".", reforzar(recinto, acceso)));
        }
        if (!pasos.isEmpty() || !puertas.isEmpty()) {
            // Mapa (origen, destino) -> ancho, para fundir pasos y refuerzos sin duplicar.
            Map<String, CambioAncho> cambios = new LinkedHashMap<>();
            for (Cuello c : pasos) {
                CambioAncho cambio = ampliar(recinto, c);
                cambios.put(cambio.getA() + "\u0000" + cambio.getB(), cambio);
            }
            if (!puertas.isEmpty()) {
                for (CambioAncho cambio : reforzar(recinto, puertas.get(0).getElemento())) {
                    String clave = cambio.getA() + "\u0000" + cambio.getB();
                    double anchoPrevio = cambios.containsKey(clave) ? cambios.get(clave).getAncho() : 0.0;
                    cambios.put(clave, new CambioAncho(cambio.getA(), cambio.getB(),
                            Math.max(cambio.getAncho(), anchoPrevio)));
                }
            }
            propuestas.add(new Propuesta("P-combinada",
                    "Combinar la ampliación del corte completo con el refuerzo de la puerta saturada.",
                    new ArrayList<>(cambios.values())));
        }
        return propuestas;
    }

    /**
     * Aplica una propuesta al escenario (cada cambio de ancho) y registra la
     * descripción. Reproduce {@code aplicar_propuesta}.
     *
     * @param esc       escenario a modificar
     * @param propuesta propuesta a aplicar
     */
    public static void aplicarPropuesta(Escenario esc, Propuesta propuesta) {
        for (CambioAncho cambio : propuesta.getCambios()) {
            modificarAnchoCamino(esc, cambio.getA(), cambio.getB(), cambio.getAncho());
        }
        esc.getModificaciones().add("[Propuesta " + propuesta.getId() + "] " + propuesta.getDescripcion());
    }

    // ------------------------------------------------------------------ comparación

    /**
     * Porcentaje de mejora: {@code ((final - inicial) / inicial) x 100}. Con
     * flujo inicial 0 devuelve 0.0 si el final también es 0, y {@code null}
     * (indefinido) si el final es positivo. Reproduce {@code porcentaje_mejora}.
     *
     * @param flujoInicial flujo del escenario inicial
     * @param flujoFinal   flujo del escenario final
     * @return el porcentaje de mejora, o {@code null} si es indefinido
     */
    public static Double porcentajeMejora(double flujoInicial, double flujoFinal) {
        if (flujoInicial == 0) {
            return flujoFinal == 0 ? Double.valueOf(0.0) : null;
        }
        return (flujoFinal - flujoInicial) / flujoInicial * 100.0;
    }

    /**
     * Compara dos análisis (inicial y final). Reproduce {@code comparar}.
     *
     * @param inicial       análisis inicial
     * @param finalAnalisis análisis final
     * @param nombreInicial nombre del escenario inicial
     * @param nombreFinal   nombre del escenario final
     * @return la comparación de escenarios
     */
    public static ComparacionEscenarios comparar(ResultadoAnalisis inicial, ResultadoAnalisis finalAnalisis,
                                                 String nombreInicial, String nombreFinal) {
        return new ComparacionEscenarios(nombreInicial, nombreFinal,
                inicial.getValor(), finalAnalisis.getValor(),
                finalAnalisis.getValor() - inicial.getValor(),
                porcentajeMejora(inicial.getValor(), finalAnalisis.getValor()),
                new ArrayList<>(inicial.getCuellos()), new ArrayList<>(finalAnalisis.getCuellos()),
                inicial.getRecinto().capacidadTotalCaminos(),
                finalAnalisis.getRecinto().capacidadTotalCaminos());
    }

    /**
     * Variante con nombres "Base" y "Modificado" por defecto.
     *
     * @param inicial       análisis inicial
     * @param finalAnalisis análisis final
     * @return la comparación de escenarios
     */
    public static ComparacionEscenarios comparar(ResultadoAnalisis inicial,
                                                 ResultadoAnalisis finalAnalisis) {
        return comparar(inicial, finalAnalisis, "Base", "Modificado");
    }
}
