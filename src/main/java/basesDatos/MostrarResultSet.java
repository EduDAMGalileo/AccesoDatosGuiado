package basesDatos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import basesDatos.conexion.Bd;

public class MostrarResultSet {

    public static void main(String[] args) {
        String sql = "SELECT * FROM alumno LIMIT 10";

        try (Connection cn = Bd.conexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            mostrarTodo(rs);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    public static void mostrarTodo(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int numColumnas = meta.getColumnCount();

        // Mostrar los nombres (o alias) de todas las columnas
        for (int i = 1; i <= numColumnas; i++) {
            System.out.print(meta.getColumnLabel(i) + "\t");
        }
        System.out.println("\n--------------------------------------------------");

        // Recorrer todas las filas y, dentro de cada una, todas sus columnas
        while (rs.next()) {
            for (int i = 1; i <= numColumnas; i++) {
                System.out.print(rs.getObject(i) + "\t");
            }
            System.out.println();
        }
    }
}