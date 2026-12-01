package common.util;

import java.util.NoSuchElementException;
import java.util.Scanner;


public final class Pantalla {

    private static final int LINEAS_EN_BLANCO = 5; // Si se utiliza un IDE, este controla los saltos de lineas

    private Pantalla() {}


    public static void limpiar() {

        if (System.console() != null) {

            try {

                if (System.getProperty("os.name").toLowerCase().contains("win")) {
                    new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                } else {
                    System.out.print("\033[H\033[2J");
                    System.out.flush();
                }

                return;

            } catch (Exception ignored) {
                // Vacio a propocito. No me lo olvide
            }

        }

        for (int i = 0; i < LINEAS_EN_BLANCO; i++) {
            System.out.println();
        }

    }


    public static void pausar(Scanner sc) {

        System.out.print("\nPresione Enter para continuar...");

        try {
            sc.nextLine();
        } catch (NoSuchElementException ignored) {
            // Igual
        }

    }

}
