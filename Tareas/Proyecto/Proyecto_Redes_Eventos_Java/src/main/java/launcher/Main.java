package launcher;

import controladores.ButtonHandler;
import controladores.ReporteConsola;
import interfaz.VentanaPrincipal;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Punto de entrada: Planificación de redes temporales para eventos masivos.
 *
 * <p>Equivale al módulo {@code main.py} del proyecto en Python. Inicializa la
 * aplicación y conecta interfaz y controlador, o genera el reporte y las
 * figuras en modo consola.</p>
 *
 * <p>Uso:</p>
 * <pre>
 *   java launcher.Main                      interfaz gráfica
 *   java launcher.Main --datos otro.json     interfaz con otro recinto
 *   java launcher.Main --consola             reporte y figuras sin interfaz (carpeta salidas/)
 *   java launcher.Main --consola --modo evacuacion --algoritmo edmonds_karp
 * </pre>
 */
public final class Main {

    /** Ruta del archivo JSON del recinto. */
    private final Path rutaDatos;

    /**
     * Crea la aplicación con la ruta de datos indicada.
     *
     * @param rutaDatos ruta del archivo JSON del recinto
     */
    public Main(Path rutaDatos) {
        this.rutaDatos = rutaDatos;
    }

    /** Inicializa la interfaz y el controlador, y carga el recinto inicial. Reproduce {@code inicializar}. */
    private void inicializar(VentanaPrincipal ventana) {
        ButtonHandler controlador = new ButtonHandler(ventana, rutaDatos);
        ventana.conectarControlador(controlador);
        controlador.cargarRecintoInicial();
    }

    /** Lanza la interfaz gráfica. Reproduce {@code ejecutar}. */
    public void ejecutar() {
        VentanaPrincipal ventana = new VentanaPrincipal();
        inicializar(ventana);
        ventana.iniciar();
    }

    /**
     * Genera el reporte y las figuras sin interfaz. Reproduce {@code ejecutar_consola}.
     *
     * @param carpetaSalida carpeta de salida
     * @param modo          "ingreso" o "evacuacion"
     * @param algoritmo     "dinic" o "edmonds_karp"
     */
    public void ejecutarConsola(Path carpetaSalida, String modo, String algoritmo) {
        System.out.println(ReporteConsola.generarReporte(rutaDatos, carpetaSalida, modo, algoritmo));
        System.out.println("[OK] Reporte y figuras guardados en " + carpetaSalida);
    }

    /**
     * Resuelve la ruta del dataset por defecto. Busca primero un archivo en
     * {@code datos/recinto.json} junto al directorio de trabajo; si no existe,
     * extrae el recurso empaquetado a un archivo temporal.
     *
     * @return la ruta del dataset por defecto
     */
    private static Path datosPorDefecto() {
        Path local = Path.of("datos", "recinto.json");
        if (Files.exists(local)) {
            return local;
        }
        // Si no hay archivo local, se extrae el recurso del classpath a un temporal.
        try (InputStream entrada = Main.class.getResourceAsStream("/datos/recinto.json")) {
            if (entrada != null) {
                Path temporal = Files.createTempFile("recinto", ".json");
                Files.write(temporal, entrada.readAllBytes());
                return temporal;
            }
        } catch (IOException exc) {
            // Se cae al valor local por defecto más abajo.
        }
        return local;
    }

    /** Carpeta de salida por defecto (equivale a SALIDAS_POR_DEFECTO). */
    private static Path salidasPorDefecto() {
        return Path.of("salidas");
    }

    /**
     * Punto de entrada del programa.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        Argumentos argumentos = leerArgumentos(args);
        Main aplicacion = new Main(argumentos.datos);
        if (argumentos.consola) {
            aplicacion.ejecutarConsola(argumentos.salida, argumentos.modo, argumentos.algoritmo);
        } else {
            aplicacion.ejecutar();
        }
    }

    /** Contenedor de los argumentos de línea de comandos ya analizados. */
    private static final class Argumentos {
        private Path datos = datosPorDefecto();
        private boolean consola = false;
        private Path salida = salidasPorDefecto();
        private String modo = "ingreso";
        private String algoritmo = "dinic";
    }

    /**
     * Analiza los argumentos de línea de comandos. Reproduce {@code _leer_argumentos}.
     *
     * @param args argumentos recibidos
     * @return los argumentos analizados
     */
    private static Argumentos leerArgumentos(String[] args) {
        Argumentos a = new Argumentos();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--datos":
                    a.datos = Path.of(requerirValor(args, ++i, "--datos"));
                    break;
                case "--consola":
                    a.consola = true;
                    break;
                case "--salida":
                    a.salida = Path.of(requerirValor(args, ++i, "--salida"));
                    break;
                case "--modo":
                    a.modo = elegir(requerirValor(args, ++i, "--modo"), "ingreso", "evacuacion");
                    break;
                case "--algoritmo":
                    a.algoritmo = elegir(requerirValor(args, ++i, "--algoritmo"), "dinic", "edmonds_karp");
                    break;
                default:
                    throw new IllegalArgumentException("argumento desconocido: " + args[i]);
            }
        }
        return a;
    }

    /** Devuelve el valor de un argumento o lanza un error si falta. */
    private static String requerirValor(String[] args, int indice, String nombre) {
        if (indice >= args.length) {
            throw new IllegalArgumentException("falta el valor de " + nombre);
        }
        return args[indice];
    }

    /** Valida que el valor sea una de las opciones permitidas. */
    private static String elegir(String valor, String... opciones) {
        for (String o : opciones) {
            if (o.equals(valor)) {
                return valor;
            }
        }
        throw new IllegalArgumentException("valor inválido: " + valor
                + " (use " + String.join(", ", opciones) + ")");
    }
}
