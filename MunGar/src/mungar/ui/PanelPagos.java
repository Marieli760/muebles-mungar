package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import mungar.db.Sesion;

public class PanelPagos extends JPanel {
    private final JComboBox<Item> cmbVenta = new JComboBox<>();
    private final JTextField txtMonto = Tema.campo();
    private final JComboBox<String> cmbForma = new JComboBox<>(new String[]{"Efectivo", "Transferencia"});
    private final DefaultTableModel modelo = new DefaultTableModel(
        new String[]{"Pago", "Fecha", "Monto", "Saldo anterior", "Saldo después", "Forma"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private boolean cargando = false;

    public PanelPagos() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel titulo = new JLabel("Pagos de ventas a crédito");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.CAFE);
        add(titulo, BorderLayout.NORTH);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        JTable tabla = new JTable(modelo);
        Tema.estilizarTabla(tabla);
        panelTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(14, 14, 14, 14)
        ));
        cmbVenta.setFont(Tema.TEXTO_FUENTE);
        cmbForma.setFont(Tema.TEXTO_FUENTE);
        Tema.fila(form, 0, "Venta pendiente", cmbVenta);
        Tema.fila(form, 1, "Monto ($)", txtMonto);
        Tema.fila(form, 2, "Forma de pago", cmbForma);

        JButton bPagar = Tema.boton("Registrar pago", Tema.NARANJA, Color.WHITE);
        bPagar.setPreferredSize(new Dimension(0, 42));
        bPagar.addActionListener(e -> registrar());

        JPanel arriba = new JPanel(new BorderLayout(0, 12));
        arriba.setOpaque(false);
        arriba.add(form, BorderLayout.NORTH);
        arriba.add(bPagar, BorderLayout.SOUTH);

        JPanel izq = new JPanel(new BorderLayout());
        izq.setOpaque(false);
        izq.add(arriba, BorderLayout.NORTH);
        izq.setPreferredSize(new Dimension(440, 10));
        add(izq, BorderLayout.WEST);

        cmbVenta.addActionListener(e -> { if (!cargando) cargarPagos(); });
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { recargar(); }
        });
        recargar();
    }

    private void recargar() {
        try {
            cargando = true;
            Item.llenar(cmbVenta,
                "SELECT id_venta, 'Venta ' || id_venta || ' - ' || cliente || ' - saldo $' || saldo_restante "
              + "FROM v_ventas_credito WHERE estado_venta = 'Pendiente' ORDER BY id_venta");
        } catch (SQLException ex) {
            Tema.error(this, ex);
        } finally {
            cargando = false;
        }
        cargarPagos();
    }

    private void cargarPagos() {
        modelo.setRowCount(0);
        Item v = (Item) cmbVenta.getSelectedItem();
        if (v == null) return;
        String sql = "SELECT id_pago, TO_CHAR(fecha_pago, 'DD/MM/YYYY'), monto_pagado, saldo_anterior, "
                   + "saldo_restante_despues, forma_pago FROM pago WHERE id_venta = ? ORDER BY id_pago";
        try (PreparedStatement ps = Sesion.con.prepareStatement(sql)) {
            ps.setLong(1, v.id());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] f = new Object[6];
                    for (int i = 0; i < 6; i++) f[i] = rs.getString(i + 1);
                    modelo.addRow(f);
                }
            }
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    private void registrar() {
        Item v = (Item) cmbVenta.getSelectedItem();
        if (v == null) {
            Tema.aviso(this, "No hay ventas pendientes de pago.");
            return;
        }
        BigDecimal monto;
        try {
            monto = new BigDecimal(txtMonto.getText().trim());
        } catch (NumberFormatException ex) {
            Tema.aviso(this, "Escribe un monto válido.");
            return;
        }
        try (CallableStatement cs = Sesion.con.prepareCall("{call sp_registrar_pago(?,?,?)}")) {
            cs.setLong(1, v.id());
            cs.setBigDecimal(2, monto);
            cs.setString(3, (String) cmbForma.getSelectedItem());
            cs.execute();
            Tema.info(this, "Pago registrado. El saldo se actualizó automáticamente.");
            txtMonto.setText("");
            recargar();
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }
}