package ticket.service;

import common.enums.Estado;
import common.util.Entrada;
import common.util.Pantalla;
import common.util.Tabla;
import ticket.domain.Ticket;
import ticket.menu.TicketItem;
import ticket.repository.TicketRepository;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VerHistorial {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final TicketRepository ticketRepository;

    public VerHistorial(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public void verHistorial (Scanner sc, int negocioId, Estado estado, String titulo) {

        String aviso = null;

        while (true) {

            Pantalla.limpiar();
            System.out.println("=== " + titulo + " ===\n");

            if (aviso != null) {
                System.out.println(aviso + "\n");
                aviso = null;
            }

            int anio = Entrada.entero(sc, "Anio (0 para volver): ", 0, 2100);

            if (anio == 0) {
                return;
            }

            int mes = Entrada.entero(sc, "Mes de 1 a 12 (0 para volver): ", 0, 12);

            if (mes == 0) {
                return;
            }

            List<Ticket> tickets = ticketRepository.getTicketsPorMes(negocioId, estado, anio, mes);

            if (tickets.isEmpty()) {
                aviso = "No hay " + titulo.toLowerCase() + " en " + String.format("%02d/%d", mes, anio) + ".";
                continue;
            }

            mostrarLista(sc, estado, titulo, tickets, String.format("%02d/%d", mes, anio));

        }

    }


    private void mostrarLista (Scanner sc, Estado estado, String titulo, List<Ticket> tickets, String periodo) {

        while (true) {

            Pantalla.limpiar();
            System.out.println("=== " + titulo + " - " + periodo + " ===\n");

            List<String[]> filas = new ArrayList<>();

            for (int i = 0; i < tickets.size(); i++) {

                Ticket t = tickets.get(i);

                filas.add(new String[] {
                        String.valueOf(i + 1),
                        "#" + t.getNumero(),
                        String.valueOf(t.getNumeroMesa()),
                        t.getMeseroAlias(),
                        "$" + t.getTotal().toPlainString(),
                        fecha(estado == Estado.CANCELADO ? t.getCanceladoEn() : t.getTerminadoEn())
                });

            }

            Tabla.imprimir(
                    new String[] {"Lista", "Orden", "Mesa", "Mesero", "Total", "Fecha"},
                    filas,
                    new int[] {5, 6, 4, 15, 12, 16},
                    new boolean[] {true, true, true, false, true, false});

            System.out.println();

            int n = Entrada.entero(sc, "Numero de la lista para ver el detalle (0 para elegir otro mes): ", 0, tickets.size());

            if (n == 0) {
                return;
            }

            mostrarDetalle(tickets.get(n - 1));
            Pantalla.pausar(sc);

        }

    }


    private void mostrarDetalle (Ticket t) {

        Pantalla.limpiar();
        System.out.println("=== Orden #" + t.getNumero() + " ===\n");

        String cocinero = t.getCocineroAlias() == null ? "-" : t.getCocineroAlias();

        if (t.getEstado() == Estado.CANCELADO) {

            String motivo = t.getCanceladoMotivo() == null ? "-" : t.getCanceladoMotivo();

            Tabla.imprimir(
                    new String[] {"Mesa", "Mesero", "Cocinero", "Creada", "Cancelada", "Cancelo", "Motivo"},
                    List.<String[]>of(new String[] {
                            String.valueOf(t.getNumeroMesa()), t.getMeseroAlias(), cocinero,
                            fecha(t.getCreadoEn()), fecha(t.getCanceladoEn()), String.valueOf(t.getCanceladoPor()), motivo}),
                    new int[] {4, 15, 15, 16, 16, 7, 40},
                    new boolean[] {true, false, false, false, false, false, false});

        } else {

            Tabla.imprimir(
                    new String[] {"Mesa", "Mesero", "Cocinero", "Creada", "Terminada"},
                    List.<String[]>of(new String[] {
                            String.valueOf(t.getNumeroMesa()), t.getMeseroAlias(), cocinero,
                            fecha(t.getCreadoEn()), fecha(t.getTerminadoEn())}),
                    new int[] {4, 15, 15, 16, 16},
                    new boolean[] {true, false, false, false, false});

        }

        System.out.println("\nProductos:");

        List<String[]> filas = new ArrayList<>();

        for (TicketItem item : ticketRepository.getItems(t.getId())) {

            filas.add(new String[] {
                    String.valueOf(item.getCantidad()),
                    item.getNombre(),
                    "$" + item.getPrecioUnitario().toPlainString(),
                    "$" + item.getSubtotal().toPlainString()
            });

        }

        Tabla.imprimir(
                new String[] {"Cant.", "Producto", "Precio unitario", "Subtotal"},
                filas,
                new int[] {5, 30, 15, 12},
                new boolean[] {true, false, true, true});

        System.out.println("\nTotal: $" + t.getTotal().toPlainString());

    }


    private String fecha (Instant instante) {

        if (instante == null) {
            return "-";
        }

        return FORMATO.format(instante.atZone(ZoneId.systemDefault()));

    }

}
