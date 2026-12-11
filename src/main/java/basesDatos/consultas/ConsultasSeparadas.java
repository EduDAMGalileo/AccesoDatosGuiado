package basesDatos.consultas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import basesDatos.conexion.Bd;

public class ConsultasSeparadas {

    private static final String SQL_ALUMNO =
            "SELECT id, nombre, apellidos FROM alumno WHERE id = ?";

    private static final String SQL_TODOS_ALUMNOS =
            "SELECT id, nombre, apellidos FROM alumno ORDER BY apellidos, nombre, id";

    private static final String SQL_MATRICULAS = """
            SELECT m.codigo, m.nombre AS modulo, mat.curso_academico
            FROM matricula mat
            JOIN modulo m ON m.id = mat.modulo_id
            WHERE mat.alumno_id = ?
            ORDER BY m.codigo""";

    public static void main(String[] args) {
        try {
            // PARA UN SOLO ALUMNO: súper limpio y legible (solo 2 consultas)
            System.out.println("=== 1. Un solo alumno (2 consultas) ===");
            Alumno a = buscarAlumno(42);
            if (a != null) {
                a.setMatriculas(buscarMatriculasDe(42));

                System.out.println(a.getId() + " - " + a.getNombre() + " " + a.getApellidos());
                for (Matricula m : a.getMatriculas()) {
                    System.out.println("  - " + m);
                }
            }

            // 2. PARA TODOS LOS ALUMNOS: aparece un "pequeño" problema "Problema N+1"
            System.out.println("\n=== 2. Todos los alumnos (Problema N+1) ===");
            long inicio = System.currentTimeMillis();

            List<Alumno> todos = listarSoloAlumnos(); // 1ª consulta: trae N alumnos
            int numConsultas = 1;

            for (Alumno al : todos) {
                al.setMatriculas(buscarMatriculasDe(al.getId())); // + N consultas dentro del bucle
                numConsultas++;
            }

            long ms = System.currentTimeMillis() - inicio;
            System.out.printf("Cargados %d alumnos lanzando %d consultas (1 + %d) en %d ms.%n",
                    todos.size(), numConsultas, todos.size(), ms);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static Alumno buscarAlumno(int id) throws SQLException {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);
            try (PreparedStatement ps = cn.prepareStatement(SQL_ALUMNO)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Alumno a = new Alumno();
                        a.setId(rs.getInt("id"));
                        a.setNombre(rs.getString("nombre"));
                        a.setApellidos(rs.getString("apellidos"));
                        return a;
                    }
                    return null;
                }
            }
        }
    }

    private static List<Matricula> buscarMatriculasDe(int idAlumno) throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);
            try (PreparedStatement ps = cn.prepareStatement(SQL_MATRICULAS)) {
                ps.setInt(1, idAlumno);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Matricula mat = new Matricula();
                        mat.setCodigoModulo(rs.getString("codigo"));
                        mat.setNombreModulo(rs.getString("modulo"));
                        mat.setCurso(rs.getString("curso_academico"));
                        lista.add(mat);
                    }
                }
            }
        }
        return lista;
    }

    private static List<Alumno> listarSoloAlumnos() throws SQLException {
        List<Alumno> lista = new ArrayList<>();
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);
            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(SQL_TODOS_ALUMNOS)) {
                while (rs.next()) {
                    Alumno a = new Alumno();
                    a.setId(rs.getInt("id"));
                    a.setNombre(rs.getString("nombre"));
                    a.setApellidos(rs.getString("apellidos"));
                    lista.add(a);
                }
            }
        }
        return lista;
    }
}
