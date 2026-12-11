package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej38 {
	public static void main(String[] args) throws SQLException {
		String sql = "INSERT INTO cliente (dni, nombre, apellidos) VALUES (?, ?, ?)";
		try (Connection cn = Bd.conexion();
				PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, "88888888Y");
			ps.setString(2, "Pablo");
			ps.setString(3, "Ortega Gil");
			ps.executeUpdate();
			try (ResultSet claves = ps.getGeneratedKeys()) {
				claves.next();
				int id = claves.getInt("id");
				System.out.println("Cliente nuevo con id " + id);
				System.out.println("Columnas devueltas: " + claves.getMetaData().getColumnCount());
				System.out.println("Fecha de alta que puso el gestor: " + claves.getDate("alta"));
			}
		}

	}
}