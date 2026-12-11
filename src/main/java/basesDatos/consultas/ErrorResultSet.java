package basesDatos.consultas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import basesDatos.conexion.Bd;

public class ErrorResultSet {

    private static final String SQL =
            "SELECT id, nia, nombre, apellidos, fecha_nacimiento, correo FROM alumno WHERE id = ?";

    public static void main(String[] args) {

        // EL ERROR COMÚN: devuelve un ResultSet que ya no existe como tal
        try {
            ResultSet rs = buscarMal(1);

            if (rs.next()) { // <-- AQUÍ EXPLOTA EN EJECUCIÓN
                System.out.println(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            System.err.println("Fallo esperado (MAL): " + e.getMessage());
        }

        //LA FORMA CORRECTA: selee el ResultSet dentro y se devuelve el objeto Alumno
        try {
            Alumno alumno = buscarBien(1);
            System.out.println("Objeto devuelto (BIEN): " + alumno);
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    // MAL: Compila sin problemas, pero al hacer 'return' se cierra el try-with-resources
    // (se cierran ps y cn, y con ellos se cierra automáticamente el ResultSet).
    private static ResultSet buscarMal(int id) throws SQLException {
        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(SQL)) {

            ps.setInt(1, id);
            return ps.executeQuery();
        }
    }

    //BIEN: El ResultSet se consume y se cierra aquí dentro.
    // Fuera de la clase de acceso a datos solo sale el objeto del dominio (Alumno).
    private static Alumno buscarBien(int id) throws SQLException {
        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Alumno(
                            rs.getInt("id"),
                            rs.getString("nia"),
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getObject("fecha_nacimiento", LocalDate.class),
                            rs.getString("correo")
                    );
                }
                return null;
            }
        }
    }
}