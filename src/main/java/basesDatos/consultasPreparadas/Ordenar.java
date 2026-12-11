package basesDatos.consultasPreparadas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;

import basesDatos.conexion.Bd;

public class Ordenar {

    private static final Set<String> ORDENABLES = Set.of("nombre", "apellidos", "fecha_nacimiento", "nia");

    public static void main(String[] args) {
        // Con PreparedStatement ("ORDER BY ?"): NO funciona como columna
        System.out.println("=== Con PreparedStatement (ORDER BY ?) pidiendo 'nombre' ===");
        ordenarConParametro("nombre");

        // Sin preparar (VULNERABLE concatenando)
        System.out.println("\n=== Sin preparar (VULNERABLE) con entrada normal: 'nombre' ===");
        ordenarVulnerable("nombre");

        System.out.println("\n=== Sin preparar (VULNERABLE) con ataque: 'id DESC LIMIT 2' ===");
        ordenarVulnerable("id DESC LIMIT 2");

        // Solución correcta: lista blanca
        System.out.println("\n=== Lista blanca con columna permitida: 'nombre' ===");
        ordenarConListaBlanca("nombre");

        System.out.println("\n=== Lista blanca con entrada maliciosa: 'id DESC LIMIT 2' ===");
        ordenarConListaBlanca("id DESC LIMIT 2");
    }

    //NO FUNCIONA: '?' solo vale para valores, no para nombres de columna
    private static void ordenarConParametro(String columna) {
        String sql = "SELECT id, nia, nombre, apellidos FROM alumno ORDER BY ? LIMIT 5";

        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                // PostgreSQL recibe el texto literal 'nombre', NO el identificador de columna
                ps.setString(1, columna);

                try (ResultSet rs = ps.executeQuery()) {
                    imprimirPrimeros(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
        }
    }

    //VULNERABLE: concatenar la entrada deja reescribir el final de la consulta
    private static void ordenarVulnerable(String columnaElegida) {
        String sql = "SELECT id, nia, nombre, apellidos FROM alumno ORDER BY " + columnaElegida;
        System.out.println("SQL ejecutado: " + sql);

        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);
            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                imprimirPrimeros(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
        }
    }

    //CORRECTA: lista blanca cerrada (solo se concatena un valor de ORDENABLES)
    private static void ordenarConListaBlanca(String columnaElegida) {
    	// Por defecto apellidos, si no está en la lista
        String columna = ORDENABLES.contains(columnaElegida) ? columnaElegida : "apellidos"; 

        String sql = "SELECT id, nia, nombre, apellidos FROM alumno ORDER BY " + columna + " LIMIT 5";
        System.out.println("Columna aplicada: '" + columna + "' | SQL: " + sql);

        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);
            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                imprimirPrimeros(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
        }
    }

    private static void imprimirPrimeros(ResultSet rs) throws SQLException {
        int cont = 0;
        while (rs.next() && cont < 5) {
            System.out.printf("  %3d | %s | %s %s%n",
                    rs.getInt("id"),
                    rs.getString("nia"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"));
            cont++;
        }
    }
}