package ticket.menu;

import java.math.BigDecimal;

public class TicketItem {

    private int id;
    private int ticketId;
    private int negocioId;
    private String nombre;
    private BigDecimal precioUnitario;
    private int cantidad;

    public TicketItem(
            int id, int ticketId, int negocioId, String nombre,
            BigDecimal precioUnitario, int cantidad
    ) {
        this.id = id;
        this.ticketId = ticketId;
        this.negocioId = negocioId;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario == null ? BigDecimal.ZERO : precioUnitario;
        this.cantidad = cantidad;
    }

    public TicketItem(int negocioId, String nombre, BigDecimal precioUnitario, int cantidad) {
        this(0, 0, negocioId, nombre, precioUnitario, cantidad);
    }


    public int getId() {
        return id;
    }

    public int getTicketId() {
        return ticketId;
    }

    public int getNegocioId() {
        return negocioId;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }


    public void setId(int id) {
        this.id = id;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

}
