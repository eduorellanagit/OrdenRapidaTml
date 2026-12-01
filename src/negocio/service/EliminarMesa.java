package negocio.service;

import common.util.Pantalla;
import common.util.Entrada;
import negocio.domain.Mesa;
import negocio.repository.MesaRepository;

import java.util.Optional;
import java.util.Scanner;

public class EliminarMesa {

    private final MesaRepository mesaRepository;

    public EliminarMesa(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }


    public void eliminarMesa (Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Eliminar Mesa ===\n");

        while (true) {

            int mesaNumero = Entrada.entero(sc, "Ingrese el numero de la mesa (0 para volver): ", 0, 50);

            if (mesaNumero == 0) {
                return;
            }

            Optional<Mesa> mesa = mesaRepository.getMesaPorNumero(negocioId, mesaNumero);

            if (mesa.isEmpty()) {
                System.out.println("Error: La Mesa con este numero: " + mesaNumero + " no existe.");
                continue;
            }

            if (Entrada.confirmar(sc, "Deseas eliminar la mesa " + mesaNumero + "?")) {
                mesaRepository.deleteMesa(mesa.get());
                System.out.println("Mesa eliminada con exito.");
            } else {
                System.out.println("Operacion cancelada.");
            }

            return;

        }

    }

}
