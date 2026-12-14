package mungar.ui;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JComboBox;
import mungar.db.Sesion;

public record Item(long id, String texto) {
    @Override
    public String toString() { return texto; }

    // llena una lista con una consulta de dos columnas: id, texto
    public static void llenar(JComboBox<Item> combo, String sql) throws SQLException {
        combo.removeAllItems();
        try (Statement st = Sesion.con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) combo.addItem(new Item(rs.getLong(1), rs.getString(2)));
        }
    }
}