package menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import ticket.service.CrearOrden;
import ticket.service.VerAvisosCocina;
import ticket.service.VerOrdenesEspera;
import ticket.service.VerOrdenesPreparacion;
import ticket.service.VerOrdenesTerminadas;

import java.util.Scanner;

public class MeseroMenu {

    private final Scanner sc;
    private final CrearOrden crearOrden;
    private final VerOrdenesEspera verOrdenesEspera;
    private final VerOrdenesPreparacion verOrdenesPreparacion;
    private final VerOrdenesTerminadas verOrdenesTerminadas;
    private final VerAvisosCocina verAvisosCocina;

    public MeseroMenu(Scanner sc, CrearOrden crearOrden, VerOrdenesEspera verOrdenesEspera,
                      VerOrdenesPreparacion verOrdenesPreparacion, VerOrdenesTerminadas verOrdenesTerminadas,
                      VerAvisosCocina verAvisosCocina) {
        this.sc = sc;
        this.crearOrden = crearOrden;
        this.verOrdenesEspera = verOrdenesEspera;
        this.verOrdenesPreparacion = verOrdenesPreparacion;
        this.verOrdenesTerminadas = verOrdenesTerminadas;
        this.verAvisosCocina = verAvisosCocina;
    }

    public void iniciar(Sesion sesion) {

        boolean cerrar = false;

        do {

            Pantalla.limpiar();

            System.out.println("=== Mesero ===\n");
            System.out.println("Bienvenido " + sesion.getAlias() + ", este es el menu principal.\n");
            System.out.println("1. Crear orden");
            System.out.println("2. Ver ordenes en espera");
            System.out.println("3. Ver ordenes en preparacion");
            System.out.println("4. Ver ordenes terminadas");
            System.out.println("5. Avisos de cocina");
            System.out.println("0. Cerrar sesion\n");

            int op = Entrada.entero(sc, "Elija su opcion: ", 0, 5);

            switch (op) {

                case 1 -> {
                    crearOrden.crear(sc, sesion);
                    Pantalla.pausar(sc);
                }

                case 2 -> {
                    verOrdenesEspera.gestionar(sc, sesion);
                    Pantalla.pausar(sc);
                }

                case 3 -> {
                    verOrdenesPreparacion.ver(sesion);
                    Pantalla.pausar(sc);
                }

                case 4 -> {
                    verOrdenesTerminadas.gestionar(sc, sesion);
                    Pantalla.pausar(sc);
                }

                case 5 -> {
                    verAvisosCocina.ver(sesion);
                    Pantalla.pausar(sc);
                }

                case 0 -> cerrar = Entrada.confirmar(sc, "Deseas cerrar sesion?");

            }

        } while (!cerrar);

    }

}
