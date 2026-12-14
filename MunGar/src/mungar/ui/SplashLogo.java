package mungar.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class SplashLogo extends JWindow {

    private int progreso = 0;

    private static final String[] RUTAS_LOGO = {
        "imagenes_productos/logo.png",
        "imagenes_productos/logo.jpg",
        "logo.png",
        "logo.jpg",
        "src/logo.png",
        "src/logo.jpg"
    };

    public SplashLogo(Runnable alTerminar) {
        setSize(520, 340);
        setLocationRelativeTo(null);

        JPanel fondo = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Tema.NEGRO, getWidth(), getHeight(), Tema.CAFE));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.NARANJA);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
                g2.dispose();
            }
        };
        fondo.setBorder(new EmptyBorder(24, 28, 22, 28));

        Image logoImg = buscarLogo();
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);

        if (logoImg != null) {
            JLabel lblLogo = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    double escala = Math.min((double) getWidth() / logoImg.getWidth(null),
                                             (double) getHeight() / logoImg.getHeight(null));
                    int w = Math.max(1, (int) Math.round(logoImg.getWidth(null) * escala));
                    int h = Math.max(1, (int) Math.round(logoImg.getHeight(null) * escala));
                    int x = (getWidth() - w) / 2;
                    int y = (getHeight() - h) / 2;
                    g2.drawImage(logoImg, x, y, w, h, this);
                    g2.dispose();
                }
            };
            lblLogo.setPreferredSize(new Dimension(220, 150));
            centro.add(lblLogo, BorderLayout.CENTER);
        } else {
            JLabel emblema = new JLabel("<html><center><span style='font-size:32px;color:#F7B32B;'>MUEBLES</span><br>"
                    + "<span style='font-size:20px;letter-spacing:6px;color:#E8731A;'>MUN-GAR</span></center></html>",
                    SwingConstants.CENTER);
            centro.add(emblema, BorderLayout.CENTER);
        }

        JLabel subtitulo = new JLabel("Sistema Integral de Ventas, Créditos e Inventario", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(Tema.CREMA);
        centro.add(subtitulo, BorderLayout.SOUTH);

        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue(0);
        barra.setStringPainted(false);
        barra.setPreferredSize(new Dimension(0, 6));
        barra.setForeground(Tema.NARANJA);
        barra.setBackground(new Color(55, 40, 30));
        barra.setBorderPainted(false);

        fondo.add(centro, BorderLayout.CENTER);
        fondo.add(barra, BorderLayout.SOUTH);
        setContentPane(fondo);

        Timer timer = new Timer(22, e -> {
            progreso += 4;
            barra.setValue(Math.min(100, progreso));
            if (progreso >= 100) {
                ((Timer) e.getSource()).stop();
                dispose();
                if (alTerminar != null) {
                    alTerminar.run();
                }
            }
        });
        timer.start();
    }

    private Image buscarLogo() {
        for (String ruta : RUTAS_LOGO) {
            File f = new File(ruta);
            if (f.exists() && f.isFile()) {
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                if (icon.getIconWidth() > 0) {
                    return icon.getImage();
                }
            }
        }
        return null;
    }
}