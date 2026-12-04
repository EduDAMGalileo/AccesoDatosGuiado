package basesDatos.modificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import basesDatos.conexion.Bd;

public class InsercionLotes {

    private static final int TOTAL_ALUMNOS = 5000;
    private static final int TAMANO_LOTE = 500;

    record Alumno(String nia, String nombre, String apellidos, LocalDate fechaNacimiento, String correo) {}

    public static void main(String[] args) {
        List<Alumno> alumnos = generarAlumnos(TOTAL_ALUMNOS);

        try (Connection cn = Bd.conexion()) {

            crearTablaTemporal(cn, "demo_uno_a_uno");
            crearTablaTemporal(cn, "demo_en_lotes");

            // 1) Medimos inserción UNO A UNO
            long inicio1 = System.nanoTime();
            insertarUnoAUno(cn, "demo_uno_a_uno", alumnos);
            double msUnoAUno = (System.nanoTime() - inicio1) / 1_000_000.0;

            // 2) Medimos inserción EN LOTES de 500
            long inicio2 = System.nanoTime();
            insertarEnLotes(cn, "demo_en_lotes", alumnos, TAMANO_LOTE);
            double msLotes = (System.nanoTime() - inicio2) / 1_000_000.0;

            // Comprobamos que en ambas tablas están los 5.000
            int total1 = contarFilas(cn, "demo_uno_a_uno");
            int total2 = contarFilas(cn, "demo_en_lotes");

            System.out.println("=== RESULTADO DE LA COMPARATIVA ===");
            System.out.printf("Uno a uno (%d filas):    %.2f ms%n", total1, msUnoAUno);
            System.out.printf("En lotes de %d (%d filas): %.2f ms%n", TAMANO_LOTE, total2, msLotes);
            System.out.printf("Mejora: en lotes ha sido %.1f veces más rápido.%n", msUnoAUno / msLotes);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static void insertarUnoAUno(Connection cn, String tabla, List<Alumno> alumnos) throws SQLException {
        String sql = "INSERT INTO " + tabla
                   + " (nia, nombre, apellidos, fecha_nacimiento, correo) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Alumno a : alumnos) {
                rellenar(ps, a);
                ps.executeUpdate(); // Un viaje de red por cada alumno
            }
        }
    }

    private static void insertarEnLotes(Connection cn, String tabla, List<Alumno> alumnos, int tamanoLote)
            throws SQLException {
        String sql = "INSERT INTO " + tabla
                   + " (nia, nombre, apellidos, fecha_nacimiento, correo) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            int n = 0;
            for (Alumno a : alumnos) {
                rellenar(ps, a);
                ps.addBatch();

                if (++n % tamanoLote == 0) {
                    ps.executeBatch();
                }
            }
            ps.executeBatch(); // Los que queden
        }
    }

    private static void rellenar(PreparedStatement ps, Alumno a) throws SQLException {
        ps.setString(1, a.nia());
        ps.setString(2, a.nombre());
        ps.setString(3, a.apellidos());
        ps.setObject(4, a.fechaNacimiento());

        if (a.correo() != null) {
            ps.setString(5, a.correo());
        } else {
            ps.setNull(5, Types.VARCHAR);
        }
    }

    private static void crearTablaTemporal(Connection cn, String nombre) throws SQLException {
        try (Statement st = cn.createStatement()) {
            st.executeUpdate("CREATE TEMPORARY TABLE " + nombre + " ("
                    + "id SERIAL PRIMARY KEY, "
                    + "nia VARCHAR(20) UNIQUE NOT NULL, "
                    + "nombre VARCHAR(100) NOT NULL, "
                    + "apellidos VARCHAR(100) NOT NULL, "
                    + "fecha_nacimiento DATE NOT NULL, "
                    + "correo VARCHAR(100)"
                    + ")");
        }
    }

    private static int contarFilas(Connection cn, String tabla) throws SQLException {
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static List<Alumno> generarAlumnos(int cantidad) {
        List<Alumno> lista = new ArrayList<>(cantidad);
        for (int i = 1; i <= cantidad; i++) {
            String correo = (i % 10 == 0) ? null : "alumno" + i + "@example.org";
            lista.add(new Alumno(
                    String.format("A%05d", i),
                    "Nombre" + i,
                    "Apellido" + i,
                    LocalDate.of(2005, 1, 1).plusDays(i % 365),
                    correo
            ));
        }
        return lista;
    }
}