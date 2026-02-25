//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.List;
import java.util.Scanner;

/**
 * Programa principal con menú para interactuar con el análisis de expresiones aritméticas.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static String expresionActual = "";

    public static void main(String[] args) {
        menu();
    }

    public static void menu() {
        int opcion;

        do {
            mostrarEncabezado();
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    ingresarExpresion();
                    break;
                case 2:
                    mostrarExpresionActual();
                    break;
                case 3:
                    validarExpresion();
                    break;
                case 4:
                    convertirAPostfija();
                    break;
                case 5:
                    mostrarTrazaConversion();
                    break;
                case 6:
                    limpiarExpresion();
                    break;
                case 7:
                    System.out.println("\nSaliendo del programa... ¡Hasta luego!");
                    break;
                default:
                    System.out.println("\nOpción inválida. Intente nuevamente.");
            }

            if (opcion != 7) {
                pausar();
            }

        } while (opcion != 7);
    }

    private static void mostrarEncabezado() {
        System.out.println("\n========================================================");
        System.out.println("   ESTUDIO DE CASO 1 - PILAS");
        System.out.println("   Análisis de expresiones aritméticas (Java)");
        System.out.println("========================================================");
    }

    private static void mostrarMenu() {
        System.out.println("1. Ingresar expresión aritmética");
        System.out.println("2. Mostrar expresión actual");
        System.out.println("3. Validar expresión (caracteres, balanceo y sintaxis básica)");
        System.out.println("4. Convertir expresión infija a postfija");
        System.out.println("5. Mostrar traza paso a paso de la conversión");
        System.out.println("6. Limpiar expresión actual");
        System.out.println("7. Salir");
        System.out.println("--------------------------------------------------------");
    }

    private static void ingresarExpresion() {
        System.out.print("\nIngrese la expresión aritmética: ");
        expresionActual = scanner.nextLine();
        System.out.println("Expresión almacenada correctamente.");
    }

    private static void mostrarExpresionActual() {
        if (AnalizadorExpresiones.estaVaciaONula(expresionActual)) {
            System.out.println("\nNo hay una expresión almacenada.");
        } else {
            System.out.println("\nExpresión actual: " + expresionActual);
        }
    }

    private static void validarExpresion() {
        if (AnalizadorExpresiones.estaVaciaONula(expresionActual)) {
            System.out.println("\nPrimero debe ingresar una expresión.");
            return;
        }

        String resultado = AnalizadorExpresiones.validarExpresion(expresionActual);
        System.out.println("\nResultado de validación: " + resultado);
    }

    private static void convertirAPostfija() {
        if (AnalizadorExpresiones.estaVaciaONula(expresionActual)) {
            System.out.println("\nPrimero debe ingresar una expresión.");
            return;
        }

        try {
            String validacion = AnalizadorExpresiones.validarExpresion(expresionActual);
            if (!"Expresión válida.".equals(validacion)) {
                System.out.println("\nNo se puede convertir.");
                System.out.println("Detalle: " + validacion);
                return;
            }

            String postfija = AnalizadorExpresiones.convertirInfijaAPostfija(expresionActual);
            System.out.println("\nExpresión infija : " + AnalizadorExpresiones.normalizar(expresionActual));
            System.out.println("Expresión postfija: " + postfija);

        } catch (Exception e) {
            System.out.println("\nError al convertir la expresión: " + e.getMessage());
        }
    }

    private static void mostrarTrazaConversion() {
        if (AnalizadorExpresiones.estaVaciaONula(expresionActual)) {
            System.out.println("\nPrimero debe ingresar una expresión.");
            return;
        }

        try {
            String validacion = AnalizadorExpresiones.validarExpresion(expresionActual);
            if (!"Expresión válida.".equals(validacion)) {
                System.out.println("\nNo se puede generar la traza.");
                System.out.println("Detalle: " + validacion);
                return;
            }

            List<String> traza = AnalizadorExpresiones.generarTrazaConversion(expresionActual);

            System.out.println("\nTRAZA DE CONVERSIÓN (Infija -> Postfija)");
            System.out.println("Expresión: " + AnalizadorExpresiones.normalizar(expresionActual));
            System.out.println();

            for (String linea : traza) {
                System.out.println(linea);
            }

        } catch (Exception e) {
            System.out.println("\nError al generar traza: " + e.getMessage());
        }
    }

    private static void limpiarExpresion() {
        expresionActual = "";
        System.out.println("\nLa expresión actual ha sido eliminada.");
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                String entrada = scanner.nextLine();
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Debe ingresar un número entero.");
            }
        }
    }

    private static void pausar() {
        System.out.print("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }
}