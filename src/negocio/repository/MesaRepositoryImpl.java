package negocio.repository;

import negocio.domain.Mesa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MesaRepositoryImpl implements MesaRepository {

    private final Connection conexion;

    public MesaRepositoryImpl (Connection conexion) {
        this.conexion = conexion;
    }


    @Override
    public void createMesa (Mesa mesa) {

        String sql = "INSERT INTO mesa (negocio_id, numero) VALUES (?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, mesa.getNegocioId());
            ps.setInt(2, mesa.getNumero());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    mesa.setId(claves.getInt(1));
                }

            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar la mesa: " + e.getMessage(), e);
        }

    }


    @Override
    public void deleteMesa (Mesa mesa) {

        String sql = "DELETE FROM mesa WHERE id = ? AND negocio_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, mesa.getId());
            ps.setInt(2, mesa.getNegocioId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar la mesa: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Mesa> getMesaPorNumero (int negocioId, int numero) {

        String sql = "SELECT id, negocio_id, numero FROM mesa WHERE negocio_id = ? AND numero = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setInt(2, numero);

            try (ResultSet fila = ps.executeQuery()) {
                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar la mesa: " + e.getMessage(), e);
        }

    }


    @Override
    public List<Mesa> getMesas (int negocioId) {

        String sql = "SELECT id, negocio_id, numero FROM mesa WHERE negocio_id = ? ORDER BY numero";
        List<Mesa> mesas = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);

            try (ResultSet fila = ps.executeQuery()) {

                while (fila.next()) {
                    mesas.add(leer(fila));
                }

            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer las mesas: " + e.getMessage(), e);
        }

        return mesas;

    }


    @Override
    public int contarMesas (int negocioId) {

        String sql = "SELECT COUNT(*) FROM mesa WHERE negocio_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);

            try (ResultSet fila = ps.executeQuery()) {
                fila.next();
                return fila.getInt(1);
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo contar las mesas: " + e.getMessage(), e);
        }

    }


    private Mesa leer (ResultSet fila) throws SQLException {
        return new Mesa(fila.getInt("id"), fila.getInt("negocio_id"), fila.getInt("numero"));
    }

}
