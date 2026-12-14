package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.io.File;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import mungar.db.Sesion;

public class PanelTrabajadores extends JPanel {

    private static final Set<String> ROLES_VALIDOS = Set.of(
        "ROL_ADMINISTRADOR",
        "ROL_VENDEDOR",
        "ROL_ALMACENISTA"
    );

    private final TarjetaTrabajador tarjeta = new TarjetaTrabajador();
    private final JTextField txtUsuarioBd = Tema.campo();
    private final JPasswordField txtClaveBd = new JPasswordField();
    private final JComboBox<String> cmbRol = new JComboBox<>(new String[]{
        "ROL_ADMINISTRADOR",
        "ROL_VENDEDOR",
        "ROL_ALMACENISTA"
    });
    private final PanelCrud crud;
    private String[] ultimos = null;

    public PanelTrabajadores() {
        setLayout(new BorderLayout(0, 6));
        setBackground(Tema.CREMA);

        tarjeta.setPreferredSize(new Dimension(0, 88));

        crud = Paneles.crudTrabajadores();

        JButton bFoto = Tema.boton("Cambiar foto", Tema.CAFE, Color.WHITE);
        bFoto.setPreferredSize(new Dimension(120, 34));
        bFoto.addActionListener(e -> cambiarFoto());

        txtUsuarioBd.setPreferredSize(new Dimension(130, 34));
        txtUsuarioBd.setToolTipText("Usuario Oracle (ej. USR_ROSA)");

        txtClaveBd.setFont(Tema.TEXTO_FUENTE);
        txtClaveBd.setPreferredSize(new Dimension(120, 34));
        txtClaveBd.setBorder(txtUsuarioBd.getBorder());
        txtClaveBd.setToolTipText("Contraseña para iniciar sesión");

        cmbRol.setFont(Tema.TEXTO_FUENTE);
        cmbRol.setPreferredSize(new Dimension(165, 34));

        JButton bRol = Tema.boton("Asignar acceso", Tema.NARANJA, Color.WHITE);
        bRol.setPreferredSize(new Dimension(130, 34));
        bRol.setEnabled(Sesion.esAdmin());
        bRol.addActionListener(e -> asignarAcceso());

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        panelAcciones.setOpaque(false);
        panelAcciones.add(bFoto);
        panelAcciones.add(new JLabel("Usuario:"));
        panelAcciones.add(txtUsuarioBd);
        panelAcciones.add(new JLabel("Clave:"));
        panelAcciones.add(txtClaveBd);
        panelAcciones.add(cmbRol);
        panelAcciones.add(bRol);

        JPanel envAcciones = new JPanel(new GridBagLayout());
        envAcciones.setOpaque(false);
        envAcciones.add(panelAcciones);

        JPanel arriba = new JPanel(new BorderLayout(12, 0));
        arriba.setOpaque(false);
        arriba.setBorder(new EmptyBorder(10, 26, 0, 26));
        arriba.add(tarjeta, BorderLayout.CENTER);
        arriba.add(envAcciones, BorderLayout.EAST);

        crud.setAlSeleccionar(v -> {
            if (v[0] == null || v[0].isBlank()) return;
            ultimos = v.clone();
            mostrarTarjeta();
            cargarUsuarioVinculado();
        });

        add(arriba, BorderLayout.NORTH);
        add(crud, BorderLayout.CENTER);
    }

    private void mostrarTarjeta() {
        tarjeta.actualizarTrabajador(
            ultimos[0], ultimos[1], ultimos[2], ultimos[3],
            ultimos[4], ultimos[5], ultimos[6], ultimos[7]
        );
    }

    private void cargarUsuarioVinculado() {
        txtClaveBd.setText("");
        if (ultimos == null || ultimos[0] == null || ultimos[0].isBlank()) {
            txtUsuarioBd.setText("");
            return;
        }
        try {
            long idTrabajador = Long.parseLong(ultimos[0].trim());
            try (PreparedStatement ps = Sesion.con.prepareStatement(
                    "SELECT usuario_bd FROM trabajador WHERE id_trabajador = ?")) {
                ps.setLong(1, idTrabajador);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String usr = rs.getString(1);
                        txtUsuarioBd.setText(usr != null ? usr.trim().toUpperCase(Locale.ROOT) : "");
                        return;
                    }
                }
            }
        } catch (NumberFormatException | SQLException ignorada) {
        }
        txtUsuarioBd.setText("");
    }

    private void asignarAcceso() {
        if (ultimos == null || ultimos[0] == null || ultimos[0].isBlank()) {
            Tema.aviso(this, "Selecciona un trabajador de la tabla.");
            return;
        }

        String usuario = txtUsuarioBd.getText().trim().toUpperCase(Locale.ROOT);
        String clave = new String(txtClaveBd.getPassword());
        String rol = String.valueOf(cmbRol.getSelectedItem()).trim().toUpperCase(Locale.ROOT);

        if (!usuario.matches("[A-Z][A-Z0-9_$#]{1,29}")) {
            Tema.aviso(this, "Escribe un nombre de usuario válido de Oracle (ej. USR_ROSA).");
            return;
        }
        if (clave.length() < 4 || clave.contains("\"")) {
            Tema.aviso(this, "Escribe una contraseña de al menos 4 caracteres (sin comillas dobles).");
            return;
        }
        if (!ROLES_VALIDOS.contains(rol)) {
            Tema.aviso(this, "Rol no válido.");
            return;
        }

        if (JOptionPane.showConfirmDialog(
                this,
                "¿Configurar usuario " + usuario + " con rol " + rol + " para iniciar sesión?",
                "Confirmar acceso",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            long idTrabajador = Long.parseLong(ultimos[0].trim());
            boolean existeUsuario;
            try (PreparedStatement ps = Sesion.con.prepareStatement(
                    "SELECT COUNT(*) FROM all_users WHERE username = ?")) {
                ps.setString(1, usuario);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    existeUsuario = rs.getInt(1) > 0;
                }
            }

            try (Statement st = Sesion.con.createStatement()) {
                if (!existeUsuario) {
                    st.execute("CREATE USER " + usuario + " IDENTIFIED BY \"" + clave + "\""
                             + " DEFAULT TABLESPACE users TEMPORARY TABLESPACE temp QUOTA 0 ON users");
                } else {
                    st.execute("ALTER USER " + usuario + " IDENTIFIED BY \"" + clave + "\" ACCOUNT UNLOCK");
                }
                st.execute("GRANT CREATE SESSION TO " + usuario);
                st.execute("GRANT " + rol + " TO " + usuario);
                st.execute("ALTER USER " + usuario + " DEFAULT ROLE ALL");
            }

            try (PreparedStatement ps = Sesion.con.prepareStatement(
                    "UPDATE trabajador SET usuario_bd = ? WHERE id_trabajador = ?")) {
                ps.setString(1, usuario);
                ps.setLong(2, idTrabajador);
                ps.executeUpdate();
            }

            txtClaveBd.setText("");
            crud.cargarDatos();
            Tema.info(this, "Acceso listo para " + usuario + " (" + rol + "). Ya puede iniciar sesión.");
        } catch (NumberFormatException | SQLException ex) {
            Tema.error(this, ex);
        }
    } 

    private void cambiarFoto() {
        if (ultimos == null) {
            Tema.aviso(this, "Selecciona un trabajador de la tabla.");
            return;
        }
        File f = Fotos.elegirImagen(this);
        if (f == null) return;
        try {
            long id = Long.parseLong(ultimos[0].trim());
            String nombre = Fotos.guardar(Fotos.TRABAJADORES, id, f);
            try (PreparedStatement ps = Sesion.con.prepareStatement(
                    "UPDATE trabajador SET imagen = ? WHERE id_trabajador = ?")) {
                ps.setString(1, nombre);
                ps.setLong(2, id);
                ps.executeUpdate();
            }
            mostrarTarjeta();
            Tema.info(this, "Foto actualizada.");
         } catch (NumberFormatException | SQLException ex) {
    ex.printStackTrace();
    JOptionPane.showMessageDialog(
        this,
        ex.getMessage(),
        "Error detallado",
        JOptionPane.ERROR_MESSAGE
    );
}
    }
}