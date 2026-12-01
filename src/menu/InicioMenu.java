package menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import usuario.service.CrearCuenta;
import usuario.service.IniciarSesion;

import java.util.Optional;
import java.util.Scanner;

public class InicioMenu {

    private final Scanner sc;
    private final CrearCuenta crearCuenta;
    private final IniciarSesion iniciarSesion;
    private final AdminMenu adminMenu;
    private final MeseroMenu meseroMenu;
    private final CocinaMenu cocinaMenu;

    public InicioMenu (Scanner sc, CrearCuenta crearCuenta, IniciarSesion iniciarSesion,
                      AdminMenu adminMenu, MeseroMenu meseroMenu, CocinaMenu cocinaMenu) {
        this.sc = sc;
        this.crearCuenta = crearCuenta;
        this.iniciarSesion = iniciarSesion;
        this.adminMenu = adminMenu;
        this.meseroMenu = meseroMenu;
        this.cocinaMenu = cocinaMenu;

    }


    public void iniciar () {

        int op;

        do {

            Pantalla.limpiar();

            System.out.println("=== Bienvenido a OrdenRapida ===\n");
            System.out.println("Para empezar inicie sesion o cree una cuenta.\n");
            System.out.println("1. Crear cuenta");
            System.out.println("2. Iniciar sesion");
            System.out.println("0. Salir\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 2);

            Optional<Sesion> sesion = Optional.empty();

            switch (op) {
                case 1 -> sesion = crearCuenta.crearNegocio(sc);
                case 2 -> sesion = iniciarSesion.validarCuenta(sc);
            }

            if (sesion.isPresent()) {
                abrirMenu(sesion.get());
            } else if (op != 0) {
                Pantalla.pausar(sc);
            }

        } while (op != 0);

        System.out.println("\nSalio del sistema. Adios.");

    }


    private void abrirMenu (Sesion sesion) {

        switch (sesion.getRol()) {

            case ADMIN -> adminMenu.iniciar(sesion);
            case MESERO -> meseroMenu.iniciar(sesion);
            case COCINA -> cocinaMenu.iniciar(sesion);

            default -> System.out.println("Error: la cuenta no tiene un rol valido.");

        }

    }

}
