package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ej41 {
	static void lauras(Statement st) throws SQLException {
		try (ResultSet rs = st.executeQuery(
				"SELECT id, dni, correo FROM cliente WHERE nombre = 'Laura' ORDER BY id")) {
			while (rs.next()) {
				System.out.println(" " + rs.getInt(1) + " " + rs.getString(2) + " " + rs.getString(3));
			}
		}
	}
	public static void main(String[] args) throws SQLException {
		try (Connection cn = Bd.conexion();
				Statement st = cn.createStatement()) {
			// La socia SOC-001 pide cambiar su correo.
			// Se la busca "por su nombre"...
			try (PreparedStatement ps = cn.prepareStatement(
					"UPDATE cliente SET correo = ? WHERE nombre = ? AND apellidos = ?")) {
				ps.setString(1, "laura.gp@nuevo.es");
				ps.setString(2, "Laura");
				ps.setString(3, "Gómez Prieto");
				System.out.println("Por nombre y apellidos: "+ ps.executeUpdate() + " fila(s)");
			}
			lauras(st);
			// Arreglarlo: devolver su correo a la otra Laura,
			// identificándola por su DNI
			try (PreparedStatement ps = cn.prepareStatement(
					"UPDATE cliente SET correo = ? WHERE dni = ?")) {
				ps.setString(1, "lgomez.p@correo.es");
				ps.setString(2, "44444444A");
				System.out.println("Por DNI: " + ps.executeUpdate()
				+ " fila(s)");
			}
			lauras(st);
		}
	}
}