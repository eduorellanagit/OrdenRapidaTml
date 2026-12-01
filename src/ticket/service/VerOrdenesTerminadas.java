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


public class VerOrdenesTerminadas {

    private final TicketRepository ticketRepository;

    public VerOrdenesTerminadas (TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void gestionar(Scanner sc, Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Ordenes terminadas ===\n");

        List<Ticket> tickets = ticketRepository.getTickets(sesion.getNegocioId(), Estado.TERMINADO);

        if (tickets.isEmpty()) {
            System.out.println("No hay ordenes terminadas.");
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
        System.out.println("1. Servir (marcar como entregada)");
        System.out.println("2. Cancelar");
        System.out.println("0. Volver\n");

        int op = Entrada.entero(sc, "Elija su opcion: ", 0, 2);

        switch (op) {
            case 1 -> servir(ticket);
            case 2 -> OrdenMesero.cancelar(sc, ticketRepository, ticket, Estado.TERMINADO);
        }

    }


    private void servir (Ticket ticket) {

        Optional<Ticket> actual = OrdenCocina.recargar(ticketRepository, ticket, Estado.TERMINADO);

        if (actual.isEmpty()) {
            return;
        }

        Ticket t = actual.get();

        t.setEstado(Estado.ENTREGADO);

        ticketRepository.updateTicket(t);

        System.out.println("Orden #" + t.getNumero() + " entregada. Ya figura en el historial.");

    }

}
