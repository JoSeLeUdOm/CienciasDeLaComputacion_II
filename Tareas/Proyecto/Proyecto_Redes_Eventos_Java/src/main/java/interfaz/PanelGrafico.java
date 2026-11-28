package interfaz;

import visualizacion.Graficos;
import visualizacion.Lienzo;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Panel de Swing que dibuja una vista del proyecto usando {@link Graficos}.
 *
 * <p>Reemplaza al {@code FigureCanvasTkAgg} de matplotlib embebido en Tkinter:
 * cada pestaña de la ventana contiene un {@code PanelGrafico}. La rutina de
 * dibujo ({@link Graficos.Dibujo}) se asigna desde el controlador y el panel la
 * ejecuta en cada repintado.</p>
 */
public final class PanelGrafico extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Rutina de dibujo actual (puede ser {@code null} si aún no hay nada que mostrar). */
    private transient Graficos.Dibujo dibujo;

    /**
     * Asigna la rutina de dibujo y solicita repintar el panel.
     *
     * @param dibujo rutina que dibuja la vista
     */
    public void setDibujo(Graficos.Dibujo dibujo) {
        this.dibujo = dibujo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (dibujo == null) {
            return;
        }
        Lienzo lienzo = new Lienzo((Graphics2D) g, getWidth(), getHeight());
        dibujo.dibujar(lienzo);
    }

    /**
     * Guarda el contenido actual del panel como PNG.
     *
     * @param ruta ruta del archivo PNG
     */
    public void guardarComoPng(String ruta) {
        if (dibujo == null) {
            return;
        }
        int ancho = Math.max(getWidth(), 100);
        int alto = Math.max(getHeight(), 100);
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
}
