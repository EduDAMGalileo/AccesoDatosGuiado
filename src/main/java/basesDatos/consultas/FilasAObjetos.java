package basesDatos.consultas;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import basesDatos.conexion.Bd;


public class FilasAObjetos {

    private static final String SQL = """
            SELECT a.id, a.nombre, a.apellidos,
                   m.codigo, m.nombre AS modulo, mat.curso_academico
            FROM alumno a
            JOIN matricula mat ON mat.alumno_id = a.id
            JOIN modulo m      ON m.id = mat.modulo_id
            WHERE a.id = ?
            ORDER BY m.codigo""";

    public static void main(String[] args) {
        try {
            Alumno alumno = buscarAlumnoConMatriculas(42);

            if (alumno == null) {
                System.out.println("No existe el alumno (o no tiene matrículas).");
            } else {
                System.out.println("Alumno: " + alumno.getId() + " - " + alumno.getNombre() + " " + alumno.getApellidos());
                System.out.println("Módulos matriculados (" + alumno.getMatriculas().size() + "):");

                for (Matricula m : alumno.getMatriculas()) {
                    System.out.println("  - " + m);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static Alumno buscarAlumnoConMatriculas(int idAlumno) throws SQLException {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);

            try (PreparedStatement ps = cn.prepareStatement(SQL)) {
                ps.setInt(1, idAlumno);

                try (ResultSet rs = ps.executeQuery()) {
                    Alumno alumno = null;

                    while (rs.next()) {
                        // Solo en la primera fila creamos el objeto Alumno
                        if (alumno == null) {
                            alumno = new Alumno();
                            alumno.setId(rs.getInt("id"));
                            alumno.setNombre(rs.getString("nombre"));
                            alumno.setApellidos(rs.getString("apellidos"));
                        }

                        // En TODAS las filas creamos una Matricula y la metemos en la lista
                        Matricula mat = new Matricula();
                        mat.setCodigoModulo(rs.getString("codigo"));
                        mat.setNombreModulo(rs.getString("modulo"));
                        mat.setCurso(rs.getString("curso_academico"));

                        alumno.getMatriculas().add(mat);
                    }

                    return alumno;
                }
            }
        }
    }
}