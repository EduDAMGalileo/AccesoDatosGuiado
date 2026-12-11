package basesDatos.consultas;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import basesDatos.conexion.Bd;


public class AlumnosConMatriculas {

    private static final String SQL = """
            SELECT a.id, a.nombre, a.apellidos,
                   m.codigo, m.nombre AS modulo, mat.curso_academico
            FROM alumno a
            JOIN matricula mat ON mat.alumno_id = a.id
            JOIN modulo m      ON m.id = mat.modulo_id
            ORDER BY a.apellidos, a.nombre, a.id, m.codigo""";

    public static void main(String[] args) {
        try {
            List<Alumno> alumnos = listarTodosConMatriculas();

            System.out.println("Total de alumnos recuperados: " + alumnos.size());
            for (Alumno a : alumnos) {
                System.out.println("\n" + a.getId() + " - " + a.getNombre() + " " + a.getApellidos()
                        + " (" + a.getMatriculas().size() + " módulos):");

                for (Matricula m : a.getMatriculas()) {
                    System.out.println("   - " + m);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static List<Alumno> listarTodosConMatriculas() throws SQLException {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(SQL)) {

                // LinkedHashMap mantiene el orden en que llegan los alumnos del ORDER BY
                Map<Integer, Alumno> porId = new LinkedHashMap<>();

                while (rs.next()) {
                    int id = rs.getInt("id");

                    //Si el alumno no está lo añade
                    Alumno a = porId.get(id);
                    if (a == null) {
                        a = construirAlumno(rs);
                        porId.put(id, a);
                    }

                    //La matrícula se añade siempre
                    a.getMatriculas().add(construirMatricula(rs));
                }

                return new ArrayList<>(porId.values());
            }
        }
    }

    private static Alumno construirAlumno(ResultSet rs) throws SQLException {
        Alumno a = new Alumno();
        a.setId(rs.getInt("id"));
        a.setNombre(rs.getString("nombre"));
        a.setApellidos(rs.getString("apellidos"));
        return a;
    }

    private static Matricula construirMatricula(ResultSet rs) throws SQLException {
        Matricula mat = new Matricula();
        mat.setCodigoModulo(rs.getString("codigo"));
        mat.setNombreModulo(rs.getString("modulo"));
        mat.setCurso(rs.getString("curso_academico"));
        return mat;
    }
}