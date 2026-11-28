package util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Utilidades de formato numérico que reproducen la salida de las cadenas de
 * formato de Python usadas en el proyecto original.
 *
 * <p>Java y Python difieren en algunos formatos (por ejemplo {@code %g} o el
 * separador de miles {@code ,}). Esta clase concentra esas conversiones para
 * que los informes de texto salgan idénticos a los del proyecto en Python.</p>
 */
public final class Formato {

    /** Clase de utilidades: no se instancia. */
    private Formato() {
    }

    /**
     * Reproduce el formato {@code :g} de Python (notación "general"): elimina
     * los ceros finales y el punto decimal cuando el número es entero. Por
     * ejemplo, 7.0 -&gt; "7", 2.5 -&gt; "2.5", 1.1 -&gt; "1.1".
     *
     * <p>Python usa, por defecto, 6 cifras significativas para {@code %g}.</p>
     *
     * @param valor número a formatear
     * @return la representación equivalente a {@code "%g" % valor} de Python
     */
    public static String g(double valor) {
        if (valor == 0.0) {
            return "0";
        }
        if (Double.isNaN(valor)) {
            return "nan";
        }
        if (Double.isInfinite(valor)) {
            return valor > 0 ? "inf" : "-inf";
        }
        // Se redondea a 6 cifras significativas, como el %g por defecto de Python.
        BigDecimal redondeado = new BigDecimal(valor).round(new MathContext(6, RoundingMode.HALF_EVEN));
        double v = redondeado.doubleValue();
        double absoluto = Math.abs(v);
        // Python usa notación científica fuera del rango [1e-4, 1e16) aproximadamente;
        // en este proyecto los valores siempre están dentro del rango de notación fija.
        if (absoluto != 0 && (absoluto < 1e-4 || absoluto >= 1e16)) {
            // Caso poco frecuente: se delega en la notación científica de Java.
            return String.format(Locale.US, "%g", v).replaceAll("0+e", "e");
        }
        String texto = redondeado.stripTrailingZeros().toPlainString();
        // stripTrailingZeros puede dejar "-0"; se normaliza.
        if (texto.equals("-0")) {
            return "0";
        }
        return texto;
    }

    /**
     * Formatea un entero con separador de miles por coma, como {@code :,.0f} de
     * Python (por ejemplo 1353.0 -&gt; "1,353").
     *
     * @param valor número a formatear (se redondea al entero más cercano)
     * @return el entero con separador de miles por coma
     */
    public static String miles0(double valor) {
        return String.format(Locale.US, "%,.0f", valor);
    }

    /**
     * Formatea un número con separador de miles por coma y un decimal, como
     * {@code :,.1f} de Python.
     *
     * @param valor número a formatear
     * @return el número con separador de miles y un decimal
     */
    public static String miles1(double valor) {
        return String.format(Locale.US, "%,.1f", valor);
    }

    /**
     * Formatea un número con signo explícito y un decimal, como {@code :+.1f}.
     *
     * @param valor número a formatear
     * @return el número con signo y un decimal
     */
    public static String signo1(double valor) {
        return String.format(Locale.US, "%+.1f", valor);
    }

    /**
     * Formatea un número con signo explícito y dos decimales, como {@code :+.2f}.
     *
     * @param valor número a formatear
     * @return el número con signo y dos decimales
     */
    public static String signo2(double valor) {
        return String.format(Locale.US, "%+.2f", valor);
    }

    /**
     * Formatea un número con signo explícito, separador de miles y sin
     * decimales, como {@code :+,.0f} de Python.
     *
     * @param valor número a formatear
     * @return el número con signo, separador de miles y sin decimales
     */
    public static String signoMiles0(double valor) {
        return String.format(Locale.US, "%+,.0f", valor);
    }

    /**
     * Formatea una fracción como porcentaje entero, como {@code :.0%} o
     * {@code :4.0%} de Python (multiplica por 100 y agrega "%").
     *
     * <p>Importante: en Python el ancho de {@code :4.0%} incluye el propio
     * símbolo "%". Por ejemplo, {@code "{:4.0%}".format(0.71)} -&gt; {@code " 71%"}
     * y {@code "{:4.0%}".format(1.0)} -&gt; {@code "100%"} (ambos de 4 caracteres).
     * Por eso el relleno se aplica a la cadena completa número+"%", no solo al
     * número.</p>
     *
     * @param fraccion valor entre 0 y 1
     * @param ancho    ancho total del campo, incluido el "%" (0 para no rellenar)
     * @return el porcentaje entero con el símbolo "%"
     */
    public static String porcentaje0(double fraccion, int ancho) {
        // Python usa redondeo bancario (half-to-even) en el formateo de %; Math.rint lo replica.
        long entero = (long) Math.rint(fraccion * 100.0);
        String texto = entero + "%";
        if (ancho > 0) {
            // Rellena con espacios a la izquierda hasta el ancho total (número + "%").
            return String.format(Locale.US, "%" + ancho + "s", texto);
        }
        return texto;
    }
}
