package negocio.domain;

import java.time.Instant;

public class Negocio {

    private int id;
    private String nombre;
    private boolean tieneMesero;
    private boolean tieneCocinero;
    private Instant creadoEn;


    public Negocio(int id, String nombre, boolean tieneMesero, boolean tieneCocinero, Instant creadoEn) {
        this.id = id;
        this.nombre = nombre;
        this.tieneMesero = tieneMesero;
        this.tieneCocinero = tieneCocinero;
        this.creadoEn = creadoEn;
    }

    public Negocio(String nombre) {
        this(0, nombre, false, false, Instant.now());
    }


    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isTieneMesero() {
        return tieneMesero;
    }

    public boolean isTieneCocinero() {
        return tieneCocinero;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void cambiarMesero(boolean tieneMesero) {
        this.tieneMesero = tieneMesero;
    }

    public void cambiarCocinero(boolean tieneCocinero) {
        this.tieneCocinero = tieneCocinero;
    }

}
