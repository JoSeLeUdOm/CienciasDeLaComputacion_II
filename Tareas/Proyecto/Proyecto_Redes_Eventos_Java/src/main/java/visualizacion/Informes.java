package visualizacion;

import modelos.Camino;
import modelos.CaminoUtilizado;
import modelos.ComparacionEscenarios;
import modelos.Cuello;
import modelos.Nodo;
import modelos.Propuesta;
import modelos.Recinto;
import modelos.ResultadoAnalisis;
import modelos.ZonaInfluencia;
import util.Formato;
import util.Par;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Texto de resultados (paneles de la interfaz, consola y reporte exportado).
 *
 * <p>Equivale al módulo {@code visualizacion/informes.py}. Solo formatea; no
 * calcula nada. Las capacidades y flujos se expresan en personas/segundo (p/s)
 * con su equivalente en personas/minuto (p/min).</p>
 */
public final class Informes {

    /** Nota de estimación que se incluye en el informe del recinto. */
    public static final String NOTA_ESTIMACION =
            "Nota: las capacidades son una estimación teórica C = A x D; "
                    + "no predicen el comportamiento real de las personas.";

    /** Clase de utilidades: no se instancia. */
    private Informes() {
    }

    /**
     * Formatea un valor de flujo como "{@code X.XX p/s (Y p/min)}".
     * Reproduce {@code formato_flujo}.
     *
     * @param valorPs valor en personas/segundo
     * @return el texto formateado
     */
    public static String formatoFlujo(double valorPs) {
        return String.format(Locale.US, "%.2f p/s (%s p/min)", valorPs, Formato.miles0(valorPs * 60));
    }

    /**
     * Formatea un porcentaje de mejora; indica si es indefinido (flujo inicial 0).
     * Reproduce {@code formato_porcentaje}.
     *
     * @param pct porcentaje ({@code null} si indefinido)
     * @return el texto formateado
     */
    public static String formatoPorcentaje(Double pct) {
        return pct == null ? "no definido (flujo inicial = 0)" : Formato.signo1(pct) + " %";
    }

    /** Título subrayado con guiones. Reproduce {@code _titulo}. */
    private static String titulo(String texto) {
        StringBuilder guiones = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            guiones.append('-');
        }
        return texto + "\n" + guiones;
    }

    /**
     * Informe de texto del recinto: resumen y capacidad de los caminos.
     * Reproduce {@code informe_recinto}.
     *
     * @param recinto recinto a describir
     * @return el informe del recinto
     */
    public static String informeRecinto(Recinto recinto) {
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo("RECINTO: " + recinto.getNombre()));
        lineas.add("Accesos: " + recinto.accesos().size() + " | Zonas internas: "
                + recinto.zonas().size() + " | Intersecciones: " + recinto.intersecciones().size()
                + " | Caminos: " + recinto.getCaminos().size());
        lineas.add("Tasa de circulación D = " + Formato.g(recinto.getTasa())
                + " p/s por metro de ancho");
        lineas.add(NOTA_ESTIMACION);
        lineas.add("");
        lineas.add("CAPACIDAD DE LOS CAMINOS  (C = A x D)");
        for (Camino c : recinto.getCaminos()) {
            double cap = recinto.capacidadCamino(c);
            lineas.add(String.format(Locale.US, "  %6s - %-6s A=%5.2f m  C=%6.2f p/s (%6.0f p/min)",
                    c.getOrigen(), c.getDestino(), c.getAnchoM(), cap, cap * 60));
        }
        return String.join("\n", lineas);
    }

    /**
     * Informe de texto de las zonas de influencia (envolvente convexa).
     * Reproduce {@code informe_envolventes}.
     *
     * @param zonas zonas de influencia
     * @return el informe de envolventes
     */
    public static String informeEnvolventes(List<ZonaInfluencia> zonas) {
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo("ZONAS DE INFLUENCIA (Monotone Chain)"));
        for (ZonaInfluencia z : zonas) {
            lineas.add("[" + z.getGrupoId() + "] " + z.getNombre());
            lineas.add("   puntos del grupo : " + String.join(", ", z.getPuntosIds()));
            StringBuilder vertices = new StringBuilder();
            for (int i = 0; i < z.getVertices().size(); i++) {
                if (i > 0) {
                    vertices.append("  ");
                }
                vertices.append(z.getVerticesIds().get(i)).append("(")
                        .append(Formato.g(z.getVertices().get(i).getX())).append(",")
                        .append(Formato.g(z.getVertices().get(i).getY())).append(")");
            }
            lineas.add("   vértices (antihorario): " + vertices);
            List<String> noVertices = new ArrayList<>();
            for (Map.Entry<String, String> entrada : z.getClasificacion().entrySet()) {
                if (!entrada.getValue().equals("vertice")) {
                    noVertices.add(entrada.getKey());
                }
            }
            lineas.add("   puntos no vértice: "
                    + (noVertices.isEmpty() ? "ninguno" : String.join(", ", noVertices)));
            lineas.add(String.format(Locale.US, "   área = %s m² | centroide = (%.1f, %.1f)",
                    Formato.miles1(z.getArea()), z.getCentroide().getX(), z.getCentroide().getY()));
            lineas.add("   nodos dentro del polígono (ajenos al grupo): "
                    + (z.getContenidosIds().isEmpty() ? "ninguno" : String.join(", ", z.getContenidosIds())));
        }
        lineas.add("");
        lineas.add("Las envolventes organizan espacialmente los accesos; la conectividad real "
                + "de la red proviene de los caminos físicos.");
        return String.join("\n", lineas);
    }

    /**
     * Informe de texto del flujo máximo. Reproduce {@code informe_flujo}.
     *
     * @param analisis resultado del análisis
     * @return el informe de flujo
     */
    public static String informeFlujo(ResultadoAnalisis analisis) {
        Recinto r = analisis.getRecinto();
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo("FLUJO MÁXIMO — modo " + analisis.getModo() + " — " + analisis.getAlgoritmo()));
        lineas.add("Flujo máximo: " + formatoFlujo(analisis.getValor()));
        String estado = analisis.algoritmosCoinciden() ? "coinciden" : "NO COINCIDEN";
        lineas.add(String.format(Locale.US,
                "Verificación con el otro algoritmo: %.2f p/s -> %s",
                analisis.getFlujoVerificacion(), estado));
        double total = 0.0;
        for (double v : analisis.getCapacidadesAccesos().values()) {
            total += v;
        }
        lineas.add("Capacidad de los accesos que participan: " + formatoFlujo(total));
        lineas.add("");
        lineas.add("CAPACIDAD Y FLUJO POR ACCESO");
        for (Nodo a : r.accesos()) {
            if (analisis.getCapacidadesAccesos().containsKey(a.getId())) {
                lineas.add(String.format(Locale.US, "  %-4s %-26s capacidad %6.2f p/s",
                        a.getId(), a.getNombre(), analisis.getCapacidadesAccesos().get(a.getId())));
            }
        }
        lineas.add("");
        lineas.add("CAMINOS MÁS UTILIZADOS (flujo neto / capacidad)");
        for (CaminoUtilizado cu : modelos.Analisis.caminosMasUtilizados(analisis)) {
            lineas.add(String.format(Locale.US, "  %6s - %-6s %6.2f / %5.2f p/s (%s)",
                    cu.getCamino().getOrigen(), cu.getCamino().getDestino(), cu.getFlujo(),
                    cu.getCapacidad(), Formato.porcentaje0(cu.getFlujo() / cu.getCapacidad(), 4)));
        }
        lineas.add("");
        lineas.add("FLUJO POR ZONA DE INFLUENCIA");
        for (ZonaInfluencia z : analisis.getZonas()) {
            lineas.add(String.format(Locale.US,
                    "  %-8s flujo %6.2f p/s (%s del total) | capacidad accesos %6.2f | uso %s",
                    z.getGrupoId(), z.getFlujoAccesos(), Formato.porcentaje0(z.getParticipacion(), 4),
                    z.getCapacidadAccesos(), Formato.porcentaje0(z.getUtilizacion(), 4)));
        }
        return String.join("\n", lineas);
    }

    /**
     * Informe de texto de los cuellos de botella (corte mínimo).
     * Reproduce {@code informe_cuellos}.
     *
     * @param analisis resultado del análisis
     * @return el informe de cuellos
     */
    public static String informeCuellos(ResultadoAnalisis analisis) {
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo("CUELLOS DE BOTELLA (corte mínimo)"));
        if (analisis.getCuellos().isEmpty()) {
            lineas.add("No hay aristas en el corte: el flujo máximo es 0 o la red no está conectada.");
            return String.join("\n", lineas);
        }
        double suma = 0.0;
        for (Cuello c : analisis.getCuellos()) {
            suma += c.getCapacidad();
        }
        lineas.add(String.format(Locale.US,
                "Suma de capacidades del corte = %.2f p/s = flujo máximo (%.2f p/s)",
                suma, analisis.getValor()));
        lineas.add("Conexiones críticas (de menor a mayor capacidad):");
        Recinto r = analisis.getRecinto();
        for (Cuello c : analisis.getCuellos()) {
            String tipo = c.getTipo().equals("acceso") ? "puerta saturada" : "paso físico";
            lineas.add(String.format(Locale.US,
                    "  %-26s -> %-26s cap %5.2f p/s | flujo %5.2f (%s) | %s",
                    r.nombreDe(c.getOrigen()), r.nombreDe(c.getDestino()), c.getCapacidad(),
                    c.getFlujo(), Formato.porcentaje0(c.utilizacion(), 4), tipo));
        }
        List<Par<String, List<String>>> dentro = new ArrayList<>();
        for (ZonaInfluencia z : analisis.getZonas()) {
            if (!z.getCuellosDentro().isEmpty()) {
                dentro.add(new Par<>(z.getGrupoId(), z.getCuellosDentro()));
            }
        }
        if (!dentro.isEmpty()) {
            lineas.add("");
            lineas.add("Cuellos ubicados dentro de zonas de influencia:");
            for (Par<String, List<String>> par : dentro) {
                lineas.add("  " + par.getPrimero() + ": " + String.join(", ", par.getSegundo()));
            }
        }
        lineas.add("El corte mínimo no es único; se muestra el más cercano a la fuente.");
        return String.join("\n", lineas);
    }

    /** Lista abreviada de cuellos "{elemento} (capacidad)". Reproduce {@code _lista_cuellos}. */
    private static String listaCuellos(List<Cuello> cuellos) {
        if (cuellos.isEmpty()) {
            return "ninguno";
        }
        List<String> partes = new ArrayList<>();
        for (Cuello c : cuellos) {
            partes.add(String.format(Locale.US, "%s (%.2f)", c.getElemento(), c.getCapacidad()));
        }
        return String.join(", ", partes);
    }

    /**
     * Informe de texto de la comparación de escenarios. Reproduce {@code informe_comparacion}.
     *
     * @param comp           comparación de escenarios
     * @param modificaciones modificaciones aplicadas (puede estar vacía)
     * @return el informe de comparación
     */
    public static String informeComparacion(ComparacionEscenarios comp, List<String> modificaciones) {
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo("COMPARACIÓN: " + comp.getNombreInicial() + " vs " + comp.getNombreFinal()));
        if (modificaciones != null && !modificaciones.isEmpty()) {
            lineas.add("Modificaciones aplicadas:");
            for (String m : modificaciones) {
                lineas.add("  - " + m);
            }
            lineas.add("");
        }
        lineas.add("Flujo máximo inicial : " + formatoFlujo(comp.getFlujoInicial()));
        lineas.add("Flujo máximo final   : " + formatoFlujo(comp.getFlujoFinal()));
        lineas.add(String.format(Locale.US, "Diferencia absoluta  : %s p/s (%s p/min)",
                Formato.signo2(comp.getDiferencia()), Formato.signoMiles0(comp.getDiferencia() * 60)));
        lineas.add("Porcentaje de mejora : " + formatoPorcentaje(comp.getPorcentaje()));
        lineas.add(String.format(Locale.US, "Capacidad total de caminos: %.1f -> %.1f p/s",
                comp.getCapacidadTotalInicial(), comp.getCapacidadTotalFinal()));
        lineas.add("Cuellos iniciales: " + listaCuellos(comp.getCuellosIniciales()));
        lineas.add("Cuellos finales  : " + listaCuellos(comp.getCuellosFinales()));
        return String.join("\n", lineas);
    }

    /**
     * Variante sin modificaciones de
     * {@link #informeComparacion(ComparacionEscenarios, List)}.
     *
     * @param comp comparación de escenarios
     * @return el informe de comparación
     */
    public static String informeComparacion(ComparacionEscenarios comp) {
        return informeComparacion(comp, new ArrayList<>());
    }

    /**
     * Informe de texto de las propuestas automáticas. Reproduce {@code informe_propuestas}.
     *
     * @param filas pares (propuesta, comparación)
     * @return el informe de propuestas
     */
    public static String informePropuestas(List<Par<Propuesta, ComparacionEscenarios>> filas) {
        List<String> lineas = new ArrayList<>();
        lineas.add(titulo("PROPUESTAS AUTOMÁTICAS SOBRE EL CORTE MÍNIMO"));
        if (filas.isEmpty()) {
            lineas.add("No hay propuestas: el análisis no encontró cuellos de botella.");
        }
        for (Par<Propuesta, ComparacionEscenarios> fila : filas) {
            Propuesta p = fila.getPrimero();
            ComparacionEscenarios c = fila.getSegundo();
            lineas.add("[" + p.getId() + "] " + p.getDescripcion());
            lineas.add(String.format(Locale.US, "    flujo %s | %s p/s | %s",
                    formatoFlujo(c.getFlujoFinal()), Formato.signo2(c.getDiferencia()),
                    formatoPorcentaje(c.getPorcentaje())));
            // Solo los tres primeros cuellos finales.
            List<Cuello> finales = c.getCuellosFinales();
            List<Cuello> primeros = finales.subList(0, Math.min(3, finales.size()));
            lineas.add("    cuellos finales: " + listaCuellos(primeros));
        }
        return String.join("\n", lineas);
    }

    /**
     * Informe completo: recinto, envolventes, flujo, cuellos, y opcionalmente
     * comparaciones y propuestas. Reproduce {@code informe_completo}.
     *
     * @param analisis      resultado del análisis
     * @param comparaciones comparaciones a incluir (puede ser {@code null})
     * @param propuestas    propuestas a incluir (puede estar vacía)
     * @return el informe completo con un salto de línea final
     */
    public static String informeCompleto(ResultadoAnalisis analisis,
                                         List<ComparacionEscenarios> comparaciones,
                                         List<Par<Propuesta, ComparacionEscenarios>> propuestas) {
        List<String> partes = new ArrayList<>();
        partes.add(informeRecinto(analisis.getRecinto()));
        partes.add(informeEnvolventes(analisis.getZonas()));
        partes.add(informeFlujo(analisis));
        partes.add(informeCuellos(analisis));
        if (comparaciones != null) {
            for (ComparacionEscenarios comp : comparaciones) {
                partes.add(informeComparacion(comp));
            }
        }
        if (propuestas != null && !propuestas.isEmpty()) {
            partes.add(informePropuestas(propuestas));
        }
        return String.join("\n\n", partes) + "\n";
    }

    /**
     * Variante solo con el análisis (sin comparaciones ni propuestas).
     *
     * @param analisis resultado del análisis
     * @return el informe completo
     */
    public static String informeCompleto(ResultadoAnalisis analisis) {
        return informeCompleto(analisis, null, null);
    }
}
