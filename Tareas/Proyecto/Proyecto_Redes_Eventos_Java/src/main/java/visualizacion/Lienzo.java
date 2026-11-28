package visualizacion;

import algoritmos.Punto;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.util.List;

/**
 * Lienzo de dibujo con transformación de coordenadas del mundo (metros) a
 * píxeles de pantalla, más utilidades gráficas comunes.
 *
 * <p>Reemplaza el papel que cumple el objeto {@code Axes} de matplotlib en el
 * proyecto en Python: define el área de dibujo, mantiene la relación de aspecto
 * (igual que {@code ax.set_aspect("equal")}) y ofrece primitivas para dibujar
 * puntos, líneas, polígonos y textos usando coordenadas del recinto.</p>
 */
public final class Lienzo {

    /** Contexto gráfico Java2D donde se dibuja. */
    private final Graphics2D g;
    /** Ancho total del área de dibujo en píxeles. */
    private final int ancho;
    /** Alto total del área de dibujo en píxeles. */
    private final int alto;
    /** Margen en píxeles alrededor del área de datos. */
    private final int margen = 70;

    // Límites del mundo (en metros) y factor de escala para conservar el aspecto.
    private double minX;
    private double minY;
    private double escala;
    /** Alto del área interior (sin márgenes) en píxeles, para invertir el eje Y. */
    private double altoInterior;
    private double anchoInterior;
    private double centradoX;
    private double centradoY;

    /**
     * Crea un lienzo sobre el contexto gráfico dado.
     *
     * @param g     contexto gráfico Java2D
     * @param ancho ancho del área en píxeles
     * @param alto  alto del área en píxeles
     */
    public Lienzo(Graphics2D g, int ancho, int alto) {
        this.g = g;
        this.ancho = ancho;
        this.alto = alto;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ancho, alto);
    }

    /** @return el contexto gráfico subyacente. */
    public Graphics2D getGraphics() {
        return g;
    }

    /** @return el ancho del lienzo en píxeles. */
    public int getAncho() {
        return ancho;
    }

    /** @return el alto del lienzo en píxeles. */
    public int getAlto() {
        return alto;
    }

    /**
     * Calcula la transformación mundo-&gt;pantalla a partir de los límites de los
     * datos, conservando la relación de aspecto (un metro mide igual en x y en y).
     *
     * @param minX coordenada x mínima de los datos
     * @param maxX coordenada x máxima de los datos
     * @param minY coordenada y mínima de los datos
     * @param maxY coordenada y máxima de los datos
     */
    public void ajustarLimites(double minX, double maxX, double minY, double maxY) {
        double rangoX = Math.max(maxX - minX, 1e-9);
        double rangoY = Math.max(maxY - minY, 1e-9);
        this.anchoInterior = ancho - 2.0 * margen;
        this.altoInterior = alto - 2.0 * margen;
        // Escala común a ambos ejes para no deformar el plano.
        this.escala = Math.min(anchoInterior / rangoX, altoInterior / rangoY);
        this.minX = minX;
        this.minY = minY;
        // Centrado del dibujo dentro del área interior.
        this.centradoX = (anchoInterior - rangoX * escala) / 2.0;
        this.centradoY = (altoInterior - rangoY * escala) / 2.0;
    }

    /**
     * Convierte una coordenada x del mundo a píxel de pantalla.
     *
     * @param x coordenada del mundo
     * @return la coordenada x en píxeles
     */
    public double px(double x) {
        return margen + centradoX + (x - minX) * escala;
    }

    /**
     * Convierte una coordenada y del mundo a píxel de pantalla (eje Y invertido).
     *
     * @param y coordenada del mundo
     * @return la coordenada y en píxeles
     */
    public double py(double y) {
        return alto - margen - centradoY - (y - minY) * escala;
    }

    /**
     * Dibuja una línea entre dos puntos del mundo.
     *
     * @param a      punto inicial
     * @param b      punto final
     * @param color  color de la línea
     * @param grosor grosor en píxeles
     */
    public void linea(Punto a, Punto b, Color color, float grosor) {
        g.setColor(color);
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(px(a.getX()), py(a.getY()), px(b.getX()), py(b.getY())));
    }

    /**
     * Dibuja una línea discontinua entre dos puntos del mundo.
     *
     * @param a      punto inicial
     * @param b      punto final
     * @param color  color de la línea
     * @param grosor grosor en píxeles
     */
    public void lineaDiscontinua(Punto a, Punto b, Color color, float grosor) {
        g.setColor(color);
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                10f, new float[] {8f, 6f}, 0f));
        g.draw(new Line2D.Double(px(a.getX()), py(a.getY()), px(b.getX()), py(b.getY())));
    }

    /**
     * Dibuja un círculo relleno centrado en un punto del mundo.
     *
     * @param p      centro
     * @param radio  radio en píxeles
     * @param color  color de relleno
     */
    public void circulo(Punto p, double radio, Color color) {
        g.setColor(color);
        g.fillOval((int) Math.round(px(p.getX()) - radio), (int) Math.round(py(p.getY()) - radio),
                (int) Math.round(radio * 2), (int) Math.round(radio * 2));
    }

    /**
     * Dibuja el contorno de un círculo centrado en un punto del mundo.
     *
     * @param p      centro
     * @param radio  radio en píxeles
     * @param color  color del borde
     * @param grosor grosor del borde
     */
    public void circuloBorde(Punto p, double radio, Color color, float grosor) {
        g.setColor(color);
        g.setStroke(new BasicStroke(grosor));
        g.drawOval((int) Math.round(px(p.getX()) - radio), (int) Math.round(py(p.getY()) - radio),
                (int) Math.round(radio * 2), (int) Math.round(radio * 2));
    }

    /**
     * Rellena un polígono definido por una lista de vértices del mundo, con
     * transparencia.
     *
     * @param vertices vértices del polígono
     * @param color    color de relleno (se aplica el alfa dado)
     * @param alfa     opacidad entre 0 y 255
     */
    public void poligonoRelleno(List<Punto> vertices, Color color, int alfa) {
        if (vertices.size() < 3) {
            return;
        }
        int[] xs = new int[vertices.size()];
        int[] ys = new int[vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            xs[i] = (int) Math.round(px(vertices.get(i).getX()));
            ys[i] = (int) Math.round(py(vertices.get(i).getY()));
        }
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa));
        g.fillPolygon(xs, ys, vertices.size());
    }

    /**
     * Dibuja un texto en la posición de pantalla correspondiente a un punto del
     * mundo, con un desplazamiento en píxeles.
     *
     * @param texto    texto a dibujar
     * @param p        punto del mundo de referencia
     * @param dx       desplazamiento horizontal en píxeles
     * @param dy       desplazamiento vertical en píxeles
     * @param color    color del texto
     * @param tamanoPt tamaño de fuente en puntos
     * @param negrita  si el texto va en negrita
     */
    public void texto(String texto, Punto p, int dx, int dy, Color color, int tamanoPt, boolean negrita) {
        g.setColor(color);
        g.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tamanoPt));
        int x = (int) Math.round(px(p.getX())) + dx;
        int y = (int) Math.round(py(p.getY())) + dy;
        for (String linea : texto.split("\n")) {
            g.drawString(linea, x, y);
            y += tamanoPt + 2;
        }
    }

    /**
     * Dibuja un texto en una posición absoluta de pantalla.
     *
     * @param texto    texto a dibujar
     * @param x        coordenada x en píxeles
     * @param y        coordenada y en píxeles
     * @param color    color del texto
     * @param tamanoPt tamaño de fuente en puntos
     * @param negrita  si el texto va en negrita
     */
    public void textoPantalla(String texto, int x, int y, Color color, int tamanoPt, boolean negrita) {
        g.setColor(color);
        g.setFont(new Font("SansSerif", negrita ? Font.BOLD : Font.PLAIN, tamanoPt));
        g.drawString(texto, x, y);
    }
}
