package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej43 {
	static int entradasDe(Connection cn, int compra) throws SQLException {
		try (PreparedStatement ps = cn.prepareStatement("SELECT count(*) FROM entrada WHERE compra_id = ?")) {
			ps.setInt(1, compra);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		}
	}
	
	public static void main(String[] args) throws SQLException {
		try (Connection cn = Bd.conexion();
				Statement st = cn.createStatement()) {
			// Una compra de Óscar con dos entradas para la sesión 4
			int compra;
			try (ResultSet rs = st.executeQuery("INSERT INTO compra (cliente_id) VALUES (5) RETURNING id")) {
				rs.next();
				compra = rs.getInt(1);
			}
			st.executeUpdate("INSERT INTO entrada (compra_id, sesion_id, fila, butaca, precio) "
					+ "VALUES (" + compra + ", 4, 1, 1, 7.00), (" + compra + ", 4, 1, 2, 7.00)");
			System.out.println("Compra " + compra + " creada con "+ entradasDe(cn, compra) + " entradas");
			int filas = st.executeUpdate("DELETE FROM compra WHERE id = " + compra);
			System.out.println("DELETE de la compra: " + filas + " fila(s)");
			System.out.println("Entradas de esa compra que quedan: " + entradasDe(cn, compra));
		}
	}
}
