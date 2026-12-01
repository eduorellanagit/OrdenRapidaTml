package common.util;

import java.math.BigDecimal;

public final class Validador {

    public static final BigDecimal PRECIO_MAXIMO = new BigDecimal("1000000");

    private Validador() {}

    public static boolean texto (
            String texto, int minimo, int maximo, boolean numeros, boolean mayusculas,
            boolean espacios, boolean guiones, boolean puntosComas, boolean especiales
    ) {

        if (texto.length() < minimo || texto.length() > maximo) {
            return false;
        }

        if (texto.startsWith(" ") || texto.endsWith(" ") || texto.contains("  ")) {
            return false;
        }

        for (char c : texto.toCharArray()) {

            boolean valido;

            if (Character.isLetter(c)) {
                valido = mayusculas || Character.isLowerCase(c);
            } else if (c >= '0' && c <= '9') {
                valido = numeros;
            } else if (c == ' ') {
                valido = espacios;
            } else if (c == '_' || c == '-') {
                valido = guiones;
            } else if (c == '.' || c == ',') {
                valido = puntosComas;
            } else {
                valido = especiales;
            }

            if (!valido) {
                return false;
            }

        }

        return true;

    }


    public static boolean alias (String texto) {

        if (texto.length() < 3 || texto.length() > 15) {
            return false;
        }

        for (char c : texto.toCharArray()) {

            boolean valido = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '_';

            if (!valido) {
                return false;
            }

        }

        return true;

    }


    public static boolean clave (String texto) {

        if (texto.length() < 8 || texto.length() > 30) {
            return false;
        }

        boolean mayuscula = false;
        boolean minuscula = false;
        boolean numero = false;

        for (char c : texto.toCharArray()) {

            if (c == ' ') {
                return false;
            }

            if (Character.isUpperCase(c)) {
                mayuscula = true;
            } else if (Character.isLowerCase(c)) {
                minuscula = true;
            } else if (c >= '0' && c <= '9') {
                numero = true;
            }

        }

        return mayuscula && minuscula && numero;

    }


    public static boolean numero (String texto) {

        if (texto.isEmpty() || texto.length() > 9) {
            return false;
        }

        for (char c : texto.toCharArray()) {

            if (c < '0' || c > '9') {
                return false;
            }

        }

        return true;

    }


    public static boolean decimal (String texto, int maximoEnteros, int maximoDecimales) {

        int punto = texto.indexOf('.');

        String enteros = punto < 0 ? texto : texto.substring(0, punto);
        String decimales = punto < 0 ? "" : texto.substring(punto + 1);

        if (enteros.isEmpty() || enteros.length() > maximoEnteros || decimales.length() > maximoDecimales) {
            return false;
        }

        if (punto >= 0 && decimales.isEmpty()) {
            return false;
        }

        for (char c : (enteros + decimales).toCharArray()) {

            if (c < '0' || c > '9') {
                return false;
            }

        }

        return true;

    }

}
