package basesDatos.consultas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import basesDatos.conexion.Bd;

public class QuienTrabaja {

    private static final String SQL_EN_MEMORIA = """
            SELECT m.codigo, c.nota
            FROM modulo m
            JOIN matricula mat  ON mat.modulo_id = m.id
            JOIN calificacion c ON c.matricula_id = mat.id
            ORDER BY m.codigo""";

    private static final String SQL_EN_GESTOR = """
            SELECT m.codigo,
                   count(c.nota)         AS notas,
                   round(avg(c.nota), 2) AS media
            FROM modulo m
            JOIN matricula mat  ON mat.modulo_id = m.id
            JOIN calificacion c ON c.matricula_id = mat.id
            GROUP BY m.codigo
            ORDER BY m.codigo""";

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);

            // En memoria: traemos todas las filas y calculamos en Java
            long t1 = System.nanoTime();
            int filasMemoria = calcularEnMemoria(cn);
            double msMemoria = (System.nanoTime() - t1) / 1_000_000.0;

            // En el gestor: PostgreSQL agrupa, cuenta y promedia
            long t2 = System.nanoTime();
            int filasGestor = calcularEnGestor(cn);
            double msGestor = (System.nanoTime() - t2) / 1_000_000.0;

            System.out.println("\n=== RESUMEN: ¿QUIÉN HACE EL TRABAJO? ===");
            System.out.printf("9.1 En memoria -> viajaron %4d filas | %.2f ms%n", filasMemoria, msMemoria);
            System.out.printf("9.2 En gestor  -> viajaron %4d filas | %.2f ms%n", filasGestor, msGestor);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    private static int calcularEnMemoria(Connection cn) throws SQLException {
        System.out.println("=== Cálculo EN MEMORIA (Java) ===");
        Map<String, List<BigDecimal>> porModulo = new LinkedHashMap<>();
        int filasViajadas = 0;

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(SQL_EN_MEMORIA)) {

            while (rs.next()) {
                filasViajadas++;
                String codigo = rs.getString("codigo");
                BigDecimal nota = rs.getBigDecimal("nota"); // null si no está evaluada

                List<BigDecimal> lista = porModulo.get(codigo);
                if (lista == null) {
                    lista = new ArrayList<>();
                    porModulo.put(codigo, lista);
                }
                if (nota != null) { // Igual que count(c.nota) en SQL: ignoramos nulos
                    lista.add(nota);
                }
            }
        }

        // Recorremos el mapa en Java calculando las medias con BigDecimal
        for (Map.Entry<String, List<BigDecimal>> entrada : porModulo.entrySet()) {
            String codigo = entrada.getKey();
            List<BigDecimal> notas = entrada.getValue();

            BigDecimal suma = BigDecimal.ZERO;
            for (BigDecimal n : notas) {
                suma = suma.add(n);
            }

            BigDecimal media = notas.isEmpty() 
            		? null : suma.divide(BigDecimal.valueOf(notas.size()), 2, RoundingMode.HALF_UP);

            System.out.printf(" %-6s | notas: %3d | media: %s%n", codigo, notas.size(), media);
        }

        return filasViajadas;
    }

    private static int calcularEnGestor(Connection cn) throws SQLException {
        System.out.println("\n=== 9.2. Cálculo EN EL GESTOR (PostgreSQL) ===");
        int filasViajadas = 0;

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(SQL_EN_GESTOR)) {

            while (rs.next()) {
                filasViajadas++;
                String codigo = rs.getString("codigo");
                int notas = rs.getInt("notas");
                BigDecimal media = rs.getBigDecimal("media");

                System.out.printf(" %-6s | notas: %3d | media: %s%n", codigo, notas, media);
            }
        }

        return filasViajadas;
    }
}