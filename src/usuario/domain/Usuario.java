package usuario.domain;

import common.enums.Rol;

import java.time.Instant;

public class Usuario {

    private int id;
    private int negocioId;
    private String alias;
    private String claveHash;
    private Rol rol;
    private boolean activo;
    private Integer creadoPorId;
    private Instant creadoEn;

    public Usuario (
            int id, int negocioId, String alias, String claveHash, Rol rol, boolean activo,
            Integer creadoPorId, Instant creadoEn
    ) {

        this.id = id;
        this.negocioId = negocioId;
        this.alias = alias;
        this.claveHash = claveHash;
        this.rol = rol;
        this.activo = activo;
        this.creadoPorId = creadoPorId;
        this.creadoEn = creadoEn;

    }

    public Usuario (int negocioId, String alias, String claveHash, Rol rol, Integer creadoPorId) {
        this(0, negocioId, alias, claveHash, rol, true, creadoPorId, Instant.now());
    }


    public int getId() {
        return id;
    }

    public int getNegocioId() {
        return negocioId;
    }

    public String getAlias() {
        return alias;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public Integer getCreadoPorId() {
        return creadoPorId;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void cambiarClave(String claveHash) {
        this.claveHash = claveHash;
    }

    public void cambiarActivo(boolean activo) {
        this.activo = activo;
    }

}
