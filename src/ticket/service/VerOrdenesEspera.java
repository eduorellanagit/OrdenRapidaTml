package ticket.service;

import common.util.Pantalla;
import common.Sesion;
import common.enums.Estado;
import common.util.Entrada;
import ticket.domain.Ticket;
import ticket.repository.TicketRepository;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class VerOrdenesEspera {

    private final TicketRepository ticketRepository;

    public VerOrdenesEspera (TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void gestionar (Scanner sc, Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Ordenes en espera ===\n");

        List<Ticket> tickets = ticketRepository.getTickets(sesion.getNegocioId(), Estado.ESPERA);

        if (tickets.isEmpty()) {
            System.out.println("No hay ordenes en espera.");
            return;
        }

        OrdenCocina.mostrar(ticketRepository, tickets);

        Optional<Ticket> elegida = OrdenCocina.elegir(sc, tickets);

        if (elegida.isEmpty()) {
            return;
        }

        Ticket ticket = elegida.get();

        System.out.println();
        System.out.println("Orden #" + ticket.getNumero() + " (Mesa " + ticket.getNumeroMesa() + ")\n");
        System.out.println("1. Cancelar orden");
        System.out.println("0. Volver\n");

        int op = Entrada.entero(sc, "Elija su opcion: ", 0, 1);

        if (op == 1) {
            OrdenMesero.cancelar(sc, ticketRepository, ticket, Estado.ESPERA);
        }

    }

}
