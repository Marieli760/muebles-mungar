package mungar.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import mungar.db.Sesion;

public class MenuPrincipal extends JFrame {

    private record Opcion(String nombre, Supplier<JPanel> fabrica) {
    }

    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final JPanel zonaNav = new JPanel();
    private final Map<String, Supplier<JPanel>> fabricas = new LinkedHashMap<>();
    private final Set<String> creados = new HashSet<>();
    private final Map<BotonNav, List<String>> botonesGrupo = new LinkedHashMap<>();
    private String primero;

    public MenuPrincipal() {
        setTitle("Muebles Mun-Gar · Panel Principal");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1080, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Sesion.cerrar();
                System.exit(0);
            }
        });

        UIManager.put("MenuItem.selectionBackground", Tema.AMARILLO);
        UIManager.put("MenuItem.selectionForeground", Tema.NEGRO);

        setLayout(new BorderLayout());
        contenido.setBackground(Tema.CREMA);
        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);

        boolean admin = Sesion.esAdmin();
        boolean vend = Sesion.esVendedor();
        boolean alm = Sesion.esAlmacenista();
        boolean ventas = admin || vend;

        grupo("Inicio",
            op(true, "Tablero", PanelInicio::new)
        );
        grupo("Ventas",
            op(ventas, "Ventas", PanelVentas::new),
            op(ventas, "Pagos", PanelPagos::new),
            op(ventas, "Estado de cuenta", PanelEstadoCuenta::new),
            op(ventas || alm, "Reportes", PanelReportes::new)
        );
        grupo("Catálogo",
            op(true, "Productos", Paneles::productos),
            op(admin || alm, "Proveedores", Paneles::proveedores)
        );
        grupo("Personas",
            op(ventas, "Clientes", Paneles::clientes),
            op(ventas, "Avales", Paneles::avales),
            op(admin, "Trabajadores", Paneles::trabajadores),
            op(admin || alm, "Administración", PanelAdministracion::new)
        );

        if (primero != null) {
            mostrar(primero);
        }
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(18, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.NEGRO, getWidth(), 0, Tema.CAFE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.NARANJA);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        barra.setOpaque(false);
        barra.setBorder(new EmptyBorder(6, 18, 9, 18));
        barra.setPreferredSize(new Dimension(0, 72));

        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        BufferedImage logo = Fotos.logo();
        if (logo != null) {
            marca.add(new JLabel(new ImageIcon(Fotos.escalarAlto(logo, 46))));
        }
        JLabel texto = new JLabel("<html>MUEBLES<br><span style='color:#E8731A;font-size:10px;'>MUN-GAR</span></html>");
        texto.setFont(new Font("Segoe UI", Font.BOLD, 17));
        texto.setForeground(Tema.AMARILLO);
        marca.add(texto);

        zonaNav.setOpaque(false);
        zonaNav.setLayout(new BoxLayout(zonaNav, BoxLayout.X_AXIS));

        barra.add(centrado(marca, GridBagConstraints.WEST, 0), BorderLayout.WEST);
        barra.add(centrado(zonaNav, GridBagConstraints.WEST, 1), BorderLayout.CENTER);
        barra.add(centrado(crearBadgeUsuario(), GridBagConstraints.EAST, 0), BorderLayout.EAST);
        return barra;
    }

    private JPanel centrado(JPanel interior, int ancla, double pesoX) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = ancla;
        gc.weightx = pesoX;
        p.add(interior, gc);
        return p;
    }

    private JPanel crearBadgeUsuario() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        p.setOpaque(false);

        BufferedImage foto = Sesion.esIndividual()
            ? Fotos.cargar(Fotos.TRABAJADORES, Sesion.idTrabajador, Sesion.imagenTrabajador, 200)
            : null;
        JLabel avatar = new JLabel(new ImageIcon(Fotos.circulo(foto, 42, iniciales())));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel nombre = new JLabel(Sesion.nombreMostrar());
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nombre.setForeground(Color.WHITE);

        JLabel rol = new JLabel(Sesion.nombreRol() + (Sesion.esIndividual() ? "" : " · cuenta compartida"));
        rol.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rol.setForeground(Tema.AMARILLO);

        textos.add(nombre);
        textos.add(rol);

        JButton salir = Tema.boton("Salir", Tema.NARANJA, Color.WHITE);
        salir.setPreferredSize(new Dimension(80, 36));
        salir.addActionListener(e -> {
            Sesion.cerrar();
            new Login().setVisible(true);
            dispose();
        });

        p.add(avatar);
        p.add(textos);
        p.add(salir);
        return p;
    }

    private String iniciales() {
        String[] partes = Sesion.nombreMostrar()
            .replaceFirst("(?i)^usr_", "")
            .replace("_", " ")
            .trim()
            .split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < partes.length && sb.length() < 2; i++) {
            if (!partes[i].isEmpty()) {
                sb.append(Character.toUpperCase(partes[i].charAt(0)));
            }
        }
        return sb.length() == 0 ? "MG" : sb.toString();
    }

    private static Opcion op(boolean visible, String nombre, Supplier<JPanel> fabrica) {
        return visible ? new Opcion(nombre, fabrica) : null;
    }

    private void grupo(String titulo, Opcion... opciones) {
        List<Opcion> lista = new ArrayList<>();
        for (Opcion o : opciones) {
            if (o != null) {
                lista.add(o);
            }
        }
        if (lista.isEmpty()) {
            return;
        }

        List<String> nombres = new ArrayList<>();
        for (Opcion o : lista) {
            fabricas.put(o.nombre(), o.fabrica());
            nombres.add(o.nombre());
            if (primero == null) {
                primero = o.nombre();
            }
        }

        BotonNav boton;
        if (lista.size() == 1) {
            String unico = lista.get(0).nombre();
            boton = new BotonNav(unico, false);
            boton.addActionListener(e -> mostrar(unico));
        } else {
            boton = new BotonNav(titulo, true);
            JPopupMenu menu = new JPopupMenu();
            menu.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
            for (Opcion o : lista) {
                JMenuItem mi = new JMenuItem(o.nombre());
                mi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                mi.setBorder(new EmptyBorder(8, 18, 8, 30));
                mi.addActionListener(e -> mostrar(o.nombre()));
                menu.add(mi);
            }
            boton.addActionListener(e -> menu.show(boton, 0, boton.getHeight()));
        }

        botonesGrupo.put(boton, nombres);
        zonaNav.add(boton);
        zonaNav.add(Box.createHorizontalStrut(4));
    }

    private void mostrar(String nombre) {
        if (!creados.contains(nombre)) {
            try {
                contenido.add(fabricas.get(nombre).get(), nombre);
                creados.add(nombre);
            } catch (RuntimeException ex) {
                Tema.aviso(this, "No se pudo abrir la pantalla: " + ex.getMessage());
                return;
            }
        }
        cartas.show(contenido, nombre);
        for (Map.Entry<BotonNav, List<String>> e : botonesGrupo.entrySet()) {
            e.getKey().setActivo(e.getValue().contains(nombre));
        }
    }

    private static class BotonNav extends JButton {
        private boolean activo = false;
        private boolean hover = false;

        BotonNav(String texto, boolean desplegable) {
            super(desplegable ? texto + "" : texto);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Tema.CREMA);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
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
            });
        }

        void setActivo(boolean a) {
            activo = a;
            setForeground(a ? Tema.AMARILLO : Tema.CREMA);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (hover && !activo) {
                g2.setColor(new Color(255, 255, 255, 26));
                g2.fillRoundRect(0, 4, getWidth(), getHeight() - 8, 12, 12);
            }
            if (activo) {
                g2.setColor(Tema.NARANJA);
                g2.fillRoundRect(12, getHeight() - 6, getWidth() - 24, 4, 4, 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}