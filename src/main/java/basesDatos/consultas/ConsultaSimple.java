package basesDatos.consultas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import basesDatos.conexion.Bd;

public class ConsultaSimple {

    public static void main(String[] args) {
        String sql = "SELECT id, nia, nombre, apellidos, correo FROM alumno WHERE id = ?";

        try (Connection cn = Bd.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, 40);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println(rs.getString("nombre"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }
}