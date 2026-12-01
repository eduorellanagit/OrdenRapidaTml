package ticket.service;

import common.enums.Estado;
import common.enums.Rol;
import common.util.Entrada;
import ticket.domain.Ticket;
import ticket.repository.TicketRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.Scanner;


final class OrdenMesero {

    private OrdenMesero() {}

    static void cancelar(Scanner sc, TicketRepository ticketRepository, Ticket ticket, Estado esperado) {

        if (!Entrada.confirmar(sc, "Deseas cancelar la orden #" + ticket.getNumero() + "?")) {
            System.out.println("Operacion cancelada. La orden queda sin cambios.");
            return;
        }

        Optional<Ticket> actual = OrdenCocina.recargar(ticketRepository, ticket, esperado);

        if (actual.isEmpty()) {
            return;
        }

        Ticket t = actual.get();

        t.setEstado(Estado.CANCELADO);
        t.setCanceladoEn(Instant.now());
        t.setCanceladoPor(Rol.MESERO);

        ticketRepository.updateTicket(t);

        System.out.println("Orden #" + t.getNumero() + " cancelada.");

    }

}
