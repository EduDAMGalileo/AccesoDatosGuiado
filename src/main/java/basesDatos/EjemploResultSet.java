package basesDatos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import basesDatos.conexion.Bd;

public class EjemploResultSet {

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {

            // 1) Varias filas -> while (rs.next())
            String sql = "SELECT id, nia, nombre, apellidos, fecha_nacimiento FROM alumno LIMIT 5";

            try (ResultSet rs = st.executeQuery(sql)) {
                System.out.println("=== Primeros alumnos ===");

                while (rs.next()) {
                    // Lectura por nombre de columna (más legible y seguro)
                    int id = rs.getInt("id");
                    String nia = rs.getString("nia");
                    String nombre = rs.getString("nombre");
                    String apellidos = rs.getString("apellidos");
                    //Con LocalDate.class esta columna y devuélvemela ya convertida a LocalDate
                    //Evitamos el casting
                    LocalDate fecha = rs.getObject("fecha_nacimiento", LocalDate.class);

                    System.out.println(id + " | " + nia + " | " + nombre + " " + apellidos + " | " + fecha);
                }
            }

            // 2) Una sola fila -> if (rs.next())
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM alumno")) {
                if (rs.next()) {
                    // Lectura por posición de columna (la 1ª columna)
                    int total = rs.getInt(1); // Equivalente a rs.getInt("total")
                    System.out.println("\nTotal de alumnos: " + total);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}