package common.util;

import java.util.ArrayList;
import java.util.List;


public final class Tabla {

    private Tabla() {}

    public static void imprimir (String[] encabezados, List<String[]> filas, int[] ancho, boolean[] derecha) {
        imprimir(encabezados, filas, ancho, derecha, true);
    }


    public static void imprimir (String[] encabezados, List<String[]> filas, int[] ancho, boolean[] derecha, boolean lineaEncabezado) {
        imprimir(encabezados, filas, ancho, derecha, lineaEncabezado, false);
    }


    public static void imprimir (String[] encabezados, List<String[]> filas, int[] ancho, boolean[] derecha, boolean lineaEncabezado, boolean lineaEntreFilas) {

        String borde = borde(ancho);

        System.out.println(borde);
        imprimirFila(encabezados, ancho, derecha);

        if (lineaEncabezado) {
            System.out.println(borde);
        }

        for (int i = 0; i < filas.size(); i++) {

            imprimirFila(filas.get(i), ancho, derecha);

            if (lineaEntreFilas && i < filas.size() - 1) {
                System.out.println(borde);
            }

        }

        System.out.println(borde);

    }


    private static void imprimirFila (String[] celdas, int[] ancho, boolean[] derecha) {

        List<List<String>> partes = new ArrayList<>();
        int altura = 1;

        for (int c = 0; c < celdas.length; c++) {

            List<String> lineas = partir(celdas[c], ancho[c]);
            partes.add(lineas);
            altura = Math.max(altura, lineas.size());

        }

        for (int l = 0; l < altura; l++) {

            StringBuilder linea = new StringBuilder("|");

            for (int c = 0; c < celdas.length; c++) {

                String texto = l < partes.get(c).size() ? partes.get(c).get(l) : "";
                String relleno = " ".repeat(ancho[c] - texto.length());

                linea.append(' ').append(derecha[c] ? relleno + texto : texto + relleno).append(" |");

            }

            System.out.println(linea);

        }

    }


    private static List<String> partir (String texto, int ancho) {

        List<String> lineas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();

        for (String palabra : texto.replace("\n", " \n ").split(" ")) {

            if (palabra.equals("\n")) {
                lineas.add(actual.toString());
                actual.setLength(0);
                continue;
            }

            while (palabra.length() > ancho) {

                if (!actual.isEmpty()) {
                    lineas.add(actual.toString());
                    actual.setLength(0);
                }

                lineas.add(palabra.substring(0, ancho));
                palabra = palabra.substring(ancho);

            }

            if (!actual.isEmpty() && actual.length() + 1 + palabra.length() > ancho) {
                lineas.add(actual.toString());
                actual.setLength(0);
            }

            if (!actual.isEmpty()) {
                actual.append(' ');
            }

            actual.append(palabra);

        }

        lineas.add(actual.toString());

        return lineas;

    }


    private static String borde (int[] ancho) {

        StringBuilder borde = new StringBuilder("+");

        for (int a : ancho) {
            borde.append("-".repeat(a + 2)).append('+');
        }

        return borde.toString();

    }

}
