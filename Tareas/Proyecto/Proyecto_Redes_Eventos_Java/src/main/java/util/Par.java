package util;

/**
 * Par genérico inmutable de dos valores.
 *
 * <p>Reemplaza a las tuplas de dos elementos que el proyecto en Python usa en
 * varios puntos (por ejemplo, el par propuesta-comparación de los informes).</p>
 *
 * @param <A> tipo del primer elemento
 * @param <B> tipo del segundo elemento
 */
public final class Par<A, B> {

    /** Primer elemento del par. */
    private final A primero;
    /** Segundo elemento del par. */
    private final B segundo;

    /**
     * Crea un par con los dos elementos dados.
     *
     * @param primero primer elemento
     * @param segundo segundo elemento
     */
    public Par(A primero, B segundo) {
        this.primero = primero;
        this.segundo = segundo;
    }

    /** @return el primer elemento del par. */
    public A getPrimero() {
        return primero;
    }

    /** @return el segundo elemento del par. */
    public B getSegundo() {
        return segundo;
    }
}
