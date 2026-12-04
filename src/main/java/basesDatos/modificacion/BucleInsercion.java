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

public class BucleInsercion {

    // Pequeño record local para no depender de otras clases en la prueba
	//Es lo mismo que crear una clase Alumno con sus get
    record Alumno(String nia, String nombre, String apellidos, LocalDate fechaNacimiento, String correo) {}

    public static void main(String[] args) {
        List<Alumno> alumnos = List.of(
            new Alumno("A1001", "Marta",  "Ibáñez Soler",  LocalDate.of(2005, 4, 17), "marta@example.org"),
            new Alumno("A1002", "Lucía",  "Gómez Ruiz",    LocalDate.of(2006, 1, 10), null), // Sin correo (válido)
            new Alumno("A1001", "Clon",   "NIA Repetido",  LocalDate.of(2005, 8, 20), "clon@example.org"), // FALLA: NIA duplicado
            new Alumno("A1003", null,     "Sin Nombre",    LocalDate.of(2004, 3, 5),  "sin@example.org"),  // FALLA: nombre NOT NULL
            new Alumno("A1004", "Carlos", "Pérez López",   LocalDate.of(2005, 11, 2), "carlos@example.org")
        );

        String sql = "INSERT INTO demo_alumno (nia, nombre, apellidos, fecha_nacimiento, correo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = Bd.conexion()) {

            // Creamos tabla temporal aislada para la prueba, así no reventamos la base de datos
            try (Statement st = cn.createStatement()) {
                st.executeUpdate("""
                    CREATE TEMPORARY TABLE demo_alumno (
                        id SERIAL PRIMARY KEY,
                        nia VARCHAR(20) UNIQUE NOT NULL,
                        nombre VARCHAR(100) NOT NULL,
                        apellidos VARCHAR(100) NOT NULL,
                        fecha_nacimiento DATE NOT NULL,
                        correo VARCHAR(100)
                    )
                """);
            }

            List<String> rechazados = new ArrayList<>();
            int insertados = 0;

            // Un solo PreparedStatement reutilizado para todo el bucle
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                for (Alumno a : alumnos) {
                    try {
                        rellenar(ps, a);
                        ps.executeUpdate();
                        insertados++;

                    } catch (SQLException e) {
                        // Guardamos quién falló, el código SQLState y el motivo
                        rechazados.add(a.nia() + " [" + e.getSQLState() + "] " + e.getMessage());
                    }
                }
            }

            System.out.printf("Insertados %d, rechazados %d%n", insertados, rechazados.size());
            rechazados.forEach(System.err::println);
            
            //alternativa a ese forEach
            //for (String rechazo : rechazados) {
            //    System.err.println(rechazo);
            // }

            // Comprobamos qué alumnos entraron finalmente
            System.out.println("\n=== Alumnos guardados en BD ===");
            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, nia, nombre, correo FROM demo_alumno")) {
                while (rs.next()) {
                    System.out.printf("%d | %s | %s | %s%n",
                            rs.getInt("id"), rs.getString("nia"),
                            rs.getString("nombre"), rs.getString("correo"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error general de BD: " + e.getMessage());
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
}
