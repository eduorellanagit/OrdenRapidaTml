package negocio.service;

import common.util.Pantalla;
import negocio.domain.Mesa;
import negocio.repository.MesaRepository;

import java.util.List;

public class VerMesas {

    private final MesaRepository mesaRepository;

    public VerMesas(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }


    public void verMesas (int negocioId) {

        Pantalla.limpiar();
        System.out.println("=== Ver Mesas ===\n");

        List<Mesa> mesaList = mesaRepository.getMesas(negocioId);

        if (mesaList.isEmpty()) {
            System.out.println("Error: No se encontro mesas creadas.");
            return;
        }

        StringBuilder numeros = new StringBuilder();

        for (Mesa mesa : mesaList) {

            if (!numeros.isEmpty()) {
                numeros.append(" | ");
            }

            numeros.append(mesa.getNumero());

        }

        System.out.println("Mesas Disponibles: " + numeros);
        System.out.println("\nTotal de mesas creadas: " + mesaList.size() + ".");

    }

}
