package controladores;

import interfaz.DatosModificacion;
import interfaz.OpcionEtiquetada;
import interfaz.OpcionesSimulacion;
import interfaz.Parametros;
import interfaz.VentanaPrincipal;
import modelos.Analisis;
import modelos.Camino;
import modelos.ComparacionEscenarios;
import modelos.Escenario;
import modelos.Escenarios;
import modelos.Nodo;
import modelos.Propuesta;
import modelos.Recinto;
import modelos.Red;
import modelos.ResultadoAnalisis;
import util.Formato;
import util.Par;
import visualizacion.Graficos;
import visualizacion.Informes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador de los botones de la interfaz.
 *
 * <p>Equivale a la clase {@code ButtonHandler} del proyecto en Python. Es el
 * intermediario entre la ventana y los módulos de procesamiento: recibe las
 * acciones del usuario, valida los datos, invoca los modelos/algoritmos, pide
 * dibujar las figuras y muestra resultados y mensajes. No implementa ningún
 * algoritmo.</p>
 */
public final class ButtonHandler {

    private final VentanaPrincipal ventana;
    private final Path rutaEjemplo;
    private Recinto recintoBase;
    private Escenario escenario;

    /**
     * Crea el controlador.
     *
     * @param ventana     ventana que gestiona
     * @param rutaEjemplo ruta del dataset de ejemplo
     */
    public ButtonHandler(VentanaPrincipal ventana, Path rutaEjemplo) {
        this.ventana = ventana;
        this.rutaEjemplo = rutaEjemplo;
    }

    /**
     * Ejecuta una acción capturando los errores esperados y mostrándolos al
     * usuario. Reproduce el decorador {@code _protegido} del original.
     *
     * @param accion acción a ejecutar de forma protegida
     */
    private void protegido(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException exc) {
            // ErrorRecinto es subclase de IllegalArgumentException, por lo que
            // ambos (errores esperados del recinto y validaciones) entran aquí.
            ventana.mostrarMensaje("error", "No se pudo completar la acción", exc.getMessage());
            ventana.establecerEstado("Error: " + exc.getMessage());
        } catch (RuntimeException exc) {
            ventana.mostrarMensaje("error", "Error inesperado",
                    exc.getClass().getSimpleName() + ": " + exc.getMessage());
            ventana.establecerEstado("Error inesperado.");
        }
    }

    // ------------------------------------------------------------------ carga

    /** Carga el dataset de ejemplo al iniciar si existe. Reproduce {@code cargar_recinto_inicial}. */
    public void cargarRecintoInicial() {
        if (Files.exists(rutaEjemplo)) {
            cargarEjemplo();
        } else {
            ventana.establecerEstado("Carga un recinto (JSON) para comenzar.");
        }
    }

    /** Botón "Cargar ejemplo". */
    public void cargarEjemplo() {
        protegido(() -> cargar(rutaEjemplo));
    }

    /** Botón "Cargar recinto (JSON)". */
    public void cargarArchivo() {
        protegido(() -> {
            String ruta = ventana.pedirArchivoJson(rutaEjemplo.getParent().toString());
            if (ruta != null) {
                cargar(Path.of(ruta));
            }
        });
    }

    /** Carga un recinto desde la ruta dada y actualiza la interfaz. Reproduce {@code _cargar}. */
    private void cargar(Path ruta) {
        recintoBase = Red.cargarRecinto(ruta);
        escenario = Escenarios.crearEscenario(recintoBase);
        ventana.establecerTasa(recintoBase.getTasa());
        dibujarPlano();
        ventana.mostrarTexto(Informes.informeRecinto(recintoBase));
        ventana.establecerEstado("Recinto cargado: " + ruta.getFileName());
    }

    // ---------------------------------------------------------------- apoyo

    /** Exige que haya un recinto cargado. Reproduce {@code _exigir_recinto}. */
    private void exigirRecinto() {
        if (recintoBase == null) {
            throw new IllegalArgumentException(
                    "Primero carga un recinto (botón «Cargar recinto» o «Cargar ejemplo»).");
        }
    }

    /** Valida los controles y aplica la tasa D a ambos recintos. Reproduce {@code _leer_parametros}. */
    private Parametros leerParametros() {
        Parametros p = ventana.leerParametros();
        double tasa;
        try {
            tasa = Double.parseDouble(p.getTasa().replace(",", "."));
        } catch (NumberFormatException exc) {
            throw new IllegalArgumentException(
                    "La tasa D debe ser un número (recibido «" + p.getTasa() + "»).");
        }
        if (!(tasa > 0) || Double.isInfinite(tasa)) {
            throw new IllegalArgumentException("La tasa D debe ser un número positivo y finito.");
        }
        recintoBase.setTasa(tasa);
        escenario.getRecinto().setTasa(tasa);
        return p;
    }

    /** Analiza el escenario actual con los parámetros de la interfaz. Reproduce {@code _analizar_actual}. */
    private ResultadoAnalisis analizarActual() {
        Parametros p = leerParametros();
        return Analisis.analizar(escenario.getRecinto(), p.getModo(), p.getAlgoritmo());
    }

    /** Analiza el recinto base con los parámetros de la interfaz. Reproduce {@code _analizar_base}. */
    private ResultadoAnalisis analizarBase() {
        Parametros p = leerParametros();
        return Analisis.analizar(recintoBase, p.getModo(), p.getAlgoritmo());
    }

    // ------------------------------------------------------------ dibujo

    /** Dibuja el plano del escenario actual. Reproduce {@code _dibujar_plano}. */
    private void dibujarPlano() {
        Recinto r = escenario.getRecinto();
        ventana.establecerDibujo("plano", lienzo -> Graficos.dibujarPlano(lienzo, r), true);
    }

    /** Dibuja las envolventes del escenario actual. Reproduce {@code _dibujar_envolventes}. */
    private void dibujarEnvolventes(List<modelos.ZonaInfluencia> zonas) {
        Recinto r = escenario.getRecinto();
        ventana.establecerDibujo("envolventes", lienzo -> Graficos.dibujarEnvolventes(lienzo, r, zonas), true);
    }

    /** Dibuja envolventes, vista conjunta y flujo; muestra la pestaña indicada. Reproduce {@code _dibujar_analisis}. */
    private void dibujarAnalisis(ResultadoAnalisis analisis, String pestana) {
        Recinto r = escenario.getRecinto();
        ventana.establecerDibujo("envolventes",
                lienzo -> Graficos.dibujarEnvolventes(lienzo, r, analisis.getZonas()), false);
        ventana.establecerDibujo("conjunta",
                lienzo -> Graficos.dibujarConjunto(lienzo, r, analisis), false);
        ventana.establecerDibujo("flujo",
                lienzo -> Graficos.dibujarFlujo(lienzo, r, analisis), false);
        // Selecciona finalmente la pestaña pedida.
        ventana.establecerDibujo(pestana, pestanaDibujo(pestana, r, analisis), true);
    }

    /** Devuelve la rutina de dibujo correspondiente a una pestaña. */
    private Graficos.Dibujo pestanaDibujo(String pestana, Recinto r, ResultadoAnalisis analisis) {
        switch (pestana) {
            case "plano":
                return lienzo -> Graficos.dibujarPlano(lienzo, r);
            case "envolventes":
                return lienzo -> Graficos.dibujarEnvolventes(lienzo, r, analisis.getZonas());
            case "conjunta":
                return lienzo -> Graficos.dibujarConjunto(lienzo, r, analisis);
            case "flujo":
            default:
                return lienzo -> Graficos.dibujarFlujo(lienzo, r, analisis);
        }
    }

    /** Dibuja la comparación en su pestaña. Reproduce {@code _dibujar_comparacion}. */
    private void dibujarComparacion(List<ComparacionEscenarios> comparaciones, boolean mostrar) {
        ventana.establecerDibujo("comparacion",
                lienzo -> Graficos.dibujarComparacion(lienzo, comparaciones), mostrar);
    }

    // -------------------------------------------------------------- botones

    /** Botón "Monotone Chain": calcula y dibuja las zonas de influencia. */
    public void ejecutarEnvolvente() {
        protegido(() -> {
            exigirRecinto();
            leerParametros();
            List<modelos.ZonaInfluencia> zonas = Analisis.calcularZonasInfluencia(escenario.getRecinto());
            dibujarEnvolventes(zonas);
            ventana.mostrarTexto(Informes.informeEnvolventes(zonas));
            ventana.establecerEstado("Monotone Chain: " + zonas.size()
                    + " zonas de influencia calculadas.");
        });
    }

    /** Botón "Flujo máximo": calcula el flujo, integra las zonas y dibuja. */
    public void calcularFlujo() {
        protegido(() -> {
            exigirRecinto();
            ResultadoAnalisis analisis = analizarActual();
            dibujarAnalisis(analisis, "flujo");
            ventana.mostrarTexto(Informes.informeFlujo(analisis));
            ventana.establecerEstado("Flujo máximo (" + analisis.getModo() + ", "
                    + analisis.getAlgoritmo() + "): " + Informes.formatoFlujo(analisis.getValor()));
        });
    }

    /** Botón "Cuellos de botella": muestra el corte mínimo. */
    public void identificarCuellos() {
        protegido(() -> {
            exigirRecinto();
            ResultadoAnalisis analisis = analizarActual();
            dibujarAnalisis(analisis, "flujo");
            ventana.mostrarTexto(Informes.informeCuellos(analisis));
            ventana.establecerEstado(analisis.getCuellos().size()
                    + " conexiones críticas en el corte mínimo.");
        });
    }

    /** Botón "Simular modificaciones": aplica un cambio y recalcula todo. */
    public void simularModificaciones() {
        protegido(() -> {
            exigirRecinto();
            ResultadoAnalisis actual = analizarActual();
            Map<String, Propuesta> propuestas = new LinkedHashMap<>();
            for (Propuesta p : Escenarios.generarPropuestas(actual)) {
                propuestas.put(p.getId(), p);
            }
            Recinto r = escenario.getRecinto();
            // Opciones para los desplegables del diálogo.
            List<OpcionEtiquetada<Par<String, String>>> caminos = new ArrayList<>();
            for (Camino c : r.getCaminos()) {
                caminos.add(new OpcionEtiquetada<>(
                        c.getOrigen() + " — " + c.getDestino() + "  (" + Formato.g(c.getAnchoM()) + " m)",
                        new Par<>(c.getOrigen(), c.getDestino())));
            }
            List<OpcionEtiquetada<String>> nodos = new ArrayList<>();
            for (Nodo n : r.getNodos().values()) {
                nodos.add(new OpcionEtiquetada<>((n.getId() + "  " + n.getNombre()).trim(), n.getId()));
            }
            List<OpcionEtiquetada<String>> accesos = new ArrayList<>();
            for (Nodo n : r.accesos()) {
                accesos.add(new OpcionEtiquetada<>(
                        n.getId() + "  " + n.getNombre() + " (" + Formato.g(n.getX()) + ", "
                                + Formato.g(n.getY()) + ")", n.getId()));
            }
            List<OpcionEtiquetada<String>> opcionesPropuestas = new ArrayList<>();
            for (Propuesta p : propuestas.values()) {
                opcionesPropuestas.add(new OpcionEtiquetada<>(p.getId() + ": " + p.getDescripcion(), p.getId()));
            }
            OpcionesSimulacion opciones = new OpcionesSimulacion(caminos, nodos, accesos, opcionesPropuestas);

            DatosModificacion datos = ventana.pedirModificacion(opciones);
            if (datos == null) {
                return;
            }
            aplicarModificacion(datos, propuestas);
            ResultadoAnalisis analisis = analizarActual();
            dibujarPlano();
            dibujarAnalisis(analisis, "flujo");
            ComparacionEscenarios comparacion = Escenarios.comparar(analizarBase(), analisis,
                    "Base", escenario.getNombre());
            List<ComparacionEscenarios> lista = new ArrayList<>();
            lista.add(comparacion);
            dibujarComparacion(lista, false);
            ventana.mostrarTexto(Informes.informeComparacion(comparacion, escenario.getModificaciones()));
            ventana.establecerEstado("Modificación aplicada y análisis recalculado.");
        });
    }

    /** Aplica la modificación elegida al escenario. Reproduce {@code _aplicar_modificacion}. */
    private void aplicarModificacion(DatosModificacion datos, Map<String, Propuesta> propuestas) {
        String accion = datos.getAccion();
        Escenario esc = escenario;
        double valor = 0.0;
        if (accion.equals("ancho") || accion.equals("capacidad") || accion.equals("agregar")) {
            valor = numero(datos.getValor(), "El valor");
        }
        switch (accion) {
            case "ancho":
                exigir(datos.getCamino() != null, "Selecciona un camino.");
                Escenarios.modificarAnchoCamino(esc, datos.getCamino().getPrimero(),
                        datos.getCamino().getSegundo(), valor);
                break;
            case "capacidad":
                exigir(datos.getCamino() != null, "Selecciona un camino.");
                Escenarios.modificarCapacidadCamino(esc, datos.getCamino().getPrimero(),
                        datos.getCamino().getSegundo(), valor);
                break;
            case "agregar":
                exigir(datos.getOrigen() != null && datos.getDestino() != null,
                        "Selecciona origen y destino.");
                Escenarios.agregarCamino(esc, datos.getOrigen(), datos.getDestino(), valor);
                break;
            case "mover":
                exigir(datos.getAcceso() != null, "Selecciona un acceso.");
                double x = numero(datos.getValor(), "La coordenada x");
                double y = numero(datos.getValor2(), "La coordenada y");
                Escenarios.moverAcceso(esc, datos.getAcceso(), x, y, datos.isReconectar());
                break;
            case "propuesta":
                exigir(datos.getPropuesta() != null, "No hay propuestas disponibles.");
                Escenarios.aplicarPropuesta(esc, propuestas.get(datos.getPropuesta()));
                break;
            default:
                throw new IllegalArgumentException("Acción desconocida: " + accion);
        }
    }

    /** Convierte un texto a número o lanza un error legible. Reproduce {@code _numero}. */
    private static double numero(String texto, String nombre) {
        try {
            return Double.parseDouble(String.valueOf(texto).replace(",", "."));
        } catch (NumberFormatException exc) {
            throw new IllegalArgumentException(nombre + " debe ser un número (recibido «" + texto + "»).");
        }
    }

    /** Exige que se cumpla una condición o lanza un error. Reproduce {@code _exigir}. */
    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    /** Botón "Comparar escenarios". */
    public void compararEscenarios() {
        protegido(() -> {
            exigirRecinto();
            ResultadoAnalisis base = analizarBase();
            if (!escenario.getModificaciones().isEmpty()) {
                ResultadoAnalisis finalAnalisis = analizarActual();
                ComparacionEscenarios comparacion = Escenarios.comparar(base, finalAnalisis,
                        "Base", escenario.getNombre());
                List<ComparacionEscenarios> lista = new ArrayList<>();
                lista.add(comparacion);
                dibujarComparacion(lista, true);
                ventana.mostrarTexto(Informes.informeComparacion(comparacion, escenario.getModificaciones()));
                ventana.establecerEstado("Comparación: "
                        + Informes.formatoPorcentaje(comparacion.getPorcentaje()) + " de mejora.");
                return;
            }
            List<Par<Propuesta, ComparacionEscenarios>> filas = evaluarPropuestas(base);
            List<ComparacionEscenarios> comparaciones = new ArrayList<>();
            for (Par<Propuesta, ComparacionEscenarios> fila : filas) {
                comparaciones.add(fila.getSegundo());
            }
            dibujarComparacion(comparaciones, true);
            String texto = "Aún no hay modificaciones aplicadas. Se comparan las propuestas automáticas "
                    + "con el escenario base.\n\n" + Informes.informePropuestas(filas);
            ventana.mostrarTexto(texto);
            ventana.establecerEstado("Comparación de propuestas automáticas.");
        });
    }

    /** Evalúa cada propuesta automática contra el escenario base. Reproduce {@code _evaluar_propuestas}. */
    private List<Par<Propuesta, ComparacionEscenarios>> evaluarPropuestas(ResultadoAnalisis base) {
        String algoritmo = base.getAlgoritmo();
        String modo = base.getModo();
        List<Par<Propuesta, ComparacionEscenarios>> filas = new ArrayList<>();
        for (Propuesta propuesta : Escenarios.generarPropuestas(base)) {
            Escenario esc = Escenarios.crearEscenario(recintoBase, propuesta.getId());
            Escenarios.aplicarPropuesta(esc, propuesta);
            ResultadoAnalisis finalAnalisis = Analisis.analizar(esc.getRecinto(), modo, algoritmo);
            filas.add(new Par<>(propuesta, Escenarios.comparar(base, finalAnalisis, "Base", propuesta.getId())));
        }
        return filas;
    }

    /** Botón "Reiniciar escenario". */
    public void reiniciarEscenario() {
        protegido(() -> {
            exigirRecinto();
            escenario = Escenarios.crearEscenario(recintoBase);
            dibujarPlano();
            ventana.mostrarTexto(Informes.informeRecinto(recintoBase));
            ventana.establecerEstado("Escenario reiniciado al recinto original.");
        });
    }

    /** Botón "Exportar resultados": guarda reporte.txt y las figuras PNG. */
    public void exportarResultados() {
        protegido(() -> {
            exigirRecinto();
            String carpetaTexto = ventana.pedirCarpeta(rutaEjemplo.getParent().getParent().toString());
            if (carpetaTexto == null) {
                return;
            }
            Path carpeta = Path.of(carpetaTexto);
            ResultadoAnalisis actual = analizarActual();
            List<ComparacionEscenarios> comparaciones = new ArrayList<>();
            if (!escenario.getModificaciones().isEmpty()) {
                comparaciones.add(Escenarios.comparar(analizarBase(), actual, "Base", escenario.getNombre()));
            }
            dibujarAnalisis(actual, "flujo");
            dibujarPlano();
            if (!comparaciones.isEmpty()) {
                dibujarComparacion(comparaciones, false);
            }
            try {
                Files.writeString(carpeta.resolve("reporte.txt"),
                        Informes.informeCompleto(actual, comparaciones, null),
                        java.nio.charset.StandardCharsets.UTF_8);
            } catch (java.io.IOException exc) {
                throw new java.io.UncheckedIOException(exc);
            }
            List<String> nombres = new ArrayList<>(List.of("plano", "envolventes", "flujo", "conjunta"));
            if (!comparaciones.isEmpty()) {
                nombres.add("comparacion");
            }
            for (String nombre : nombres) {
                ventana.guardarFigura(nombre, carpeta.resolve(nombre + ".png").toString());
            }
            ventana.mostrarMensaje("info", "Exportación completa", String.format(Locale.US,
                    "Reporte y %d figuras guardados en:%n%s", nombres.size(), carpeta));
            ventana.establecerEstado("Resultados exportados a " + carpeta);
        });
    }
}
