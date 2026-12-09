package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej12 {
    public static void main(String[] args) throws SQLException {
        String sql = "SELECT nombre, aforo FROM sala ORDER BY aforo DESC";
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                // Por posición (empieza en 1) y por nombre: leen lo mismo
                System.out.printf("%-13s %3d | %-13s %3d%n",
                        rs.getString(1), rs.getInt(2),
                        rs.getString("nombre"), rs.getInt("aforo"));
            }
        }
        // Un nombre que no está en la consulta
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            System.out.println(rs.getString("id"));
        } catch (SQLException e) {
            System.out.println("[" + e.getSQLState() + "] " + e.getMessage());
        }
    }
}
