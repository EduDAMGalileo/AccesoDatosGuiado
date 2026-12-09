package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej08 {
    public static void main(String[] args) throws SQLException {
        String sql =
                "SELECT current_user, current_database(), inet_server_port()";
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            System.out.println("Usuario: " + rs.getString(1));
            System.out.println("Base:    " + rs.getString(2));
            System.out.println("Puerto:  " + rs.getInt(3));
        }
    }
}
