package negocio.service;

import common.util.Pantalla;
import common.util.Entrada;
import negocio.domain.Mesa;
import negocio.repository.MesaRepository;

import java.util.Optional;
import java.util.Scanner;

public class CrearMesa {

    private static final int MAXIMO_MESAS = 50;

    private final MesaRepository mesaRepository;

    public CrearMesa(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }


    public void crearMesa (Scanner sc, int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Crear Mesa ===\n");

        if (mesaRepository.contarMesas(negocioId) >= MAXIMO_MESAS) {
            System.out.println("Error: Limite de mesas alcanzado (" + MAXIMO_MESAS + ").");
            return;
        }

        while (true) {

            int mesaNumero = Entrada.entero(sc, "Ingrese el numero de la mesa (0 para volver): ", 0, MAXIMO_MESAS);

            if (mesaNumero == 0) {
                return;
            }

            Optional<Mesa> mesa = mesaRepository.getMesaPorNumero(negocioId, mesaNumero);

            if (mesa.isPresent()) {
                System.out.println("Error: La Mesa con este numero: " + mesaNumero + " ya existe.");
                continue;
            }

            mesaRepository.createMesa(new Mesa(negocioId, mesaNumero));

            System.out.println("Mesa Creada Exitosamente.");
            return;

        }

    }

}
