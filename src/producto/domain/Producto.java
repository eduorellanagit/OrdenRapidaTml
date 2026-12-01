package producto.domain;

import common.enums.Categoria;

import java.math.BigDecimal;
import java.time.Instant;

public class Producto {

    private int id;
    private int negocioId;
    private String titulo;
    private String descripcion;
    private BigDecimal precio;
    private Categoria categoria;
    private boolean agotado;
    private Instant creadoEn;

    public Producto(
            int id, int negocioId, String titulo, String descripcion, BigDecimal precio,
            Categoria categoria, boolean agotado, Instant creadoEn
    ) {
        this.id = id;
        this.negocioId = negocioId;
        this.titulo = titulo;
        this.descripcion = descripcion == null ? "" : descripcion;
        this.precio = precio == null ? BigDecimal.ZERO : precio;
        this.categoria = categoria;
        this.agotado = agotado;
        this.creadoEn = creadoEn;
    }

    public Producto(int negocioId, String titulo, String descripcion, BigDecimal precio, Categoria categoria) {
        this(0, negocioId, titulo, descripcion, precio, categoria, false, Instant.now());
    }


    public int getId() {
        return id;
    }

    public int getNegocioId() {
        return negocioId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public boolean isAgotado() {
        return agotado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void cambiarProducto (

            String titulo,
            String descripcion,
            BigDecimal precio,
            Categoria categoria

    ) {
        this.titulo = titulo;
        this.descripcion = descripcion == null ? "" : descripcion;
        this.precio = precio;
        this.categoria = categoria;
    }

    public void cambiarProductoEstado(boolean agotado) {
        this.agotado = agotado;
    }

}
