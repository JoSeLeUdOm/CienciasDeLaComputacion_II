package controladores;

import modelos.Analisis;
import modelos.ComparacionEscenarios;
import modelos.Escenario;
import modelos.Escenarios;
import modelos.Propuesta;
import modelos.Recinto;
import modelos.Red;
import modelos.ResultadoAnalisis;
import util.Par;
import visualizacion.Graficos;
import visualizacion.Informes;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Modo consola: ejecuta el análisis completo sin interfaz gráfica.
 *
 * <p>Equivale al módulo {@code controladores/reporte_consola.py}. Genera un
 * reporte de texto y las figuras PNG en la carpeta de salida. Sirve para
 * obtener resultados en servidores sin pantalla.</p>
 */
public final class ReporteConsola {

    /** Clase de utilidades: no se instancia. */
    private ReporteConsola() {
    }

    /**
     * Analiza el recinto, evalúa las propuestas automáticas y guarda
     * {@code reporte.txt} y las figuras. Devuelve el texto del reporte.
     * Reproduce {@code generar_reporte}.
     *
     * @param rutaDatos      ruta del archivo JSON del recinto
     * @param carpetaSalida  carpeta donde guardar el reporte y las figuras
     * @param modo           "ingreso" o "evacuacion"
     * @param algoritmo      "dinic" o "edmonds_karp"
     * @return el texto del reporte generado
     */
    public static String generarReporte(Path rutaDatos, Path carpetaSalida, String modo,
                                         String algoritmo) {
        try {
            Files.createDirectories(carpetaSalida);
        } catch (IOException exc) {
            throw new UncheckedIOException(exc);
        }
        Recinto recinto = Red.cargarRecinto(rutaDatos);
        ResultadoAnalisis base = Analisis.analizar(recinto, modo, algoritmo);

        List<Par<Propuesta, ComparacionEscenarios>> evaluaciones = new ArrayList<>();
        for (Propuesta propuesta : Escenarios.generarPropuestas(base)) {
            Escenario escenario = Escenarios.crearEscenario(recinto, propuesta.getId());
            Escenarios.aplicarPropuesta(escenario, propuesta);
            ResultadoAnalisis finalAnalisis = Analisis.analizar(escenario.getRecinto(), modo, algoritmo);
            ComparacionEscenarios comparacion = Escenarios.comparar(base, finalAnalisis, "Base",
                    propuesta.getId());
            evaluaciones.add(new Par<>(propuesta, comparacion));
        }

        String texto = Informes.informeCompleto(base, null, evaluaciones);
        try {
            Files.writeString(carpetaSalida.resolve("reporte.txt"), texto, StandardCharsets.UTF_8);
        } catch (IOException exc) {
            throw new UncheckedIOException(exc);
        }
        // Figuras PNG (equivalen a graficos.guardar_png del original).
        final Recinto r = recinto;
        final ResultadoAnalisis b = base;
        Graficos.guardarPng(lienzo -> Graficos.dibujarPlano(lienzo, r),
                carpetaSalida.resolve("plano.png").toString());
        Graficos.guardarPng(lienzo -> Graficos.dibujarEnvolventes(lienzo, r, b.getZonas()),
                carpetaSalida.resolve("envolventes.png").toString());
        Graficos.guardarPng(lienzo -> Graficos.dibujarFlujo(lienzo, r, b),
                carpetaSalida.resolve("flujo.png").toString());
        Graficos.guardarPng(lienzo -> Graficos.dibujarConjunto(lienzo, r, b),
                carpetaSalida.resolve("conjunto.png").toString());
        List<ComparacionEscenarios> comparaciones = new ArrayList<>();
        for (Par<Propuesta, ComparacionEscenarios> par : evaluaciones) {
            comparaciones.add(par.getSegundo());
        }
        Graficos.guardarPng(lienzo -> Graficos.dibujarComparacion(lienzo, comparaciones),
                carpetaSalida.resolve("comparacion.png").toString(), 1430, 845);
        return texto;
    }
}
