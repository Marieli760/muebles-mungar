package mungar.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import mungar.db.Conexion;
import mungar.db.Sesion;

public class Login extends JFrame {
    private final JTextField txtUsuario = Tema.campo();
    private final JPasswordField txtClave = new JPasswordField();

    public Login() {
        setTitle("Muebles Mun-Gar · Acceso al Sistema");
        setSize(880, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        // ---- Panel izquierdo con degradado y logo ----
        JPanel izq = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Tema.CAFE, 0, getHeight(), Tema.NEGRO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.insets = new Insets(0, 20, 12, 20);

        Image logo = cargarLogoOpcional();
        if (logo != null) {
            JLabel imgLbl = new JLabel() {
                @Override
                protected void paintComponent(Graphics gr) {
                    Graphics2D g2 = (Graphics2D) gr.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    double es = Math.min((double) getWidth() / logo.getWidth(null),
                                         (double) getHeight() / logo.getHeight(null));
                    int w = Math.max(1, (int) Math.round(logo.getWidth(null) * es));
                    int h = Math.max(1, (int) Math.round(logo.getHeight(null) * es));
                    g2.drawImage(logo, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
                    g2.dispose();
                }
            };
            imgLbl.setPreferredSize(new Dimension(160, 110));
            izq.add(imgLbl, g);
            g.gridy++;
        }

        JLabel marca = new JLabel("<html><center>MUEBLES<br><span style='color:#E8731A;font-size:24px;letter-spacing:6px;'>MUN-GAR</span></center></html>");
        marca.setFont(new Font("Segoe UI", Font.BOLD, 34));
        marca.setForeground(Tema.AMARILLO);
        izq.add(marca, g);

        g.gridy++;
        g.insets = new Insets(8, 28, 0, 28);
        JLabel lema = new JLabel("<html><center>Gestión de ventas, créditos, pagos e inventario</center></html>");
        lema.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lema.setForeground(Tema.CREMA);
        izq.add(lema, g);

        // ---- Panel derecho con tarjeta de acceso ----
        JPanel der = new JPanel(new GridBagLayout());
        der.setBackground(Tema.CREMA);

        JPanel caja = new JPanel(new GridBagLayout());
        caja.setBackground(Color.WHITE);
        caja.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDE, 1),
            new EmptyBorder(28, 30, 28, 30)
        ));

        JLabel titulo = new JLabel("Iniciar sesión");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(Tema.CAFE);
        GridBagConstraints t = new GridBagConstraints();
        t.gridx = 0; t.gridy = 0; t.gridwidth = 2;
        t.insets = new Insets(0, 0, 4, 0);
        t.anchor = GridBagConstraints.WEST;
        caja.add(titulo, t);

        JLabel sub = new JLabel("Ingresa tus credenciales de base de datos");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(Tema.CAFE_CLARO);
        t.gridy = 1;
        t.insets = new Insets(0, 0, 18, 0);
        caja.add(sub, t);

        txtClave.setFont(Tema.TEXTO_FUENTE);
        txtClave.setPreferredSize(new Dimension(220, 34));
        txtClave.setBorder(txtUsuario.getBorder());

        Tema.fila(caja, 2, "Usuario", txtUsuario);
        Tema.fila(caja, 3, "Contraseña", txtClave);

        JButton btnEntrar = Tema.boton("Entrar al sistema", Tema.NARANJA, Color.WHITE);
        btnEntrar.setPreferredSize(new Dimension(220, 40));
        btnEntrar.addActionListener(e -> entrar());

        GridBagConstraints b = new GridBagConstraints();
        b.gridx = 0; b.gridy = 4; b.gridwidth = 2;
        b.insets = new Insets(20, 4, 0, 4);
        b.fill = GridBagConstraints.HORIZONTAL;
        caja.add(btnEntrar, b);

        der.add(caja);
        add(izq);
        add(der);
        getRootPane().setDefaultButton(btnEntrar);
    }

    private Image cargarLogoOpcional() {
        String[] rutas = {"imagenes_productos/logo.png", "imagenes_productos/logo.jpg", "logo.png", "logo.jpg"};
        for (String r : rutas) {
            File f = new File(r);
            if (f.exists() && f.isFile()) {
                ImageIcon ic = new ImageIcon(f.getAbsolutePath());
                if (ic.getIconWidth() > 0) return ic.getImage();
            }
        }
        return null;
    }

   
private void entrar() {
    String usuario = txtUsuario.getText().trim();
    String clave = new String(txtClave.getPassword());

    if (usuario.isEmpty() || clave.isEmpty()) {
        Tema.aviso(this, "Escribe tu usuario y contraseña.");
        return;
    }

    try {
        Connection con = Conexion.conectar(usuario, clave);
        Sesion.iniciar(con, usuario);

        System.out.println("========== DATOS DE SESION ==========");
        System.out.println("Usuario: " + Sesion.usuario);
        System.out.println("Rol detectado: " + Sesion.rol);
        System.out.println("¿Es administrador?: " + Sesion.esAdmin());
        System.out.println("=====================================");

        new MenuPrincipal().setVisible(true);
        dispose();

    } catch (SQLException ex) {
        Tema.error(this, ex);
    }
}

}