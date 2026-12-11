package basesDatos.consultas;


import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;

import basesDatos.conexion.Bd;

public class TiposLectura {

    public static void main(String[] args) {
        try (Connection cn = Bd.conexion()) {
            cn.setReadOnly(true);

            try (Statement st = cn.createStatement()) {

                //INTEGER, VARCHAR y DATE desde 'alumno'
                System.out.println("=== Alumnos (int, String, LocalDate) ===");
                try (ResultSet rs = st.executeQuery(
                        "SELECT id, nia, fecha_nacimiento FROM alumno LIMIT 3")) {
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String nia = rs.getString("nia");
                        LocalDate nacimiento = rs.getObject("fecha_nacimiento", LocalDate.class);

                        System.out.println(id + " | " + nia + " | " + nacimiento);
                    }
                }

                //INTEGER (horas) desde 'modulo'
                System.out.println("\n=== Módulos (horas -> int) ===");
                try (ResultSet rs = st.executeQuery("SELECT horas FROM modulo LIMIT 3")) {
                    while (rs.next()) {
                        int horas = rs.getInt("horas");
                        System.out.println("Horas del módulo: " + horas);
                    }
                }

                //TIMESTAMP -> LocalDateTime
                System.out.println("\n=== Timestamp del servidor (LocalDateTime) ===");
                try (ResultSet rs = st.executeQuery("SELECT LOCALTIMESTAMP AS momento")) {
                    if (rs.next()) {
                        LocalDateTime momento = rs.getObject("momento", LocalDateTime.class);
                        System.out.println("Momento actual: " + momento);
                    }
                }

                //DECIMAL(4,2) desde 'calificacion' (BigDecimal)
                System.out.println("\n=== Calificaciones (DECIMAL -> BigDecimal) ===");
                try (ResultSet rs = st.executeQuery(
                        "SELECT nota FROM calificacion WHERE nota IS NOT NULL LIMIT 3")) {
                    while (rs.next()) {
                        BigDecimal nota = rs.getBigDecimal("nota");
                        System.out.println("Nota exacta: " + nota);
                    }
                }

                //Lo que pasa si lees DECIMAL con getDouble()
                System.out.println("\n=== Por qué getDouble() estropea el último eslabón ===");
                try (ResultSet rs = st.executeQuery(
                        "SELECT 7.10::DECIMAL(4,2) AS n1, 8.20::DECIMAL(4,2) AS n2")) {
                    if (rs.next()) {
                        // MAL: PostgreSQL envía 7.10 y 8.20 exactos, pero getDouble() los pasa a coma flotante
                        double sumaMala = rs.getDouble("n1") + rs.getDouble("n2");

                        // BIEN: getBigDecimal() mantiene la exactitud hasta el final
                        BigDecimal sumaExacta = rs.getBigDecimal("n1").add(rs.getBigDecimal("n2"));

                        System.out.println("Con getDouble()     -> " + sumaMala);  
                        System.out.println("Con getBigDecimal() -> " + sumaExacta);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}