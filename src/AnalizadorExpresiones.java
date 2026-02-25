import java.util.ArrayList;
import java.util.List;

/**
 * Clase con métodos para analizar expresiones aritméticas utilizando pilas.
 * Soporta:
 * - Validación de caracteres permitidos
 * - Balanceo de (), [], {}
 * - Validación sintáctica básica
 * - Conversión de infija a postfija
 * - Traza paso a paso de la conversión
 */
public class AnalizadorExpresiones {

    private AnalizadorExpresiones() {
        // Evita instanciación (clase utilitaria).
    }

    public static String normalizar(String expresion) {
        if (expresion == null) {
            return "";
        }
        return expresion.replaceAll("\\s+", "");
    }

    public static boolean estaVaciaONula(String expresion) {
        return expresion == null || normalizar(expresion).isEmpty();
    }

    /**
     * Permite letras, dígitos, operadores aritméticos, punto decimal y delimitadores.
     */
    public static boolean validarCaracteresPermitidos(String expresion) {
        String exp = normalizar(expresion);
        if (exp.isEmpty()) return false;

        for (int i = 0; i < exp.length(); i++) {
            char c = exp.charAt(i);

            if (Character.isLetterOrDigit(c)) continue;
            if (c == '.' || esOperador(c) || esApertura(c) || esCierre(c)) continue;

            return false;
        }
        return true;
    }

    /**
     * Valida el balanceo de (), [], {} con una pila de caracteres.
     */
    public static boolean validarBalanceo(String expresion) {
        String exp = normalizar(expresion);
        Pila<Character> pila = new Pila<>();

        for (int i = 0; i < exp.length(); i++) {
            char c = exp.charAt(i);

            if (esApertura(c)) {
                pila.apilar(c);
            } else if (esCierre(c)) {
                if (pila.estaVacia()) {
                    return false;
                }
                char apertura = pila.desapilar();
                if (!hacenPareja(apertura, c)) {
                    return false;
                }
            }
        }

        return pila.estaVacia();
    }

    /**
     * Validación sintáctica básica (no es un parser completo).
     * Detecta:
     * - operador al inicio o al final
     * - dos operadores seguidos
     * - separadores mal colocados
     * - paréntesis vacíos ()
     * - operando seguido de apertura sin operador (ej: 2(3+4))
     * - cierre seguido de operando sin operador (ej: )a )
     */
    public static boolean validarSintaxisBasica(String expresion) {
        String exp = normalizar(expresion);

        if (exp.isEmpty()) return false;
        if (!validarCaracteresPermitidos(exp)) return false;
        if (!validarBalanceo(exp)) return false;

        char primero = exp.charAt(0);
        char ultimo = exp.charAt(exp.length() - 1);

        if (esOperador(primero) || esOperador(ultimo)) {
            return false;
        }

        for (int i = 0; i < exp.length(); i++) {
            char actual = exp.charAt(i);

            if (i < exp.length() - 1) {
                char siguiente = exp.charAt(i + 1);

                // Dos operadores seguidos: ++, *-, etc. (se simplifica: no se permite operador unario)
                if (esOperador(actual) && esOperador(siguiente)) {
                    return false;
                }

                // Paréntesis vacíos
                if (esApertura(actual) && esCierre(siguiente)) {
                    return false;
                }

                // Operando seguido de apertura sin operador: 2(3+4), a(b+c)
                if (esOperando(actual) && esApertura(siguiente)) {
                    return false;
                }

                // Cierre seguido de operando sin operador: )a o )2
                if (esCierre(actual) && esOperando(siguiente)) {
                    return false;
                }

                // Cierre seguido de apertura sin operador: )(  o )( sin operador
                if (esCierre(actual) && esApertura(siguiente)) {
                    return false;
                }

                // Apertura seguida de operador
                if (esApertura(actual) && esOperador(siguiente)) {
                    return false;
                }

                // Operador seguido de cierre
                if (esOperador(actual) && esCierre(siguiente)) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Valida la expresión y devuelve un mensaje descriptivo.
     */
    public static String validarExpresion(String expresion) {
        if (estaVaciaONula(expresion)) {
            return "Expresión inválida: está vacía.";
        }
        if (!validarCaracteresPermitidos(expresion)) {
            return "Expresión inválida: contiene caracteres no permitidos.";
        }
        if (!validarBalanceo(expresion)) {
            return "Expresión inválida: los símbolos de agrupación no están balanceados.";
        }
        if (!validarSintaxisBasica(expresion)) {
            return "Expresión inválida: error de sintaxis básica (operadores o agrupación mal ubicados).";
        }
        return "Expresión válida.";
    }

    /**
     * Convierte una expresión infija a postfija (Shunting-yard simplificado).
     * Soporta operandos alfanuméricos y números con punto decimal.
     * La salida separa tokens con espacios.
     */
    public static String convertirInfijaAPostfija(String expresion) {
        String exp = normalizar(expresion);

        if (!"Expresión válida.".equals(validarExpresion(exp))) {
            throw new IllegalArgumentException("No se puede convertir: la expresión es inválida.");
        }

        Pila<Character> operadores = new Pila<>();
        StringBuilder salida = new StringBuilder();

        int i = 0;
        while (i < exp.length()) {
            char c = exp.charAt(i);

            // Operando: letras/dígitos (soporta tokens de varios caracteres, ej: var1, 123, 12.5)
            if (Character.isLetterOrDigit(c) || c == '.') {
                StringBuilder token = new StringBuilder();

                // Un token puede empezar con letra o dígito; si es numérico puede contener '.'
                while (i < exp.length()) {
                    char t = exp.charAt(i);
                    if (Character.isLetterOrDigit(t) || t == '.') {
                        token.append(t);
                        i++;
                    } else {
                        break;
                    }
                }

                salida.append(token).append(' ');
                continue; // ya avanzamos i dentro del while
            }

            // Apertura
            if (esApertura(c)) {
                operadores.apilar(c);
            }
            // Cierre
            else if (esCierre(c)) {
                while (!operadores.estaVacia() && !esApertura(operadores.cima())) {
                    salida.append(operadores.desapilar()).append(' ');
                }

                if (operadores.estaVacia()) {
                    throw new IllegalArgumentException("Error de conversión: delimitadores desbalanceados.");
                }

                operadores.desapilar(); // eliminar apertura
            }
            // Operador
            else if (esOperador(c)) {
                while (!operadores.estaVacia()
                        && esOperador(operadores.cima())
                        && debeDesapilarAntes(c, operadores.cima())) {
                    salida.append(operadores.desapilar()).append(' ');
                }
                operadores.apilar(c);
            }

            i++;
        }

        while (!operadores.estaVacia()) {
            char op = operadores.desapilar();
            if (esApertura(op)) {
                throw new IllegalArgumentException("Error de conversión: delimitadores desbalanceados.");
            }
            salida.append(op).append(' ');
        }

        return salida.toString().trim();
    }

    /**
     * Genera una traza paso a paso de la conversión infija -> postfija.
     */
    public static List<String> generarTrazaConversion(String expresion) {
        String exp = normalizar(expresion);

        if (!"Expresión válida.".equals(validarExpresion(exp))) {
            throw new IllegalArgumentException("No se puede generar traza: la expresión es inválida.");
        }

        List<String> traza = new ArrayList<>();
        Pila<Character> operadores = new Pila<>();
        StringBuilder salida = new StringBuilder();

        traza.add(formatearLineaTraza("Paso", "Símbolo", "Acción", "Pila", "Salida"));
        traza.add("-".repeat(115));

        int paso = 1;
        int i = 0;

        while (i < exp.length()) {
            char c = exp.charAt(i);

            if (Character.isLetterOrDigit(c) || c == '.') {
                StringBuilder token = new StringBuilder();
                int inicio = i;

                while (i < exp.length()) {
                    char t = exp.charAt(i);
                    if (Character.isLetterOrDigit(t) || t == '.') {
                        token.append(t);
                        i++;
                    } else {
                        break;
                    }
                }

                salida.append(token).append(' ');
                traza.add(formatearLineaTraza(
                        String.valueOf(paso++),
                        token.toString(),
                        "Operando -> se envía a salida",
                        estadoPila(operadores),
                        salida.toString().trim()
                ));
                continue;
            }

            if (esApertura(c)) {
                operadores.apilar(c);
                traza.add(formatearLineaTraza(
                        String.valueOf(paso++),
                        String.valueOf(c),
                        "Apertura -> push",
                        estadoPila(operadores),
                        salida.toString().trim()
                ));
            } else if (esCierre(c)) {
                while (!operadores.estaVacia() && !esApertura(operadores.cima())) {
                    salida.append(operadores.desapilar()).append(' ');
                }
                if (!operadores.estaVacia() && esApertura(operadores.cima())) {
                    operadores.desapilar(); // eliminar apertura
                }

                traza.add(formatearLineaTraza(
                        String.valueOf(paso++),
                        String.valueOf(c),
                        "Cierre -> pop hasta apertura",
                        estadoPila(operadores),
                        salida.toString().trim()
                ));
            } else if (esOperador(c)) {
                while (!operadores.estaVacia()
                        && esOperador(operadores.cima())
                        && debeDesapilarAntes(c, operadores.cima())) {
                    salida.append(operadores.desapilar()).append(' ');
                }
                operadores.apilar(c);

                traza.add(formatearLineaTraza(
                        String.valueOf(paso++),
                        String.valueOf(c),
                        "Operador -> compara precedencia y push",
                        estadoPila(operadores),
                        salida.toString().trim()
                ));
            }

            i++;
        }

        while (!operadores.estaVacia()) {
            salida.append(operadores.desapilar()).append(' ');
        }

        traza.add(formatearLineaTraza(
                String.valueOf(paso),
                "FIN",
                "Vaciar pila restante",
                estadoPila(operadores),
                salida.toString().trim()
        ));

        return traza;
    }

    // =========================
    // MÉTODOS AUXILIARES
    // =========================

    private static boolean esOperando(char c) {
        return Character.isLetterOrDigit(c) || c == '.';
    }

    private static boolean esOperador(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '^';
    }

    private static boolean esApertura(char c) {
        return c == '(' || c == '[' || c == '{';
    }

    private static boolean esCierre(char c) {
        return c == ')' || c == ']' || c == '}';
    }

    private static boolean hacenPareja(char apertura, char cierre) {
        return (apertura == '(' && cierre == ')')
                || (apertura == '[' && cierre == ']')
                || (apertura == '{' && cierre == '}');
    }

    private static int precedencia(char operador) {
        switch (operador) {
            case '^':
                return 3;
            case '*':
            case '/':
            case '%':
                return 2;
            case '+':
            case '-':
                return 1;
            default:
                return -1;
        }
    }

    private static boolean esAsociativoIzquierda(char operador) {
        // ^ usualmente se maneja como asociativo a la derecha
        return operador != '^';
    }

    /**
     * Determina si debe desapilarse el operador de la pila antes de insertar el actual.
     */
    private static boolean debeDesapilarAntes(char actual, char enPila) {
        int pActual = precedencia(actual);
        int pEnPila = precedencia(enPila);

        if (esAsociativoIzquierda(actual)) {
            return pActual <= pEnPila;
        } else {
            return pActual < pEnPila;
        }
    }

    private static String estadoPila(Pila<Character> pila) {
        return pila.toString();
    }

    private static String formatearLineaTraza(String paso, String simbolo, String accion, String pila, String salida) {
        return String.format("%-6s | %-12s | %-40s | %-25s | %s",
                paso, simbolo, accion, pila, salida);
    }
}