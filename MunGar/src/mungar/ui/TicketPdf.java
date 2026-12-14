package mungar.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import mungar.db.Sesion;

public final class TicketPdf {

    private record LineaDetalle(String producto, int cantidad, BigDecimal precio, BigDecimal subtotal) {}

    private TicketPdf() {
    }

    public static void generarYMostrar(Component padre, long idVenta) {
        String sqlCabecera =
            "SELECT v.id_venta, TO_CHAR(v.fecha_venta, 'DD/MM/YYYY HH24:MI'), v.metodo_pago, v.estado_venta, "
          + "v.total_venta, v.enganche, v.saldo_restante, "
          + "c.nombre || ' ' || c.apellido_pacli || ' ' || NVL(c.apellido_macli, ''), c.telefono, "
          + "NVL(t.nombre || ' ' || t.apellido_patra, 'No asignado') "
          + "FROM venta v "
          + "JOIN cliente c ON c.id_cliente = v.id_cliente "
          + "LEFT JOIN trabajador t ON t.id_trabajador = v.id_trabajador "
          + "WHERE v.id_venta = ?";

        String sqlDetalle =
    "SELECT p.nombre, d.cantidad, d.precio_unitario, (d.cantidad * d.precio_unitario) AS subtotal "
  + "FROM detalle_venta d "
  + "JOIN producto p ON p.id_producto = d.id_producto "
  + "WHERE d.id_venta = ? "
  + "ORDER BY d.id_producto";

        try {
            long folio;
            String fecha;
            String metodo;
            String estado;
            BigDecimal total;
            BigDecimal enganche;
            BigDecimal saldo;
            String cliente;
            String telefono;
            String trabajador;

            try (PreparedStatement ps = Sesion.con.prepareStatement(sqlCabecera)) {
                ps.setLong(1, idVenta);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        Tema.aviso(padre, "No se encontró la venta #" + idVenta + ".");
                        return;
                    }
                    folio = rs.getLong(1);
                    fecha = rs.getString(2);
                    metodo = rs.getString(3);
                    estado = rs.getString(4);
                    total = rs.getBigDecimal(5);
                    enganche = rs.getBigDecimal(6);
                    saldo = rs.getBigDecimal(7);
                    cliente = rs.getString(8);
                    telefono = rs.getString(9);
                    trabajador = rs.getString(10);
                }
            }

            List<LineaDetalle> detalles = new ArrayList<>();
            try (PreparedStatement ps = Sesion.con.prepareStatement(sqlDetalle)) {
                ps.setLong(1, idVenta);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        detalles.add(new LineaDetalle(
                            rs.getString(1),
                            rs.getInt(2),
                            rs.getBigDecimal(3),
                            rs.getBigDecimal(4)
                        ));
                    }
                }
            }

            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Guardar ticket de venta en PDF");
            fc.setSelectedFile(new File("ticket_venta_" + folio + ".pdf"));
            fc.setFileFilter(new FileNameExtensionFilter("Archivo PDF (*.pdf)", "pdf"));
            if (fc.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File destino = fc.getSelectedFile();
            if (!destino.getName().toLowerCase().endsWith(".pdf")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
            }

            escribirPdfConOpenPdf(destino, folio, fecha, metodo, estado, cliente, telefono,
                trabajador, detalles, total, enganche, saldo);

            Tema.info(padre, "Ticket PDF guardado en:\n" + destino.getAbsolutePath());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(destino);
            }
        } catch (ClassNotFoundException ex) {
            Tema.aviso(padre,
                "Falta el archivo .jar de OpenPDF en MunGar/lib/.\n"
              + "Descarga openpdf (ej. openpdf-1.3.30.jar) y colócalo en MunGar/lib/ para generar el PDF.");
        } catch (SQLException | IOException | ReflectiveOperationException ex) {
            Tema.error(padre, ex);
        }
    }

    private static void escribirPdfConOpenPdf(
            File destino,
            long folio,
            String fecha,
            String metodo,
            String estado,
            String cliente,
            String telefono,
            String trabajador,
            List<LineaDetalle> detalles,
            BigDecimal total,
            BigDecimal enganche,
            BigDecimal saldo
    ) throws ReflectiveOperationException, IOException {
        Class<?> docClass = Class.forName("com.lowagie.text.Document");
        Class<?> writerClass = Class.forName("com.lowagie.text.pdf.PdfWriter");
        Class<?> paragraphClass = Class.forName("com.lowagie.text.Paragraph");
        Class<?> fontFactoryClass = Class.forName("com.lowagie.text.FontFactory");
        Class<?> fontClass = Class.forName("com.lowagie.text.Font");
        Class<?> pdfPTableClass = Class.forName("com.lowagie.text.pdf.PdfPTable");
        Class<?> pdfPCellClass = Class.forName("com.lowagie.text.pdf.PdfPCell");
        Class<?> phraseClass = Class.forName("com.lowagie.text.Phrase");

        Object doc = docClass.getConstructor().newInstance();
        Method getInstance = writerClass.getMethod("getInstance", docClass, java.io.OutputStream.class);
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            getInstance.invoke(null, doc, fos);
            docClass.getMethod("open").invoke(doc);

            Method getFont = fontFactoryClass.getMethod("getFont", String.class, float.class, int.class, Color.class);
            Object fTitulo = getFont.invoke(null, "Helvetica", 18f, 1, Tema.CAFE);
            Object fSub = getFont.invoke(null, "Helvetica", 10f, 0, Color.DARK_GRAY);
            Object fCab = getFont.invoke(null, "Helvetica", 10f, 1, Color.WHITE);
            Object fNorm = getFont.invoke(null, "Helvetica", 10f, 0, Color.BLACK);
            Object fTotal = getFont.invoke(null, "Helvetica", 11f, 1, Tema.CAFE);

            Constructor<?> pCtor = paragraphClass.getConstructor(String.class, fontClass);
            Constructor<?> phCtor = phraseClass.getConstructor(String.class, fontClass);
            Constructor<?> cellCtor = pdfPCellClass.getConstructor(phraseClass);

            Method add = docClass.getMethod("add", Class.forName("com.lowagie.text.Element"));
            add.invoke(doc, pCtor.newInstance("MUEBLES MUN-GAR", fTitulo));
            add.invoke(doc, pCtor.newInstance("Comprobante de Venta · Folio #" + folio, fSub));
            add.invoke(doc, pCtor.newInstance("Fecha: " + fecha + "   |   Método: " + metodo + "   |   Estado: " + estado, fNorm));
            add.invoke(doc, pCtor.newInstance("Cliente: " + cliente + "   |   Tel: " + (telefono != null ? telefono : "—"), fNorm));
            add.invoke(doc, pCtor.newInstance("Atendió: " + trabajador + "\n ", fNorm));

            Object tabla = pdfPTableClass.getConstructor(int.class).newInstance(4);
            pdfPTableClass.getMethod("setWidthPercentage", float.class).invoke(tabla, 100f);
            Method addCell = pdfPTableClass.getMethod("addCell", pdfPCellClass);
            Method setBg = pdfPCellClass.getMethod("setBackgroundColor", Color.class);
            Method setPad = pdfPCellClass.getMethod("setPadding", float.class);

            String[] enc = {"Producto", "Cantidad", "Precio Unit.", "Subtotal"};
            for (String h : enc) {
                Object celda = cellCtor.newInstance(phCtor.newInstance(h, fCab));
                setBg.invoke(celda, Tema.CAFE);
                setPad.invoke(celda, 6f);
                addCell.invoke(tabla, celda);
            }

            for (LineaDetalle d : detalles) {
                Object c1 = cellCtor.newInstance(phCtor.newInstance(d.producto(), fNorm));
                Object c2 = cellCtor.newInstance(phCtor.newInstance(String.valueOf(d.cantidad()), fNorm));
                Object c3 = cellCtor.newInstance(phCtor.newInstance(String.format("$%.2f", d.precio()), fNorm));
                Object c4 = cellCtor.newInstance(phCtor.newInstance(String.format("$%.2f", d.subtotal()), fNorm));
                setPad.invoke(c1, 5f); setPad.invoke(c2, 5f); setPad.invoke(c3, 5f); setPad.invoke(c4, 5f);
                addCell.invoke(tabla, c1);
                addCell.invoke(tabla, c2);
                addCell.invoke(tabla, c3);
                addCell.invoke(tabla, c4);
            }
            add.invoke(doc, tabla);

            add.invoke(doc, pCtor.newInstance("\nTotal de la venta: " + String.format("$%.2f", total), fTotal));
            add.invoke(doc, pCtor.newInstance("Enganche: " + String.format("$%.2f", enganche), fNorm));
            add.invoke(doc, pCtor.newInstance("Saldo restante: " + String.format("$%.2f", saldo), fTotal));

            docClass.getMethod("close").invoke(doc);
        }
    }
}