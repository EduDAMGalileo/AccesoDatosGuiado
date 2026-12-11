package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class Ej37 {
	public static void main(String[] args) throws SQLException {
		String sql = "INSERT INTO cliente (dni, nombre, apellidos, correo) VALUES (?, ?, ?, ?)";
		try (Connection cn = Bd.conexion();
				PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, "77777777B");
			ps.setString(2, "Marta");
			ps.setString(3, "Ruiz Sanz");
			ps.setString(4, "marta.ruiz@correo.es");
			// no executeQuery: no devuelve filas
			int filas = ps.executeUpdate();
			System.out.println("Filas insertadas: " + filas);
		}
	}
}
