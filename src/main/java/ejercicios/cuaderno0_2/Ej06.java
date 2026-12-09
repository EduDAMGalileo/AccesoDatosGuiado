package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej06 {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/cine";
        try (Connection cn = DriverManager.getConnection(url, "app_cine", "admin");
             Statement st = cn.createStatement()) {
            System.out.println("Conexión abierta");
            try (ResultSet rs = st.executeQuery(
                    "SELECT count(*) FROM sesion")) {
                rs.next();
                System.out.println("Sesiones en cartelera: " + rs.getInt(1));
            }
        } catch (SQLException e) {
            System.out.println("[" + e.getSQLState() + "] " + e.getMessage());
        }
    }
}
