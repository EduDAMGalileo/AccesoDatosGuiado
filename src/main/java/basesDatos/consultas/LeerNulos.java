package basesDatos.consultas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import basesDatos.conexion.Bd;

public class LeerNulos {

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true); // Solo lectura

            try (Statement st = cn.createStatement()) {

                // Comparación sobre una calificación cuya nota es NULL
                System.out.println("=== 1. Leyendo una nota NULL ===");
                try (ResultSet rs = st.executeQuery(
                        "SELECT nota FROM calificacion WHERE nota IS NULL LIMIT 1")) {
                    if (rs.next()) {
                        // Trampa: getInt() convierte NULL en 0 sin avisar
                        int notaPrimitiva = rs.getInt("nota");
                        // Solución 1: preguntar inmediatamente después
                        boolean eraNulo = rs.wasNull();
                        // Solución 2: leer como objeto (devuelve null directamente)
                        BigDecimal notaObjeto = rs.getBigDecimal("nota");

                        System.out.println("getInt(\"nota\")        -> " + notaPrimitiva + " (¡parece un cero!)");
                        System.out.println("rs.wasNull()          -> " + eraNulo);
                        System.out.println("getBigDecimal(\"nota\") -> " + notaObjeto);
                    }
                }

                //El bug silencioso en acción: media de 'calificacion'
                System.out.println("\n=== 2. Media real de calificaciones: primitivo vs BigDecimal ===");
                double sumaMala = 0;
                int totalFilas = 0;

                BigDecimal sumaBuena = BigDecimal.ZERO;
                int evaluadas = 0;
                int noEvaluadas = 0;

                try (ResultSet rs = st.executeQuery("SELECT nota FROM calificacion")) {
                    while (rs.next()) {
                        // MAL: los NULL suman 0.0 y cuentan en totalFilas -> la media baja
                        sumaMala += rs.getDouble("nota");
                        totalFilas++;

                        // BIEN: BigDecimal devuelve null cuando la nota es NULL
                        BigDecimal nota = rs.getBigDecimal("nota");
                        if (nota != null) {
                            sumaBuena = sumaBuena.add(nota);
                            evaluadas++;
                        } else {
                            noEvaluadas++;
                        }
                    }
                }

                if (totalFilas > 0 && evaluadas > 0) {
                    double mediaMala = sumaMala / totalFilas;
                    BigDecimal mediaBuena = sumaBuena.divide(
                            BigDecimal.valueOf(evaluadas), 2, RoundingMode.HALF_UP);

                    System.out.printf("Media MALA  (metiendo %d NULL como 0, sobre %d filas): %.2f%n",
                            noEvaluadas, totalFilas, mediaMala);
                    System.out.println("Media BUENA (solo sobre " + evaluadas + " evaluadas): " + mediaBuena);
                }

                // Solución para enteros anulables: getObject(..., Integer.class)
                System.out.println("\n=== 3. Entero anulable (Integer vs int) ===");
                try (ResultSet rs = st.executeQuery("SELECT NULL::INTEGER AS horas")) {
                    if (rs.next()) {
                        int horasPrimitivo = rs.getInt("horas");
                        Integer horasObjeto = rs.getObject("horas", Integer.class);

                        System.out.println("getInt(\"horas\")                   -> " + horasPrimitivo);
                        System.out.println("getObject(\"horas\", Integer.class) -> " + horasObjeto);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}