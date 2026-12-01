package common.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexion {

    private static final String URL = "jdbc:h2:file:./data/ordenrapida;AUTO_SERVER=TRUE";
    private static final String USUARIO = "sa";
    private static final String CLAVE = "";

    private final Connection conexion;

    public Conexion() {
        this(URL);
    }


    public Conexion (String url) {

        try {

            conexion = DriverManager.getConnection(url, USUARIO, CLAVE);
            crearTablas();

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo abrir la base de datos: " + e.getMessage(), e);
        }

    }


    public Connection get() {
        return conexion;
    }

    public void cerrar() {

        try {
            conexion.close();
        } catch (SQLException e) {
            System.out.println("Aviso: no se pudo cerrar la base de datos: " + e.getMessage());
        }

    }

    private void crearTablas() throws SQLException {

        try (Statement st = conexion.createStatement()) {

            for (String sentencia : Esquema.SQL.split(";")) {

                if (!sentencia.isBlank()) {
                    st.execute(sentencia.trim());
                }

            }

        }

    }


}
