package ticket.repository;

import common.enums.Estado;
import ticket.domain.Ticket;
import ticket.menu.TicketItem;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    void createTicket (Ticket ticket, List<TicketItem> items);
    void updateTicket (Ticket ticket);

    Optional<Ticket> getTicketPorId (int negocioId, int id);

    List<Ticket> getTickets (int negocioId, Estado estado);
    List<Ticket> getTicketsPorMes (int negocioId, Estado estado, int anio, int mes);
    List<TicketItem> getItems (int ticketId);

    int contarPendientes (int negocioId, int numeroMesa);

    List<Ticket> getCanceladosPorCocina (int negocioId, int meseroId, int limite);

}
