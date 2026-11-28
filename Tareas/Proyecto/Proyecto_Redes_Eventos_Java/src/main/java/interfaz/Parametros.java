package interfaz;

/**
 * Valores actuales de los controles de la barra superior de la ventana.
 *
 * <p>Reemplaza al diccionario que devuelve {@code leer_parametros} en la
 * ventana del proyecto en Python. El controlador valida estos valores (la tasa
 * llega como texto tal cual la escribió el usuario).</p>
 */
public final class Parametros {

    /** Algoritmo de flujo seleccionado ("dinic" o "edmonds_karp"). */
    private final String algoritmo;
    /** Modo seleccionado ("ingreso" o "evacuacion"). */
    private final String modo;
    /** Tasa D como texto, tal cual la escribió el usuario. */
    private final String tasa;

    /**
     * Crea el contenedor de parámetros.
     *
     * @param algoritmo algoritmo seleccionado
     * @param modo      modo seleccionado
     * @param tasa      tasa D como texto
     */
    public Parametros(String algoritmo, String modo, String tasa) {
        this.algoritmo = algoritmo;
        this.modo = modo;
        this.tasa = tasa;
    }

    /** @return el algoritmo seleccionado. */
    public String getAlgoritmo() {
        return algoritmo;
    }

    /** @return el modo seleccionado. */
    public String getModo() {
        return modo;
    }

    /** @return la tasa D como texto. */
    public String getTasa() {
        return tasa;
    }
}
