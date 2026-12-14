package mungar.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class TarjetaProducto extends JPanel {

    private boolean hover = false;
    private final int idProducto;
    private final Image foto;
    private final JButton btnAccion = new JButton("Ver / Editar");

    private static final String[] CARPETAS_FOTOS = {
        "imagenes_productos",
        "src/imagenes_productos",
        "resources/productos",
        "src/resources/productos",
        "static/img/productos"
    };

    private static final String[] EXTENSIONES = {
        ".jpg", ".jpeg", ".png", ".webp"
    };

    public TarjetaProducto(
            int idProducto,
            String nombre,
            String categoria,
            String marca,
            String color,
            double precio,
            int stock,
            String imagenGuardada,
            Runnable alSeleccionar
    ) {
        this.idProducto = idProducto;
                this.foto = Fotos.cargar(Fotos.PRODUCTOS, idProducto, imagenGuardada, 700);

        setOpaque(false);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(12, 12, 14, 12));
        setPreferredSize(new Dimension(255, 345));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel panelFoto = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setClip(clip);

                g2.setPaint(new GradientPaint(0, 0, new Color(246, 235, 214), getWidth(), getHeight(), new Color(235, 218, 190)));
                g2.fill(clip);

               Image img = foto;
                if (img != null) {
                    int w = getWidth();
                    int h = getHeight();
                    double escala = Math.max((double) w / img.getWidth(null), (double) h / img.getHeight(null));
                    int dw = (int) Math.round(img.getWidth(null) * escala);
                    int dh = (int) Math.round(img.getHeight(null) * escala);
                    int dx = (w - dw) / 2;
                    int dy = (h - dh) / 2;
                    g2.drawImage(img, dx, dy, dw, dh, this);
                } else {
                    g2.setColor(Tema.CAFE_CLARO);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                    String texto = "SIN FOTO (#" + idProducto + ")";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, getHeight() / 2);
                }

                g2.dispose();
                super.paintChildren(g);
            }
        };
        panelFoto.setOpaque(false);
        panelFoto.setPreferredSize(new Dimension(230, 165));

        JLabel badge = crearBadgeStock(stock);
        badge.setBounds(10, 10, badge.getPreferredSize().width + 14, 24);
        panelFoto.add(badge);

        add(panelFoto, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BorderLayout(0, 4));

        String meta = ((categoria != null && !categoria.isBlank()) ? categoria.toUpperCase() : "MUEBLE")
                + ((marca != null && !marca.isBlank()) ? " · " + marca : "");
        JLabel lblMeta = new JLabel(meta);
        lblMeta.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMeta.setForeground(Tema.CAFE_CLARO);

        JLabel lblNombre = new JLabel("<html><body style='width:195px'>" + escaparHtml(nombre) + "</body></html>");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblNombre.setForeground(Tema.CAFE);

        String detalleTxt = ((color != null && !color.isBlank()) ? "Color: " + color + "  |  " : "") + "Stock: " + stock + " pzas";
        JLabel lblDetalle = new JLabel(detalleTxt);
        lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetalle.setForeground(new Color(115, 92, 72));

        centro.add(lblMeta, BorderLayout.NORTH);
        centro.add(lblNombre, BorderLayout.CENTER);
        centro.add(lblDetalle, BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE));

        NumberFormat mxn = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        JLabel lblPrecio = new JLabel(mxn.format(precio));
        lblPrecio.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPrecio.setForeground(Tema.NARANJA);
        lblPrecio.setBorder(new EmptyBorder(8, 0, 0, 0));

        Tema.estilizarBotonPrimario(btnAccion);
        btnAccion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAccion.setBorder(new EmptyBorder(6, 12, 6, 12));

        JPanel envoltorioBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        envoltorioBtn.setOpaque(false);
        envoltorioBtn.add(btnAccion);

        pie.add(lblPrecio, BorderLayout.WEST);
        pie.add(envoltorioBtn, BorderLayout.EAST);

        add(pie, BorderLayout.SOUTH);

        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (alSeleccionar != null) {
                    alSeleccionar.run();
                }
            }
        };

        addMouseListener(listener);
        panelFoto.addMouseListener(listener);
        btnAccion.addActionListener(e -> {
            if (alSeleccionar != null) {
                alSeleccionar.run();
            }
        });
    }

    public JButton getBotonAccion() {
        return btnAccion;
    }

    public int getIdProducto() {
        return idProducto;
    }

    private JLabel crearBadgeStock(int stock) {
        String texto;
        Color fondo;
        Color colorTexto;

        if (stock <= 0) {
            texto = "AGOTADO";
            fondo = new Color(250, 219, 216);
            colorTexto = new Color(146, 43, 33);
        } else if (stock < 5) {
            texto = "POCAS PIEZAS";
            fondo = new Color(255, 240, 199);
            colorTexto = new Color(154, 103, 0);
        } else {
            texto = "DISPONIBLE";
            fondo = new Color(221, 243, 225);
            colorTexto = new Color(30, 123, 52);
        }

        JLabel badge = new JLabel(texto, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(colorTexto);
        return badge;
    }

 private Image cargarImagenProducto(int id, String imagenGuardada) {
        java.util.Set<String> basesNombres = new java.util.LinkedHashSet<>();
        if (imagenGuardada != null && !imagenGuardada.isBlank()) {
            String limpio = imagenGuardada.trim();
            basesNombres.add(limpio);
            int punto = limpio.lastIndexOf('.');
            if (punto > 0) {
                basesNombres.add(limpio.substring(0, punto));
            }
        }
        basesNombres.add(String.valueOf(id));

        for (String baseCarpeta : CARPETAS_FOTOS) {
            for (String candidato : basesNombres) {
                File directo = new File(baseCarpeta, candidato);
                if (directo.exists() && directo.isFile()) {
                    ImageIcon icon = new ImageIcon(directo.getAbsolutePath());
                    if (icon.getIconWidth() > 0) {
                        return icon.getImage();
                    }
                }
                for (String ext : EXTENSIONES) {
                    File f = new File(baseCarpeta, candidato + ext);
                    if (f.exists() && f.isFile()) {
                        ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                        if (icon.getIconWidth() > 0) {
                            return icon.getImage();
                        }
                    }
                }
            }
        }
        return null;
    }

    private String escaparHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int elevacion = hover ? 2 : 4;
        g2.setColor(new Color(60, 35, 15, hover ? 38 : 22));
        g2.fillRoundRect(4, elevacion + 2, getWidth() - 6, getHeight() - 6, 20, 20);

        g2.setColor(Tema.TARJETA_BLANCA);
        g2.fillRoundRect(2, elevacion, getWidth() - 6, getHeight() - 6, 20, 20);

        g2.setColor(hover ? Tema.NARANJA : Tema.BORDE);
        g2.setStroke(new BasicStroke(hover ? 2f : 1.2f));
        g2.drawRoundRect(2, elevacion, getWidth() - 7, getHeight() - 7, 20, 20);

        g2.dispose();
        super.paintComponent(g);
    }
}