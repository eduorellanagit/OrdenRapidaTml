package menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import negocio.menu.MesaMenu;
import negocio.menu.NegocioMenu;
import producto.menu.ProductoMenu;
import ticket.menu.HistorialMenu;
import usuario.menu.CuentaMenu;

import java.util.Scanner;

public class AdminMenu {

    private final Scanner sc;
    private final ProductoMenu productoMenu;
    private final MesaMenu mesaMenu;
    private final CuentaMenu cuentaMenu;
    private final HistorialMenu historialMenu;
    private final NegocioMenu negocioMenu;

    public AdminMenu(Scanner sc, ProductoMenu productoMenu, MesaMenu mesaMenu,
                     CuentaMenu cuentaMenu, HistorialMenu historialMenu, NegocioMenu negocioMenu) {
        this.sc = sc;
        this.productoMenu = productoMenu;
        this.mesaMenu = mesaMenu;
        this.cuentaMenu = cuentaMenu;
        this.historialMenu = historialMenu;
        this.negocioMenu = negocioMenu;
    }


    public void iniciar (Sesion sesion) {

        boolean cerrar = false;

        do {

            Pantalla.limpiar();

            System.out.println("=== Administracion ===\n");
            System.out.println("Bienvenido " + sesion.getAlias() + ", este es el menu principal.\n");
            System.out.println("1. Productos");
            System.out.println("2. Mesas");
            System.out.println("3. Cuentas");
            System.out.println("4. Historial");
            System.out.println("5. Negocio");
            System.out.println("0. Cerrar sesion\n");

            int op = Entrada.entero(sc, "Elija su opcion: ", 0, 5);

            switch (op) {

                case 1 -> productoMenu.iniciar(sesion);
                case 2 -> mesaMenu.iniciar(sesion);
                case 3 -> cuentaMenu.iniciar(sesion);
                case 4 -> historialMenu.iniciar(sesion);
                case 5 -> {

                    if (negocioMenu.iniciar(sesion)) {
                        return;
                    }

                }
                case 0 -> cerrar = Entrada.confirmar(sc, "Deseas cerrar sesion?");

            }

        } while (!cerrar);

    }

}
