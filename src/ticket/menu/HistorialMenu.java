package ticket.menu;

import common.Sesion;
import common.enums.Estado;
import common.util.Entrada;
import common.util.Pantalla;
import ticket.service.VerHistorial;

import java.util.Scanner;

public class HistorialMenu {

    private final Scanner sc;
    private final VerHistorial verHistorial;

    public HistorialMenu(Scanner sc, VerHistorial verHistorial) {
        this.sc = sc;
        this.verHistorial = verHistorial;
    }

    public void iniciar(Sesion sesion) {

        int op;

        do {

            Pantalla.limpiar();

            System.out.println("=== Administracion > Historial ===\n");
            System.out.println("1. Ver ordenes completadas");
            System.out.println("2. Ver ordenes canceladas");
            System.out.println("0. Volver\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 2);

            switch (op) {
                case 1 -> verHistorial.verHistorial(sc, sesion.getNegocioId(), Estado.ENTREGADO, "Ordenes completadas");
                case 2 -> verHistorial.verHistorial(sc, sesion.getNegocioId(), Estado.CANCELADO, "Ordenes canceladas");
            }

        } while (op != 0);

    }

}
