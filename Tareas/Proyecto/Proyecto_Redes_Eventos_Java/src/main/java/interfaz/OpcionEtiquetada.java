package interfaz;

/**
 * Opción de un desplegable: el texto que ve el usuario y el valor asociado.
 *
 * <p>Reemplaza a las tuplas {@code (texto, clave)} que el proyecto en Python usa
 * para llenar los combos del diálogo de simulación.</p>
 *
 * @param <T> tipo del valor asociado a la opción
 */
public final class OpcionEtiquetada<T> {

    /** Texto mostrado al usuario. */
    private final String texto;
    /** Valor asociado a la opción. */
    private final T valor;

    /**
     * Crea una opción etiquetada.
     *
     * @param texto texto mostrado
     * @param valor valor asociado
     */
    public OpcionEtiquetada(String texto, T valor) {
        this.texto = texto;
        this.valor = valor;
    }

    /** @return el texto mostrado al usuario. */
    public String getTexto() {
        return texto;
    }

    /** @return el valor asociado a la opción. */
    public T getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return texto;
    }
}
