package negocio.menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import negocio.service.CrearMesa;
import negocio.service.EliminarMesa;
import negocio.service.VerMesas;

import java.util.Scanner;

public class MesaMenu {

    private final Scanner sc;
    private final CrearMesa crearMesa;
    private final VerMesas verMesas;
    private final EliminarMesa eliminarMesa;

    public MesaMenu(Scanner sc, CrearMesa crearMesa, VerMesas verMesas, EliminarMesa eliminarMesa) {
        this.sc = sc;
        this.crearMesa = crearMesa;
        this.verMesas = verMesas;
        this.eliminarMesa = eliminarMesa;
    }


    public void iniciar (Sesion sesion) {

        int op;

        do {

            Pantalla.limpiar();

            System.out.println("=== Administracion > Mesas ===\n");
            System.out.println("1. Crear mesa");
            System.out.println("2. Ver mesas");
            System.out.println("3. Eliminar mesa");
            System.out.println("0. Volver\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 3);

            switch (op) {
                case 1 -> crearMesa.crearMesa(sc, sesion.getNegocioId());
                case 2 -> verMesas.verMesas(sesion.getNegocioId());
                case 3 -> eliminarMesa.eliminarMesa(sc, sesion.getNegocioId());
            }

            if (op != 0) {
                Pantalla.pausar(sc);
            }

        } while (op != 0);

    }

}
