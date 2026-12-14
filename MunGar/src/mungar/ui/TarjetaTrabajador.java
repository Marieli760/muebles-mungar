package mungar.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class TarjetaTrabajador extends JPanel {

    private final JLabel lblNombre = new JLabel("Selecciona un trabajador");
    private final JLabel lblPuesto = new JLabel("Puesto · Departamento");
    private final JLabel lblSueldo = new JLabel("$0.00");
    private final JLabel lblContacto = new JLabel("Tel: —  |  Edad: —");
    private Image fotoActual;
    private String inicialesActuales = "MG";

    private static final String[] CARPETAS_TRABAJADORES = {
        "imagenes_productos/trabajadores",
        "src/imagenes_productos/trabajadores",
        "resources/trabajadores",
        "src/resources/trabajadores",
        "imagenes_productos",
        "src/imagenes_productos"
    };

    private static final String[] EXTENSIONES = {
        ".jpg", ".jpeg", ".png", ".webp"
    };

    public TarjetaTrabajador() {
        setOpaque(false);
        setLayout(new BorderLayout(14, 0));
        setBorder(new EmptyBorder(12, 14, 12, 14));
        setPreferredSize(new Dimension(0, 118));

        JPanel avatarPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setClip(clip);

                g2.setPaint(new GradientPaint(0, 0, Tema.CAFE, getWidth(), getHeight(), Tema.NEGRO));
                g2.fill(clip);

                if (fotoActual != null) {
                    int w = getWidth();
                    int h = getHeight();
                    double es = Math.max((double) w / fotoActual.getWidth(null),
                                         (double) h / fotoActual.getHeight(null));
                    int dw = (int) Math.round(fotoActual.getWidth(null) * es);
                    int dh = (int) Math.round(fotoActual.getHeight(null) * es);
                    g2.drawImage(fotoActual, (w - dw) / 2, (h - dh) / 2, dw, dh, this);
                } else {
                    g2.setColor(Tema.AMARILLO);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(inicialesActuales,
                        (getWidth() - fm.stringWidth(inicialesActuales)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                }

                g2.dispose();
            }
        };
        avatarPanel.setOpaque(false);
        avatarPanel.setPreferredSize(new Dimension(92, 92));
        add(avatarPanel, BorderLayout.WEST);

        JPanel datos = new JPanel();
        datos.setOpaque(false);
        datos.setLayout(new BorderLayout(0, 2));

        lblPuesto.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPuesto.setForeground(Tema.CAFE_CLARO);

        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblNombre.setForeground(Tema.CAFE);

        lblContacto.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblContacto.setForeground(new Color(115, 92, 72));

        datos.add(lblPuesto, BorderLayout.NORTH);
        datos.add(lblNombre, BorderLayout.CENTER);
        datos.add(lblContacto, BorderLayout.SOUTH);
        add(datos, BorderLayout.CENTER);

        NumberFormat mxn = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        lblSueldo.setText(mxn.format(0));
        lblSueldo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSueldo.setForeground(Tema.NARANJA);
        lblSueldo.setHorizontalAlignment(SwingConstants.RIGHT);
        add(lblSueldo, BorderLayout.EAST);
    }

    public void actualizarTrabajador(String id, String nombre, String apPat, String apMat,
                                     String edad, String sueldo, String puesto, String telefono) {
        String nombreCompleto = ((nombre != null ? nombre : "") + " "
                + (apPat != null ? apPat : "") + " "
                + (apMat != null ? apMat : "")).trim().replaceAll("\\s+", " ");

        lblNombre.setText(nombreCompleto.isEmpty() ? "Trabajador #" + id : nombreCompleto);
        lblPuesto.setText(((puesto != null && !puesto.isBlank()) ? puesto.toUpperCase() : "COLABORADOR")
                + (id != null && !id.isBlank() ? " · ID #" + id : ""));

        String telTxt = (telefono != null && !telefono.isBlank()) ? telefono : "Sin teléfono";
        String edadTxt = (edad != null && !edad.isBlank()) ? edad + " años" : "—";
        lblContacto.setText("Tel: " + telTxt + "  |  Edad: " + edadTxt);

        NumberFormat mxn = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        try {
            double val = (sueldo != null && !sueldo.isBlank()) ? Double.parseDouble(sueldo.trim()) : 0.0;
            lblSueldo.setText(mxn.format(val));
        } catch (NumberFormatException ex) {
            lblSueldo.setText(sueldo != null ? sueldo : "$0.00");
        }

        inicialesActuales = construirIniciales(nombre, apPat, nombreCompleto);
        fotoActual = buscarFotoTrabajador(id, nombre);
        repaint();
    }

    private String construirIniciales(String nombre, String apPat, String completo) {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) {
            sb.append(Character.toUpperCase(nombre.trim().charAt(0)));
        }
        if (apPat != null && !apPat.isBlank()) {
            sb.append(Character.toUpperCase(apPat.trim().charAt(0)));
        }
        if (sb.length() == 0 && completo != null && !completo.isBlank()) {
            sb.append(Character.toUpperCase(completo.trim().charAt(0)));
        }
        return sb.length() > 0 ? sb.toString() : "MG";
    }
    private Image buscarFotoTrabajador(String id, String nombre) {
        try {
            long n = Long.parseLong(id == null ? "" : id.trim());
            return Fotos.cargar(Fotos.TRABAJADORES, n, null, 300);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Tema.TARJETA_BLANCA);
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 18, 18);

        g2.setColor(Tema.BORDE);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);

        g2.dispose();
        super.paintComponent(g);
    }
}