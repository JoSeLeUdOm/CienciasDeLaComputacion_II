package modelos;

/**
 * Excepción lanzada cuando los datos del recinto son inconsistentes o inválidos.
 *
 * <p>Equivale a la clase {@code ErrorRecinto(ValueError)} de
 * {@code modelos/red.py}. Se extiende de {@link IllegalArgumentException}, el
 * equivalente en Java de {@code ValueError} de Python, de modo que el manejo de
 * errores del controlador (que captura "ValueError") siga siendo coherente.</p>
 */
public class ErrorRecinto extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el mensaje descriptivo del problema.
     *
     * @param mensaje descripción del error
     */
    public ErrorRecinto(String mensaje) {
        super(mensaje);
    }
}
