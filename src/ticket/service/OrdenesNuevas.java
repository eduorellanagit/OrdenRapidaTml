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


public class OrdenesNuevas {

    private final TicketRepository ticketRepository;

    public OrdenesNuevas(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void gestionar (Scanner sc, Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Ordenes nuevas ===\n");

        List<Ticket> tickets = ticketRepository.getTickets(sesion.getNegocioId(), Estado.ESPERA);

        if (tickets.isEmpty()) {
            System.out.println("No hay ordenes nuevas.");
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
        System.out.println("1. Aceptar (pasa a preparacion)");
        System.out.println("2. Cancelar");
        System.out.println("0. Volver\n");

        int op = Entrada.entero(sc, "Elija su opcion: ", 0, 2);

        switch (op) {
            case 1 -> aceptar(sesion, ticket);
            case 2 -> OrdenCocina.cancelar(sc, ticketRepository, sesion, ticket, Estado.ESPERA);
        }

    }


    private void aceptar (Sesion sesion, Ticket ticket) {

        Optional<Ticket> actual = OrdenCocina.recargar(ticketRepository, ticket, Estado.ESPERA);

        if (actual.isEmpty()) {
            return;
        }

        Ticket t = actual.get();

        t.setEstado(Estado.PREPARANDO);
        t.setCocinero(sesion.getUsuarioId(), sesion.getAlias());

        ticketRepository.updateTicket(t);

        System.out.println("Orden #" + t.getNumero() + " aceptada. Ahora esta en preparacion.");

    }

}
