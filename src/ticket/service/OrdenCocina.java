package ticket.service;

import common.Sesion;
import common.enums.Estado;
import common.enums.Rol;
import common.util.Entrada;
import common.util.Tabla;
import ticket.domain.Ticket;
import ticket.menu.TicketItem;
import ticket.repository.TicketRepository;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

final class OrdenCocina {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private OrdenCocina() {}

    static void mostrar (TicketRepository ticketRepository, List<Ticket> tickets) {

        List<String[]> filas = new ArrayList<>();

        for (Ticket t : tickets) {

            StringBuilder productos = new StringBuilder();

            for (TicketItem item : ticketRepository.getItems(t.getId())) {

                if (!productos.isEmpty()) {
                    productos.append("\n");
                }

                productos.append(item.getCantidad()).append(" x ").append(item.getNombre());

            }

            filas.add(new String[] {
                    "#" + t.getNumero(),
                    String.valueOf(t.getNumeroMesa()),
                    t.getMeseroAlias(),
                    t.getCocineroAlias() == null ? "-" : t.getCocineroAlias(),
                    HORA.format(t.getCreadoEn().atZone(ZoneId.systemDefault())),
                    productos.toString()
            });

        }

        Tabla.imprimir(
                new String[] {"Orden", "Mesa", "Mesero", "Cocinero", "Creada", "Productos"},
                filas,
                new int[] {6, 4, 15, 15, 6, 36},
                new boolean[] {true, true, false, false, false, false},
                true, true);

    }


    static Optional<Ticket> elegir (Scanner sc, List<Ticket> tickets) {

        System.out.println();

        while (true) {

            int numero = Entrada.entero(sc, "Ingrese el numero de la orden (0 para volver): ", 0, 999_999_999);

            if (numero == 0) {
                return Optional.empty();
            }

            for (Ticket t : tickets) {

                if (t.getNumero() == numero) {
                    return Optional.of(t);
                }

            }

            System.out.println("Error: no hay una orden con el numero " + numero + " en esta lista.");

        }

    }


    static Optional<Ticket> recargar (TicketRepository ticketRepository, Ticket ticket, Estado esperado) {

        Optional<Ticket> actual = ticketRepository.getTicketPorId(ticket.getNegocioId(), ticket.getId());

        if (actual.isEmpty() || actual.get().getEstado() != esperado) {
            System.out.println("Error: la orden #" + ticket.getNumero() + " ya cambio de estado. No se hizo nada.");
            return Optional.empty();
        }

        return actual;

    }


    static void cancelar (Scanner sc, TicketRepository ticketRepository, Sesion sesion, Ticket ticket, Estado esperado) {

        String motivo = Entrada.textoOCero(sc, "Motivo de la cancelacion (0 para volver): ",
                "el motivo debe tener de 3 a 100 caracteres.",
                3, 100, true, true, true, true, true, true);

        if (motivo == null) {
            System.out.println("Operacion cancelada. La orden queda sin cambios.");
            return;
        }

        Optional<Ticket> actual = recargar(ticketRepository, ticket, esperado);

        if (actual.isEmpty()) {
            return;
        }

        Ticket t = actual.get();

        if (t.getCocineroId() == null) {
            t.setCocinero(sesion.getUsuarioId(), sesion.getAlias());
        }

        t.setEstado(Estado.CANCELADO);
        t.setCanceladoEn(Instant.now());
        t.setCanceladoPor(Rol.COCINA);
        t.setCanceladoMotivo(motivo);

        ticketRepository.updateTicket(t);

        System.out.println("Orden #" + t.getNumero() + " cancelada. El mesero vera el motivo.");

    }

}
