package common;

import common.enums.Rol;

public class Sesion {

    private final int usuarioId;
    private final int negocioId;
    private final String alias;
    private final Rol rol;

    public Sesion( int usuarioId, int negocioId, String alias, Rol rol ) {

        this.usuarioId = usuarioId;
        this.negocioId = negocioId;
        this.alias = alias;
        this.rol = rol;

    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public int getNegocioId() {
        return negocioId;
    }

    public String getAlias() {
        return alias;
    }

    public Rol getRol() {
        return rol;
    }

}
