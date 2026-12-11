package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class Ej42 {
	public static void main(String[] args) throws SQLException {
		try (Connection cn = Bd.conexion();
				PreparedStatement ps = cn.prepareStatement("DELETE FROM cliente WHERE dni = ?")) {
			for (String dni : new String[] {"77777777B", "88888888Y", "77777777B"}) {
				ps.setString(1, dni);
				System.out.println("DELETE " + dni + ": " + ps.executeUpdate()+ " fila(s)");
			}
		}
	}
}