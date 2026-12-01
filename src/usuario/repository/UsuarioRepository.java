package usuario.repository;

import common.enums.Rol;
import usuario.domain.Usuario;

import java.util.Optional;

public interface UsuarioRepository {

    void createUsuario (Usuario usuario);
    void updateUsuario (Usuario usuario);
    void deleteUsuario (Usuario usuario);

    Optional<Usuario> getUsuarioPorAlias (int negocioId, String alias);
    Optional<Usuario> getUsuarioPorRol (int negocioId, Rol rol);

}
