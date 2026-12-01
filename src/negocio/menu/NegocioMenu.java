package negocio.menu;

import common.Sesion;
import common.util.Entrada;
import common.util.Pantalla;
import negocio.domain.Negocio;
import negocio.repository.NegocioRepository;

import java.util.Optional;
import java.util.Scanner;

public class NegocioMenu {

    private final Scanner sc;
    private final NegocioRepository negocioRepository;

    public NegocioMenu(Scanner sc, NegocioRepository negocioRepository) {
        this.sc = sc;
        this.negocioRepository = negocioRepository;
    }


    public boolean iniciar (Sesion sesion) {

        int op;

        do {

            Pantalla.limpiar();

            System.out.println("=== Administracion > Negocio ===\n");
            System.out.println("1. Eliminar negocio");
            System.out.println("0. Volver\n");

            op = Entrada.entero(sc, "Elija su opcion: ", 0, 1);

            if (op == 1) {

                if (eliminarNegocio(sesion)) {
                    return true;
                }

                Pantalla.pausar(sc);

            }

        } while (op != 0);

        return false;

    }


    // Como este es mas cortito lo dejo aqui.

    private boolean eliminarNegocio (Sesion sesion) {

        Optional<Negocio> negocio = negocioRepository.getNegocioPorId(sesion.getNegocioId());

        if (negocio.isEmpty()) {
            System.out.println("Error: no se encontro el negocio.");
            return false;
        }

        System.out.println("\nATENCION: se borraran el negocio, sus cuentas, productos, mesas e historial.");
        System.out.println("Esto no se puede deshacer.\n");
        System.out.print("Para confirmar, escriba el nombre del negocio (" + negocio.get().getNombre() + "): ");

        String nombreNegocio = sc.nextLine().trim();

        if (!nombreNegocio.equalsIgnoreCase(negocio.get().getNombre())) {
            System.out.println("\nEl nombre no coincide. No se elimino nada.");
            return false;
        }

        negocioRepository.deleteNegocio(negocio.get());
        System.out.println("\nEl negocio fue eliminado.");

        return true;

    }

}
