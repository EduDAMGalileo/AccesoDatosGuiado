package basesDatos.modificacion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;

import basesDatos.conexion.Bd;

public class TiposDatosConflictivos {

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion()) {
            probarDecimales(cn);
            probarFechas(cn);
            probarNulos(cn);
        } catch (SQLException e) {
            System.err.println("Error general de conexión: " + e.getMessage());
        }
    }

    // =========================================================================
    // 5.1. DECIMALES: Error silencioso de precisión (no falla, pero engaña)
    // =========================================================================
    private static void probarDecimales(Connection cn) throws SQLException {
        System.out.println("=== 5.1. DECIMALES (BigDecimal vs double) ===");

        try (Statement st = cn.createStatement()) {
            st.executeUpdate("CREATE TEMPORARY TABLE demo_dec (caso VARCHAR(35), valor NUMERIC(20, 18))");
        }

        String sql = "INSERT INTO demo_dec (caso, valor) VALUES (?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            // MAL 1: Enviar double tras operar en coma flotante
            ps.setString(1, "MAL: setDouble(0.1 + 0.2)");
            ps.setDouble(2, 0.1 + 0.2);
            ps.executeUpdate();

            // MAL 2: BigDecimal construido desde double (sin comillas)
            ps.setString(1, "MAL: new BigDecimal(0.1)");
            ps.setBigDecimal(2, new BigDecimal(0.1));
            ps.executeUpdate();

            // BIEN: BigDecimal construido desde String
            ps.setString(1, "BIEN: new BigDecimal(\"0.1\")+0.2");
            ps.setBigDecimal(2, new BigDecimal("0.1").add(new BigDecimal("0.2")));
            ps.executeUpdate();
        }

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT caso, valor FROM demo_dec")) {
            while (rs.next()) {
                System.out.printf(" %-32s -> %s%n", rs.getString("caso"), rs.getBigDecimal("valor"));
            }
        }
    }

    // =========================================================================
    // 5.2. FECHAS: Una falla con excepción, otra guarda un disparate, una va bien
    // =========================================================================
    @SuppressWarnings("deprecation")
    private static void probarFechas(Connection cn) throws SQLException {
        System.out.println("\n=== 5.2. FECHAS (String vs java.sql.Date vs LocalDate) ===");

        try (Statement st = cn.createStatement()) {
            st.executeUpdate("CREATE TEMPORARY TABLE demo_fec (caso VARCHAR(35), fecha DATE)");
        }

        String sql = "INSERT INTO demo_fec (caso, fecha) VALUES (?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            // MAL 1 (FALLA): Enviar un String a una columna DATE en PostgreSQL
            try {
                ps.setString(1, "MAL: String");
                ps.setString(2, "2005-04-17");
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println(" MAL (String) FALLÓ como se esperaba -> " + e.getMessage());
            }

            // MAL 2 (TRAMPA HEREDADA): java.sql.Date(año, mes, día) suma 1900 y empieza meses en 0
            // Además está depreacado
            ps.setString(1, "MAL: new java.sql.Date(2005,4,17)");
            ps.setDate(2, new java.sql.Date(2005, 4, 17));
            ps.executeUpdate();

            // BIEN: java.time.LocalDate con setObject
            ps.setString(1, "BIEN: LocalDate.of(2005, 4, 17)");
            ps.setObject(2, LocalDate.of(2005, 4, 17));
            ps.executeUpdate();
        }

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT caso, fecha FROM demo_fec")) {
            while (rs.next()) {
                System.out.printf(" %-35s -> %s%n",
                        rs.getString("caso"), rs.getObject("fecha", LocalDate.class));
            }
        }
    }

    // =========================================================================
    // 5.3. NULOS: Al enviar (falla sin tipo) y al recuperar (uno se pierde, otro no)
    // =========================================================================
    private static void probarNulos(Connection cn) throws SQLException {
        System.out.println("\n=== 5.3. NULOS (enviar y recuperar) ===");

        // A) AL ENVIAR cuando PostgreSQL no puede deducir el tipo del '?'
        try (PreparedStatement ps = cn.prepareStatement("SELECT ? IS NULL")) {
            // MAL: setObject(1, null) sin tipo explícito
            try {
                ps.setObject(1, null);
                ps.executeQuery();
            } catch (SQLException e) {
                System.out.println(" MAL (setObject null sin tipo) FALLÓ -> " + e.getMessage());
            }

            // BIEN: setNull con Types.VARCHAR
            ps.setNull(1, Types.VARCHAR);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println(" BIEN (setNull con Types.VARCHAR) OK -> ¿Es null? " + rs.getBoolean(1));
                }
            }
        }

        // B) AL GUARDAR Y RECUPERAR: null recuperable vs null perdido
        try (Statement st = cn.createStatement()) {
            st.executeUpdate("CREATE TEMPORARY TABLE demo_nul (caso VARCHAR(30), correo VARCHAR(100), edad INTEGER)");
        }

        String sql = "INSERT INTO demo_nul (caso, correo, edad) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            // Fila 1 (MAL): aplanamos el correo ausente a cadena vacía ""
            ps.setString(1, "NO recuperable (\"\")");
            ps.setString(2, "");
            ps.setInt(3, 0);
            ps.executeUpdate();

            // Fila 2 (BIEN): guardamos NULL explícito
            ps.setString(1, "SÍ recuperable (NULL)");
            ps.setNull(2, Types.VARCHAR);
            ps.setNull(3, Types.INTEGER);
            ps.executeUpdate();
        }

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT caso, correo, edad FROM demo_nul")) {
            while (rs.next()) {
                String caso = rs.getString("caso");

                // En texto: "" ya no es null; NULL sí se recupera como null
                String correo = rs.getString("correo");

                // En números: getInt() convierte NULL en 0 (¡se pierde!); getObject(..., Integer.class) recupera null
                int edadMala = rs.getInt("edad");
                Integer edadBuena = rs.getObject("edad", Integer.class);

                System.out.printf(" %-23s | correo==null? %-5s (valor='%s') | getInt=%d vs Integer=%s%n",
                        caso, (correo == null), correo, edadMala, edadBuena);
            }
        }
    }
}