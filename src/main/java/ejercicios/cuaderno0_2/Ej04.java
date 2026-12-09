package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Ej04 {
    static final String URL = "jdbc:postgresql://localhost:5432/cine";

    public static void main(String[] args) throws SQLException {
        // Cerrar a mano
        Connection cn = DriverManager.getConnection(URL, "app_cine", "admin");
        System.out.println("Recién abierta, ¿cerrada? " + cn.isClosed());
        cn.close();
        System.out.println("Tras close(),  ¿cerrada? " + cn.isClosed());
        try {
            cn.createStatement();
        } catch (SQLException e) {
            System.out.println("Usarla después: [" + e.getSQLState() + "] "
                    + e.getMessage());
        }

        //Que la cierre el try-with-resources
        Connection guardada;
        try (Connection c2 = DriverManager.getConnection(URL, "app_cine", "admin")) {
            guardada = c2;
            System.out.println("Dentro del try, ¿cerrada? " + c2.isClosed());
        }
        System.out.println("Fuera del try,  ¿cerrada? " + guardada.isClosed());
    }
}
