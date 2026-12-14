package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import mungar.db.Sesion;

public class PanelCrud extends JPanel {

    private final String tablaBD;
    private final String secuencia;
    private final String[] cols;
    private final String[] etiquetas;
    private final String[] tipos;
    private final boolean puedeCrear;
    private final boolean puedeEditar;
    private final boolean puedeEliminar;

    private final JTextField[] campos;
    private final JTextField txtBuscar = Tema.campo();
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final TableRowSorter<DefaultTableModel> ordenador;
    private Consumer<String[]> alSeleccionar;

    public PanelCrud(
            String titulo,
            String tablaBD,
            String secuencia,
            String[] cols,
            String[] etiquetas,
            String[] tipos,
            boolean puedeCrear,
            boolean puedeEditar,
            boolean puedeEliminar
    ) {
        this.tablaBD = tablaBD;
        this.secuencia = secuencia;
        this.cols = cols;
        this.etiquetas = etiquetas;
        this.tipos = tipos;
        this.puedeCrear = puedeCrear;
        this.puedeEditar = puedeEditar;
        this.puedeEliminar = puedeEliminar;
        this.campos = new JTextField[cols.length];

        setLayout(new BorderLayout(14, 14));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(14, 26, 18, 26));

        // ---- Cabecera superior: título + buscador ----
        JPanel cabecera = new JPanel(new BorderLayout(12, 8));
        cabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.TITULO);
        lblTitulo.setForeground(Tema.CAFE);

        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelBuscar.setOpaque(false);
        txtBuscar.setPreferredSize(new Dimension(220, 34));
        txtBuscar.setToolTipText("Filtrar tabla...");
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrar();
            }
        });
        panelBuscar.add(new JLabel("Buscar:"));
        panelBuscar.add(txtBuscar);

        cabecera.add(lblTitulo, BorderLayout.WEST);
        cabecera.add(panelBuscar, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        // ---- Panel lateral izquierdo: botones arriba + formulario desplazable ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(10, 12, 10, 12));

        for (int i = 0; i < cols.length; i++) {
            JTextField tf = Tema.campo();
            tf.setPreferredSize(new Dimension(180, 30));
            if (secuencia != null && i == 0) {
                tf.setEditable(false);
                tf.setToolTipText("Se asigna automáticamente");
            }
            campos[i] = tf;
            Tema.fila(form, i, etiquetas[i], tf);
        }

        JScrollPane scrollForm = new JScrollPane(form);
        scrollForm.setBorder(null);
        scrollForm.getViewport().setBackground(Color.WHITE);
        scrollForm.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 8, 8));
        panelBotones.setOpaque(false);
        panelBotones.setBorder(new EmptyBorder(0, 0, 10, 0));

        JButton btnGuardar = Tema.boton("Guardar", Tema.NARANJA, Color.WHITE);
        JButton btnActualizar = Tema.boton("Actualizar", Tema.CAFE, Color.WHITE);
        JButton btnLimpiar = Tema.boton("Limpiar", Tema.CREMA, Tema.CAFE);
        JButton btnEliminar = Tema.boton("Eliminar", new Color(169, 50, 38), Color.WHITE);

        btnGuardar.setEnabled(puedeCrear);
        btnActualizar.setEnabled(puedeEditar);
        btnEliminar.setEnabled(puedeEliminar);

        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnEliminar.addActionListener(e -> eliminar());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnEliminar);

        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 6));
        panelIzquierdo.setBackground(Color.WHITE);
        panelIzquierdo.setPreferredSize(new Dimension(370, 0));
        panelIzquierdo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        panelIzquierdo.add(panelBotones, BorderLayout.NORTH);
        panelIzquierdo.add(scrollForm, BorderLayout.CENTER);

        add(panelIzquierdo, BorderLayout.WEST);

        // ---- Tabla a la derecha ----
        modelo = new DefaultTableModel(etiquetas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tema.estilizarTabla(tabla);
        ordenador = new TableRowSorter<>(modelo);
        tabla.setRowSorter(ordenador);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                llenarCampos();
            }
        });
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                llenarCampos();
            }
        });

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        panelTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        cargarDatos();
    }

    public void setAlSeleccionar(Consumer<String[]> accion) {
        this.alSeleccionar = accion;
    }

    private String validar() {
        for (int i = 0; i < cols.length; i++) {
            if (secuencia != null && i == 0) continue;
            String col = cols[i].toLowerCase();
            String v = campos[i].getText().trim();

            if (col.startsWith("nombre") && v.isEmpty()) {
                return "Escribe el nombre.";
            }
            if (col.contains("telefono")) {
                if (v.isEmpty() && tablaBD.equals("cliente")) {
                    return "El teléfono del cliente es obligatorio.";
                }
                if (!v.isEmpty() && !v.matches("\\d{10}")) {
                    return "El teléfono debe tener exactamente 10 dígitos.";
                }
            }
            if (col.equals("rfc") && !v.isEmpty()) {
                v = v.toUpperCase();
                campos[i].setText(v);
                if (!v.matches("[A-Z&]{3,4}\\d{6}[A-Z0-9]{3}")) {
                    return "El RFC no tiene un formato válido (por ejemplo RALJ850312AB1).";
                }
            }
            if (col.equals("id_cliente") && v.isEmpty()) {
                return "Indica el ID del cliente que respalda el aval.";
            }
            if (tipos[i].equals("N") && !v.isEmpty()) {
                try {
                    BigDecimal n = new BigDecimal(v);
                    if (col.equals("edad") && n.intValue() < 18) {
                        return "El trabajador debe ser mayor de edad.";
                    }
                    if (col.equals("sueldo") && n.signum() <= 0) {
                        return "El sueldo debe ser mayor a cero.";
                    }
                } catch (NumberFormatException ex) {
                    return "El campo «" + etiquetas[i] + "» debe ser un número.";
                }
            }
            if (tipos[i].equals("D") && !v.isEmpty()) {
                try {
                    LocalDate.parse(v);
                } catch (DateTimeParseException ex) {
                    return "La fecha debe ser válida y tener el formato AAAA-MM-DD.";
                }
            }
        }
        return null;
    }

    private void filtrar() {
        String q = txtBuscar.getText().trim();
        if (q.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
        }
    }

    public void cargarDatos() {
        modelo.setRowCount(0);
        String listaCols = String.join(", ", cols);
        String sql = "SELECT " + listaCols + " FROM " + tablaBD + " ORDER BY " + cols[0];
        try (Statement st = Sesion.con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int nCols = meta.getColumnCount();
            while (rs.next()) {
                Object[] fila = new Object[nCols];
                for (int i = 0; i < nCols; i++) {
                    if ("D".equals(tipos[i]) && rs.getDate(i + 1) != null) {
                        fila[i] = rs.getDate(i + 1).toLocalDate().toString();
                    } else {
                        Object val = rs.getObject(i + 1);
                        fila[i] = val != null ? val.toString() : "";
                    }
                }
                modelo.addRow(fila);
            }
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    private void llenarCampos() {
        int vistaRow = tabla.getSelectedRow();
        if (vistaRow < 0) return;
        int modelRow = tabla.convertRowIndexToModel(vistaRow);
        for (int i = 0; i < cols.length; i++) {
            Object val = modelo.getValueAt(modelRow, i);
            campos[i].setText(val != null ? val.toString() : "");
        }
        if (alSeleccionar != null) {
            String[] valores = new String[cols.length];
            for (int i = 0; i < cols.length; i++) {
                valores[i] = campos[i].getText();
            }
            alSeleccionar.accept(valores);
        }
    }

    private void limpiar() {
        for (JTextField tf : campos) {
            tf.setText("");
        }
        tabla.clearSelection();
    }

    private void guardar() {
        String error = validar();
        if (error != null) {
            Tema.aviso(this, error);
            return;
        }

        int inicio = (secuencia != null) ? 1 : 0;
        StringBuilder sbCols = new StringBuilder();
        StringBuilder sbVals = new StringBuilder();

        if (secuencia != null) {
            sbCols.append(cols[0]);
            sbVals.append(secuencia).append(".NEXTVAL");
        }
        for (int i = inicio; i < cols.length; i++) {
            if (sbCols.length() > 0) {
                sbCols.append(", ");
                sbVals.append(", ");
            }
            sbCols.append(cols[i]);
            sbVals.append("?");
        }

        String sql = "INSERT INTO " + tablaBD + " (" + sbCols + ") VALUES (" + sbVals + ")";
        try (PreparedStatement ps = Sesion.con.prepareStatement(sql)) {
            int idx = 1;
            for (int i = inicio; i < cols.length; i++) {
                asignarParametro(ps, idx++, campos[i].getText().trim(), tipos[i]);
            }
            ps.executeUpdate();
            Tema.info(this, "Registro guardado correctamente.");
            limpiar();
            cargarDatos();
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    private void actualizar() {
        if (campos[0].getText().trim().isEmpty()) {
            Tema.aviso(this, "Selecciona un registro de la tabla o indica su ID.");
            return;
        }
        String error = validar();
        if (error != null) {
            Tema.aviso(this, error);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Guardar los cambios de este registro?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        StringBuilder sbSet = new StringBuilder();
        for (int i = 1; i < cols.length; i++) {
            if (sbSet.length() > 0) sbSet.append(", ");
            sbSet.append(cols[i]).append(" = ?");
        }

        String sql = "UPDATE " + tablaBD + " SET " + sbSet + " WHERE " + cols[0] + " = ?";
        try (PreparedStatement ps = Sesion.con.prepareStatement(sql)) {
            int idx = 1;
            for (int i = 1; i < cols.length; i++) {
                asignarParametro(ps, idx++, campos[i].getText().trim(), tipos[i]);
            }
            asignarParametro(ps, idx, campos[0].getText().trim(), tipos[0]);
            ps.executeUpdate();
            Tema.info(this, "Registro actualizado.");
            cargarDatos();
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    private void eliminar() {
        if (campos[0].getText().trim().isEmpty()) {
            Tema.aviso(this, "Selecciona un registro para eliminar.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Seguro que deseas eliminar este registro?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM " + tablaBD + " WHERE " + cols[0] + " = ?";
        try (PreparedStatement ps = Sesion.con.prepareStatement(sql)) {
            asignarParametro(ps, 1, campos[0].getText().trim(), tipos[0]);
            ps.executeUpdate();
            Tema.info(this, "Registro eliminado.");
            limpiar();
            cargarDatos();
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    // ================= Apoyo =================
    private void asignarParametro(PreparedStatement ps, int idx, String valor, String tipo) throws SQLException {
        if (valor.isEmpty()) {
            if ("N".equals(tipo)) {
                ps.setNull(idx, Types.NUMERIC);
            } else if ("D".equals(tipo)) {
                ps.setNull(idx, Types.DATE);
            } else {
                ps.setNull(idx, Types.VARCHAR);
            }
            return;
        }
        if ("N".equals(tipo)) {
            ps.setBigDecimal(idx, new BigDecimal(valor));
        } else if ("D".equals(tipo)) {
            ps.setDate(idx, java.sql.Date.valueOf(LocalDate.parse(valor)));
        } else {
            ps.setString(idx, valor);
        }
    }
}