package mungar.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Sesion {
    public static Connection con;
    public static String usuario = "";
    public static String rol = "";
    public static long idTrabajador = 0;
    public static String nombreTrabajador = "";
    public static String imagenTrabajador = null;

    public static void iniciar(Connection conexion, String user) throws SQLException {
        con = conexion;
        usuario = user == null ? "" : user.trim().toUpperCase();
        rol = "";
        idTrabajador = 0;
        nombreTrabajador = "";
        imagenTrabajador = null;

        boolean tieneAdmin = false;
        String primerRol = "";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT granted_role FROM user_role_privs WHERE granted_role LIKE 'ROL_%'")) {
            while (rs.next()) {
                String r = rs.getString(1);
                if (r == null || r.isBlank()) continue;
                r = r.trim().toUpperCase();
                if (primerRol.isEmpty()) {
                    primerRol = r;
                }
                if ("ROL_ADMINISTRADOR".equals(r)) {
                    tieneAdmin = true;
                    rol = "ROL_ADMINISTRADOR";
                    break;
                }
            }
        }

        if (!tieneAdmin) {
            rol = primerRol;
        }

        if (rol.isEmpty()) {
            cerrar();
            throw new SQLException("Este usuario no tiene un rol asignado en el sistema.");
        }

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT id_trabajador, nombre, imagen FROM v_mi_trabajador")) {
            if (rs.next()) {
                idTrabajador = rs.getLong(1);
                nombreTrabajador = rs.getString(2);
                imagenTrabajador = rs.getString(3);
            }
        } catch (SQLException ignorada) {
            // Si aún no existe la vista o no tiene fila ligada, opera como cuenta compartida
        }
    }

    public static void cerrar() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException ignored) {
        }
        con = null;
        usuario = "";
        rol = "";
        idTrabajador = 0;
        nombreTrabajador = "";
        imagenTrabajador = null;
    }

    public static boolean esAdmin() {
        return "ROL_ADMINISTRADOR".equals(rol);
    }

    public static boolean esVendedor() {
        return "ROL_VENDEDOR".equals(rol);
    }

    public static boolean esAlmacenista() {
        return "ROL_ALMACENISTA".equals(rol);
    }

    public static boolean esIndividual() {
        return idTrabajador > 0;
    }

    public static String nombreMostrar() {
        return (nombreTrabajador != null && !nombreTrabajador.isBlank())
                ? nombreTrabajador
                : usuario;
    }

    public static String nombreRol() {
        if (esAdmin()) return "Administrador";
        if (esVendedor()) return "Vendedor";
        if (esAlmacenista()) return "Almacenista";
        return "Sin rol";
    }
}