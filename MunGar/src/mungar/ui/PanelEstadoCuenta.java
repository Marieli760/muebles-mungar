package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import mungar.db.Sesion;

public class PanelEstadoCuenta extends JPanel {

    private static final Locale MX = new Locale("es", "MX");
    private static final NumberFormat MONEDA = NumberFormat.getCurrencyInstance(MX);

    private final JComboBox<Item> cmbCliente = new JComboBox<>();
    private final JLabel lblTotalCredito = new JLabel("Total crédito: $0.00");
    private final JLabel lblTotalPagado = new JLabel("Total pagado: $0.00");
    private final JLabel lblSaldoActual = new JLabel("Saldo pendiente: $0.00");

    private final DefaultTableModel modeloVentas = new DefaultTableModel(
        new String[]{"Venta", "Fecha", "Total", "Enganche", "Saldo", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaVentas = new JTable(modeloVentas);

    private final DefaultTableModel modeloPagos = new DefaultTableModel(
        new String[]{"Pago", "Fecha", "Venta", "Forma", "Monto"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaPagos = new JTable(modeloPagos);

    public PanelEstadoCuenta() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel cabecera = new JPanel(new BorderLayout(12, 8));
        cabecera.setOpaque(false);

        JLabel titulo = new JLabel("Estado de Cuenta del Cliente");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.CAFE);
        cabecera.add(titulo, BorderLayout.WEST);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controles.setOpaque(false);

        cmbCliente.setFont(Tema.TEXTO_FUENTE);
        cmbCliente.setPreferredSize(new Dimension(240, 36));
        cmbCliente.addActionListener(e -> cargarEstadoCuenta());

        JButton btnActualizar = Tema.boton("Consultar", Tema.CAFE, Color.WHITE);
        btnActualizar.setPreferredSize(new Dimension(105, 36));
        btnActualizar.addActionListener(e -> cargarEstadoCuenta());

        JButton btnImprimir = Tema.boton("Imprimir / PDF", Tema.NARANJA, Color.WHITE);
        btnImprimir.setPreferredSize(new Dimension(135, 36));
        btnImprimir.addActionListener(e -> imprimirEstadoCuenta());

        controles.add(new JLabel("Cliente:"));
        controles.add(cmbCliente);
        controles.add(btnActualizar);
        controles.add(btnImprimir);
        cabecera.add(controles, BorderLayout.EAST);

        add(cabecera, BorderLayout.NORTH);

        JPanel resumen = new JPanel(new GridLayout(1, 3, 14, 0));
        resumen.setOpaque(false);
        resumen.add(crearTarjetaResumen(lblTotalCredito, Tema.CAFE));
        resumen.add(crearTarjetaResumen(lblTotalPagado, new Color(39, 110, 74)));
        resumen.add(crearTarjetaResumen(lblSaldoActual, Tema.NARANJA));

        Tema.estilizarTabla(tablaVentas);
        Tema.estilizarTabla(tablaPagos);

        JPanel panelSup = new JPanel(new BorderLayout(0, 6));
        panelSup.setOpaque(false);
        JLabel lblSubVentas = new JLabel("Ventas a crédito del cliente");
        lblSubVentas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSubVentas.setForeground(Tema.CAFE);
        panelSup.add(lblSubVentas, BorderLayout.NORTH);
        panelSup.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);

        JPanel panelInf = new JPanel(new BorderLayout(0, 6));
        panelInf.setOpaque(false);
        JLabel lblSubPagos = new JLabel("Historial de pagos registrados");
        lblSubPagos.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSubPagos.setForeground(Tema.CAFE);
        panelInf.add(lblSubPagos, BorderLayout.NORTH);
        panelInf.add(new JScrollPane(tablaPagos), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelSup, panelInf);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        split.setOpaque(false);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(resumen, BorderLayout.NORTH);
        centro.add(split, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { cargarClientes(); }
        });
        cargarClientes();
    }

    private JPanel crearTarjetaResumen(JLabel etiqueta, Color acento) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, acento),
            new EmptyBorder(12, 14, 12, 14)
        ));
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 15));
        etiqueta.setForeground(acento);
        p.add(etiqueta, BorderLayout.CENTER);
        return p;
    }

    private void cargarClientes() {
        try {
            Item.llenar(cmbCliente,
                "SELECT id_cliente, nombre || ' ' || apellido_pacli || ' ' || NVL(apellido_macli, '') "
              + "FROM cliente ORDER BY nombre, apellido_pacli");
            cargarEstadoCuenta();
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    private void cargarEstadoCuenta() {
        modeloVentas.setRowCount(0);
        modeloPagos.setRowCount(0);
        BigDecimal totalCred = BigDecimal.ZERO;
        BigDecimal totalPag = BigDecimal.ZERO;
        BigDecimal saldoPend = BigDecimal.ZERO;

        Item sel = (Item) cmbCliente.getSelectedItem();
        if (sel == null) {
            actualizarEtiquetas(totalCred, totalPag, saldoPend);
            return;
        }

        String sqlVentas =
            "SELECT id_venta, TO_CHAR(fecha_venta, 'DD/MM/YYYY'), total_venta, enganche, saldo_restante, estado_venta "
          + "FROM venta WHERE id_cliente = ? AND UPPER(metodo_pago) = 'CREDITO' ORDER BY id_venta DESC";

        String sqlPagos =
            "SELECT p.id_pago, TO_CHAR(p.fecha_pago, 'DD/MM/YYYY'), p.id_venta, p.forma_pago, p.monto_pagado "
          + "FROM pago p JOIN venta v ON v.id_venta = p.id_venta "
          + "WHERE v.id_cliente = ? ORDER BY p.fecha_pago DESC, p.id_pago DESC";

        try {
            try (PreparedStatement ps = Sesion.con.prepareStatement(sqlVentas)) {
                ps.setLong(1, sel.id());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        BigDecimal tot = rs.getBigDecimal(3);
                        BigDecimal eng = rs.getBigDecimal(4);
                        BigDecimal sal = rs.getBigDecimal(5);
                        if (tot != null) totalCred = totalCred.add(tot);
                        if (eng != null) totalPag = totalPag.add(eng);
                        if (sal != null) saldoPend = saldoPend.add(sal);

                        modeloVentas.addRow(new Object[]{
                            rs.getLong(1),
                            rs.getString(2),
                            MONEDA.format(tot != null ? tot : BigDecimal.ZERO),
                            MONEDA.format(eng != null ? eng : BigDecimal.ZERO),
                            MONEDA.format(sal != null ? sal : BigDecimal.ZERO),
                            rs.getString(6)
                        });
                    }
                }
            }

            try (PreparedStatement ps = Sesion.con.prepareStatement(sqlPagos)) {
                ps.setLong(1, sel.id());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        BigDecimal monto = rs.getBigDecimal(5);
                        if (monto != null) totalPag = totalPag.add(monto);
                        modeloPagos.addRow(new Object[]{
                            rs.getLong(1),
                            rs.getString(2),
                            rs.getLong(3),
                            rs.getString(4),
                            MONEDA.format(monto != null ? monto : BigDecimal.ZERO)
                        });
                    }
                }
            }
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }

        actualizarEtiquetas(totalCred, totalPag, saldoPend);
    }

    private void actualizarEtiquetas(BigDecimal tot, BigDecimal pag, BigDecimal sal) {
        lblTotalCredito.setText("Total crédito: " + MONEDA.format(tot));
        lblTotalPagado.setText("Total abonado: " + MONEDA.format(pag));
        lblSaldoActual.setText("Saldo pendiente: " + MONEDA.format(sal));
    }

    private void imprimirEstadoCuenta() {
        Item sel = (Item) cmbCliente.getSelectedItem();
        if (sel == null) {
            Tema.aviso(this, "Selecciona un cliente primero.");
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Estado_Cuenta_" + sel.id());

        final String nombreCliente = sel.texto();
        final String fechaHoy = LocalDate.now().toString();

        job.setPrintable((Graphics g, PageFormat pf, int pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2 = (Graphics2D) g;
            g2.translate(pf.getImageableX(), pf.getImageableY());

            int y = 24;
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.setColor(Tema.CAFE);
            g2.drawString("MUEBLES MUN-GAR · ESTADO DE CUENTA", 16, y);

            y += 20;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Cliente: " + nombreCliente + "   |   Fecha de emisión: " + fechaHoy, 16, y);

            y += 18;
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(Color.BLACK);
            g2.drawString(lblTotalCredito.getText() + "    |    " + lblTotalPagado.getText() + "    |    " + lblSaldoActual.getText(), 16, y);

            y += 24;
            g2.drawString("VENTAS A CRÉDITO:", 16, y);
            y += 15;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            for (int r = 0; r < modeloVentas.getRowCount() && y < pf.getImageableHeight() - 90; r++) {
                String linea = String.format("#%s | Fecha: %s | Total: %s | Enganche: %s | Saldo: %s | %s",
                    modeloVentas.getValueAt(r, 0), modeloVentas.getValueAt(r, 1),
                    modeloVentas.getValueAt(r, 2), modeloVentas.getValueAt(r, 3),
                    modeloVentas.getValueAt(r, 4), modeloVentas.getValueAt(r, 5));
                g2.drawString(linea, 16, y);
                y += 13;
            }

            y += 14;
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("PAGOS REGISTRADOS:", 16, y);
            y += 15;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            for (int r = 0; r < modeloPagos.getRowCount() && y < pf.getImageableHeight() - 20; r++) {
                String linea = String.format("Pago #%s | Fecha: %s | Venta #%s | %s | %s",
                    modeloPagos.getValueAt(r, 0), modeloPagos.getValueAt(r, 1),
                    modeloPagos.getValueAt(r, 2), modeloPagos.getValueAt(r, 3),
                    modeloPagos.getValueAt(r, 4));
                g2.drawString(linea, 16, y);
                y += 13;
            }

            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            try {
                job.print();
                Tema.info(this, "Documento enviado a impresión / guardado.");
            } catch (PrinterException ex) {
                Tema.error(this, ex);
            }
        }
    }
}