package ejercicios.cuaderno0_2;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej39 {
	
	static void precios(Statement st) throws SQLException {
		try (ResultSet rs = st.executeQuery(
				"SELECT id, precio FROM sesion WHERE sala_id = 3 ORDER BY id")) {
			while (rs.next()) {
				System.out.print(" sesión " + rs.getInt(1) + ": " + rs.getBigDecimal(2) + " €");
			}
		}
		System.out.println();
	}
	
	public static void main(String[] args) throws SQLException {
		try (Connection cn = Bd.conexion();
				Statement st = cn.createStatement()) {
			System.out.print("Antes: ");
			precios(st);
			try (PreparedStatement ps = cn.prepareStatement(
					"UPDATE sesion SET precio = precio + ? WHERE sala_id = ?")) {
				ps.setBigDecimal(1, new BigDecimal("0.50"));
				ps.setInt(2, 3);
				System.out.println("Filas actualizadas: " + ps.executeUpdate());
			}
			
			System.out.print("Después: ");
			precios(st);
			try (ResultSet rs = st.executeQuery(
					"SELECT precio FROM entrada WHERE sesion_id = 8")) {
				rs.next();
				System.out.println("La entrada ya vendida de la sesión 8 sigue a "
								+ rs.getBigDecimal(1) + " €");
			}
		}
	}
}