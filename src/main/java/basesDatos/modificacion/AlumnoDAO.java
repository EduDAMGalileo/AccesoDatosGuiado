package basesDatos.modificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import basesDatos.conexion.Bd;


public class AlumnoDAO {

    private static final String INSERTAR = """
            INSERT INTO alumno (nia, nombre, apellidos, fecha_nacimiento, correo)
            VALUES (?, ?, ?, ?, ?)""";

    public Alumno crear(Alumno a) {
        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(INSERTAR,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.getNia());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getApellidos());
            ps.setObject(4, a.getFechaNacimiento());
            ps.setObject(5, a.getCorreo());

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                a.setId(claves.getInt(1));
            }
            return a;

        } catch (SQLException e) {
            throw traducir(e, a);
        }
    }
    
    private RuntimeException traducir(SQLException e, Alumno a) {
        if ("23505".equals(e.getSQLState())) {
            return new IllegalArgumentException("Ya existe un alumno con NIA " + a.getNia(), e);
        }
        if ("23502".equals(e.getSQLState())) {
            return new IllegalArgumentException("Falta un campo obligatorio en " + a.getNia(), e);
        }
        return new RuntimeException("Error en BD al guardar el alumno " + a.getNia(), e);
    }
}
