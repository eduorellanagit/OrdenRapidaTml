package usuario.menu;

import common.Sesion;
import common.enums.Rol;
import common.util.Entrada;
import common.util.Pantalla;
import common.util.Tabla;
import usuario.domain.Usuario;
import usuario.service.CuentaEmpleado;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CuentaMenu {

    private final Scanner sc;
    private final CuentaEmpleado cuentaEmpleado;

    public CuentaMenu(Scanner sc, CuentaEmpleado cuentaEmpleado) {
        this.sc = sc;
        this.cuentaEmpleado = cuentaEmpleado;
    }

    public void iniciar(Sesion sesion) {

        int op;

        do {

            Pantalla.limpiar();

            System.out.println("=== Administracion > Cuentas ===\n");
            System.out.println("1. Mesero");
            System.out.println("2. Cocinero");
            System.out.println("0. Volver\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 2);

            switch (op) {
                case 1 -> menuCuenta(sesion, Rol.MESERO, "Mesero");
                case 2 -> menuCuenta(sesion, Rol.COCINA, "Cocinero");
            }

        } while (op != 0);

    }


    private void menuCuenta(Sesion sesion, Rol rol, String nombreRol) {

        int op;

        do {

            Optional<Usuario> cuenta = cuentaEmpleado.obtener(sesion.getNegocioId(), rol);

            Pantalla.limpiar();

            System.out.println("=== Administracion > Cuentas > " + nombreRol + " ===\n");

            if (cuenta.isEmpty()) {

                System.out.println("Todavia no hay una cuenta de " + nombreRol.toLowerCase() + ".\n");
                System.out.println("1. Crear cuenta");
                System.out.println("0. Volver\n");

                op = Entrada.entero(sc, "Elija su opcion: ", 0, 1);

                if (op == 1) {
                    cuentaEmpleado.crear(sc, sesion, rol, nombreRol);
                    Pantalla.pausar(sc);
                }

                continue;

            }

            Usuario usuario = cuenta.get();

            Tabla.imprimir(
                    new String[] {"Alias", "Estado"},
                    List.<String[]>of(new String[] {usuario.getAlias(), usuario.isActivo() ? "Activa" : "Desactivada"}),
                    new int[] {15, 11},
                    new boolean[] {false, false});

            System.out.println();

            System.out.println("1. Cambiar contraseña");
            System.out.println("2. " + (usuario.isActivo() ? "Desactivar cuenta" : "Activar cuenta"));
            System.out.println("3. Eliminar cuenta");
            System.out.println("0. Volver\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 3);

            switch (op) {
                case 1 -> cuentaEmpleado.cambiarClave(sc, usuario);
                case 2 -> cuentaEmpleado.cambiarEstado(sc, usuario);
                case 3 -> cuentaEmpleado.eliminar(sc, usuario);
            }

            if (op != 0) {
                Pantalla.pausar(sc);
            }

        } while (op != 0);

    }

}
