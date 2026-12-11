package basesDatos.consultas;


import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import basesDatos.conexion.Bd;

public class InspectorTablas {

    private static final String ESQUEMA = "public";

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion();
             Scanner sc = new Scanner(System.in)) {

            cn.setReadOnly(true);
            DatabaseMetaData db = cn.getMetaData();

            List<String> tablas = obtenerTablas(db);
            if (tablas.isEmpty()) {
                System.out.println("No hay tablas en el esquema '" + ESQUEMA + "'.");
                return;
            }

            while (true) {
                System.out.println("\n=== TABLAS DISPONIBLES EN '" + ESQUEMA + "' ===");
                for (String t : tablas) {
                    System.out.println(" - " + t);
                }

                System.out.print("\nEscribe el nombre de la tabla (o 'salir'): ");
                String entrada = sc.nextLine().trim();

                if (entrada.equalsIgnoreCase("salir") || entrada.isEmpty()) {
                    System.out.println("¡Hasta luego!");
                    break;
                }

                String tablaReal = buscarTabla(tablas, entrada);
                if (tablaReal == null) {
                    System.out.println("La tabla '" + entrada + "' no existe.");
                } else {
                    inspeccionarTabla(db, tablaReal);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static List<String> obtenerTablas(DatabaseMetaData db) throws SQLException {
        List<String> tablas = new ArrayList<>();
        try (ResultSet rs = db.getTables(null, ESQUEMA, "%", new String[] { "TABLE" })) {
            while (rs.next()) {
                tablas.add(rs.getString("TABLE_NAME"));
            }
        }
        return tablas;
    }

    private static String buscarTabla(List<String> tablas, String nombreBuscado) {
        for (String t : tablas) {
            if (t.equalsIgnoreCase(nombreBuscado)) {
                return t;
            }
        }
        return null;
    }

    private static void inspeccionarTabla(DatabaseMetaData db, String tabla) throws SQLException {
        System.out.println("\n================================================================================");
        System.out.println(" ESTRUCTURA DE LA TABLA: " + tabla);
        System.out.println("================================================================================");

        mostrarColumnas(db, tabla);
        mostrarClavePrimaria(db, tabla);
        mostrarClavesForaneas(db, tabla);
        mostrarIndicesUnicos(db, tabla);
    }

    private static void mostrarColumnas(DatabaseMetaData db, String tabla) throws SQLException {
        System.out.println("\n--- Columnas ---");
        System.out.printf("%-20s %-18s %-8s %-6s %s%n",
                "NOMBRE", "TIPO", "NULO?", "AUTO?", "POR DEFECTO");
        System.out.println("--------------------------------------------------------------------------------");

        try (ResultSet rs = db.getColumns(null, ESQUEMA, tabla, "%")) {
            while (rs.next()) {
                String nombre = rs.getString("COLUMN_NAME");
                String tipo = formatearTipo(
                        rs.getString("TYPE_NAME"),
                        rs.getInt("COLUMN_SIZE"),
                        rs.getInt("DECIMAL_DIGITS")
                );
                String nulo = rs.getString("IS_NULLABLE"); // YES / NO
                String auto = rs.getString("IS_AUTOINCREMENT"); // YES / NO
                String defecto = rs.getString("COLUMN_DEF");

                System.out.printf("%-20s %-18s %-8s %-6s %s%n",
                        nombre, tipo, nulo, auto, (defecto != null ? defecto : "-"));
            }
        }
    }

    private static void mostrarClavePrimaria(DatabaseMetaData db, String tabla) throws SQLException {
        System.out.println("\n--- Clave Primaria (PK) ---");
        boolean hayPk = false;

        try (ResultSet rs = db.getPrimaryKeys(null, ESQUEMA, tabla)) {
            while (rs.next()) {
                hayPk = true;
                System.out.println(" * " + rs.getString("PK_NAME")
                        + " -> columna: " + rs.getString("COLUMN_NAME"));
            }
        }
        if (!hayPk) {
            System.out.println(" (Ninguna)");
        }
    }

    private static void mostrarClavesForaneas(DatabaseMetaData db, String tabla) throws SQLException {
        System.out.println("\n--- Claves Foráneas (FK) ---");
        boolean hayFk = false;

        try (ResultSet rs = db.getImportedKeys(null, ESQUEMA, tabla)) {
            while (rs.next()) {
                hayFk = true;
                String nombreFk = rs.getString("FK_NAME");
                String colOrigen = rs.getString("FKCOLUMN_NAME");
                String tablaDestino = rs.getString("PKTABLE_NAME");
                String colDestino = rs.getString("PKCOLUMN_NAME");
                String alBorrar = traducirReglaBorrado(rs.getShort("DELETE_RULE"));

                System.out.printf(" * %s: (%s) -> %s(%s) [ON DELETE %s]%n",
                        nombreFk, colOrigen, tablaDestino, colDestino, alBorrar);
            }
        }
        if (!hayFk) {
            System.out.println(" (Ninguna)");
        }
    }

    private static void mostrarIndicesUnicos(DatabaseMetaData db, String tabla) throws SQLException {
        System.out.println("\n--- Índices / Restricciones UNIQUE ---");
        boolean hayUnicos = false;

        try (ResultSet rs = db.getIndexInfo(null, ESQUEMA, tabla, true, false)) {
            while (rs.next()) {
                String nombreIdx = rs.getString("INDEX_NAME");
                String columna = rs.getString("COLUMN_NAME");
                if (nombreIdx != null && columna != null) {
                    hayUnicos = true;
                    System.out.println(" * " + nombreIdx + " -> columna: " + columna);
                }
            }
        }
        if (!hayUnicos) {
            System.out.println(" (Ninguno)");
        }
    }

    private static String formatearTipo(String tipo, int tamano, int decimales) {
        if ("varchar".equalsIgnoreCase(tipo) && tamano > 0 && tamano < Integer.MAX_VALUE) {
            return tipo + "(" + tamano + ")";
        }
        if (("numeric".equalsIgnoreCase(tipo) || "decimal".equalsIgnoreCase(tipo)) && tamano > 0) {
            return tipo + "(" + tamano + "," + decimales + ")";
        }
        return tipo;
    }

    private static String traducirReglaBorrado(short regla) {
        return switch (regla) {
            case DatabaseMetaData.importedKeyCascade    -> "CASCADE";
            case DatabaseMetaData.importedKeyRestrict   -> "RESTRICT";
            case DatabaseMetaData.importedKeyNoAction   -> "NO ACTION";
            case DatabaseMetaData.importedKeySetNull    -> "SET NULL";
            case DatabaseMetaData.importedKeySetDefault -> "SET DEFAULT";
            default                                     -> "DESCONOCIDA";
        };
    }
}
