package basesDatos.modificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import basesDatos.conexion.Bd;

public class InsertarParametros {

    public static void main(String[] args) {
        String sql = "INSERT INTO alumno (nia, nombre, apellidos, fecha_nacimiento, correo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "X1234567");
            ps.setString(2, "Marta");
            ps.setString(3, "Ibáñez Soler");
            ps.setObject(4, LocalDate.of(2005, 4, 17));
            ps.setString(5, "marta.ibanez@example.org");

            int filas = ps.executeUpdate();
            System.out.println("Alumnos insertados: " + filas);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}