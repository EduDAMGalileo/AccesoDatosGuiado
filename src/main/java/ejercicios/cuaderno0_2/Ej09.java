package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej09 {
    public static void main(String[] args) throws SQLException {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT count(*) FROM pelicula")) {
            rs.next();                        // ir a la única fila
            int total = rs.getInt(1);         // primera (y única) columna
            System.out.println("Películas en cartelera: " + total);
        }
    }
}
