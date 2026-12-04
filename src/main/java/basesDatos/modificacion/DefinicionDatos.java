package basesDatos.modificacion;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

import basesDatos.conexion.Bd;

public class DefinicionDatos {

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {

            // Sentencia DDL con el método general execute(...)
        	// Si quitamos TEMPORARY falla, app_centros no puede crear tablas
            boolean devuelveFilas = st.execute("""
                    CREATE TEMPORARY TABLE IF NOT EXISTS auditoria (
                        id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        momento   TIMESTAMP NOT NULL DEFAULT now(),
                        operacion VARCHAR(20) NOT NULL
                    )""");

            System.out.println("¿Devolvió ResultSet el CREATE TABLE?: " + devuelveFilas); // false

            // Insertamos un par de registros (id y momento los pone PostgreSQL solos)
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO auditoria (operacion) VALUES (?)")) {
                ps.setString(1, "ARRANQUE");
                ps.executeUpdate();

                ps.setString(1, "CONSULTA");
                ps.executeUpdate();
            }

            // Leemos la tabla para comprobar la identidad generada y el DEFAULT now()
            try (ResultSet rs = st.executeQuery("SELECT id, momento, operacion FROM auditoria")) {
                System.out.println("\n=== Registros de auditoría ===");
                while (rs.next()) {
                    int id = rs.getInt("id");
                    //Para evitar el cast, usa genéricos
                    LocalDateTime momento = rs.getObject("momento", LocalDateTime.class);
                    String operacion = rs.getString("operacion");
                    System.out.println(id + " | " + momento + " | " + operacion);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
        }
    }
}