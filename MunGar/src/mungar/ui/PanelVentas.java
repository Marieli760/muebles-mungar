package mungar.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import mungar.db.Sesion;

public class PanelVentas extends JPanel {

    private record RenglónCarrito(
        long idProducto,
        String nombreProducto,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
    ) {}

    private final List<RenglónCarrito> carrito = new ArrayList<>();

    private final JComboBox<Item> cmbCliente = new JComboBox<>();
    private final JComboBox<Item> cmbProducto = new JComboBox<>();
    private final JComboBox<Item> cmbTrabajador = new JComboBox<>();
    private final JSpinner spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JComboBox<String> cmbMetodo = new JComboBox<>(new String[]{"Contado", "Credito"});
    private final JTextField txtEnganche = Tema.campo();
    private final JLabel lblTotalCarrito = new JLabel("Total del carrito: $0.00");

    private final DefaultTableModel modeloCarrito = new DefaultTableModel(
        new String[]{"ID", "Producto", "Cant.", "P. Unitario", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaCarrito = new JTable(modeloCarrito);

    private final DefaultTableModel modeloVentas = new DefaultTableModel(
        new String[]{"Venta", "Fecha", "Cliente", "Método", "Total", "Enganche", "Saldo", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tablaVentas = new JTable(modeloVentas);

    public PanelVentas() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.CREMA);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel titulo = new JLabel("Ventas y Carrito");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.CAFE);
        add(titulo, BorderLayout.NORTH);

        // ---- Columna izquierda: formulario de venta + carrito ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(14, 14, 14, 14)
        ));
        for (JComboBox<?> c : new JComboBox<?>[]{cmbCliente, cmbProducto, cmbTrabajador, cmbMetodo}) {
            c.setFont(Tema.TEXTO_FUENTE);
        }
        spCantidad.setFont(Tema.TEXTO_FUENTE);

        Tema.fila(form, 0, "Cliente", cmbCliente);
        Tema.fila(form, 1, "Atiende", cmbTrabajador);
        Tema.fila(form, 2, "Producto", cmbProducto);
        Tema.fila(form, 3, "Cantidad", spCantidad);
        Tema.fila(form, 4, "Método de pago", cmbMetodo);
        Tema.fila(form, 5, "Enganche ($)", txtEnganche);

        cmbMetodo.addActionListener(e -> {
            boolean credito = "Credito".equals(cmbMetodo.getSelectedItem());
            txtEnganche.setEnabled(credito);
            if (!credito) {
                txtEnganche.setText("");
            }
        });
        txtEnganche.setEnabled(false);

        JButton btnAgregar = Tema.boton("+ Agregar al carrito", Tema.CAFE, Color.WHITE);
        JButton btnQuitar = Tema.boton("Quitar", new Color(169, 50, 38), Color.WHITE);
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        btnQuitar.addActionListener(e -> quitarDelCarrito());

        JPanel filaAdd = new JPanel(new GridLayout(1, 2, 8, 8));
        filaAdd.setOpaque(false);
        filaAdd.add(btnAgregar);
        filaAdd.add(btnQuitar);

        JPanel cajaCarrito = new JPanel(new BorderLayout(8, 8));
        cajaCarrito.setBackground(Color.WHITE);
        cajaCarrito.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        Tema.estilizarTabla(tablaCarrito);
        tablaCarrito.setRowHeight(24);
        JScrollPane scrollCarrito = new JScrollPane(tablaCarrito);
        scrollCarrito.setPreferredSize(new Dimension(0, 145));

        lblTotalCarrito.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalCarrito.setForeground(Tema.CAFE);

        JButton btnFinalizar = Tema.boton("Finalizar venta y PDF", Tema.NARANJA, Color.WHITE);
        btnFinalizar.setPreferredSize(new Dimension(0, 40));
        btnFinalizar.addActionListener(e -> finalizarVenta());

        JPanel pieCarrito = new JPanel(new BorderLayout(0, 8));
        pieCarrito.setOpaque(false);
        pieCarrito.add(lblTotalCarrito, BorderLayout.NORTH);
        pieCarrito.add(btnFinalizar, BorderLayout.SOUTH);

        cajaCarrito.add(scrollCarrito, BorderLayout.CENTER);
        cajaCarrito.add(pieCarrito, BorderLayout.SOUTH);

        JPanel izq = new JPanel(new BorderLayout(0, 12));
        izq.setOpaque(false);
        izq.setPreferredSize(new Dimension(440, 10));

        JPanel norteIzq = new JPanel(new BorderLayout(0, 8));
        norteIzq.setOpaque(false);
        norteIzq.add(form, BorderLayout.CENTER);
        norteIzq.add(filaAdd, BorderLayout.SOUTH);

        izq.add(norteIzq, BorderLayout.NORTH);
        izq.add(cajaCarrito, BorderLayout.CENTER);
        add(izq, BorderLayout.WEST);

        // ---- Columna derecha: historial de ventas + botón PDF ----
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        Tema.estilizarTabla(tablaVentas);
        panelTabla.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);

        JPanel barraDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barraDer.setOpaque(false);
        JButton btnPdfSeleccionado = Tema.boton("Generar PDF de venta seleccionada", Tema.CAFE_CLARO, Color.WHITE);
        btnPdfSeleccionado.addActionListener(e -> imprimirVentaSeleccionada());
        barraDer.add(btnPdfSeleccionado);
        panelTabla.add(barraDer, BorderLayout.SOUTH);

        add(panelTabla, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { recargar(); }
        });
        recargar();
    }

    private void recargar() {
        try {
            Item.llenar(cmbCliente,
                "SELECT id_cliente, nombre || ' ' || apellido_pacli FROM cliente ORDER BY nombre");
            Item.llenar(cmbProducto,
                "SELECT id_producto, nombre || ' - $' || precio || ' (stock ' || stock || ')' "
              + "FROM producto ORDER BY nombre");
            Item.llenar(cmbTrabajador,
                "SELECT id_trabajador, nombre || ' (' || puesto || ')' FROM v_trabajadores_ventas");

            if (Sesion.esIndividual() && Sesion.idTrabajador > 0) {
                for (int i = 0; i < cmbTrabajador.getItemCount(); i++) {
                    if (cmbTrabajador.getItemAt(i).id() == Sesion.idTrabajador) {
                        cmbTrabajador.setSelectedIndex(i);
                        cmbTrabajador.setEnabled(false);
                        break;
                    }
                }
            } else {
                cmbTrabajador.setEnabled(true);
            }
            cargarTabla();
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    private void agregarAlCarrito() {
        Item prod = (Item) cmbProducto.getSelectedItem();
        if (prod == null) {
            Tema.aviso(this, "Selecciona un producto.");
            return;
        }
        int cant = (Integer) spCantidad.getValue();
        if (cant <= 0) {
            Tema.aviso(this, "La cantidad debe ser mayor a cero.");
            return;
        }

        BigDecimal precio = obtenerPrecioActual(prod.id());
        if (precio == null) {
            Tema.aviso(this, "No se pudo consultar el precio del producto.");
            return;
        }

        String textoProd = prod.texto();
        int idxGuion = textoProd.indexOf(" - $");
        String nombreCorto = idxGuion > 0 ? textoProd.substring(0, idxGuion) : textoProd;

        for (int i = 0; i < carrito.size(); i++) {
            RenglónCarrito actual = carrito.get(i);
            if (actual.idProducto() == prod.id()) {
                int nuevaCant = actual.cantidad() + cant;
                BigDecimal nuevoSub = precio.multiply(BigDecimal.valueOf(nuevaCant));
                carrito.set(i, new RenglónCarrito(prod.id(), nombreCorto, nuevaCant, precio, nuevoSub));
                refrescarCarrito();
                return;
            }
        }

        BigDecimal sub = precio.multiply(BigDecimal.valueOf(cant));
        carrito.add(new RenglónCarrito(prod.id(), nombreCorto, cant, precio, sub));
        refrescarCarrito();
    }

    private void quitarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            Tema.aviso(this, "Selecciona un producto del carrito para quitarlo.");
            return;
        }
        carrito.remove(fila);
        refrescarCarrito();
    }

    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (RenglónCarrito r : carrito) {
            modeloCarrito.addRow(new Object[]{
                r.idProducto(),
                r.nombreProducto(),
                r.cantidad(),
                String.format("$%.2f", r.precioUnitario()),
                String.format("$%.2f", r.subtotal())
            });
            total = total.add(r.subtotal());
        }
        lblTotalCarrito.setText(String.format("Total del carrito: $%.2f", total));
    }

    private BigDecimal obtenerPrecioActual(long idProducto) {
        try (java.sql.PreparedStatement ps = Sesion.con.prepareStatement(
                "SELECT precio FROM producto WHERE id_producto = ?")) {
            ps.setLong(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
        return null;
    }

    private void cargarTabla() throws SQLException {
        String sql = "SELECT v.id_venta, TO_CHAR(v.fecha_venta, 'DD/MM/YYYY'), "
                   + "c.nombre || ' ' || c.apellido_pacli, v.metodo_pago, v.total_venta, "
                   + "v.enganche, v.saldo_restante, v.estado_venta "
                   + "FROM venta v INNER JOIN cliente c ON v.id_cliente = c.id_cliente "
                   + "ORDER BY v.id_venta DESC";
        modeloVentas.setRowCount(0);
        try (Statement st = Sesion.con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Object[] f = new Object[8];
                for (int i = 0; i < 8; i++) f[i] = rs.getString(i + 1);
                modeloVentas.addRow(f);
            }
        }
    }

    private void finalizarVenta() {
        Item cliente = (Item) cmbCliente.getSelectedItem();
        Item trabajador = (Item) cmbTrabajador.getSelectedItem();
        if (cliente == null || trabajador == null) {
            Tema.aviso(this, "Faltan datos: revisa cliente y trabajador.");
            return;
        }
        if (carrito.isEmpty()) {
            Tema.aviso(this, "Agrega al menos un producto al carrito antes de finalizar la venta.");
            return;
        }

        String metodo = (String) cmbMetodo.getSelectedItem();
        BigDecimal enganche = BigDecimal.ZERO;
        try {
            if ("Credito".equals(metodo) && !txtEnganche.getText().trim().isEmpty()) {
                enganche = new BigDecimal(txtEnganche.getText().trim());
            }
        } catch (NumberFormatException ex) {
            Tema.aviso(this, "El enganche debe ser un número válido.");
            return;
        }

        boolean autoCommitAnterior = true;
        try {
            autoCommitAnterior = Sesion.con.getAutoCommit();
            Sesion.con.setAutoCommit(false);

            long idVenta;
            try (CallableStatement csCrear = Sesion.con.prepareCall("{call sp_crear_venta(?,?,?,?,?)}")) {
                csCrear.setLong(1, cliente.id());
                csCrear.setLong(2, trabajador.id());
                csCrear.setString(3, metodo);
                csCrear.setBigDecimal(4, enganche);
                csCrear.registerOutParameter(5, Types.NUMERIC);
                csCrear.execute();
                idVenta = csCrear.getLong(5);
            }

            try (CallableStatement csDetalle = Sesion.con.prepareCall("{call sp_agregar_detalle(?,?,?)}")) {
                for (RenglónCarrito r : carrito) {
                    csDetalle.setLong(1, idVenta);
                    csDetalle.setLong(2, r.idProducto());
                    csDetalle.setInt(3, r.cantidad());
                    csDetalle.execute();
                }
            }

            try (CallableStatement csFinal = Sesion.con.prepareCall("{call sp_finalizar_venta(?)}")) {
                csFinal.setLong(1, idVenta);
                csFinal.execute();
            }

            Sesion.con.commit();
            Tema.info(this, "Venta #" + idVenta + " registrada correctamente.");

            carrito.clear();
            refrescarCarrito();
            txtEnganche.setText("");
            recargar();

            TicketPdf.generarYMostrar(this, idVenta);
        } catch (SQLException ex) {
            try {
                Sesion.con.rollback();
            } catch (SQLException ignored) {
            }
            Tema.error(this, ex);
        } finally {
            try {
                Sesion.con.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ignored) {
            }
        }
    }

    private void imprimirVentaSeleccionada() {
        int fila = tablaVentas.getSelectedRow();
        if (fila < 0) {
            Tema.aviso(this, "Selecciona una venta de la tabla para generar su ticket en PDF.");
            return;
        }
        Object valorId = modeloVentas.getValueAt(fila, 0);
        if (valorId == null) return;
        try {
            long idVenta = Long.parseLong(valorId.toString().trim());
            TicketPdf.generarYMostrar(this, idVenta);
        } catch (NumberFormatException ex) {
            Tema.aviso(this, "El folio de venta no es válido.");
        }
    }
}