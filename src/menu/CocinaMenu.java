package menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import producto.service.PlatosAgotados;
import ticket.service.OrdenesEnProceso;
import ticket.service.OrdenesNuevas;

import java.util.Scanner;

public class CocinaMenu {

    private final Scanner sc;
    private final OrdenesNuevas ordenesNuevas;
    private final OrdenesEnProceso ordenesEnProceso;
    private final PlatosAgotados platosAgotados;

    public CocinaMenu(Scanner sc, OrdenesNuevas ordenesNuevas, OrdenesEnProceso ordenesEnProceso,
                      PlatosAgotados platosAgotados) {
        this.sc = sc;
        this.ordenesNuevas = ordenesNuevas;
        this.ordenesEnProceso = ordenesEnProceso;
        this.platosAgotados = platosAgotados;
    }

    public void iniciar(Sesion sesion) {

        boolean cerrar = false;

        do {

            Pantalla.limpiar();

            System.out.println("=== Cocina ===\n");
            System.out.println("Bienvenido " + sesion.getAlias() + ", este es el menu principal.\n");
            System.out.println("1. Ordenes nuevas");
            System.out.println("2. Ordenes en proceso");
            System.out.println("3. Platos agotados");
            System.out.println("0. Cerrar sesion\n");

            int op = Entrada.entero(sc, "Elija su opcion: ", 0, 3);

            switch (op) {

                case 1 -> {
                    ordenesNuevas.gestionar(sc, sesion);
                    Pantalla.pausar(sc);
                }

                case 2 -> {
                    ordenesEnProceso.gestionar(sc, sesion);
                    Pantalla.pausar(sc);
                }

                case 3 -> {
                    platosAgotados.gestionar(sc, sesion);
                    Pantalla.pausar(sc);
                }

                case 0 -> cerrar = Entrada.confirmar(sc, "Deseas cerrar sesion?");

            }

        } while (!cerrar);

    }

}
