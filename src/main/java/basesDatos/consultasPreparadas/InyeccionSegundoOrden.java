package basesDatos.consultasPreparadas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;

import basesDatos.conexion.Bd;

public class InyeccionSegundoOrden {

    public static void main(String[] args) {
        try {
            mostrarConteos("0. Estado inicial");

            // PASO 1 ("Ayer"): Alguien se da de alta poniendo SQL dentro de su nombre.
            // Como el alta usa PreparedStatement, el texto entra y se guarda tal cual en la tabla.
            String nombreTrampa = "Pepe'; DELETE FROM alumno; --";
            insertarAlumnoSeguro("HACK9999", nombreTrampa, "Segundo Orden", LocalDate.of(2005, 1, 1));
            System.out.println("\n[Paso 1] Guardado en BD el alumno con nombre: " + nombreTrampa);
            mostrarConteos("1. Tras guardar el dato");

            // PASO 2 ("Hoy"): Otro programa distinto lee ese nombre desde nuestra propia BD.
            // Como "ya estaba en la base de datos, es de fiar", lo concatena en un Statement.
            String nombreLeidoDeBd = leerNombrePorNia("HACK9999");
            System.out.println("\n[Paso 2] Proceso confiado lee de la BD: [" + nombreLeidoDeBd + "]");

            actualizarCorreoConfiandoEnBd(nombreLeidoDeBd, "revisado@centrofp.es");

            // RESULTADO: Borra todos los alumnos y, por cascada, matrículas y calificaciones
            System.out.println("\n[Paso 3] ¡Bomba detonada!");
            mostrarConteos("2. Estado FINAL");

            System.out.println("\n--> Ahora ejecuta RestaurarBd para recuperar los 120 alumnos y sus notas.");

        } catch (SQLException e) {
            System.err.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
        }
    }

    // Paso 1: usa PreparedStatement (seguro para insertar cualquier texto)
    private static void insertarAlumnoSeguro(String nia, String nombre, String apellidos, LocalDate nacimiento)
            throws SQLException {
        String sql = "INSERT INTO alumno (nia, nombre, apellidos, fecha_nacimiento, correo) VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nia);
            ps.setString(2, nombre);
            ps.setString(3, apellidos);
            ps.setObject(4, nacimiento);
            ps.setNull(5, Types.VARCHAR);
            ps.executeUpdate();
        }
    }

    private static String leerNombrePorNia(String nia) throws SQLException {
        String sql = "SELECT nombre FROM alumno WHERE nia = ?";

        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nia);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("nombre") : null;
            }
        }
    }

    // ❌ VULNERABLE (2º orden): confía en el dato porque salió de nuestra propia BD
    private static void actualizarCorreoConfiandoEnBd(String nombre, String nuevoCorreo) throws SQLException {
        String sql = "UPDATE alumno SET correo = '" + nuevoCorreo + "' WHERE nombre = '" + nombre + "'";
        System.out.println("SQL real ejecutado:\n  " + sql);

        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private static void mostrarConteos(String etiqueta) throws SQLException {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {
            int alumnos = contar(st, "alumno");
            int matriculas = contar(st, "matricula");
            int calificaciones = contar(st, "calificacion");

            System.out.printf(" %-22s -> alumnos: %3d | matrículas: %4d | calificaciones: %4d%n",
                    etiqueta, alumnos, matriculas, calificaciones);
        }
    }

    private static int contar(Statement st, String tabla) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
