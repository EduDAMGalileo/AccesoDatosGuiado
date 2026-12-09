package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej11 {
    public static void main(String[] args) throws SQLException {
        String sql = "SELECT titulo FROM pelicula ORDER BY titulo";
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int n = 0;
            while (rs.next()) {               // false cuando no quedan filas
                n++;
                System.out.println(n + ". " + rs.getString(1));
            }
            System.out.println("(" + n + " filas)");
        }
    }
}
