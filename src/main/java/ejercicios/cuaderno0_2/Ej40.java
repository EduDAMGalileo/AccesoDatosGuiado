package ejercicios.cuaderno0_2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class Ej40 {
	/** Cambia el correo de un cliente. Devuelve false si no existía. */
	static boolean cambiaCorreo(Connection cn, int id, String correo) throws SQLException {
		try (PreparedStatement ps = cn.prepareStatement("UPDATE cliente SET correo = ? WHERE id = ?")) {
			ps.setString(1, correo);
			ps.setInt(2, id);
			int filas = ps.executeUpdate();
			System.out.println(" UPDATE del cliente " + id + ": " + filas + " fila(s)");
			return filas == 1;
		}
	}
	
	public static void main(String[] args) throws SQLException {
		try (Connection cn = Bd.conexion()) {
			if (!cambiaCorreo(cn, 99, "alguien@correo.es")) {
				System.out.println("El cliente 99 no existe: no se ha cambiado nada");
			}
			if (cambiaCorreo(cn, 2, "andres.molina@correo.es")) {
				System.out.println("Correo del cliente 2 actualizado");
			}
		}
	}
}