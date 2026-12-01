package producto.repository;

import common.enums.Categoria;
import producto.domain.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoRepositoryImpl implements ProductoRepository {

    private static final String COLUMNAS = "id, negocio_id, titulo, descripcion, precio, categoria, agotado, creado_en";

    private final Connection conexion;

    public ProductoRepositoryImpl (Connection conexion) {
        this.conexion = conexion;
    }


    @Override
    public void create (Producto producto) {

        String sql = "INSERT INTO producto (negocio_id, titulo, descripcion, precio, categoria, agotado, creado_en) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, producto.getNegocioId());
            ps.setString(2, producto.getTitulo());
            ps.setString(3, producto.getDescripcion());
            ps.setBigDecimal(4, producto.getPrecio());
            ps.setString(5, producto.getCategoria().name());
            ps.setBoolean(6, producto.isAgotado());
            ps.setTimestamp(7, Timestamp.from(producto.getCreadoEn()));
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    producto.setId(claves.getInt(1));
                }

            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar el producto: " + e.getMessage(), e);
        }

    }


    @Override
    public void update (Producto producto) {

        String sql = "UPDATE producto SET titulo = ?, descripcion = ?, precio = ?, categoria = ?, agotado = ? "
                + "WHERE id = ? AND negocio_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, producto.getTitulo());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setString(4, producto.getCategoria().name());
            ps.setBoolean(5, producto.isAgotado());
            ps.setInt(6, producto.getId());
            ps.setInt(7, producto.getNegocioId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }

    }


    @Override
    public void delete (Producto producto) {

        String sql = "DELETE FROM producto WHERE id = ? AND negocio_id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, producto.getId());
            ps.setInt(2, producto.getNegocioId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el producto: " + e.getMessage(), e);
        }

    }


    @Override
    public Optional<Producto> getProducto (int negocioId, int id) {

        String sql = "SELECT " + COLUMNAS + " FROM producto WHERE negocio_id = ? AND id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setInt(2, id);

            try (ResultSet fila = ps.executeQuery()) {
                return fila.next() ? Optional.of(leer(fila)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el producto: " + e.getMessage(), e);
        }

    }


    @Override
    public List<Producto> getProductos (int negocioId) {

        String sql = "SELECT " + COLUMNAS + " FROM producto WHERE negocio_id = ? ORDER BY categoria, id";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);

            return leerLista(ps);

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer los productos: " + e.getMessage(), e);
        }

    }


    @Override
    public List<Producto> getProductosPorCategoria (int negocioId, Categoria categoria) {

        String sql = "SELECT " + COLUMNAS + " FROM producto WHERE negocio_id = ? AND categoria = ? ORDER BY id";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, negocioId);
            ps.setString(2, categoria.name());

            return leerLista(ps);

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer los productos: " + e.getMessage(), e);
        }

    }


    private List<Producto> leerLista (PreparedStatement ps) throws SQLException {

        List<Producto> productos = new ArrayList<>();

        try (ResultSet fila = ps.executeQuery()) {

            while (fila.next()) {
                productos.add(leer(fila));
            }

        }

        return productos;

    }


    private Producto leer (ResultSet fila) throws SQLException {

        return new Producto(
                fila.getInt("id"),
                fila.getInt("negocio_id"),
                fila.getString("titulo"),
                fila.getString("descripcion"),
                fila.getBigDecimal("precio"),
                Categoria.valueOf(fila.getString("categoria")),
                fila.getBoolean("agotado"),
                fila.getTimestamp("creado_en").toInstant()
        );

    }

}
