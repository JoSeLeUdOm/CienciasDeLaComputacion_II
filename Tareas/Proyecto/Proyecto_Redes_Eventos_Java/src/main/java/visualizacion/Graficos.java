package visualizacion;

import algoritmos.ParNodos;
import algoritmos.Punto;
import algoritmos.Segmento;
import modelos.Camino;
import modelos.ComparacionEscenarios;
import modelos.Cuello;
import modelos.Nodo;
import modelos.Recinto;
import modelos.ResultadoAnalisis;
import modelos.ZonaInfluencia;
import util.Formato;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

/**
 * Visualizaciones del proyecto con Java2D (equivalente estándar de matplotlib).
 *
 * <p>Equivale al módulo {@code visualizacion/graficos.py}. Todas las funciones
 * {@code dibujar*} reciben un {@link Lienzo} ya creado, de modo que sirven tanto
 * para la interfaz gráfica (un {@code JPanel}) como para exportar PNG con
 * {@link #guardarPng}. Se conservan el esquema de colores y el contenido de
 * cada vista del proyecto original.</p>
 */
public final class Graficos {

    /** Paleta de colores por zona (igual que COLORES_ZONAS del original). */
    public static final Color[] COLORES_ZONAS = {
            Color.decode("#1f77b4"), Color.decode("#ff7f0e"), Color.decode("#2ca02c"),
            Color.decode("#9467bd"), Color.decode("#8c564b"), Color.decode("#17becf"),
            Color.decode("#bcbd22")
    };
    /** Color de las aristas del corte mínimo. */
    public static final Color COLOR_CORTE = Color.decode("#d62728");
    /** Color de los caminos saturados. */
    public static final Color COLOR_SATURADO = Color.decode("#e08e0b");
    /** Color de los caminos normales. */
    public static final Color COLOR_CAMINO = Color.decode("#8a9399");
    /** Color base de la barra del escenario inicial. */
    public static final Color COLOR_BASE = Color.decode("#34495e");

    /** Clase de utilidades: no se instancia. */
    private Graficos() {
    }

    /** Equivale a {@code _p_min}: convierte personas/segundo a personas/minuto. */
    private static double pMin(double valorPs) {
        return valorPs * 60.0;
    }

    /** Ajusta los límites del lienzo a las coordenadas de todos los nodos del recinto. */
    private static void ajustarARecinto(Lienzo lienzo, Recinto recinto) {
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (Nodo n : recinto.getNodos().values()) {
            minX = Math.min(minX, n.getX());
            maxX = Math.max(maxX, n.getX());
            minY = Math.min(minY, n.getY());
            maxY = Math.max(maxY, n.getY());
        }
        if (!Double.isFinite(minX)) {
            minX = 0;
            maxX = 1;
            minY = 0;
            maxY = 1;
        }
        lienzo.ajustarLimites(minX, maxX, minY, maxY);
    }

    /** Dibuja el título centrado en la parte superior. Equivale a {@code ax.set_title}. */
    private static void titulo(Lienzo lienzo, String texto) {
        int x = 20;
        int y = 24;
        for (String linea : texto.split("\n")) {
            lienzo.textoPantalla(linea, x, y, Color.decode("#1a1a1a"), 13, true);
            y += 16;
        }
    }

    // ----------------------------------------------------------------- elementos

    /** Dibuja todos los nodos (intersecciones, zonas, accesos). Reproduce {@code _dibujar_nodos}. */
    private static void dibujarNodos(Lienzo lienzo, Recinto recinto, boolean mostrarCoordenadas) {
        for (Nodo n : recinto.intersecciones()) {
            lienzo.circulo(n.coordenadas(), 5, Color.decode("#7f8c8d"));
            lienzo.texto(n.getId(), n.coordenadas(), 6, -6, Color.decode("#555555"), 10, false);
        }
        for (Nodo n : recinto.zonas()) {
            dibujarEstrella(lienzo, n.coordenadas(), 11, Color.decode("#c0392b"));
            lienzo.texto(n.getId(), n.coordenadas(), 8, 16, Color.decode("#c0392b"), 11, true);
        }
        for (Nodo n : recinto.accesos()) {
            boolean salida = n.getFuncion().equals("salida");
            Color color = salida ? Color.decode("#1e8449") : Color.decode("#2c3e50");
            if (salida) {
                dibujarTriangulo(lienzo, n.coordenadas(), 7, color);
            } else {
                dibujarCuadrado(lienzo, n.coordenadas(), 6, color);
            }
            String texto = mostrarCoordenadas
                    ? n.getId() + "\n(" + Formato.g(n.getX()) + ", " + Formato.g(n.getY()) + ")"
                    : n.getId();
            lienzo.texto(texto, n.coordenadas(), 8, -8, Color.decode("#1a1a1a"), 10, true);
        }
    }

    /** Dibuja un cuadrado relleno (marcador de entrada/mixta). */
    private static void dibujarCuadrado(Lienzo lienzo, Punto p, double lado, Color color) {
        Graphics2D g = lienzo.getGraphics();
        g.setColor(color);
        int x = (int) Math.round(lienzo.px(p.getX()) - lado);
        int y = (int) Math.round(lienzo.py(p.getY()) - lado);
        g.fillRect(x, y, (int) Math.round(lado * 2), (int) Math.round(lado * 2));
    }

    /** Dibuja un triángulo invertido relleno (marcador de salida). */
    private static void dibujarTriangulo(Lienzo lienzo, Punto p, double tam, Color color) {
        Graphics2D g = lienzo.getGraphics();
        g.setColor(color);
        int cx = (int) Math.round(lienzo.px(p.getX()));
        int cy = (int) Math.round(lienzo.py(p.getY()));
        int t = (int) Math.round(tam);
        int[] xs = {cx - t, cx + t, cx};
        int[] ys = {cy - t, cy - t, cy + t};
        g.fillPolygon(xs, ys, 3);
    }

    /** Dibuja una estrella de cinco puntas rellena (marcador de zona interna). */
    private static void dibujarEstrella(Lienzo lienzo, Punto p, double radio, Color color) {
        Graphics2D g = lienzo.getGraphics();
        g.setColor(color);
        int puntas = 5;
        int[] xs = new int[puntas * 2];
        int[] ys = new int[puntas * 2];
        double cx = lienzo.px(p.getX());
        double cy = lienzo.py(p.getY());
        for (int i = 0; i < puntas * 2; i++) {
            double r = (i % 2 == 0) ? radio : radio * 0.4;
            double angulo = Math.PI / 2 + i * Math.PI / puntas;
            xs[i] = (int) Math.round(cx + r * Math.cos(angulo));
            ys[i] = (int) Math.round(cy - r * Math.sin(angulo));
        }
        g.fillPolygon(xs, ys, puntas * 2);
    }

    /** Dibuja los polígonos de las zonas. Reproduce {@code _dibujar_poligonos}. */
    private static void dibujarPoligonos(Lienzo lienzo, List<ZonaInfluencia> zonas, boolean intenso) {
        for (int i = 0; i < zonas.size(); i++) {
            ZonaInfluencia z = zonas.get(i);
            Color color = COLORES_ZONAS[i % COLORES_ZONAS.length];
            if (z.getVertices().size() >= 3) {
                lienzo.poligonoRelleno(z.getVertices(), color, intenso ? 51 : 31);
            }
            for (Segmento s : z.getSegmentos()) {
                if (intenso) {
                    lienzo.linea(s.getA(), s.getB(), color, 2.4f);
                } else {
                    lienzo.lineaDiscontinua(s.getA(), s.getB(), color, 1.6f);
                }
            }
        }
    }

    /** Dibuja los caminos con grosor según capacidad y etiqueta. Reproduce {@code _dibujar_caminos}. */
    private static void dibujarCaminos(Lienzo lienzo, Recinto recinto, ResultadoAnalisis analisis,
                                       boolean etiquetas) {
        Map<String, Punto> coords = recinto.coordenadas();
        // Conjunto de claves (no dirigidas) de los caminos del corte.
        Set<Set<String>> corte = new HashSet<>();
        for (Cuello c : analisis.getCuellos()) {
            if (c.getTipo().equals("camino")) {
                Set<String> clave = new HashSet<>();
                clave.add(c.getOrigen());
                clave.add(c.getDestino());
                corte.add(clave);
            }
        }
        for (Camino c : recinto.getCaminos()) {
            Punto a = coords.get(c.getOrigen());
            Punto b = coords.get(c.getDestino());
            double cap = recinto.capacidadCamino(c);
            double neto = analisis.getFlujoPorCamino()
                    .getOrDefault(new ParNodos(c.getOrigen(), c.getDestino()), 0.0);
            double uso = Math.abs(neto);
            boolean esCorte = corte.contains(c.clave());
            boolean saturado = cap > 0 && uso >= cap - 1e-6;
            Color color = esCorte ? COLOR_CORTE : (saturado ? COLOR_SATURADO : COLOR_CAMINO);
            lienzo.linea(a, b, color, (float) (1.0 + cap / 1.6));
            if (uso > 1e-9) {
                // Flecha en el sentido del flujo neto.
                Punto desde = neto > 0 ? a : b;
                Punto hasta = neto > 0 ? b : a;
                dibujarFlecha(lienzo, desde, hasta);
            }
            if (etiquetas) {
                Punto medio = new Punto((a.getX() + b.getX()) / 2, (a.getY() + b.getY()) / 2);
                Color colorTexto = esCorte ? COLOR_CORTE : Color.decode("#2c3e50");
                lienzo.texto(String.format(Locale.US, "%.1f/%.1f", uso, cap), medio, -12, 4,
                        colorTexto, 9, esCorte);
            }
        }
    }

    /** Dibuja una pequeña flecha del segmento, a ~62% del recorrido. */
    private static void dibujarFlecha(Lienzo lienzo, Punto desde, Punto hasta) {
        Graphics2D g = lienzo.getGraphics();
        double x1 = lienzo.px(desde.getX());
        double y1 = lienzo.py(desde.getY());
        double x2 = lienzo.px(hasta.getX());
        double y2 = lienzo.py(hasta.getY());
        double xa = x1 + 0.62 * (x2 - x1);
        double ya = y1 + 0.62 * (y2 - y1);
        double angulo = Math.atan2(ya - (y1 + 0.42 * (y2 - y1)), xa - (x1 + 0.42 * (x2 - x1)));
        g.setColor(Color.decode("#222222"));
        double largo = 9;
        int[] xs = {
                (int) Math.round(xa),
                (int) Math.round(xa - largo * Math.cos(angulo - Math.PI / 7)),
                (int) Math.round(xa - largo * Math.cos(angulo + Math.PI / 7))
        };
        int[] ys = {
                (int) Math.round(ya),
                (int) Math.round(ya - largo * Math.sin(angulo - Math.PI / 7)),
                (int) Math.round(ya - largo * Math.sin(angulo + Math.PI / 7))
        };
        g.fillPolygon(xs, ys, 3);
    }

    // ------------------------------------------------------------ vistas completas

    /**
     * Plano del recinto: caminos, accesos, zonas internas e intersecciones.
     * Reproduce {@code dibujar_plano}.
     *
     * @param lienzo  lienzo de dibujo
     * @param recinto recinto a dibujar
     */
    public static void dibujarPlano(Lienzo lienzo, Recinto recinto) {
        ajustarARecinto(lienzo, recinto);
        Map<String, Punto> coords = recinto.coordenadas();
        for (Camino c : recinto.getCaminos()) {
            Punto a = coords.get(c.getOrigen());
            Punto b = coords.get(c.getDestino());
            lienzo.linea(a, b, COLOR_CAMINO, (float) (1.0 + c.getAnchoM() / 1.2));
            Punto medio = new Punto((a.getX() + b.getX()) / 2, (a.getY() + b.getY()) / 2);
            lienzo.texto(Formato.g(c.getAnchoM()) + " m", medio, -10, 4, Color.decode("#333333"), 9, false);
        }
        dibujarNodos(lienzo, recinto, true);
        titulo(lienzo, "Plano del recinto: " + recinto.getNombre() + "\n"
                + "(ancho útil de cada camino; tasa D = " + Formato.g(recinto.getTasa())
                + " p/s por metro)");
    }

    /**
     * Puntos, vértices, segmentos y zonas de influencia (Monotone Chain).
     * Reproduce {@code dibujar_envolventes}.
     *
     * @param lienzo  lienzo de dibujo
     * @param recinto recinto a dibujar
     * @param zonas   zonas de influencia
     */
    public static void dibujarEnvolventes(Lienzo lienzo, Recinto recinto, List<ZonaInfluencia> zonas) {
        ajustarARecinto(lienzo, recinto);
        dibujarNodos(lienzo, recinto, false);
        dibujarPoligonos(lienzo, zonas, true);
        for (int i = 0; i < zonas.size(); i++) {
            ZonaInfluencia z = zonas.get(i);
            Color color = COLORES_ZONAS[i % COLORES_ZONAS.length];
            for (Punto p : z.getPuntos()) {
                lienzo.circulo(p, 3, color);
            }
            for (int k = 0; k < z.getVertices().size(); k++) {
                Punto v = z.getVertices().get(k);
                lienzo.circuloBorde(v, 8, color, 2f);
                lienzo.texto("V" + (k + 1) + " (" + Formato.g(v.getX()) + ", " + Formato.g(v.getY()) + ")",
                        v, -8, 16, color, 9, false);
            }
            lienzo.texto("x", z.getCentroide(), -4, 4, color, 12, true);
            lienzo.texto(z.getNombre() + "\n" + Formato.miles0(z.getArea()) + " m²",
                    z.getCentroide(), 10, -8, color, 10, true);
        }
        titulo(lienzo, "Zonas de influencia de los accesos (envolvente convexa, Monotone Chain)");
    }

    /**
     * Red de circulación con flujo, capacidad y corte mínimo resaltado.
     * Reproduce {@code dibujar_flujo}.
     *
     * @param lienzo   lienzo de dibujo
     * @param recinto  recinto a dibujar
     * @param analisis resultado del análisis
     */
    public static void dibujarFlujo(Lienzo lienzo, Recinto recinto, ResultadoAnalisis analisis) {
        ajustarARecinto(lienzo, recinto);
        dibujarCaminos(lienzo, recinto, analisis, true);
        dibujarNodos(lienzo, recinto, false);
        titulo(lienzo, String.format(Locale.US, "Flujo máximo (%s) = %.2f p/s (%s p/min) — %s",
                analisis.getModo(), analisis.getValor(), Formato.miles0(pMin(analisis.getValor())),
                analisis.getAlgoritmo()));
    }

    /**
     * Zonas de influencia y red de circulación sobre el mismo plano.
     * Reproduce {@code dibujar_conjunto}.
     *
     * @param lienzo   lienzo de dibujo
     * @param recinto  recinto a dibujar
     * @param analisis resultado del análisis
     */
    public static void dibujarConjunto(Lienzo lienzo, Recinto recinto, ResultadoAnalisis analisis) {
        ajustarARecinto(lienzo, recinto);
        dibujarPoligonos(lienzo, analisis.getZonas(), false);
        dibujarCaminos(lienzo, recinto, analisis, false);
        dibujarNodos(lienzo, recinto, false);
        for (int i = 0; i < analisis.getZonas().size(); i++) {
            ZonaInfluencia z = analisis.getZonas().get(i);
            Color color = COLORES_ZONAS[i % COLORES_ZONAS.length];
            lienzo.texto(String.format(Locale.US, "%s\nflujo %.1f p/s (%s)", z.getNombre(),
                            z.getFlujoAccesos(), Formato.porcentaje0(z.getParticipacion(), 0)),
                    z.getCentroide(), -20, 0, color, 10, true);
        }
        titulo(lienzo, String.format(Locale.US,
                "Vista conjunta: zonas de influencia + red de flujo (%.2f p/s, %s p/min)",
                analisis.getValor(), Formato.miles0(pMin(analisis.getValor()))));
    }

    /**
     * Barras de flujo máximo: escenario inicial frente a uno o más finales.
     * Reproduce {@code dibujar_comparacion}.
     *
     * @param lienzo        lienzo de dibujo
     * @param comparaciones comparaciones a graficar
     */
    public static void dibujarComparacion(Lienzo lienzo, List<ComparacionEscenarios> comparaciones) {
        Graphics2D g = lienzo.getGraphics();
        if (comparaciones.isEmpty()) {
            lienzo.textoPantalla("Sin escenarios para comparar", lienzo.getAncho() / 2 - 100,
                    lienzo.getAlto() / 2, Color.decode("#333333"), 13, false);
            return;
        }
        ComparacionEscenarios base = comparaciones.get(0);
        int barras = comparaciones.size() + 1;
        double[] valores = new double[barras];
        String[] etiquetas = new String[barras];
        Color[] colores = new Color[barras];
        valores[0] = base.getFlujoInicial();
        etiquetas[0] = base.getNombreInicial();
        colores[0] = COLOR_BASE;
        for (int i = 0; i < comparaciones.size(); i++) {
            valores[i + 1] = comparaciones.get(i).getFlujoFinal();
            etiquetas[i + 1] = comparaciones.get(i).getNombreFinal();
            colores[i + 1] = COLORES_ZONAS[i % COLORES_ZONAS.length];
        }
        double maximo = 0;
        for (double v : valores) {
            maximo = Math.max(maximo, v);
        }
        double tope = maximo > 0 ? maximo * 1.22 : 1;

        int margenIzq = 70;
        int margenInf = 90;
        int margenSup = 50;
        int anchoUtil = lienzo.getAncho() - margenIzq - 30;
        int altoUtil = lienzo.getAlto() - margenInf - margenSup;
        int baseY = lienzo.getAlto() - margenInf;
        double anchoBarra = anchoUtil / (double) barras * 0.6;
        double paso = anchoUtil / (double) barras;

        // Eje y línea del flujo base.
        g.setColor(Color.decode("#999999"));
        g.drawLine(margenIzq, margenSup, margenIzq, baseY);
        int yBase = (int) Math.round(baseY - (base.getFlujoInicial() / tope) * altoUtil);
        g.setColor(COLOR_BASE);
        g.drawLine(margenIzq, yBase, lienzo.getAncho() - 30, yBase);

        for (int i = 0; i < barras; i++) {
            double h = (valores[i] / tope) * altoUtil;
            int x = (int) Math.round(margenIzq + paso * i + (paso - anchoBarra) / 2);
            int y = (int) Math.round(baseY - h);
            g.setColor(colores[i]);
            g.fillRect(x, y, (int) Math.round(anchoBarra), (int) Math.round(h));
            String texto;
            if (i == 0) {
                texto = String.format(Locale.US, "%.2f p/s (%s p/min)",
                        valores[i], Formato.miles0(pMin(valores[i])));
            } else {
                ComparacionEscenarios c = comparaciones.get(i - 1);
                String pct = c.getPorcentaje() == null ? "n/d" : Formato.signo1(c.getPorcentaje()) + "%";
                texto = String.format(Locale.US, "%.2f p/s (%s, %s)",
                        valores[i], Formato.signo2(c.getDiferencia()), pct);
            }
            lienzo.textoPantalla(texto, x, y - 6, Color.decode("#1a1a1a"), 9, true);
            lienzo.textoPantalla(etiquetas[i], x, baseY + 16, Color.decode("#1a1a1a"), 9, false);
        }
        titulo(lienzo, "Comparación de escenarios: flujo máximo");
    }

    // ---------------------------------------------------------------- exportación

    /**
     * Interfaz funcional de una rutina de dibujo que recibe un {@link Lienzo}.
     * Reemplaza al parámetro {@code dibujar: Callable} del original.
     */
    @FunctionalInterface
    public interface Dibujo {
        /**
         * Dibuja sobre el lienzo dado.
         *
         * @param lienzo lienzo de dibujo
         */
        void dibujar(Lienzo lienzo);
    }

    /**
     * Crea una imagen, ejecuta la rutina de dibujo y la guarda como PNG.
     * Reproduce {@code guardar_png} (el tamaño se da en píxeles).
     *
     * @param dibujo rutina que dibuja la vista
     * @param ruta   ruta del archivo PNG a crear
     * @param ancho  ancho de la imagen en píxeles
     * @param alto   alto de la imagen en píxeles
     */
    public static void guardarPng(Dibujo dibujo, String ruta, int ancho, int alto) {
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        try {
            Lienzo lienzo = new Lienzo(g, ancho, alto);
            dibujo.dibujar(lienzo);
        } finally {
            g.dispose();
        }
        try {
            ImageIO.write(imagen, "png", new File(ruta));
        } catch (IOException exc) {
            throw new UncheckedIOException(exc);
        }
    }

    /**
     * Variante con tamaño por defecto de 1430x1170 px (equivale a la figura de
     * 11x9 pulgadas a 130 ppp del original).
     *
     * @param dibujo rutina que dibuja la vista
     * @param ruta   ruta del archivo PNG
     */
    public static void guardarPng(Dibujo dibujo, String ruta) {
        guardarPng(dibujo, ruta, 1430, 1170);
    }
}
