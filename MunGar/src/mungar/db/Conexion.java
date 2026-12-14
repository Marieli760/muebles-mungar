package mungar.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexion {

    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String ESQUEMA = "MUNGAR";

    public static Connection conectar(String usuario, String clave) throws SQLException {
        Connection con = DriverManager.getConnection(URL, usuario, clave);
        try (Statement st = con.createStatement()) {
            st.execute("ALTER SESSION SET CURRENT_SCHEMA = " + ESQUEMA);
        }
        return con;
    }
}