package ticket.service;

import common.util.Pantalla;
import common.Sesion;
import common.enums.Estado;
import ticket.domain.Ticket;
import ticket.repository.TicketRepository;

import java.util.List;


public class VerOrdenesPreparacion {

    private final TicketRepository ticketRepository;

    public VerOrdenesPreparacion (TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void ver(Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Ordenes en preparacion ===\n");

        List<Ticket> tickets = ticketRepository.getTickets(sesion.getNegocioId(), Estado.PREPARANDO);

        if (tickets.isEmpty()) {
            System.out.println("No hay ordenes en preparacion.");
            return;
        }

        OrdenCocina.mostrar(ticketRepository, tickets);

    }

}
