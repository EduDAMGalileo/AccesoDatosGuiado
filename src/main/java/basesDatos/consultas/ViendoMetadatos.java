package basesDatos.consultas;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import basesDatos.conexion.Bd;

public class ViendoMetadatos {

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);

            //Ese limit 0 lo que hace es devolver 0 registros, solo las columnas
            mostrarMetadatosResultado(cn, "SELECT * FROM alumno LIMIT 0");
            mostrarMetadatosBaseDatos(cn);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    // Sobre el resultado de una consulta
    private static void mostrarMetadatosResultado(Connection cn, String sql) throws SQLException {
        System.out.println("=== Metadatos del resultado ===");
        System.out.printf("%-20s %-14s %s%n", "COLUMNA", "TIPO SQL", "¿ADMITE NULL?");
        System.out.println("--------------------------------------------------");

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData md = rs.getMetaData();

            for (int i = 1; i <= md.getColumnCount(); i++) {
                System.out.printf("%-20s %-14s %s%n",
                        md.getColumnLabel(i),
                        md.getColumnTypeName(i),
                        md.isNullable(i) == ResultSetMetaData.columnNullable);
            }
        }
    }

    // 12.2. Sobre la base de datos y el driver
    private static void mostrarMetadatosBaseDatos(Connection cn) throws SQLException {
        System.out.println("\n=== Metadatos de la base de datos ===");

        DatabaseMetaData db = cn.getMetaData();

        System.out.println("Gestor: " + db.getDatabaseProductName() + " " + db.getDatabaseProductVersion());
        System.out.println("Driver: " + db.getDriverName() + " " + db.getDriverVersion());

        System.out.println("\nTablas del esquema 'public':");
        // (catálogo=null, esquema="public", patrón="%", solo tablas normales)
        try (ResultSet tablas = db.getTables(null, "public", "%", new String[] { "TABLE" })) {
            while (tablas.next()) {
                System.out.println(" - " + tablas.getString("TABLE_NAME"));
            }
        }
    }
}