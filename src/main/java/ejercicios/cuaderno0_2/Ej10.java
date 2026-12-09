package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej10 {
    public static void main(String[] args) throws SQLException {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT count(*) FROM pelicula")) {
            try {
                System.out.println("Sin next(): " + rs.getInt(1));
            } catch (SQLException e) {
                System.out.println("Sin next(): [" + e.getSQLState() + "] " + e.getMessage());
            }
            System.out.println("Primer next():  " + rs.next());
            System.out.println("Leo:            " + rs.getInt(1));
            System.out.println("Segundo next(): " + rs.next());
            try {
                System.out.println("Leo otra vez: " + rs.getInt(1));
            } catch (SQLException e) {
                System.out.println("Leo otra vez: [" + e.getSQLState() + "] " + e.getMessage());
            }
        }
    }
}
