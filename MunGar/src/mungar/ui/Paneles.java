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
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import mungar.db.Sesion;

public class Paneles {

    private record DatoProducto(
        int id,
        String nombre,
        String categoria,
        String color,
        double precio,
        int stock,
        String marca,
        String imagen
    ) {}

    public static PanelCrud clientes() {
        boolean edita = Sesion.esAdmin() || Sesion.esVendedor();
        return new PanelCrud("Clientes", "cliente", "seq_cliente",
            new String[]{"id_cliente", "nombre", "apellido_pacli", "apellido_macli",
                         "fecha_nacimiento", "rfc", "telefono", "ubicacion"},
            new String[]{"ID", "Nombre", "Apellido paterno", "Apellido materno",
                         "Nacimiento (AAAA-MM-DD)", "RFC", "Teléfono", "Ubicación"},
            new String[]{"N", "T", "T", "T", "D", "T", "T", "T"},
            edita, edita, Sesion.esAdmin());
    }

    public static PanelCrud avales() {
        boolean edita = Sesion.esAdmin() || Sesion.esVendedor();
        return new PanelCrud("Avales", "aval", "seq_aval",
            new String[]{"id_aval", "nombre_aval", "apellido_paval", "apellido_maval",
                         "num_ine", "telefono_aval", "parentesco_aval", "id_cliente"},
            new String[]{"ID", "Nombre", "Apellido paterno", "Apellido materno",
                         "Número de INE", "Teléfono", "Parentesco", "ID del cliente"},
            new String[]{"N", "T", "T", "T", "T", "T", "T", "N"},
            edita, edita, Sesion.esAdmin());
    }

    public static JPanel productos() {
        boolean puedeEditar = Sesion.esAdmin() || Sesion.esAlmacenista();
        boolean puedeEliminar = Sesion.esAdmin();

        JPanel raiz = new JPanel(new BorderLayout(16, 16));
        raiz.setBackground(Tema.CREMA);
        raiz.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel cabecera = new JPanel(new BorderLayout(12, 8));
        cabecera.setOpaque(false);

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 2));
        titulos.setOpaque(false);
        JLabel lblTitulo = new JLabel("Catálogo de Productos");
        lblTitulo.setFont(Tema.TITULO);
        lblTitulo.setForeground(Tema.CAFE);
        JLabel lblSub = new JLabel("Explora muebles, existencias y precios");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(Tema.CAFE_CLARO);
        titulos.add(lblTitulo);
        titulos.add(lblSub);

        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraFiltros.setOpaque(false);

        JTextField txtBuscar = Tema.campo();
        txtBuscar.setPreferredSize(new Dimension(210, 36));
        txtBuscar.setToolTipText("Buscar por nombre o marca");

        JComboBox<String> cmbCategoria = new JComboBox<>(new String[]{"Todas las categorías"});
        cmbCategoria.setFont(Tema.TEXTO_FUENTE);
        cmbCategoria.setPreferredSize(new Dimension(180, 36));

        JButton btnBuscar = Tema.boton("Buscar", Tema.CAFE, Color.WHITE);
        btnBuscar.setPreferredSize(new Dimension(95, 36));

        barraFiltros.add(txtBuscar);
        barraFiltros.add(cmbCategoria);
        barraFiltros.add(btnBuscar);

        JPanel cuadrícula = new JPanel(new GridLayout(0, 3, 18, 18));
        cuadrícula.setOpaque(false);

        JPanel envoltorioGrid = new JPanel(new BorderLayout());
        envoltorioGrid.setOpaque(false);
        envoltorioGrid.add(cuadrícula, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(envoltorioGrid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Tema.CREMA);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        final Runnable[] refrescar = new Runnable[1];
        refrescar[0] = () -> cargarCatalogo(
            cuadrícula, cmbCategoria, txtBuscar.getText().trim(),
            (String) cmbCategoria.getSelectedItem(), puedeEditar, puedeEliminar,
            refrescar[0]
        );

        if (puedeEditar) {
            JButton btnNuevo = Tema.boton("+ Nuevo producto", Tema.NARANJA, Color.WHITE);
            btnNuevo.setPreferredSize(new Dimension(145, 36));
            btnNuevo.addActionListener(e -> abrirDialogoProducto(raiz, null, puedeEditar, puedeEliminar, refrescar[0]));
            barraFiltros.add(btnNuevo);
        }

        cabecera.add(titulos, BorderLayout.WEST);
        cabecera.add(barraFiltros, BorderLayout.EAST);

        btnBuscar.addActionListener(e -> refrescar[0].run());
        txtBuscar.addActionListener(e -> refrescar[0].run());
        cmbCategoria.addActionListener(e -> refrescar[0].run());

        raiz.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refrescar[0].run();
            }
        });

        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(scroll, BorderLayout.CENTER);
        refrescar[0].run();
        return raiz;
    }

    private static void cargarCatalogo(
            JPanel cuadrícula,
            JComboBox<String> cmbCategoria,
            String filtroTexto,
            String filtroCategoria,
            boolean puedeEditar,
            boolean puedeEliminar,
            Runnable alRefrescar
    ) {
        List<DatoProducto> todos = new ArrayList<>();
        Set<String> cats = new LinkedHashSet<>();

        String sql = "SELECT id_producto, nombre, categoria, color, precio, stock, marca, imagen FROM producto ORDER BY id_producto";
        try (Statement st = Sesion.con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt(1);
                String nom = rs.getString(2);
                String cat = rs.getString(3);
                String col = rs.getString(4);
                double pre = rs.getDouble(5);
                int stk = rs.getInt(6);
                String mar = rs.getString(7);
                String img = rs.getString(8);
                todos.add(new DatoProducto(id, nom, cat, col, pre, stk, mar, img));
                if (cat != null && !cat.isBlank()) {
                    cats.add(cat.trim());
                }
            }
        } catch (SQLException ex) {
            Tema.error(cuadrícula, ex);
            return;
        }

        String seleccionPrevia = filtroCategoria != null ? filtroCategoria : "Todas las categorías";
        cmbCategoria.removeAllItems();
        cmbCategoria.addItem("Todas las categorías");
        for (String c : cats) {
            cmbCategoria.addItem(c);
        }
        cmbCategoria.setSelectedItem(seleccionPrevia);
        if (cmbCategoria.getSelectedItem() == null) {
            cmbCategoria.setSelectedIndex(0);
        }

        String qLower = filtroTexto.toLowerCase();
        String catSel = (String) cmbCategoria.getSelectedItem();

        cuadrícula.removeAll();
        int mostrados = 0;

        for (DatoProducto p : todos) {
            boolean coincideTexto = qLower.isEmpty()
                || (p.nombre() != null && p.nombre().toLowerCase().contains(qLower))
                || (p.marca() != null && p.marca().toLowerCase().contains(qLower))
                || String.valueOf(p.id()).contains(qLower);

            boolean coincideCat = catSel == null
                || "Todas las categorías".equals(catSel)
                || (p.categoria() != null && p.categoria().equalsIgnoreCase(catSel));

            if (coincideTexto && coincideCat) {
                TarjetaProducto card = new TarjetaProducto(
                    p.id(),
                    p.nombre(),
                    p.categoria(),
                    p.marca(),
                    p.color(),
                    p.precio(),
                    p.stock(),
                    p.imagen(),
                    () -> abrirDialogoProducto(cuadrícula, p, puedeEditar, puedeEliminar, alRefrescar)
                );
                if (!puedeEditar) {
                    card.getBotonAccion().setText("Ver detalle");
                }
                cuadrícula.add(card);
                mostrados++;
            }
        }

        if (mostrados == 0) {
            JLabel vacio = new JLabel("No hay productos que coincidan con el filtro.");
            vacio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            vacio.setForeground(Tema.CAFE_CLARO);
            cuadrícula.add(vacio);
        }

        cuadrícula.revalidate();
        cuadrícula.repaint();
    }

    private static void abrirDialogoProducto(
            JPanel padre,
            DatoProducto actual,
            boolean puedeEditar,
            boolean puedeEliminar,
            Runnable alRefrescar
    ) {
        JFrame ventanaPadre = (JFrame) SwingUtilities.getWindowAncestor(padre);
        JDialog dlg = new JDialog(ventanaPadre, actual == null ? "Nuevo producto" : "Detalle de producto #" + actual.id(), true);
        dlg.setSize(480, 570);
        dlg.setLocationRelativeTo(ventanaPadre);

        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(Tema.CREMA);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel vista = new JLabel("Sin foto", SwingConstants.CENTER);
        vista.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        vista.setForeground(Tema.CAFE_CLARO);
        vista.setOpaque(true);
        vista.setBackground(Color.WHITE);
        vista.setPreferredSize(new Dimension(0, 124));
        vista.setBorder(BorderFactory.createLineBorder(Tema.BORDE, 1));
        if (actual != null) {
            ponerVista(vista, Fotos.cargar(Fotos.PRODUCTOS, actual.id(), actual.imagen(), 400));
        }
        panel.add(vista, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(14, 14, 14, 14)
        ));

        JTextField txtNombre = Tema.campo();
        JTextField txtCategoria = Tema.campo();
        JTextField txtColor = Tema.campo();
        JTextField txtMarca = Tema.campo();
        JTextField txtPrecio = Tema.campo();
        JTextField txtStock = Tema.campo();

        if (actual != null) {
            txtNombre.setText(actual.nombre() != null ? actual.nombre() : "");
            txtCategoria.setText(actual.categoria() != null ? actual.categoria() : "");
            txtColor.setText(actual.color() != null ? actual.color() : "");
            txtMarca.setText(actual.marca() != null ? actual.marca() : "");
            txtPrecio.setText(String.valueOf(actual.precio()));
            txtStock.setText(String.valueOf(actual.stock()));
        }

        boolean editable = puedeEditar;
        for (JTextField t : new JTextField[]{txtNombre, txtCategoria, txtColor, txtMarca, txtPrecio, txtStock}) {
            t.setEditable(editable);
        }

        final File[] fotoElegida = {null};
        JButton btnFoto = Tema.boton("Elegir foto…", Tema.CAFE, Color.WHITE);
        btnFoto.setEnabled(editable);
        btnFoto.addActionListener(e -> {
            File f = Fotos.elegirImagen(dlg);
            if (f == null) return;
            BufferedImage previa = Fotos.leerArchivo(f);
            if (previa == null) {
                Tema.aviso(dlg, "Ese archivo no es una imagen compatible (usa JPG, PNG, GIF o BMP).");
                return;
            }
            fotoElegida[0] = f;
            ponerVista(vista, previa);
        });

        Tema.fila(form, 0, "Nombre *", txtNombre);
        Tema.fila(form, 1, "Categoría", txtCategoria);
        Tema.fila(form, 2, "Color", txtColor);
        Tema.fila(form, 3, "Marca", txtMarca);
        Tema.fila(form, 4, "Precio *", txtPrecio);
        Tema.fila(form, 5, "Stock *", txtStock);
        Tema.fila(form, 6, "Foto", btnFoto);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pie.setOpaque(false);

        JButton btnCerrar = Tema.boton("Cerrar", Tema.CAFE, Color.WHITE);
        btnCerrar.addActionListener(e -> dlg.dispose());

        if (actual != null && puedeEliminar) {
            JButton btnEliminar = Tema.boton("Eliminar", new Color(169, 50, 38), Color.WHITE);
            btnEliminar.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(dlg, "¿Seguro que deseas eliminar este producto?",
                        "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                try (PreparedStatement ps = Sesion.con.prepareStatement("DELETE FROM producto WHERE id_producto = ?")) {
                    ps.setInt(1, actual.id());
                    ps.executeUpdate();
                    Tema.info(dlg, "Producto eliminado.");
                    dlg.dispose();
                    alRefrescar.run();
                } catch (SQLException ex) {
                    Tema.error(dlg, ex);
                }
            });
            pie.add(btnEliminar);
        }

        if (puedeEditar) {
            JButton btnGuardar = Tema.boton("Guardar", Tema.NARANJA, Color.WHITE);
            btnGuardar.addActionListener(e -> {
                String nom = txtNombre.getText().trim();
                if (nom.isEmpty()) {
                    Tema.aviso(dlg, "Escribe el nombre del producto.");
                    return;
                }
                BigDecimal precio;
                int stock;
                try {
                    precio = new BigDecimal(txtPrecio.getText().trim());
                    stock = Integer.parseInt(txtStock.getText().trim());
                } catch (NumberFormatException ex) {
                    Tema.aviso(dlg, "Revisa que precio y stock sean números válidos.");
                    return;
                }
                if (precio.signum() <= 0) {
                    Tema.aviso(dlg, "El precio debe ser mayor a cero.");
                    return;
                }
                if (stock < 0) {
                    Tema.aviso(dlg, "El stock no puede ser negativo.");
                    return;
                }

                String cat = txtCategoria.getText().trim();
                String col = txtColor.getText().trim();
                String mar = txtMarca.getText().trim();

                try {
                    long idGuardado;
                    if (actual == null) {
                        try (PreparedStatement ps = Sesion.con.prepareStatement(
                                "INSERT INTO producto (id_producto, nombre, categoria, color, precio, stock, marca) "
                              + "VALUES (seq_producto.NEXTVAL, ?, ?, ?, ?, ?, ?)")) {
                            ps.setString(1, nom);
                            ps.setString(2, cat.isEmpty() ? null : cat);
                            ps.setString(3, col.isEmpty() ? null : col);
                            ps.setBigDecimal(4, precio);
                            ps.setInt(5, stock);
                            ps.setString(6, mar.isEmpty() ? null : mar);
                            ps.executeUpdate();
                        }
                        idGuardado = idActualProducto();
                    } else {
                        if (JOptionPane.showConfirmDialog(dlg, "¿Guardar los cambios de este producto?",
                                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                        try (PreparedStatement ps = Sesion.con.prepareStatement(
                                "UPDATE producto SET nombre = ?, categoria = ?, color = ?, precio = ?, stock = ?, marca = ? "
                              + "WHERE id_producto = ?")) {
                            ps.setString(1, nom);
                            ps.setString(2, cat.isEmpty() ? null : cat);
                            ps.setString(3, col.isEmpty() ? null : col);
                            ps.setBigDecimal(4, precio);
                            ps.setInt(5, stock);
                            ps.setString(6, mar.isEmpty() ? null : mar);
                            ps.setInt(7, actual.id());
                            ps.executeUpdate();
                        }
                        idGuardado = actual.id();
                    }
                    if (fotoElegida[0] != null) {
                        guardarFotoProducto(idGuardado, fotoElegida[0]);
                    }
                    Tema.info(dlg, actual == null ? "Producto guardado correctamente." : "Producto actualizado.");
                    dlg.dispose();
                    alRefrescar.run();
                } catch (SQLException | IOException ex) {
                    Tema.error(dlg, ex);
                }
            });
            pie.add(btnGuardar);
        }

        pie.add(btnCerrar);
        panel.add(form, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private static void ponerVista(JLabel lbl, BufferedImage img) {
        if (img == null) {
            lbl.setIcon(null);
            lbl.setText("Sin foto");
            return;
        }
        lbl.setText("");
        lbl.setIcon(new ImageIcon(Fotos.ajustar(img, 300, 114)));
    }

    private static long idActualProducto() throws SQLException {
        try (Statement st = Sesion.con.createStatement();
             ResultSet rs = st.executeQuery("SELECT seq_producto.CURRVAL FROM dual")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private static void guardarFotoProducto(long id, File origen) throws SQLException, IOException {
        String nombre = Fotos.guardar(Fotos.PRODUCTOS, id, origen);
        try (PreparedStatement ps = Sesion.con.prepareStatement(
                "UPDATE producto SET imagen = ? WHERE id_producto = ?")) {
            ps.setString(1, nombre);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public static PanelCrud proveedores() {
        return new PanelCrud("Proveedores", "proveedor", "seq_proveedor",
            new String[]{"id_proveedor", "nombre_prov_empresa", "productos_suministra",
                         "telefono", "direccion", "marca"},
            new String[]{"ID", "Proveedor / empresa", "Productos que surte",
                         "Teléfono", "Dirección", "Marca"},
            new String[]{"N", "T", "T", "T", "T", "T"},
            true, true, true);
    }

    public static PanelCrud crudTrabajadores() {
        return new PanelCrud("Trabajadores", "trabajador", "seq_trabajador",
            new String[]{"id_trabajador", "nombre", "apellido_patra", "apellido_matra",
                         "edad", "sueldo", "puesto", "telefono", "direccion"},
            new String[]{"ID", "Nombre", "Apellido paterno", "Apellido materno",
                         "Edad", "Sueldo", "Puesto", "Teléfono", "Dirección"},
            new String[]{"N", "T", "T", "T", "N", "N", "T", "T", "T"},
            true, true, true);
    }

    public static JPanel trabajadores() {
        return new PanelTrabajadores();
    }
}