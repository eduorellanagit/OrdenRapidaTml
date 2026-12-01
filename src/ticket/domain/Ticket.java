package ticket.domain;

import common.enums.Estado;
import common.enums.Rol;

import java.math.BigDecimal;
import java.time.Instant;

public class Ticket {

    private int id;
    private int negocioId;
    private int numero;
    private int numeroMesa;

    private Integer meseroId;
    private String meseroAlias;

    private Integer cocineroId;
    private String cocineroAlias;

    private Estado estado;
    private BigDecimal total;

    private Instant creadoEn;
    private Instant terminadoEn;
    private Instant canceladoEn;

    private Rol canceladoPor;
    private String canceladoMotivo;

    public Ticket(
            int id, int negocioId, int numero, int numeroMesa, Integer meseroId, String meseroAlias,
            Integer cocineroId, String cocineroAlias, Estado estado, BigDecimal total,
            Instant creadoEn, Instant terminadoEn, Instant canceladoEn,
            Rol canceladoPor, String canceladoMotivo
    ) {
        this.id = id;
        this.negocioId = negocioId;
        this.numero = numero;
        this.numeroMesa = numeroMesa;
        this.meseroId = meseroId;
        this.meseroAlias = meseroAlias;
        this.cocineroId = cocineroId;
        this.cocineroAlias = cocineroAlias;
        this.estado = estado;
        this.total = total == null ? BigDecimal.ZERO : total;
        this.creadoEn = creadoEn;
        this.terminadoEn = terminadoEn;
        this.canceladoEn = canceladoEn;
        this.canceladoPor = canceladoPor == null ? Rol.NINGUNO : canceladoPor;
        this.canceladoMotivo = canceladoMotivo;
    }

    public Ticket(int negocioId, int numero, int numeroMesa, Integer meseroId, String meseroAlias, BigDecimal total) {

        this(0, negocioId, numero, numeroMesa, meseroId, meseroAlias,
                null, null, Estado.ESPERA, total,
                Instant.now(), null, null, Rol.NINGUNO, null);

    }


    public int getId() {
        return id;
    }

    public int getNegocioId() {
        return negocioId;
    }

    public int getNumero() {
        return numero;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public Integer getMeseroId() {
        return meseroId;
    }

    public String getMeseroAlias() {
        return meseroAlias;
    }

    public Integer getCocineroId() {
        return cocineroId;
    }

    public String getCocineroAlias() {
        return cocineroAlias;
    }

    public Estado getEstado() {
        return estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getTerminadoEn() {
        return terminadoEn;
    }

    public Instant getCanceladoEn() {
        return canceladoEn;
    }

    public Rol getCanceladoPor() {
        return canceladoPor;
    }

    public String getCanceladoMotivo() {
        return canceladoMotivo;
    }


    public void setId(int id) {
        this.id = id;
    }


    public void setNumero(int numero) {
        this.numero = numero;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public void setCocinero(Integer cocineroId, String cocineroAlias) {
        this.cocineroId = cocineroId;
        this.cocineroAlias = cocineroAlias;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public void setTerminadoEn(Instant terminadoEn) {
        this.terminadoEn = terminadoEn;
    }

    public void setCanceladoEn(Instant canceladoEn) {
        this.canceladoEn = canceladoEn;
    }

    public void setCanceladoPor(Rol canceladoPor) {
        this.canceladoPor = canceladoPor == null ? Rol.NINGUNO : canceladoPor;
    }

    public void setCanceladoMotivo(String canceladoMotivo) {
        this.canceladoMotivo = canceladoMotivo;
    }

}
