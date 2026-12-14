package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import mungar.db.Sesion;

public class PanelReportes extends JPanel {

    private static final Locale MX = new Locale("es", "MX");
    private static final NumberFormat MONEDA = NumberFormat.getCurrencyInstance(MX);
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{
        "Productos vendidos en el periodo",
        "Ventas por vendedor y método de pago",
        "Clientes con saldo pendiente",
        "Pagos recibidos en el periodo"
    });
    private final JTextField txtDesde = Tema.campo();
    private final JTextField txtHasta = Tema.campo();
    private final JLabel lblResumen = new JLabel("Registros: 0 | Total del reporte: $0.00");

    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public PanelReportes() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel titulo = new JLabel("Reportes y Exportación a Excel");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.CAFE);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(10, 12, 10, 12)
        ));

        cmbTipo.setFont(Tema.TEXTO_FUENTE);
        cmbTipo.setPreferredSize(new Dimension(245, 34));

        txtDesde.setPreferredSize(new Dimension(105, 34));
        txtHasta.setPreferredSize(new Dimension(105, 34));
        txtDesde.setToolTipText("AAAA-MM-DD");
        txtHasta.setToolTipText("AAAA-MM-DD");

        JButton btnHoy = botonRapido("Hoy");
        JButton btnSemana = botonRapido("Esta semana");
        JButton btnMes = botonRapido("Este mes");
        JButton btnTodo = botonRapido("Todo");

        LocalDate hoy = LocalDate.now();
        txtDesde.setText(hoy.withDayOfMonth(1).format(ISO));
        txtHasta.setText(hoy.format(ISO));

        btnHoy.addActionListener(e -> establecerRango(LocalDate.now(), LocalDate.now()));
        btnSemana.addActionListener(e -> {
            LocalDate base = LocalDate.now();
            establecerRango(base.with(DayOfWeek.MONDAY), base);
        });
        btnMes.addActionListener(e -> {
            LocalDate base = LocalDate.now();
            establecerRango(base.withDayOfMonth(1), base);
        });
        btnTodo.addActionListener(e -> {
            txtDesde.setText("");
            txtHasta.setText("");
            cargarReporte();
        });

        JButton btnConsultar = Tema.boton("Generar", Tema.CAFE, Color.WHITE);
        btnConsultar.setPreferredSize(new Dimension(100, 34));
        btnConsultar.addActionListener(e -> cargarReporte());
        cmbTipo.addActionListener(e -> cargarReporte());

        JButton btnExcel = Tema.boton("Exportar Excel", Tema.NARANJA, Color.WHITE);
        btnExcel.setPreferredSize(new Dimension(135, 34));
        btnExcel.addActionListener(e -> exportarExcel());

        panelFiltros.add(cmbTipo);
        panelFiltros.add(new JLabel("Desde:"));
        panelFiltros.add(txtDesde);
        panelFiltros.add(new JLabel("Hasta:"));
        panelFiltros.add(txtHasta);
        panelFiltros.add(btnHoy);
        panelFiltros.add(btnSemana);
        panelFiltros.add(btnMes);
        panelFiltros.add(btnTodo);
        panelFiltros.add(btnConsultar);
        panelFiltros.add(btnExcel);

        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setOpaque(false);
        norte.add(titulo, BorderLayout.NORTH);
        norte.add(panelFiltros, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        Tema.estilizarTabla(tabla);
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblResumen.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblResumen.setForeground(Tema.CAFE);
        centro.add(lblResumen, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { cargarReporte(); }
        });
        cargarReporte();
    }

    private JButton botonRapido(String texto) {
        JButton b = Tema.boton(texto, Tema.CREMA, Tema.CAFE);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return b;
    }

    private void establecerRango(LocalDate ini, LocalDate fin) {
        txtDesde.setText(ini.format(ISO));
        txtHasta.setText(fin.format(ISO));
        cargarReporte();
    }

    private void cargarReporte() {
        String tipo = (String) cmbTipo.getSelectedItem();
        String dStr = txtDesde.getText().trim();
        String hStr = txtHasta.getText().trim();
        boolean usaFechas = !dStr.isEmpty() && !hStr.isEmpty()
            && !"Clientes con saldo pendiente".equals(tipo);

        String sql;
        String[] cols;
        int colImporte;

        if ("Ventas por vendedor y método de pago".equals(tipo)) {
            cols = new String[]{"Vendedor", "Método", "Ventas", "Total", "Saldo pendiente"};
            colImporte = 3;
            sql = usaFechas
                ? "SELECT NVL(t.nombre || ' ' || t.apellido_patra, 'Sin asignar'), v.metodo_pago, "
                  + "COUNT(*), NVL(SUM(v.total_venta), 0), NVL(SUM(v.saldo_restante), 0) "
                  + "FROM venta v LEFT JOIN trabajador t ON t.id_trabajador = v.id_trabajador "
                  + "WHERE TRUNC(v.fecha_venta) BETWEEN TO_DATE(?, 'YYYY-MM-DD') AND TO_DATE(?, 'YYYY-MM-DD') "
                  + "GROUP BY NVL(t.nombre || ' ' || t.apellido_patra, 'Sin asignar'), v.metodo_pago "
                  + "ORDER BY 4 DESC"
                : "SELECT NVL(t.nombre || ' ' || t.apellido_patra, 'Sin asignar'), v.metodo_pago, "
                  + "COUNT(*), NVL(SUM(v.total_venta), 0), NVL(SUM(v.saldo_restante), 0) "
                  + "FROM venta v LEFT JOIN trabajador t ON t.id_trabajador = v.id_trabajador "
                  + "GROUP BY NVL(t.nombre || ' ' || t.apellido_patra, 'Sin asignar'), v.metodo_pago "
                  + "ORDER BY 4 DESC";
        } else if ("Clientes con saldo pendiente".equals(tipo)) {
            cols = new String[]{"ID Cliente", "Cliente", "Teléfono", "Ventas pendientes", "Saldo total"};
            colImporte = 4;
            sql = "SELECT id_cliente, cliente, NVL(telefono, '—'), ventas_pendientes, saldo_total "
                + "FROM v_clientes_saldo ORDER BY saldo_total DESC";
        } else if ("Pagos recibidos en el periodo".equals(tipo)) {
            cols = new String[]{"ID Pago", "Fecha", "Venta", "Cliente", "Forma", "Monto"};
            colImporte = 5;
            sql = usaFechas
                ? "SELECT id_pago, TO_CHAR(fecha_pago, 'DD/MM/YYYY'), id_venta, cliente, forma_pago, monto_pagado "
                  + "FROM v_pagos_rep "
                  + "WHERE TRUNC(fecha_pago) BETWEEN TO_DATE(?, 'YYYY-MM-DD') AND TO_DATE(?, 'YYYY-MM-DD') "
                  + "ORDER BY fecha_pago DESC, id_pago DESC"
                : "SELECT id_pago, TO_CHAR(fecha_pago, 'DD/MM/YYYY'), id_venta, cliente, forma_pago, monto_pagado "
                  + "FROM v_pagos_rep ORDER BY fecha_pago DESC, id_pago DESC";
        } else {
            cols = new String[]{"ID Prod", "Producto", "Categoría", "Piezas vendidas", "Importe total"};
            colImporte = 4;
            sql = usaFechas
                ? "SELECT id_producto, producto, NVL(categoria, 'General'), "
                  + "NVL(SUM(cantidad), 0), NVL(SUM(subtotal), 0) "
                  + "FROM v_detalle_ventas_rep "
                  + "WHERE TRUNC(fecha_venta) BETWEEN TO_DATE(?, 'YYYY-MM-DD') AND TO_DATE(?, 'YYYY-MM-DD') "
                  + "GROUP BY id_producto, producto, NVL(categoria, 'General') "
                  + "ORDER BY 4 DESC"
                : "SELECT id_producto, producto, NVL(categoria, 'General'), "
                  + "NVL(SUM(cantidad), 0), NVL(SUM(subtotal), 0) "
                  + "FROM v_detalle_ventas_rep "
                  + "GROUP BY id_producto, producto, NVL(categoria, 'General') "
                  + "ORDER BY 4 DESC";
        }

        modelo.setDataVector(new Object[0][0], cols);
        BigDecimal suma = BigDecimal.ZERO;
        int filas = 0;

        try (PreparedStatement ps = Sesion.con.prepareStatement(sql)) {
            if (usaFechas) {
                ps.setString(1, dStr);
                ps.setString(2, hStr);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = new Object[cols.length];
                    for (int i = 0; i < cols.length; i++) {
                        if (i == colImporte) {
                            BigDecimal val = rs.getBigDecimal(i + 1);
                            if (val != null) suma = suma.add(val);
                            fila[i] = MONEDA.format(val != null ? val : BigDecimal.ZERO);
                        } else {
                            fila[i] = rs.getString(i + 1);
                        }
                    }
                    modelo.addRow(fila);
                    filas++;
                }
            }
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }

        lblResumen.setText("Registros: " + filas + "   |   Total del reporte: " + MONEDA.format(suma));
    }

    private void exportarExcel() {
        if (modelo.getRowCount() == 0) {
            Tema.aviso(this, "No hay datos en el reporte para exportar.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportar reporte a Excel");
        fc.setSelectedFile(new File("reporte_mungar.xls"));
        fc.setFileFilter(new FileNameExtensionFilter("Libro de Excel (*.xls)", "xls"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File destino = fc.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".xls")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".xls");
        }

        boolean incluirFotoProducto = "Productos vendidos en el periodo".equals(cmbTipo.getSelectedItem());
        String tituloReporte = String.valueOf(cmbTipo.getSelectedItem());

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            bw.write("<html><head><meta charset=\"UTF-8\"><style>");
            bw.write("body{font-family:Segoe UI,Arial,sans-serif;color:#2B1A0E;}");
            bw.write("h2{color:#4A2511;margin-bottom:4px;}");
            bw.write("p{color:#5A4636;font-size:12px;margin-top:0;}");
            bw.write("table{border-collapse:collapse;width:100%;}");
            bw.write("th{background:#4A2511;color:#FFFFFF;padding:8px;border:1px solid #C8B6A2;text-align:left;}");
            bw.write("td{padding:6px 8px;border:1px solid #DFD3C3;vertical-align:middle;}");
            bw.write("tr:nth-child(even){background:#FDF8F2;}");
            bw.write("</style></head><body>");
            bw.write("<h2>Muebles Mun-Gar · " + escaparHtml(tituloReporte) + "</h2>");
            bw.write("<p>" + escaparHtml(lblResumen.getText()) + "</p>");
            bw.write("<table><thead><tr>");

            for (int c = 0; c < modelo.getColumnCount(); c++) {
                bw.write("<th>" + escaparHtml(modelo.getColumnName(c)) + "</th>");
            }
            if (incluirFotoProducto) {
                bw.write("<th>Foto</th>");
            }
            bw.write("</tr></thead><tbody>");

            for (int r = 0; r < modelo.getRowCount(); r++) {
                bw.write("<tr>");
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    Object val = modelo.getValueAt(r, c);
                    bw.write("<td>" + escaparHtml(val != null ? val.toString() : "") + "</td>");
                }
                if (incluirFotoProducto) {
                    String idTexto = modelo.getValueAt(r, 0) != null
                        ? modelo.getValueAt(r, 0).toString().trim()
                        : "";
                    File archivoFoto = buscarArchivoFotoProducto(idTexto);
                    if (archivoFoto != null) {
                        String uri = archivoFoto.toURI().toString();
                        bw.write("<td><img src=\"" + escaparHtml(uri)
                            + "\" width=\"56\" height=\"44\" alt=\"Foto\"/></td>");
                    } else {
                        bw.write("<td>Sin foto</td>");
                    }
                }
                bw.write("</tr>");
            }

            bw.write("</tbody></table></body></html>");
            bw.flush();
            Tema.info(this, "Archivo guardado en:\n" + destino.getAbsolutePath());
        } catch (IOException ex) {
            Tema.error(this, ex);
        }
    }

    private File buscarArchivoFotoProducto(String idTexto) {
        if (idTexto.isEmpty()) return null;
        String[] exts = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".jfif"};
        String[] carpetas = {"imagenes_productos", "MunGar/imagenes_productos"};
        for (String carp : carpetas) {
            for (String ext : exts) {
                File candidato = new File(carp, idTexto + ext);
                if (candidato.exists() && candidato.isFile()) {
                    return candidato.getAbsoluteFile();
                }
            }
        }
        return null;
    }

    private static String escaparHtml(String texto) {
        if (texto == null) return "";
        return texto
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }
}