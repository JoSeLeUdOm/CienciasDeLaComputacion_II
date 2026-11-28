package modelos;

import java.util.List;

/**
 * Resultado de comparar el flujo máximo de dos escenarios.
 *
 * <p>Equivale a la dataclass {@code ComparacionEscenarios} de
 * {@code modelos/escenario.py}. El porcentaje de mejora puede ser {@code null}
 * (indefinido) cuando el flujo inicial es 0 y el final es positivo.</p>
 */
public final class ComparacionEscenarios {

    /** Nombre del escenario inicial. */
    private final String nombreInicial;
    /** Nombre del escenario final. */
    private final String nombreFinal;
    /** Flujo máximo del escenario inicial. */
    private final double flujoInicial;
    /** Flujo máximo del escenario final. */
    private final double flujoFinal;
    /** Diferencia absoluta (final - inicial). */
    private final double diferencia;
    /** Porcentaje de mejora ({@code null} si es indefinido). */
    private final Double porcentaje;
    /** Cuellos de botella del escenario inicial. */
    private final List<Cuello> cuellosIniciales;
    /** Cuellos de botella del escenario final. */
    private final List<Cuello> cuellosFinales;
    /** Capacidad total de caminos del escenario inicial. */
    private final double capacidadTotalInicial;
    /** Capacidad total de caminos del escenario final. */
    private final double capacidadTotalFinal;

    /**
     * Crea la comparación de escenarios.
     *
     * @param nombreInicial         nombre del escenario inicial
     * @param nombreFinal           nombre del escenario final
     * @param flujoInicial          flujo del escenario inicial
     * @param flujoFinal            flujo del escenario final
     * @param diferencia            diferencia absoluta
     * @param porcentaje            porcentaje de mejora ({@code null} si indefinido)
     * @param cuellosIniciales      cuellos del escenario inicial
     * @param cuellosFinales        cuellos del escenario final
     * @param capacidadTotalInicial capacidad total inicial
     * @param capacidadTotalFinal   capacidad total final
     */
    public ComparacionEscenarios(String nombreInicial, String nombreFinal, double flujoInicial,
                                 double flujoFinal, double diferencia, Double porcentaje,
                                 List<Cuello> cuellosIniciales, List<Cuello> cuellosFinales,
                                 double capacidadTotalInicial, double capacidadTotalFinal) {
        this.nombreInicial = nombreInicial;
        this.nombreFinal = nombreFinal;
        this.flujoInicial = flujoInicial;
        this.flujoFinal = flujoFinal;
        this.diferencia = diferencia;
        this.porcentaje = porcentaje;
        this.cuellosIniciales = cuellosIniciales;
        this.cuellosFinales = cuellosFinales;
        this.capacidadTotalInicial = capacidadTotalInicial;
        this.capacidadTotalFinal = capacidadTotalFinal;
    }

    /** @return el nombre del escenario inicial. */
    public String getNombreInicial() {
        return nombreInicial;
    }

    /** @return el nombre del escenario final. */
    public String getNombreFinal() {
        return nombreFinal;
    }

    /** @return el flujo del escenario inicial. */
    public double getFlujoInicial() {
        return flujoInicial;
    }

    /** @return el flujo del escenario final. */
    public double getFlujoFinal() {
        return flujoFinal;
    }

    /** @return la diferencia absoluta. */
    public double getDiferencia() {
        return diferencia;
    }

    /** @return el porcentaje de mejora ({@code null} si indefinido). */
    public Double getPorcentaje() {
        return porcentaje;
    }

    /** @return los cuellos del escenario inicial. */
    public List<Cuello> getCuellosIniciales() {
        return cuellosIniciales;
    }

    /** @return los cuellos del escenario final. */
    public List<Cuello> getCuellosFinales() {
        return cuellosFinales;
    }

    /** @return la capacidad total inicial. */
    public double getCapacidadTotalInicial() {
        return capacidadTotalInicial;
    }

    /** @return la capacidad total final. */
    public double getCapacidadTotalFinal() {
        return capacidadTotalFinal;
    }
}
