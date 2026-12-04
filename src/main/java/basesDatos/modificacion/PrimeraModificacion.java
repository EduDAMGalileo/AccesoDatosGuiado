package basesDatos.modificacion;


import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Statement;

import basesDatos.conexion.Bd;

public class PrimeraModificacion {


    public static void main(String[] args) {
        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement()) {

            // Recuerda no poner aquí setReadOnly(true) ni olvidar que autoCommit está en true
            int filas = st.executeUpdate("UPDATE modulo SET plazas_libres = 30 WHERE curso = 1");

            System.out.println("Módulos actualizados: " + filas);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}