package util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lector y escritor de JSON mínimo, sin dependencias externas.
 *
 * <p>Reemplaza al módulo {@code json} de la biblioteca estándar de Python, que
 * el proyecto original usa para leer y escribir el archivo del recinto. Se
 * implementa a mano para que el proyecto Java no dependa de librerías externas
 * (solo del JDK), tal como se decidió en el diseño de la migración.</p>
 *
 * <p>Correspondencia de tipos tras el análisis:</p>
 * <ul>
 *   <li>objeto JSON &rarr; {@link LinkedHashMap LinkedHashMap&lt;String, Object&gt;}
 *       (conserva el orden de las claves),</li>
 *   <li>arreglo JSON &rarr; {@link ArrayList ArrayList&lt;Object&gt;},</li>
 *   <li>número &rarr; {@link Double},</li>
 *   <li>cadena &rarr; {@link String},</li>
 *   <li>{@code true}/{@code false} &rarr; {@link Boolean},</li>
 *   <li>{@code null} &rarr; {@code null}.</li>
 * </ul>
 */
public final class Json {

    /** Clase de utilidades: no se instancia. */
    private Json() {
    }

    // ============================================================= ANÁLISIS

    /**
     * Analiza una cadena JSON y devuelve la estructura de datos equivalente.
     *
     * @param texto contenido JSON
     * @return la estructura analizada (Map, List, String, Double, Boolean o null)
     * @throws IllegalArgumentException si el texto no es JSON válido
     */
    public static Object parse(String texto) {
        Analizador analizador = new Analizador(texto);
        analizador.saltarEspacios();
        Object valor = analizador.leerValor();
        analizador.saltarEspacios();
        if (!analizador.finalizado()) {
            throw new IllegalArgumentException("texto sobrante tras el JSON en la posición "
                    + analizador.posicion());
        }
        return valor;
    }

    /**
     * Analizador recursivo descendente que recorre el texto carácter a carácter.
     */
    private static final class Analizador {
        private final String texto;
        private int indice;

        private Analizador(String texto) {
            this.texto = texto;
            this.indice = 0;
        }

        private boolean finalizado() {
            return indice >= texto.length();
        }

        private int posicion() {
            return indice;
        }

        /** Avanza mientras haya espacios en blanco. */
        private void saltarEspacios() {
            while (indice < texto.length() && Character.isWhitespace(texto.charAt(indice))) {
                indice++;
            }
        }

        /** Lee el valor JSON que empieza en la posición actual. */
        private Object leerValor() {
            saltarEspacios();
            if (finalizado()) {
                throw new IllegalArgumentException("JSON incompleto");
            }
            char c = texto.charAt(indice);
            switch (c) {
                case '{':
                    return leerObjeto();
                case '[':
                    return leerArreglo();
                case '"':
                    return leerCadena();
                case 't':
                case 'f':
                    return leerBooleano();
                case 'n':
                    return leerNulo();
                default:
                    return leerNumero();
            }
        }

        /** Lee un objeto JSON y lo devuelve como mapa ordenado. */
        private Map<String, Object> leerObjeto() {
            Map<String, Object> objeto = new LinkedHashMap<>();
            indice++; // consume '{'
            saltarEspacios();
            if (texto.charAt(indice) == '}') {
                indice++;
                return objeto;
            }
            while (true) {
                saltarEspacios();
                String clave = leerCadena();
                saltarEspacios();
                if (texto.charAt(indice) != ':') {
                    throw new IllegalArgumentException("se esperaba ':' en la posición " + indice);
                }
                indice++; // consume ':'
                Object valor = leerValor();
                objeto.put(clave, valor);
                saltarEspacios();
                char siguiente = texto.charAt(indice);
                if (siguiente == ',') {
                    indice++;
                } else if (siguiente == '}') {
                    indice++;
                    break;
                } else {
                    throw new IllegalArgumentException("se esperaba ',' o '}' en la posición " + indice);
                }
            }
            return objeto;
        }

        /** Lee un arreglo JSON y lo devuelve como lista. */
        private List<Object> leerArreglo() {
            List<Object> lista = new ArrayList<>();
            indice++; // consume '['
            saltarEspacios();
            if (texto.charAt(indice) == ']') {
                indice++;
                return lista;
            }
            while (true) {
                Object valor = leerValor();
                lista.add(valor);
                saltarEspacios();
                char siguiente = texto.charAt(indice);
                if (siguiente == ',') {
                    indice++;
                } else if (siguiente == ']') {
                    indice++;
                    break;
                } else {
                    throw new IllegalArgumentException("se esperaba ',' o ']' en la posición " + indice);
                }
            }
            return lista;
        }

        /** Lee una cadena JSON entre comillas, interpretando los escapes. */
        private String leerCadena() {
            if (texto.charAt(indice) != '"') {
                throw new IllegalArgumentException("se esperaba '\"' en la posición " + indice);
            }
            indice++; // consume la comilla de apertura
            StringBuilder constructor = new StringBuilder();
            while (true) {
                char c = texto.charAt(indice++);
                if (c == '"') {
                    break;
                }
                if (c == '\\') {
                    char escape = texto.charAt(indice++);
                    switch (escape) {
                        case '"':
                            constructor.append('"');
                            break;
                        case '\\':
                            constructor.append('\\');
                            break;
                        case '/':
                            constructor.append('/');
                            break;
                        case 'b':
                            constructor.append('\b');
                            break;
                        case 'f':
                            constructor.append('\f');
                            break;
                        case 'n':
                            constructor.append('\n');
                            break;
                        case 'r':
                            constructor.append('\r');
                            break;
                        case 't':
                            constructor.append('\t');
                            break;
                        case 'u':
                            String hex = texto.substring(indice, indice + 4);
                            constructor.append((char) Integer.parseInt(hex, 16));
                            indice += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("escape inválido: \\" + escape);
                    }
                } else {
                    constructor.append(c);
                }
            }
            return constructor.toString();
        }

        /** Lee un número JSON y lo devuelve como {@link Double}. */
        private Double leerNumero() {
            int inicio = indice;
            while (indice < texto.length() && "+-0123456789.eE".indexOf(texto.charAt(indice)) >= 0) {
                indice++;
            }
            String numero = texto.substring(inicio, indice);
            if (numero.isEmpty()) {
                throw new IllegalArgumentException("número inválido en la posición " + inicio);
            }
            return Double.parseDouble(numero);
        }

        /** Lee el literal {@code true} o {@code false}. */
        private Boolean leerBooleano() {
            if (texto.startsWith("true", indice)) {
                indice += 4;
                return Boolean.TRUE;
            }
            if (texto.startsWith("false", indice)) {
                indice += 5;
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("booleano inválido en la posición " + indice);
        }

        /** Lee el literal {@code null}. */
        private Object leerNulo() {
            if (texto.startsWith("null", indice)) {
                indice += 4;
                return null;
            }
            throw new IllegalArgumentException("se esperaba 'null' en la posición " + indice);
        }
    }

    // ============================================================= SERIALIZACIÓN

    /**
     * Convierte una estructura de datos (Map, List, String, Number, Boolean o
     * null) en una cadena JSON con sangría de dos espacios.
     * Reemplaza a {@code json.dumps(..., ensure_ascii=False, indent=2)}.
     *
     * @param valor estructura a serializar
     * @return el texto JSON con sangría
     */
    public static String dumps(Object valor) {
        StringBuilder constructor = new StringBuilder();
        escribir(valor, constructor, 0);
        return constructor.toString();
    }

    /** Escribe recursivamente el valor con la sangría indicada. */
    private static void escribir(Object valor, StringBuilder sb, int nivel) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof Map) {
            escribirObjeto((Map<?, ?>) valor, sb, nivel);
        } else if (valor instanceof List) {
            escribirArreglo((List<?>) valor, sb, nivel);
        } else if (valor instanceof String) {
            escribirCadena((String) valor, sb);
        } else if (valor instanceof Boolean) {
            sb.append(valor.toString());
        } else if (valor instanceof Number) {
            escribirNumero((Number) valor, sb);
        } else {
            escribirCadena(valor.toString(), sb);
        }
    }

    /** Escribe un objeto JSON con sus pares clave-valor sangrados. */
    private static void escribirObjeto(Map<?, ?> mapa, StringBuilder sb, int nivel) {
        if (mapa.isEmpty()) {
            sb.append("{}");
            return;
        }
        sb.append("{\n");
        int i = 0;
        for (Map.Entry<?, ?> entrada : mapa.entrySet()) {
            sangria(sb, nivel + 1);
            escribirCadena(entrada.getKey().toString(), sb);
            sb.append(": ");
            escribir(entrada.getValue(), sb, nivel + 1);
            if (++i < mapa.size()) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sangria(sb, nivel);
        sb.append("}");
    }

    /** Escribe un arreglo JSON con sus elementos sangrados. */
    private static void escribirArreglo(List<?> lista, StringBuilder sb, int nivel) {
        if (lista.isEmpty()) {
            sb.append("[]");
            return;
        }
        sb.append("[\n");
        for (int i = 0; i < lista.size(); i++) {
            sangria(sb, nivel + 1);
            escribir(lista.get(i), sb, nivel + 1);
            if (i + 1 < lista.size()) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sangria(sb, nivel);
        sb.append("]");
    }

    /** Agrega la sangría correspondiente al nivel (dos espacios por nivel). */
    private static void sangria(StringBuilder sb, int nivel) {
        for (int i = 0; i < nivel; i++) {
            sb.append("  ");
        }
    }

    /** Escribe una cadena JSON escapando los caracteres especiales. */
    private static void escribirCadena(String texto, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                default:
                    sb.append(c);
            }
        }
        sb.append('"');
    }

    /** Escribe un número: entero sin decimales o número con decimales. */
    private static void escribirNumero(Number numero, StringBuilder sb) {
        double valor = numero.doubleValue();
        if (valor == Math.rint(valor) && !Double.isInfinite(valor)) {
            sb.append(Long.toString((long) valor));
        } else {
            sb.append(Double.toString(valor));
        }
    }

    // ============================================================= AYUDAS DE LECTURA

    /**
     * Convierte un valor JSON numérico a {@code double}.
     *
     * @param valor valor leído del JSON (Number o String)
     * @return su valor como {@code double}
     */
    public static double aDouble(Object valor) {
        if (valor instanceof Number) {
            return ((Number) valor).doubleValue();
        }
        return Double.parseDouble(valor.toString());
    }

    /**
     * Convierte un valor JSON numérico a {@code int}.
     *
     * @param valor valor leído del JSON (Number o String)
     * @return su valor como {@code int}
     */
    public static int aInt(Object valor) {
        if (valor instanceof Number) {
            return ((Number) valor).intValue();
        }
        return (int) Double.parseDouble(valor.toString());
    }
}
