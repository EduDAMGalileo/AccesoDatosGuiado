package basesDatos.modificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import basesDatos.conexion.Bd;

public class ClaveGenerada {

    public static void main(String[] args) {
        String sql = "INSERT INTO alumno (nia, nombre, apellidos, fecha_nacimiento, correo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "Y9876543");
            ps.setString(2, "Carlos");
            ps.setString(3, "Pérez Gómez");
            ps.setObject(4, LocalDate.of(2004, 11, 22));
            ps.setString(5, "carlos.perez@example.org");

            int filas = ps.executeUpdate();
            System.out.println("Alumnos insertados: " + filas);

            // Pedimos la clave primaria que acaba de generar el gestor
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    // Si tuvieras un objeto Alumno: alumno.setId(id);
                    System.out.println("ID generado automáticamente: " + id);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}