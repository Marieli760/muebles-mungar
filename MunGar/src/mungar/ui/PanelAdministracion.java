package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import mungar.db.Sesion;

public class PanelAdministracion extends JPanel {

    private final DefaultTableModel modeloBitacora = new DefaultTableModel(
        new String[]{"ID", "Fecha/Hora", "Usuario", "Tabla", "Operación", "Registro", "Detalle"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaBitacora = new JTable(modeloBitacora);

    public PanelAdministracion() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel titulo = new JLabel("Administración · Bitácora");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.CAFE);
        add(titulo, BorderLayout.NORTH);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        top.setOpaque(false);
        JButton btnRefrescar = Tema.boton("Actualizar bitácora", Tema.CAFE, Color.WHITE);
        btnRefrescar.addActionListener(e -> cargarBitacora());
        top.add(btnRefrescar);

        Tema.estilizarTabla(tablaBitacora);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tablaBitacora), BorderLayout.CENTER);
        add(p, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { cargarBitacora(); }
        });
        cargarBitacora();
    }

    private void cargarBitacora() {
        modeloBitacora.setRowCount(0);
        String sql = "SELECT id_bitacora, TO_CHAR(fecha_hora, 'DD/MM/YYYY HH24:MI:SS'), "
                   + "usuario, tabla, operacion, id_registro, detalle "
                   + "FROM bitacora ORDER BY id_bitacora DESC FETCH FIRST 200 ROWS ONLY";
        try (Statement st = Sesion.con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                modeloBitacora.addRow(new Object[]{
                    rs.getLong(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)
                });
            }
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }
}