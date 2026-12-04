package basesDatos.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EstadoConexion {

    public static void main(String[] args) {
        Configuracion cfg = new Configuracion();

        String url = cfg.obligatorio("bd.url");
        String usuario = cfg.obligatorio("bd.usuario");
        String clave = cfg.obligatorio("bd.clave");
        int timeout = cfg.entero("consulta.timeout", 10);


        try (Connection cn = DriverManager.getConnection(url, usuario, clave)) {

            // 12.1. Confirmación automática (por defecto es true)
            System.out.println("AutoCommit: " + cn.getAutoCommit());

            // 12.2. Solo lectura (se configura antes de usar la conexión)
            cn.setReadOnly(true);
            System.out.println("Solo lectura: " + cn.isReadOnly());

            // 12.3. Tiempo de espera máximo de la consulta (en segundos)
            try (Statement st = cn.createStatement()) {
                st.setQueryTimeout(timeout);

                // Consulta inofensiva
                try (ResultSet rs = st.executeQuery("SELECT 1")) {
                    if (rs.next()) {
                        System.out.println("Consulta OK: " + rs.getInt(1));
                    }
                }
                // 2) Consulta lenta (15s): fallará al superar el timeout (10s)
                // (En MySQL/MariaDB es SLEEP(15); en PostgreSQL usa pg_sleep(15))
                System.out.println("Ejecutando consulta lenta (límite " + timeout + "s)...");
                try (ResultSet rs = st.executeQuery("SELECT pg_sleep(15)")) {
                    System.out.println("La consulta lenta terminó antes del timeout.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}