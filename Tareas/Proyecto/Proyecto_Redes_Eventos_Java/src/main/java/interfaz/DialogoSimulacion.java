package interfaz;

import util.Par;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Formulario modal para elegir y parametrizar una modificación del recinto.
 *
 * <p>Equivale a la clase {@code DialogoSimulacion(tk.Toplevel)} del proyecto en
 * Python, reescrita con Swing. Según la acción elegida muestra solo los campos
 * necesarios; al aceptar, construye el objeto {@link DatosModificacion}.</p>
 */
public final class DialogoSimulacion extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Claves y textos de las acciones disponibles (equivale a ACCIONES). */
    private static final String[][] ACCIONES = {
            {"ancho", "Modificar ancho de un camino"},
            {"capacidad", "Modificar capacidad de un camino"},
            {"agregar", "Agregar un camino"},
            {"mover", "Mover una entrada o salida"},
            {"propuesta", "Aplicar propuesta automática (corte mínimo)"}
    };

    private final transient OpcionesSimulacion opciones;
    /** Resultado del diálogo ({@code null} si se cancela). */
    private transient DatosModificacion resultado;

    private final JComboBox<String> comboAccion = new JComboBox<>();
    private final JLabel etiqueta1 = new JLabel();
    private final JLabel etiqueta2 = new JLabel();
    private final JLabel etiquetaE1 = new JLabel();
    private final JLabel etiquetaE2 = new JLabel();
    private final JComboBox<OpcionEtiquetada<?>> combo1 = new JComboBox<>();
    private final JComboBox<OpcionEtiquetada<?>> combo2 = new JComboBox<>();
    private final JTextField entrada1 = new JTextField(20);
    private final JTextField entrada2 = new JTextField(20);
    private final JCheckBox check = new JCheckBox("Reconectar a la intersección más cercana");

    /**
     * Crea el diálogo de simulación.
     *
     * @param padre    ventana propietaria
     * @param opciones opciones para llenar los desplegables
     */
    public DialogoSimulacion(java.awt.Frame padre, OpcionesSimulacion opciones) {
        super(padre, "Simular modificaciones", true);
        this.opciones = opciones;
        construir();
        actualizarCampos();
        pack();
        setLocationRelativeTo(padre);
    }

    /** @return los datos ingresados, o {@code null} si se canceló. */
    public DatosModificacion getResultado() {
        return resultado;
    }

    /** Construye y coloca los componentes del formulario. */
    private void construir() {
        JPanel marco = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.anchor = GridBagConstraints.WEST;

        for (String[] accion : ACCIONES) {
            comboAccion.addItem(accion[1]);
        }
        colocar(marco, c, 0, new JLabel("Modificación:"), comboAccion);
        colocar(marco, c, 1, etiqueta1, combo1);
        colocar(marco, c, 2, etiqueta2, combo2);
        colocar(marco, c, 3, etiquetaE1, entrada1);
        colocar(marco, c, 4, etiquetaE2, entrada2);
        c.gridx = 1;
        c.gridy = 5;
        marco.add(check, c);

        JButton aceptar = new JButton("Aplicar");
        aceptar.addActionListener(e -> aceptar());
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel();
        botones.add(aceptar);
        botones.add(cancelar);
        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.EAST;
        marco.add(botones, c);

        comboAccion.addActionListener(e -> actualizarCampos());
        setContentPane(marco);
    }

    /** Coloca una fila etiqueta + campo en la rejilla. */
    private void colocar(JPanel marco, GridBagConstraints c, int fila, JLabel etiqueta,
                         java.awt.Component campo) {
        c.gridx = 0;
        c.gridy = fila;
        c.gridwidth = 1;
        marco.add(etiqueta, c);
        c.gridx = 1;
        marco.add(campo, c);
    }

    /** Devuelve la clave de la acción seleccionada ("ancho", "mover", ...). */
    private String claveAccion() {
        return ACCIONES[comboAccion.getSelectedIndex()][0];
    }

    /** Muestra solo los campos que necesita la acción elegida. Reproduce {@code _actualizar_campos}. */
    private void actualizarCampos() {
        String accion = claveAccion();
        // Se ocultan todos y luego se habilitan los pertinentes.
        ocultarFila(etiqueta1, combo1);
        ocultarFila(etiqueta2, combo2);
        ocultarFila(etiquetaE1, entrada1);
        ocultarFila(etiquetaE2, entrada2);
        check.setVisible(false);
        check.setSelected(false);
        entrada1.setText("");
        entrada2.setText("");

        switch (accion) {
            case "ancho":
                filaCombo(etiqueta1, combo1, "Camino:", opciones.getCaminos());
                filaEntrada(etiquetaE1, entrada1, "Nuevo ancho (m):");
                break;
            case "capacidad":
                filaCombo(etiqueta1, combo1, "Camino:", opciones.getCaminos());
                filaEntrada(etiquetaE1, entrada1, "Nueva capacidad (p/s):");
                break;
            case "agregar":
                filaCombo(etiqueta1, combo1, "Nodo origen:", opciones.getNodos());
                filaCombo(etiqueta2, combo2, "Nodo destino:", opciones.getNodos());
                filaEntrada(etiquetaE1, entrada1, "Ancho (m):");
                break;
            case "mover":
                filaCombo(etiqueta1, combo1, "Entrada o salida:", opciones.getAccesos());
                filaEntrada(etiquetaE1, entrada1, "Nueva x (m):");
                filaEntrada(etiquetaE2, entrada2, "Nueva y (m):");
                check.setVisible(true);
                break;
            case "propuesta":
            default:
                filaCombo(etiqueta1, combo1, "Propuesta:", opciones.getPropuestas());
                break;
        }
        pack();
    }

    /** Oculta una fila etiqueta + campo. */
    private void ocultarFila(JLabel etiqueta, java.awt.Component campo) {
        etiqueta.setVisible(false);
        campo.setVisible(false);
    }

    /** Configura una fila con un combo y sus opciones. */
    private void filaCombo(JLabel etiqueta, JComboBox<OpcionEtiquetada<?>> combo, String texto,
                           List<? extends OpcionEtiquetada<?>> valores) {
        etiqueta.setText(texto);
        etiqueta.setVisible(true);
        DefaultComboBoxModel<OpcionEtiquetada<?>> modelo = new DefaultComboBoxModel<>();
        for (OpcionEtiquetada<?> opcion : valores) {
            modelo.addElement(opcion);
        }
        combo.setModel(modelo);
        combo.setVisible(true);
        if (!valores.isEmpty()) {
            combo.setSelectedIndex(0);
        }
    }

    /** Configura una fila con una entrada de texto. */
    private void filaEntrada(JLabel etiqueta, JTextField entrada, String texto) {
        etiqueta.setText(texto);
        etiqueta.setVisible(true);
        entrada.setVisible(true);
    }

    /** Valor asociado a la opción seleccionada de un combo. */
    private Object valorSeleccionado(JComboBox<OpcionEtiquetada<?>> combo) {
        OpcionEtiquetada<?> opcion = (OpcionEtiquetada<?>) combo.getSelectedItem();
        return opcion != null ? opcion.getValor() : null;
    }

    /** Construye el resultado y cierra el diálogo. Reproduce {@code _aceptar}. */
    @SuppressWarnings("unchecked")
    private void aceptar() {
        String accion = claveAccion();
        DatosModificacion datos = new DatosModificacion();
        datos.setAccion(accion);
        datos.setValor(entrada1.getText().trim());
        datos.setValor2(entrada2.getText().trim());
        datos.setReconectar(check.isSelected());
        switch (accion) {
            case "ancho":
            case "capacidad":
                datos.setCamino((Par<String, String>) valorSeleccionado(combo1));
                break;
            case "agregar":
                datos.setOrigen((String) valorSeleccionado(combo1));
                datos.setDestino((String) valorSeleccionado(combo2));
                break;
            case "mover":
                datos.setAcceso((String) valorSeleccionado(combo1));
                break;
            default:
                datos.setPropuesta((String) valorSeleccionado(combo1));
                break;
        }
        resultado = datos;
        dispose();
    }
}
