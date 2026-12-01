package negocio.repository;

import negocio.domain.Negocio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

public class NegocioRepositoryImpl implements NegocioRepository {

    private static final String COLUMNAS = "id, nombre, tiene_mesero, tiene_cocinero, creado_en";

    private final Connection conexion;

    public NegocioRepositoryImpl(Connection conexion) {
        this.conexion = conexion;
    }


    @Override
    public void createNegocio(Negocio negocio) {

        String sql = "INSERT INTO negocio (nombre, tiene_mesero, tiene_cocinero, creado_en) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, negocio.getNombre());
            ps.setBoolean(2, negocio.isTieneMesero());
            ps.setBoolean(3, negocio.isTieneCocinero());
            ps.setTimestamp(4, Timestamp.from(negocio.getCreadoEn()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    negocio.setId(claves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar el negocio: " + e.getMessage(), e);
        }

    }


    @Override
    public void deleteNegocio(Negocio negocio) {

        String sql = "DELETE FROM negocio WHERE id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocio.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el negocio: " + e.getMessage(), e);
        }

    }


    @Override
    public void updateNegocio(Negocio negocio) {

        String sql = "UPDATE negocio SET tiene_mesero = ?, tiene_cocinero = ? WHERE id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setBoolean(1, negocio.isTieneMesero());
            ps.setBoolean(2, negocio.isTieneCocinero());
            ps.setInt(3, negocio.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el negocio: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Negocio> getNegocioPorId(int id) {

        String sql = "SELECT " + COLUMNAS + " FROM negocio WHERE id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet fila = ps.executeQuery()) {

                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el negocio: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Negocio> getNegocioPorNombre(String nombre) {

        String sql = "SELECT " + COLUMNAS + " FROM negocio WHERE LOWER(nombre) = LOWER(?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);

            try (ResultSet fila = ps.executeQuery()) {
                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el negocio: " + e.getMessage(), e);
        }

    }


    private Negocio leer(ResultSet fila) throws SQLException {

        return new Negocio(
                fila.getInt("id"),
                fila.getString("nombre"),
                fila.getBoolean("tiene_mesero"),
                fila.getBoolean("tiene_cocinero"),
                fila.getTimestamp("creado_en").toInstant()
        );

    }

}
