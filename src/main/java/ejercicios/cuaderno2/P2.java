package ejercicios.cuaderno2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class P2 {
	public static void main(String[] args) throws SQLException {
		String sql = "SELECT count(*) FROM producto";

		try (Connection cn = Bd.conexion()) {
			cn.setReadOnly(true);
			try (PreparedStatement ps = cn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery()) {
				rs.next();
				System.out.println("Número de productos: " + rs.getInt(1));
			}
		}
	}
}

