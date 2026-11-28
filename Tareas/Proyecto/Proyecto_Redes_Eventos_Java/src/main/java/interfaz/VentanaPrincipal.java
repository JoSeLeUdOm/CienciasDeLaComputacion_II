package interfaz;

import controladores.ButtonHandler;
import util.Formato;
import visualizacion.Graficos;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Ventana principal de la aplicación, reescrita con Swing.
 *
 * <p>Equivale a la clase {@code VentanaPrincipal(tk.Tk)} del proyecto en Python.
 * Como en el original, la interfaz solo muestra información y recoge acciones:
 * cada botón llama a un método del controlador ({@link ButtonHandler}). No
 * importa algoritmos ni modelos.</p>
 */
public final class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Claves y títulos de las pestañas (equivale a PESTANAS). */
    private static final String[][] PESTANAS = {
            {"plano", "Plano"}, {"envolventes", "Envolventes convexas"},
            {"flujo", "Flujo y cuellos"}, {"conjunta", "Vista conjunta"},
            {"comparacion", "Comparación"}
    };
    /** Algoritmos disponibles. */
    private static final String[] ALGORITMOS = {"dinic", "edmonds_karp"};
    /** Modos disponibles. */
    private static final String[] MODOS = {"ingreso", "evacuacion"};

    private transient ButtonHandler controlador;
    private final Map<String, PanelGrafico> paneles = new LinkedHashMap<>();
    private final Map<String, Integer> indicePestana = new LinkedHashMap<>();

    private final JTabbedPane cuaderno = new JTabbedPane();
    private final JTextArea texto = new JTextArea();
    private final JLabel estado = new JLabel("Listo.");
    private final JComboBox<String> comboAlgoritmo = new JComboBox<>(ALGORITMOS);
    private final JComboBox<String> comboModo = new JComboBox<>(MODOS);
    private final JTextField campoTasa = new JTextField("1.1", 6);

    /** Crea la ventana con sus dimensiones iniciales. */
    public VentanaPrincipal() {
        super("Planificación de redes temporales para eventos masivos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }

    /**
     * Construye los controles y enlaza cada botón con el controlador.
     * Reproduce {@code conectar_controlador}.
     *
     * @param controlador controlador de la ventana
     */
    public void conectarControlador(ButtonHandler controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout());
        construirBarraSuperior();
        construirCuerpo();
        estado.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        add(estado, BorderLayout.SOUTH);
    }

    /** Construye las dos filas de controles de la parte superior. */
    private void construirBarraSuperior() {
        ButtonHandler c = controlador;
        JPanel superior = new JPanel(new BorderLayout());

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        fila1.add(boton("Cargar recinto (JSON)…", c::cargarArchivo));
        fila1.add(boton("Cargar ejemplo", c::cargarEjemplo));
        fila1.add(new JLabel("   Algoritmo de flujo:"));
        fila1.add(comboAlgoritmo);
        fila1.add(new JLabel("Modo:"));
        fila1.add(comboModo);
        fila1.add(new JLabel("Tasa D (p/s·m):"));
        fila1.add(campoTasa);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        fila2.add(boton("1. Ejecutar Monotone Chain", c::ejecutarEnvolvente));
        fila2.add(boton("2. Calcular flujo máximo", c::calcularFlujo));
        fila2.add(boton("3. Identificar cuellos de botella", c::identificarCuellos));
        fila2.add(boton("4. Simular modificaciones…", c::simularModificaciones));
        fila2.add(boton("5. Comparar escenarios", c::compararEscenarios));
        fila2.add(boton("Reiniciar escenario", c::reiniciarEscenario));
        fila2.add(boton("Exportar resultados…", c::exportarResultados));

        superior.add(fila1, BorderLayout.NORTH);
        superior.add(fila2, BorderLayout.SOUTH);
        add(superior, BorderLayout.NORTH);
    }

    /** Crea un botón que ejecuta la acción dada. */
    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion.run());
        return b;
    }

    /** Construye el cuerpo: pestañas de figuras a la izquierda y panel de texto a la derecha. */
    private void construirCuerpo() {
        for (int i = 0; i < PESTANAS.length; i++) {
            PanelGrafico panel = new PanelGrafico();
            panel.setBackground(java.awt.Color.WHITE);
            cuaderno.addTab(PESTANAS[i][1], panel);
            paneles.put(PESTANAS[i][0], panel);
            indicePestana.put(PESTANAS[i][0], i);
        }
        texto.setEditable(false);
        texto.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane desplazamiento = new JScrollPane(texto);
        JPanel derecha = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("Resultados");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 13f));
        titulo.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        derecha.add(titulo, BorderLayout.NORTH);
        derecha.add(desplazamiento, BorderLayout.CENTER);

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, cuaderno, derecha);
        division.setResizeWeight(0.6);
        add(division, BorderLayout.CENTER);
    }

    // ------------------------------------------------------ lectura de controles

    /**
     * Valores actuales de los controles. Reproduce {@code leer_parametros}.
     *
     * @return los parámetros seleccionados
     */
    public Parametros leerParametros() {
        return new Parametros((String) comboAlgoritmo.getSelectedItem(),
                (String) comboModo.getSelectedItem(), campoTasa.getText().trim());
    }

    /**
     * Fija el valor mostrado de la tasa D. Reproduce {@code establecer_tasa}.
     *
     * @param valor nueva tasa
     */
    public void establecerTasa(double valor) {
        campoTasa.setText(Formato.g(valor));
    }

    // --------------------------------------------------------------- resultados

    /**
     * Muestra el texto de resultados. Reproduce {@code mostrar_texto}.
     *
     * @param contenido texto a mostrar
     */
    public void mostrarTexto(String contenido) {
        texto.setText(contenido);
        texto.setCaretPosition(0);
    }

    /**
     * Devuelve el texto de resultados actual. Reproduce {@code obtener_texto}.
     *
     * @return el texto mostrado
     */
    public String obtenerTexto() {
        return texto.getText();
    }

    /**
     * Fija el mensaje de la barra de estado. Reproduce {@code establecer_estado}.
     *
     * @param mensaje mensaje a mostrar
     */
    public void establecerEstado(String mensaje) {
        estado.setText(mensaje);
    }

    /**
     * Muestra un cuadro de mensaje. Reproduce {@code mostrar_mensaje}.
     *
     * @param nivel  "info", "advertencia" o "error"
     * @param titulo título del cuadro
     * @param cuerpo texto del cuadro
     */
    public void mostrarMensaje(String nivel, String titulo, String cuerpo) {
        int tipo;
        switch (nivel) {
            case "advertencia":
                tipo = JOptionPane.WARNING_MESSAGE;
                break;
            case "error":
                tipo = JOptionPane.ERROR_MESSAGE;
                break;
            default:
                tipo = JOptionPane.INFORMATION_MESSAGE;
        }
        JOptionPane.showMessageDialog(this, cuerpo, titulo, tipo);
    }

    // ----------------------------------------------------------------- figuras

    /**
     * Asigna la rutina de dibujo a una pestaña. Reemplaza al par
     * {@code obtener_eje} + {@code refrescar} del original (en Swing el panel se
     * redibuja solo con la rutina asignada).
     *
     * @param nombre  clave de la pestaña
     * @param dibujo  rutina de dibujo
     * @param mostrar si se debe seleccionar la pestaña
     */
    public void establecerDibujo(String nombre, Graficos.Dibujo dibujo, boolean mostrar) {
        paneles.get(nombre).setDibujo(dibujo);
        if (mostrar) {
            cuaderno.setSelectedIndex(indicePestana.get(nombre));
        }
    }

    /**
     * Guarda la figura de una pestaña como PNG. Reproduce {@code guardar_figura}.
     *
     * @param nombre clave de la pestaña
     * @param ruta   ruta del archivo PNG
     */
    public void guardarFigura(String nombre, String ruta) {
        paneles.get(nombre).guardarComoPng(ruta);
    }

    // ----------------------------------------------------------------- diálogos

    /**
     * Pide al usuario un archivo JSON. Reproduce {@code pedir_archivo_json}.
     *
     * @param carpetaInicial carpeta inicial del selector
     * @return la ruta elegida, o {@code null} si se canceló
     */
    public String pedirArchivoJson(String carpetaInicial) {
        JFileChooser selector = new JFileChooser(carpetaInicial);
        selector.setDialogTitle("Selecciona el archivo del recinto");
        selector.setFileFilter(new FileNameExtensionFilter("JSON", "json"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return selector.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    /**
     * Pide al usuario una carpeta de salida. Reproduce {@code pedir_carpeta}.
     *
     * @param carpetaInicial carpeta inicial del selector
     * @return la ruta elegida, o {@code null} si se canceló
     */
    public String pedirCarpeta(String carpetaInicial) {
        JFileChooser selector = new JFileChooser(carpetaInicial);
        selector.setDialogTitle("Carpeta de salida");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return selector.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    /**
     * Abre el diálogo de simulación y devuelve los datos ingresados.
     * Reproduce {@code pedir_modificacion}.
     *
     * @param opciones opciones para los desplegables
     * @return los datos ingresados, o {@code null} si se canceló
     */
    public DatosModificacion pedirModificacion(OpcionesSimulacion opciones) {
        DialogoSimulacion dialogo = new DialogoSimulacion(this, opciones);
        dialogo.setVisible(true);
        return dialogo.getResultado();
    }

    /** Muestra la ventana e inicia el ciclo de la interfaz. Reproduce {@code iniciar}. */
    public void iniciar() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
