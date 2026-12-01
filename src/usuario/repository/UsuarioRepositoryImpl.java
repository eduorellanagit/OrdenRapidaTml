package usuario.repository;

import common.enums.Rol;
import usuario.domain.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

public class UsuarioRepositoryImpl implements UsuarioRepository {

    private static final String COLUMNAS = "id, negocio_id, alias, clave_hash, rol, activo, creado_por_id, creado_en";

    private final Connection conexion;

    public UsuarioRepositoryImpl (Connection conexion) {
        this.conexion = conexion;
    }


    @Override
    public void createUsuario (Usuario usuario) {

        String sql = "INSERT INTO usuario (negocio_id, alias, clave_hash, rol, activo, creado_por_id, creado_en) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, usuario.getNegocioId());
            ps.setString(2, usuario.getAlias());
            ps.setString(3, usuario.getClaveHash());
            ps.setString(4, usuario.getRol().name());
            ps.setBoolean(5, usuario.isActivo());
            ps.setObject(6, usuario.getCreadoPorId());
            ps.setTimestamp(7, Timestamp.from(usuario.getCreadoEn()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    usuario.setId(claves.getInt(1));
                }

            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar el usuario: " + e.getMessage(), e);
        }

    }


    @Override
    public void updateUsuario (Usuario usuario) {

        String sql = "UPDATE usuario SET clave_hash = ?, activo = ? WHERE id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, usuario.getClaveHash());
            ps.setBoolean(2, usuario.isActivo());
            ps.setInt(3, usuario.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el usuario: " + e.getMessage(), e);
        }

    }


    @Override
    public void deleteUsuario (Usuario usuario) {

        String sql = "DELETE FROM usuario WHERE id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, usuario.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el usuario: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Usuario> getUsuarioPorAlias (int negocioId, String alias) {

        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE negocio_id = ? AND alias = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setString(2, alias);

            try (ResultSet fila = ps.executeQuery()) {
                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el usuario: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Usuario> getUsuarioPorRol (int negocioId, Rol rol) {

        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE negocio_id = ? AND rol = ? ORDER BY id LIMIT 1";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setString(2, rol.name());

            try (ResultSet fila = ps.executeQuery()) {
                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el usuario: " + e.getMessage(), e);
        }

    }


    private Usuario leer (ResultSet fila) throws SQLException {

        return new Usuario(
                fila.getInt("id"),
                fila.getInt("negocio_id"),
                fila.getString("alias"),
                fila.getString("clave_hash"),
                Rol.valueOf(fila.getString("rol")),
                fila.getBoolean("activo"),
                fila.getObject("creado_por_id", Integer.class),
                fila.getTimestamp("creado_en").toInstant()
        );

    }

}
