package mungar.ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class Fotos {
    public static final String[] PRODUCTOS = {
        "imagenes_productos", "src/imagenes_productos", "resources/productos", "static/img/productos"
    };
    public static final String[] TRABAJADORES = {
        "imagenes_trabajadores", "src/imagenes_trabajadores",
        "imagenes_productos/trabajadores", "src/imagenes_productos/trabajadores"
    };
    private static final String[] LOGO = {
        "imagenes_productos", ".", "src", "imagenes_trabajadores"
    };
    private static final String[] EXT = {
        "jpg", "jpeg", "jpe", "jfif", "png", "gif", "bmp", "webp"
    };
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private Fotos() {
    }

    private static String ext(String nombre) {
        int p = nombre.lastIndexOf('.');
        return p < 0 ? "" : nombre.substring(p + 1).toLowerCase();
    }

    private static String base(String nombre) {
        int p = nombre.lastIndexOf('.');
        return p < 0 ? nombre : nombre.substring(0, p);
    }

    private static boolean esImagen(File f) {
        if (!f.isFile()) return false;
        String e = ext(f.getName());
        for (String x : EXT) {
            if (x.equals(e)) return true;
        }
        return false;
    }

    public static File buscar(String[] carpetas, String nombreBase, String guardado) {
        String b = nombreBase.trim().toLowerCase();
        String g = guardado == null ? "" : guardado.trim().toLowerCase();
        String gb = g.isEmpty() ? "" : base(g);
        File mejor = null;

        for (String c : carpetas) {
            File[] archivos = new File(c).listFiles();
            if (archivos == null) continue;
            for (File f : archivos) {
                if (!esImagen(f)) continue;
                String nombre = f.getName().toLowerCase();
                String nb = base(nombre);
                boolean coincide = nb.equals(b) || nombre.equals(g) || (!gb.isEmpty() && nb.equals(gb));
                if (coincide && (mejor == null || f.lastModified() > mejor.lastModified())) {
                    mejor = f;
                }
            }
            if (mejor != null) return mejor;
        }
        return mejor;
    }

    public static BufferedImage cargar(String[] carpetas, long id, String guardado, int maximo) {
        if (id <= 0 && (guardado == null || guardado.isBlank())) return null;
        return leer(buscar(carpetas, String.valueOf(id), guardado), maximo);
    }

    public static BufferedImage logo() {
        return leer(buscar(LOGO, "logo", null), 600);
    }

    public static BufferedImage leerArchivo(File f) {
        try {
            BufferedImage img = ImageIO.read(f);
            return img == null ? null : reducir(img, 400);
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    private static synchronized BufferedImage leer(File f, int maximo) {
        if (f == null) return null;
        String clave = f.getAbsolutePath() + "|" + f.lastModified() + "|" + maximo;
        if (CACHE.containsKey(clave)) return CACHE.get(clave);

        BufferedImage img = null;
        try {
            img = ImageIO.read(f);
        } catch (IOException | RuntimeException ex) {
            img = null;
        }
        if (img != null) {
            img = reducir(img, maximo);
        }
        CACHE.put(clave, img);
        return img;
    }

    public static synchronized String guardar(String[] carpetas, long id, File origen) throws IOException {
        BufferedImage prueba = ImageIO.read(origen);
        if (prueba == null) {
            throw new IOException("El archivo no es una imagen compatible. Usa JPG, JPEG, PNG, GIF o BMP.");
        }
        File dir = new File(carpetas[0]);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + dir.getPath());
        }
        String e = ext(origen.getName());
        if (e.isEmpty() || "webp".equals(e)) {
            e = "png".equals(e) ? e : "jpg";
        }
        for (String c : carpetas) {
            File[] archivos = new File(c).listFiles();
            if (archivos == null) continue;
            for (File f : archivos) {
                if (esImagen(f) && base(f.getName()).equalsIgnoreCase(String.valueOf(id))) {
                    f.delete();
                }
            }
        }
        File destino = new File(dir, id + "." + e);
        Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        CACHE.clear();
        return destino.getName();
    }

    public static File elegirImagen(Component padre) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecciona una foto");
        fc.setFileFilter(new FileNameExtensionFilter(
            "Imágenes (jpg, jpeg, png, gif, bmp)", "jpg", "jpeg", "jpe", "jfif", "png", "gif", "bmp"
        ));
        return fc.showOpenDialog(padre) == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private static BufferedImage redimensionar(Image src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(src, 0, 0, w, h, null);
        g2.dispose();
        return out;
    }

    private static BufferedImage reducir(BufferedImage src, int max) {
        int w = src.getWidth(), h = src.getHeight();
        double es = Math.min((double) max / w, (double) max / h);
        if (es >= 1) return src;
        int objW = Math.max(1, (int) Math.round(w * es));
        int objH = Math.max(1, (int) Math.round(h * es));
        BufferedImage actual = src;
        int cw = w, ch = h;
        while (cw / 2 >= objW && ch / 2 >= objH) {
            cw /= 2;
            ch /= 2;
            actual = redimensionar(actual, cw, ch);
        }
        return redimensionar(actual, objW, objH);
    }

    public static BufferedImage ajustar(BufferedImage src, int maxW, int maxH) {
        double es = Math.min((double) maxW / src.getWidth(), (double) maxH / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * es));
        int h = Math.max(1, (int) Math.round(src.getHeight() * es));
        return redimensionar(src, w, h);
    }

    public static BufferedImage escalarAlto(BufferedImage src, int alto) {
        int w = Math.max(1, (int) Math.round(src.getWidth() * ((double) alto / src.getHeight())));
        return redimensionar(src, w, alto);
    }

    public static BufferedImage circulo(BufferedImage foto, int tam, String iniciales) {
        BufferedImage out = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setClip(new Ellipse2D.Float(0, 0, tam, tam));

        if (foto != null) {
            double es = Math.max((double) tam / foto.getWidth(), (double) tam / foto.getHeight());
            int w = (int) Math.round(foto.getWidth() * es);
            int h = (int) Math.round(foto.getHeight() * es);
            g2.drawImage(foto, (tam - w) / 2, (tam - h) / 2, w, h, null);
        } else {
            g2.setColor(Tema.AMARILLO);
            g2.fillRect(0, 0, tam, tam);
            g2.setColor(Tema.NEGRO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, tam / 2 - 2));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(iniciales, (tam - fm.stringWidth(iniciales)) / 2,
                (tam + fm.getAscent() - fm.getDescent()) / 2);
        }

        g2.setClip(null);
        g2.setColor(Tema.NARANJA);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(1, 1, tam - 3, tam - 3);
        g2.dispose();
        return out;
    }
}