package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import mungar.db.Sesion;

public class PanelInicio extends JPanel {

    private record Barra(String etiqueta, double valor) {}

    private final List<Barra> ventasMes = new ArrayList<>();
    private final List<Barra> topProductos = new ArrayList<>();
    private final List<Barra> metodosPago = new ArrayList<>();
    private final JTextArea txtAlertas = new JTextArea();

    private final JPanel graficaMes = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            dibujarBarras(g, this, "Ventas por mes ($)", ventasMes, Tema.CAFE);
        }
    };

    private final JPanel graficaTop = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            dibujarBarras(g, this, "Productos más vendidos (piezas)", topProductos, Tema.NARANJA);
        }
    };

    private final JPanel graficaMetodo = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            dibujarBarras(g, this, "Contado vs. Crédito ($)", metodosPago, new Color(180, 120, 30));
        }
    };

    public PanelInicio() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        JLabel titulo = new JLabel("Inicio · Tablero y Alertas");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.CAFE);

        JButton btnRefrescar = Tema.boton("Actualizar", Tema.CAFE, Color.WHITE);
        btnRefrescar.setPreferredSize(new Dimension(115, 36));
        btnRefrescar.addActionListener(e -> cargarDatos());

        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(btnRefrescar, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        JPanel gridGraficas = new JPanel(new GridLayout(1, 3, 14, 0));
        gridGraficas.setOpaque(false);
        gridGraficas.setPreferredSize(new Dimension(0, 270));

        for (JPanel p : new JPanel[]{graficaMes, graficaTop, graficaMetodo}) {
            p.setBackground(Color.WHITE);
            p.setBorder(BorderFactory.createLineBorder(Tema.BORDE, 1));
            gridGraficas.add(p);
        }

        JPanel panelAlertas = new JPanel(new BorderLayout(0, 8));
        panelAlertas.setBackground(Color.WHITE);
        panelAlertas.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblAlertas = new JLabel("Alertas operativas (Stock bajo <= 3 piezas y Saldos pendientes)");
        lblAlertas.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAlertas.setForeground(Tema.CAFE);
        panelAlertas.add(lblAlertas, BorderLayout.NORTH);

        txtAlertas.setEditable(false);
        txtAlertas.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtAlertas.setBackground(new Color(255, 250, 242));
        txtAlertas.setBorder(new EmptyBorder(8, 10, 8, 10));
        panelAlertas.add(new JScrollPane(txtAlertas), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(gridGraficas, BorderLayout.NORTH);
        centro.add(panelAlertas, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { cargarDatos(); }
        });
        cargarDatos();
    }

    private void cargarDatos() {
        ventasMes.clear();
        topProductos.clear();
        metodosPago.clear();

        try (Statement st = Sesion.con.createStatement()) {
            try (ResultSet rs = st.executeQuery(
                    "SELECT TO_CHAR(fecha_venta, 'YYYY-MM'), NVL(SUM(total_venta), 0) "
                  + "FROM venta GROUP BY TO_CHAR(fecha_venta, 'YYYY-MM') ORDER BY 1")) {
                while (rs.next()) {
                    ventasMes.add(new Barra(rs.getString(1), rs.getDouble(2)));
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT producto, NVL(SUM(cantidad), 0) FROM v_detalle_ventas_rep "
                  + "GROUP BY producto ORDER BY 2 DESC FETCH FIRST 5 ROWS ONLY")) {
                while (rs.next()) {
                    topProductos.add(new Barra(rs.getString(1), rs.getDouble(2)));
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT metodo_pago, NVL(SUM(total_venta), 0) FROM venta GROUP BY metodo_pago")) {
                while (rs.next()) {
                    metodosPago.add(new Barra(rs.getString(1), rs.getDouble(2)));
                }
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=== STOCK BAJO (<= 3 piezas) ===\n");
            boolean hayStockBajo = false;
            try (ResultSet rs = st.executeQuery(
                    "SELECT id_producto, nombre, stock FROM producto WHERE stock <= 3 ORDER BY stock ASC, id_producto")) {
                while (rs.next()) {
                    hayStockBajo = true;
                    sb.append(String.format("• #%d %s — Stock actual: %d%n",
                        rs.getInt(1), rs.getString(2), rs.getInt(3)));
                }
            }
            if (!hayStockBajo) {
                sb.append("Sin productos con stock bajo.\n");
            }

            sb.append("\n=== VENTAS CON SALDO PENDIENTE ===\n");
            boolean haySaldos = false;
            try (ResultSet rs = st.executeQuery(
                    "SELECT v.id_venta, c.nombre || ' ' || c.apellido_pacli, v.saldo_restante, TO_CHAR(v.fecha_venta, 'DD/MM/YYYY') "
                  + "FROM venta v JOIN cliente c ON c.id_cliente = v.id_cliente "
                  + "WHERE v.saldo_restante > 0 ORDER BY v.saldo_restante DESC")) {
                while (rs.next()) {
                    haySaldos = true;
                    sb.append(String.format("• Venta #%d (%s) — Cliente: %s — Saldo: $%.2f%n",
                        rs.getLong(1), rs.getString(4), rs.getString(2), rs.getDouble(3)));
                }
            }
            if (!haySaldos) {
                sb.append("Sin ventas con saldo pendiente.\n");
            }

            txtAlertas.setText(sb.toString());
            txtAlertas.setCaretPosition(0);
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }

        graficaMes.repaint();
        graficaTop.repaint();
        graficaMetodo.repaint();
    }

    private void dibujarBarras(Graphics g, JPanel lienzo, String titulo, List<Barra> datos, Color colorBarra) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = lienzo.getWidth();
        int h = lienzo.getHeight();
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(Tema.CAFE);
        g2.drawString(titulo, 14, 24);

        if (datos.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(Tema.CAFE_CLARO);
            g2.drawString("Sin datos registrados", 14, h / 2);
            g2.dispose();
            return;
        }

        double max = 1.0;
        for (Barra b : datos) {
            if (b.valor() > max) max = b.valor();
        }

        int topY = 42;
        int bottomY = h - 42;
        int usableH = Math.max(20, bottomY - topY);
        int leftX = 16;
        int usableW = Math.max(40, w - 32);
        int anchoBarra = Math.max(18, Math.min(54, (usableW / datos.size()) - 14));
        int espacio = usableW / datos.size();

        g2.setColor(new Color(220, 210, 198));
        g2.drawLine(leftX, bottomY, w - 16, bottomY);

        for (int i = 0; i < datos.size(); i++) {
            Barra b = datos.get(i);
            int alto = (int) Math.round((b.valor() / max) * (usableH - 18));
            int x = leftX + i * espacio + (espacio - anchoBarra) / 2;
            int y = bottomY - alto;

            g2.setColor(colorBarra);
            g2.fillRoundRect(x, y, anchoBarra, alto, 6, 6);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(Tema.CAFE);
            String valTxt = b.valor() >= 1000 ? String.format("%.0f", b.valor()) : String.format("%.0f", b.valor());
            g2.drawString(valTxt, x, Math.max(topY, y - 4));

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String etq = b.etiqueta();
            if (etq.length() > 9) etq = etq.substring(0, 9) + "…";
            g2.drawString(etq, x, bottomY + 15);
        }

        g2.dispose();
    }
}