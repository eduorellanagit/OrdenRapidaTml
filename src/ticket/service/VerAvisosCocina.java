package ticket.service;

import common.util.Pantalla;
import common.Sesion;
import common.util.Tabla;
import ticket.domain.Ticket;
import ticket.repository.TicketRepository;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class VerAvisosCocina {

    private static final int LIMITE = 10;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TicketRepository ticketRepository;

    public VerAvisosCocina(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void ver (Sesion sesion) {

        Pantalla.limpiar();
        System.out.println("=== Avisos de cocina ===\n");

        List<Ticket> tickets = ticketRepository.getCanceladosPorCocina(
                sesion.getNegocioId(), sesion.getUsuarioId(), LIMITE);

        if (tickets.isEmpty()) {
            System.out.println("No hay ordenes canceladas por cocina.");
            return;
        }

        System.out.println("Ultimas " + LIMITE + " ordenes canceladas por cocina:\n");

        List<String[]> filas = new ArrayList<>();

        for (Ticket t : tickets) {

            filas.add(new String[] {
                    "#" + t.getNumero(),
                    String.valueOf(t.getNumeroMesa()),
                    t.getCocineroAlias() == null ? "-" : t.getCocineroAlias(),
                    FORMATO.format(t.getCanceladoEn().atZone(ZoneId.systemDefault())),
                    t.getCanceladoMotivo()
            });

        }

        Tabla.imprimir(
                new String[] {"Orden", "Mesa", "Cocinero", "Cancelada", "Motivo"},
                filas,
                new int[] {6, 4, 15, 16, 40},
                new boolean[] {true, true, false, false, false});

    }

}
