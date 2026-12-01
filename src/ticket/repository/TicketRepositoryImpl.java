package ticket.repository;

import common.enums.Estado;
import common.enums.Rol;
import ticket.domain.Ticket;
import ticket.menu.TicketItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketRepositoryImpl implements TicketRepository {

    private static final String COLUMNAS = "id, negocio_id, numero, numero_mesa, mesero_id, mesero_alias, "
            + "cocinero_id, cocinero_alias, estado, total, creado_en, terminado_en, cancelado_en, "
            + "cancelado_por, cancelado_motivo";

    private final Connection conexion;

    public TicketRepositoryImpl (Connection conexion) {
        this.conexion = conexion;
    }


    @Override
    public void createTicket (Ticket ticket, List<TicketItem> items) {

        try {

            conexion.setAutoCommit(false);

            ticket.setNumero(siguienteNumero(ticket.getNegocioId()));
            ticket.setTotal(sumar(items));

            guardarTicket(ticket);

            for (TicketItem item : items) {

                item.setTicketId(ticket.getId());
                guardarItem(item);

            }

            conexion.commit();

        } catch (SQLException e) {

            deshacer();
            throw new IllegalStateException("No se pudo guardar el ticket: " + e.getMessage(), e);

        } finally {

            volverAlModoNormal();

        }

    }


    private int siguienteNumero (int negocioId) throws SQLException {

        String sql = "SELECT COALESCE(MAX(numero), 0) + 1 FROM ticket WHERE negocio_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);

            try (ResultSet fila = ps.executeQuery()) {
                fila.next();
                return fila.getInt(1);
            }

        }

    }


    private BigDecimal sumar (List<TicketItem> items) {

        BigDecimal total = BigDecimal.ZERO;

        for (TicketItem item : items) {
            total = total.add(item.getSubtotal());
        }

        return total;

    }


    private void guardarTicket (Ticket ticket) throws SQLException {

        String sql = "INSERT INTO ticket (negocio_id, numero, numero_mesa, mesero_id, mesero_alias, cocinero_id, "
                + "cocinero_alias, estado, total, creado_en, terminado_en, cancelado_en, cancelado_por, cancelado_motivo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, ticket.getNegocioId());
            ps.setInt(2, ticket.getNumero());
            ps.setInt(3, ticket.getNumeroMesa());
            ps.setObject(4, ticket.getMeseroId());
            ps.setString(5, ticket.getMeseroAlias());
            ps.setObject(6, ticket.getCocineroId());
            ps.setString(7, ticket.getCocineroAlias());
            ps.setString(8, ticket.getEstado().name());
            ps.setBigDecimal(9, ticket.getTotal());
            ps.setTimestamp(10, Timestamp.from(ticket.getCreadoEn()));
            ps.setTimestamp(11, marca(ticket.getTerminadoEn()));
            ps.setTimestamp(12, marca(ticket.getCanceladoEn()));
            ps.setString(13, nombre(ticket.getCanceladoPor()));
            ps.setString(14, ticket.getCanceladoMotivo());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    ticket.setId(claves.getInt(1));
                }

            }

        }

    }


    private void guardarItem (TicketItem item) throws SQLException {

        String sql = "INSERT INTO ticket_item (ticket_id, negocio_id, nombre, precio_unitario, cantidad) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, item.getTicketId());
            ps.setInt(2, item.getNegocioId());
            ps.setString(3, item.getNombre());
            ps.setBigDecimal(4, item.getPrecioUnitario());
            ps.setInt(5, item.getCantidad());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    item.setId(claves.getInt(1));
                }

            }

        }

    }


    private void deshacer () {

        try {
            conexion.rollback();
        } catch (SQLException e) {
            System.out.println("Aviso: no se pudo deshacer la transaccion: " + e.getMessage());
        }

    }


    private void volverAlModoNormal () {

        try {
            conexion.setAutoCommit(true);
        } catch (SQLException e) {
            System.out.println("Aviso: no se pudo volver al modo normal: " + e.getMessage());
        }

    }


    @Override
    public void updateTicket (Ticket ticket) {

        String sql = "UPDATE ticket SET cocinero_id = ?, cocinero_alias = ?, estado = ?, total = ?, "
                + "terminado_en = ?, cancelado_en = ?, cancelado_por = ?, cancelado_motivo = ? "
                + "WHERE id = ? AND negocio_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setObject(1, ticket.getCocineroId());
            ps.setString(2, ticket.getCocineroAlias());
            ps.setString(3, ticket.getEstado().name());
            ps.setBigDecimal(4, ticket.getTotal());
            ps.setTimestamp(5, marca(ticket.getTerminadoEn()));
            ps.setTimestamp(6, marca(ticket.getCanceladoEn()));
            ps.setString(7, nombre(ticket.getCanceladoPor()));
            ps.setString(8, ticket.getCanceladoMotivo());
            ps.setInt(9, ticket.getId());
            ps.setInt(10, ticket.getNegocioId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el ticket: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Ticket> getTicketPorId (int negocioId, int id) {

        String sql = "SELECT " + COLUMNAS + " FROM ticket WHERE negocio_id = ? AND id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setInt(2, id);

            try (ResultSet fila = ps.executeQuery()) {
                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el ticket: " + e.getMessage(), e);
        }

    }


    @Override
    public List<Ticket> getTickets (int negocioId, Estado estado) {

        String sql = "SELECT " + COLUMNAS + " FROM ticket WHERE negocio_id = ? AND estado = ? ORDER BY id";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setString(2, estado.name());

            return leerLista(ps);

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer los tickets: " + e.getMessage(), e);
        }

    }


    @Override
    public List<Ticket> getTicketsPorMes (int negocioId, Estado estado, int anio, int mes) {

        String columna = estado == Estado.CANCELADO ? "cancelado_en" : "terminado_en";

        String sql = "SELECT " + COLUMNAS + " FROM ticket WHERE negocio_id = ? AND estado = ? "
                + "AND YEAR(" + columna + ") = ? AND MONTH(" + columna + ") = ? ORDER BY id DESC";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setString(2, estado.name());
            ps.setInt(3, anio);
            ps.setInt(4, mes);

            return leerLista(ps);

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer los tickets: " + e.getMessage(), e);
        }

    }


    @Override
    public List<TicketItem> getItems (int ticketId) {

        String sql = "SELECT id, ticket_id, negocio_id, nombre, precio_unitario, cantidad "
                + "FROM ticket_item WHERE ticket_id = ? ORDER BY id";
        List<TicketItem> items = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, ticketId);

            try (ResultSet fila = ps.executeQuery()) {

                while (fila.next()) {

                    items.add(new TicketItem(
                            fila.getInt("id"),
                            fila.getInt("ticket_id"),
                            fila.getInt("negocio_id"),
                            fila.getString("nombre"),
                            fila.getBigDecimal("precio_unitario"),
                            fila.getInt("cantidad")
                    ));

                }

            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer los items: " + e.getMessage(), e);
        }

        return items;

    }


    @Override
    public int contarPendientes (int negocioId, int numeroMesa) {

        String sql = "SELECT COUNT(*) FROM ticket WHERE negocio_id = ? AND numero_mesa = ? "
                + "AND estado IN ('ESPERA', 'PREPARANDO', 'TERMINADO')";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setInt(2, numeroMesa);

            try (ResultSet fila = ps.executeQuery()) {
                fila.next();
                return fila.getInt(1);
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo contar los pedidos pendientes: " + e.getMessage(), e);
        }

    }


    @Override
    public List<Ticket> getCanceladosPorCocina (int negocioId, int meseroId, int limite) {

        String sql = "SELECT " + COLUMNAS + " FROM ticket WHERE negocio_id = ? AND mesero_id = ? "
                + "AND cancelado_por = 'COCINA' ORDER BY cancelado_en DESC LIMIT ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setInt(2, meseroId);
            ps.setInt(3, limite);

            return leerLista(ps);

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer los avisos: " + e.getMessage(), e);
        }

    }


    private List<Ticket> leerLista (PreparedStatement ps) throws SQLException {

        List<Ticket> tickets = new ArrayList<>();

        try (ResultSet fila = ps.executeQuery()) {

            while (fila.next()) {
                tickets.add(leer(fila));
            }

        }

        return tickets;

    }


    private Ticket leer (ResultSet fila) throws SQLException {

        return new Ticket(
                fila.getInt("id"),
                fila.getInt("negocio_id"),
                fila.getInt("numero"),
                fila.getInt("numero_mesa"),
                fila.getObject("mesero_id", Integer.class),
                fila.getString("mesero_alias"),
                fila.getObject("cocinero_id", Integer.class),
                fila.getString("cocinero_alias"),
                Estado.valueOf(fila.getString("estado")),
                fila.getBigDecimal("total"),
                fecha(fila, "creado_en"),
                fecha(fila, "terminado_en"),
                fecha(fila, "cancelado_en"),
                rol(fila, "cancelado_por"),
                fila.getString("cancelado_motivo")
        );

    }


    private Timestamp marca (Instant fecha) {
        return fecha == null ? null : Timestamp.from(fecha);
    }


    private String nombre (Rol rol) {
        return rol == null || rol == Rol.NINGUNO ? null : rol.name();
    }


    private Instant fecha (ResultSet fila, String columna) throws SQLException {

        Timestamp marca = fila.getTimestamp(columna);

        return marca == null ? null : marca.toInstant();

    }


    private Rol rol (ResultSet fila, String columna) throws SQLException {

        String nombre = fila.getString(columna);

        return nombre == null ? Rol.NINGUNO : Rol.valueOf(nombre);

    }

}
