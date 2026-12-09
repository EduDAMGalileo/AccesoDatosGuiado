package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej13 {

    static void busca(Statement st, String dni) throws SQLException {
        String sql = "SELECT nombre, apellidos FROM cliente "
                   + "WHERE dni = '" + dni + "'";
        try (ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                System.out.println(dni + " -> " + rs.getString("nombre")  + " " + rs.getString("apellidos"));
            } else {
                System.out.println(dni + " -> no hay ningún cliente con ese DNI");
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {
            busca(st, "33333333P");
            busca(st, "99999999R");
        }
    }
}
