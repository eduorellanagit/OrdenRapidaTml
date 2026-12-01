package ticket.service;

import common.util.Pantalla;
import common.Sesion;
import common.enums.Estado;
import common.util.Entrada;
import ticket.domain.Ticket;
import ticket.repository.TicketRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class OrdenesEnProceso {

    private final TicketRepository ticketRepository;

    public OrdenesEnProceso(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void gestionar (Scanner sc, Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Ordenes en proceso ===\n");

        List<Ticket> tickets = ticketRepository.getTickets(sesion.getNegocioId(), Estado.PREPARANDO);

        if (tickets.isEmpty()) {
            System.out.println("No hay ordenes en proceso.");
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
        System.out.println("1. Terminar (lista para servir)");
        System.out.println("2. Cancelar");
        System.out.println("0. Volver\n");

        int op = Entrada.entero(sc, "Elija su opcion: ", 0, 2);

        switch (op) {
            case 1 -> terminar(ticket);
            case 2 -> OrdenCocina.cancelar(sc, ticketRepository, sesion, ticket, Estado.PREPARANDO);
        }

    }


    private void terminar (Ticket ticket) {

        Optional<Ticket> actual = OrdenCocina.recargar(ticketRepository, ticket, Estado.PREPARANDO);

        if (actual.isEmpty()) {
            return;
        }

        Ticket t = actual.get();

        t.setEstado(Estado.TERMINADO);
        t.setTerminadoEn(Instant.now());

        ticketRepository.updateTicket(t);

        System.out.println("Orden #" + t.getNumero() + " terminada. Lista para que el mesero la sirva.");

    }

}
