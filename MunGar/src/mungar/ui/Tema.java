package mungar.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class Tema {

    // Paleta principal (nombres compatibles con tus clases + alias modernos)
    public static final Color NEGRO          = new Color(24, 19, 15);
    public static final Color FONDO_OSCURO   = NEGRO;
    public static final Color CAFE           = new Color(86, 48, 21);
    public static final Color CAFE_CLARO     = new Color(138, 86, 42);
    public static final Color NARANJA        = new Color(232, 115, 26);
    public static final Color NARANJA_HOVER  = new Color(245, 142, 42);
    public static final Color AMARILLO       = new Color(247, 179, 43);
    public static final Color CREMA          = new Color(252, 246, 235);
    public static final Color FONDO_CREMA    = CREMA;
    public static final Color TARJETA_BLANCA = new Color(255, 255, 255);
    public static final Color BORDE          = new Color(230, 213, 186);
    public static final Color TEXTO          = new Color(41, 31, 24);
    public static final Color FILA_ALTERNA   = new Color(255, 247, 232);

    // Fuentes (nombres compatibles con tus clases + alias modernos)
    public static final Font TITULO          = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FUENTE_TITULO   = TITULO;
    public static final Font SUBTITULO       = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_SUBTITULO = SUBTITULO;
    public static final Font TEXTO_FUENTE    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NORMAL   = TEXTO_FUENTE;
    public static final Font BOTON_FUENTE    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_BOTON    = BOTON_FUENTE;
    public static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 13);

    public static JTextField campo() {
        JTextField tf = new JTextField();
        estilizarCampo(tf);
        return tf;
    }

    public static void estilizarCampo(JComponent campo) {
        campo.setFont(TEXTO_FUENTE);
        campo.setForeground(TEXTO);
        if (campo instanceof JTextField) {
            campo.setBackground(Color.WHITE);
            ((JTextField) campo).setCaretColor(NARANJA);
        }
        campo.setPreferredSize(new Dimension(220, 34));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    public static JButton boton(String texto, Color fondo, Color frente) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground();
                if (!isEnabled()) {
                    base = new Color(200, 190, 176);
                } else if (getModel().isPressed()) {
                    base = base.darker();
                } else if (getModel().isRollover()) {
                    base = base.equals(NARANJA) ? NARANJA_HOVER : base.brighter();
                }
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(fondo);
        btn.setForeground(frente);
        btn.setFont(BOTON_FUENTE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 16, 8, 16));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.repaint(); }
            @Override public void mouseExited(MouseEvent e) { btn.repaint(); }
        });
        return btn;
    }

    public static void estilizarBotonPrimario(JButton btn) {
        btn.setBackground(NARANJA);
        btn.setForeground(Color.WHITE);
        btn.setFont(BOTON_FUENTE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 16, 8, 16));
    }

    public static void estilizarBotonSecundario(JButton btn) {
        btn.setBackground(new Color(243, 232, 214));
        btn.setForeground(CAFE);
        btn.setFont(BOTON_FUENTE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(BORDE, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 14, 8, 14));
    }

    public static void estilizarTarjeta(JPanel panel) {
        panel.setBackground(TARJETA_BLANCA);
        Border linea = BorderFactory.createLineBorder(BORDE, 1);
        panel.setBorder(BorderFactory.createCompoundBorder(linea, new EmptyBorder(16, 16, 16, 16)));
    }

    public static void estilizarEtiquetaTitulo(JLabel lbl) {
        lbl.setFont(TITULO);
        lbl.setForeground(CAFE);
    }

    public static void fila(JPanel panel, int row, String etiqueta, Component comp) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(CAFE);

        GridBagConstraints gcLbl = new GridBagConstraints();
        gcLbl.gridx = 0;
        gcLbl.gridy = row;
        gcLbl.weightx = 0;
        gcLbl.anchor = GridBagConstraints.WEST;
        gcLbl.insets = new Insets(6, 4, 6, 10);
        panel.add(lbl, gcLbl);

        GridBagConstraints gcComp = new GridBagConstraints();
        gcComp.gridx = 1;
        gcComp.gridy = row;
        gcComp.weightx = 1.0;
        gcComp.fill = GridBagConstraints.HORIZONTAL;
        gcComp.insets = new Insets(6, 4, 6, 4);
        panel.add(comp, gcComp);
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_TABLA);
        tabla.setForeground(TEXTO);
        tabla.setBackground(Color.WHITE);
        tabla.setRowHeight(30);
        tabla.setGridColor(new Color(240, 228, 206));
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(new Color(255, 222, 173));
        tabla.setSelectionForeground(NEGRO);

        DefaultTableCellRenderer zebra = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : FILA_ALTERNA);
                    c.setForeground(TEXTO);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(new EmptyBorder(0, 10, 0, 10));
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, zebra);

        JTableHeader header = tabla.getTableHeader();
        if (header != null) {
            header.setFont(new Font("Segoe UI", Font.BOLD, 12));
            header.setBackground(CAFE);
            header.setForeground(AMARILLO);
            header.setPreferredSize(new Dimension(0, 36));
            header.setReorderingAllowed(false);
        }
    }

    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Aviso · Muebles Mun-Gar", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Muebles Mun-Gar", JOptionPane.INFORMATION_MESSAGE);
    }

        private static String traducir(Exception ex) {
        if (ex instanceof NumberFormatException) return "Un campo numérico tiene un valor no válido.";
        String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        String up = msg.toUpperCase();

        // errores de tus triggers y procedimientos (ORA-20xxx)
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("ORA-20\\d{3}: ([^\\n]*)").matcher(msg);
        if (m.find()) return m.group(1);

        if (msg.contains("ORA-01017")) return "Usuario o contraseña incorrectos.";
        if (msg.contains("ORA-28000")) return "La cuenta está bloqueada. Avisa al administrador.";
        if (msg.contains("ORA-12") || up.contains("IO ERROR") || up.contains("NETWORK ADAPTER"))
            return "No se puede conectar a la base de datos. Revisa que Oracle esté encendido.";
        if (msg.contains("ORA-02290")) {
            if (up.contains("_TEL_CK")) return "El teléfono debe tener exactamente 10 dígitos.";
            if (up.contains("_RFC_CK")) return "El RFC no tiene un formato válido.";
            if (up.contains("PRECIO_CK")) return "El precio debe ser mayor a cero.";
            if (up.contains("STOCK_CK")) return "El stock no puede ser negativo.";
            if (up.contains("EDAD_CK")) return "El trabajador debe ser mayor de edad.";
            if (up.contains("SUELDO_CK")) return "El sueldo debe ser mayor a cero.";
            return "Un dato no cumple una regla de validación.";
        }
        if (msg.contains("ORA-00001")) {
            if (up.contains("RFC_UQ")) return "Ya existe un cliente con ese RFC.";
            if (up.contains("INE_UQ")) return "Ya existe un aval con ese número de INE.";
            return "Ya existe un registro con ese dato único.";
        }
        if (msg.contains("ORA-02292"))
            return "No se puede eliminar: el registro tiene información relacionada (ventas, pagos, etc.).";
        if (msg.contains("ORA-02291")) return "El cliente, producto o venta relacionado no existe.";
        if (msg.contains("ORA-01400")) return "Falta un dato obligatorio.";
        if (msg.contains("ORA-01031") || msg.contains("ORA-00942"))
            return "Tu rol no tiene privilegios para esta operación.";
        if (msg.contains("ORA-01861") || msg.contains("ORA-01843"))
            return "Fecha no válida. Usa el formato AAAA-MM-DD.";
        return msg.split("\n")[0];
    }

    public static void error(Component padre, Exception ex) {
        JOptionPane.showMessageDialog(padre, traducir(ex),
                "Error · Muebles Mun-Gar", JOptionPane.ERROR_MESSAGE);
    }
}