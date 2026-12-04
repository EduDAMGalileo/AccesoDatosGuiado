package basesDatos.modificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import basesDatos.conexion.Bd;

public class ActualizarYBorrar {

    // Las sentencias con su WHERE obligatorio declaradas como constantes: así nunca falta la condición
    private static final String SQL_ACTUALIZAR_CORREO =
            "UPDATE alumno SET correo = ? WHERE id = ?";
    private static final String SQL_BORRAR_ALUMNO =
            "DELETE FROM alumno WHERE id = ?";
    private static final String SQL_BORRAR_MODULO =
            "DELETE FROM modulo WHERE id = ?";

    //Para no llenar de clases minúsculas el repositorio
    static class NoEncontradoException extends Exception {
        private static final long serialVersionUID = 1L;

        public NoEncontradoException(String mensaje) {
            super(mensaje);
        }
    }

    public static void main(String[] args) {
        try {
            int idExistente = obtenerPrimerIdAlumno();

            // UPDATE correcto sobre un alumno que existe
            System.out.println("=== 1. UPDATE sobre alumno existente (id=" + idExistente + ") ===");
            actualizarCorreo(idExistente, "nuevo.correo@example.org");
            System.out.println("Correo actualizado correctamente.");

            // 2. UPDATE sobre un ID que no existe -> lanza NoEncontradoException
            System.out.println("\n=== 2. UPDATE sobre alumno inexistente (id=999999) ===");
            try {
                actualizarCorreo(999999, "nadie@example.org");
            } catch (NoEncontradoException e) {
                System.out.println("Excepción esperada -> No encontrado: " + e.getMessage());
            }

            // 3. Intento de DELETE sobre modulo (doble barrera: permisos + FK restringida)
            System.out.println("\n=== 3. Intento de borrar un módulo ===");
            try {
                borrarModulo(1);
            } catch (SQLException e) {
                // Con app_centro salta [42501] por falta de permiso DELETE;
                // si entraras como profesor con matrículas asociadas, saltaría [23503] por FK RESTRICT.
                System.out.println("Bloqueado por el servidor [" + e.getSQLState() + "]: " + e.getMessage());
            }

            // 4. DELETE en cascada sobre alumno (mira el recuento antes y después)
            System.out.println("\n=== 4. Borrado en cascada de alumno (id=" + idExistente + ") ===");
            mostrarConteos("ANTES de borrar");
            borrarAlumno(idExistente);
            mostrarConteos("DESPUÉS de borrar");

            System.out.println("\n(Puedes ejecutar ahora RestaurarBd para dejar centrofp como estaba).");

        } catch (NoEncontradoException | SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void actualizarCorreo(int id, String nuevoCorreo)
            throws SQLException, NoEncontradoException {

        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTUALIZAR_CORREO)) {

            ps.setString(1, nuevoCorreo);
            ps.setInt(2, id);

            if (ps.executeUpdate() == 0) {
                throw new NoEncontradoException("Alumno " + id);
            }
        }
    }

    public static void borrarAlumno(int id) throws SQLException, NoEncontradoException {
        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BORRAR_ALUMNO)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new NoEncontradoException("Alumno " + id);
            }
            // ¡OJO! executeUpdate() solo cuenta la tabla nombrada (alumno = 1),
            // pero NO informa de las matrículas y calificaciones que caen en cascada.
            System.out.println("Filas devueltas por executeUpdate() en 'alumno': " + filas);
        }
    }

    public static void borrarModulo(int id) throws SQLException, NoEncontradoException {
        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(SQL_BORRAR_MODULO)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new NoEncontradoException("Módulo " + id);
            }
        }
    }

    private static int obtenerPrimerIdAlumno() throws SQLException, NoEncontradoException {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id FROM alumno ORDER BY id LIMIT 1")) {

            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new NoEncontradoException("No hay ningún alumno en la tabla");
        }
    }

    private static void mostrarConteos(String momento) throws SQLException {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {

            int alumnos = contar(st, "alumno");
            int matriculas = contar(st, "matricula");
            int calificaciones = contar(st, "calificacion");

            System.out.printf(" %-18s -> alumnos: %d | matrículas: %d | calificaciones: %d%n",
                    momento, alumnos, matriculas, calificaciones);
        }
    }

    private static int contar(Statement st, String tabla) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}