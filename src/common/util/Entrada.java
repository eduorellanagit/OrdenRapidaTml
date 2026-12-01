package common.util;

import java.math.BigDecimal;
import java.util.Scanner;

public final class Entrada {

    private Entrada() {}

    public static int entero (Scanner sc, String mensaje, int min, int max) {

        while (true) {

            System.out.print(mensaje);
            String linea = sc.nextLine().trim();

            if (!Validador.numero(linea)) {
                System.out.println("Error: ingrese solo numeros.");
                continue;
            }

            int numero = Integer.parseInt(linea);

            if (numero >= min && numero <= max) {
                return numero;
            }

            System.out.println("Error: ingrese un numero entre " + min + " y " + max + ".");

        }

    }


    public static String texto (
            Scanner sc, String mensaje, String error, int minimo, int maximo, boolean numeros,
            boolean mayusculas, boolean espacios, boolean guiones, boolean puntosComas, boolean especiales
    ) {

        while (true) {

            System.out.print(mensaje);
            String texto = sc.nextLine().trim();

            if (Validador.texto(texto, minimo, maximo, numeros, mayusculas, espacios, guiones, puntosComas, especiales)) {
                return texto;
            }

            System.out.println("Error: " + error);

        }

    }


    public static String textoOCero (
            Scanner sc, String mensaje, String error, int minimo, int maximo, boolean numeros,
            boolean mayusculas, boolean espacios, boolean guiones, boolean puntosComas, boolean especiales
    ) {

        while (true) {

            System.out.print(mensaje);
            String texto = sc.nextLine().trim();

            if (texto.equals("0")) {
                return null;
            }

            if (Validador.texto(texto, minimo, maximo, numeros, mayusculas, espacios, guiones, puntosComas, especiales)) {
                return texto;
            }

            System.out.println("Error: " + error);

        }

    }


    public static BigDecimal precioOCero (Scanner sc, String mensaje, BigDecimal maximo) {

        while (true) {

            System.out.print(mensaje);
            String linea = sc.nextLine().trim().replace(',', '.');

            if (linea.equals("0")) {
                return null;
            }

            BigDecimal precio = validarPrecio(linea, maximo);

            if (precio != null) {
                return precio;
            }

        }

    }


    public static String alias (Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);
            String alias = sc.nextLine().trim();

            if (Validador.alias(alias)) {
                return alias;
            }

            System.out.println("Error: el alias debe tener de 3 a 15 caracteres: solo minusculas, numeros, punto o guion bajo.");

        }

    }


    public static String clave (Scanner sc, String mensaje) {

        while (true) {

            System.out.print(mensaje);
            String clave = sc.nextLine().trim();

            if (Validador.clave(clave)) {
                return clave;
            }

            System.out.println("Error: la contraseña debe tener de 8 a 30 caracteres, sin espacios, con una mayuscula, una minuscula y un numero.");

        }

    }


    public static BigDecimal precio (Scanner sc, String mensaje, BigDecimal maximo) {

        while (true) {

            System.out.print(mensaje);
            String linea = sc.nextLine().trim().replace(',', '.');

            BigDecimal precio = validarPrecio(linea, maximo);

            if (precio != null) {
                return precio;
            }

        }

    }


    private static BigDecimal validarPrecio (String linea, BigDecimal maximo) {

        if (!Validador.decimal(linea, 8, 2)) {
            System.out.println("Error: ingrese un precio valido, por ejemplo 4500 o 4500.50 (maximo 2 decimales).");
            return null;
        }

        try {

            BigDecimal precio = new BigDecimal(linea);

            if (precio.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Error: el precio debe ser mayor a 0.");

            } else if (precio.compareTo(maximo) > 0) {
                System.out.println("Error: el precio supera el limite permitido (" + maximo.toPlainString() + ").");

            } else if (precio.scale() > 2) {
                System.out.println("Error: use como maximo 2 decimales.");

            } else {
                return precio;
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: ingrese un precio valido, por ejemplo 4500 o 4500.50.");
        }

        return null;

    }


    public static boolean confirmar (Scanner sc, String mensaje) {

        System.out.println();

        while (true) {

            System.out.print(mensaje + " (s/n): ");
            String respuesta = sc.nextLine().trim().toLowerCase();

            if (respuesta.equals("s")) {
                return true;
            }

            if (respuesta.equals("n")) {
                return false;
            }

            System.out.println("Error: responda s o n.");

        }

    }


    public static void pendiente (String funcion) {
        System.out.println("(pendiente) Todavia no esta hecho: " + funcion + ".");
    }

}
