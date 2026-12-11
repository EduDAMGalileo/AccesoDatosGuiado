package basesDatos.consultasPreparadas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import basesDatos.conexion.Bd;

public class DatosVaraibles {

	public static void main(String[] args) {
		// Intento ingenuo con un solo '?'
		System.out.println("=== Con PreparedStatement ingenuo (WHERE id IN (?)) ===");
		buscarConUnSoloHueco("1, 5, 42");

		// Sin preparar (VULNERABLE concatenando)
		System.out.println("\n===  Sin preparar (VULNERABLE) con entrada normal: '1, 5, 42' ===");
		buscarVulnerable("1, 5, 42");

		System.out.println("\n===  Sin preparar (VULNERABLE) con ataque: '1) OR 1=1 --' ===");
		buscarVulnerable("1) OR 1=1 --");

		// Forma correcta: generar tantos '?' como elementos haya en la lista
		System.out.println("\n===  Correcta (PreparedStatement + nCopies) con [1, 5, 42] ===");
		buscarPorIds(List.of(1, 5, 42));

		System.out.println("\n===  Correcta con lista vacía [] (caso límite) ===");
		buscarPorIds(List.of());
	}

	// NO FUNCIONA: un '?' es un solo valor, no varios enteros
	private static void buscarConUnSoloHueco(String listaTexto) {
		String sql = "SELECT id, nia, nombre, apellidos FROM alumno WHERE id IN (?)";

		try (Connection cn = Bd.conexion()) {
			cn.setReadOnly(true);
			try (PreparedStatement ps = cn.prepareStatement(sql)) {
				ps.setString(1, listaTexto); // Error: compara integer = character varying
				try (ResultSet rs = ps.executeQuery()) {
					imprimirResultados(rs);
				}
			}
		} catch (SQLException e) {
			System.out.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
		}
	}

	// VULNERABLE: si alguien cierra el paréntesis ')', reescribe el WHERE
	private static void buscarVulnerable(String idsSeparadosPorComas) {
		String sql = "SELECT id, nia, nombre, apellidos FROM alumno WHERE id IN ("
				+ idsSeparadosPorComas + ") ORDER BY id";
		System.out.println("SQL ejecutado: " + sql);

		try (Connection cn = Bd.conexion()) {
			cn.setReadOnly(true);
			try (Statement st = cn.createStatement();
					ResultSet rs = st.executeQuery(sql)) {
				imprimirResultados(rs);
			}
		} catch (SQLException e) {
			System.out.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
		}
	}

	// CORRECTA: construimos tantos '?' como tamaño tenga la lista y rellenamos cada hueco
	private static void buscarPorIds(List<Integer> ids) {
		// Detalle clave: si la lista viene vacía, "IN ()" rompe en SQL. Hay que devolver vacío antes.
		if (ids == null || ids.isEmpty()) {
			System.out.println("Lista vacía: no se consulta la BD (0 filas).");
			return;
		}

		String huecos = String.join(", ", Collections.nCopies(ids.size(), "?"));
		String sql = "SELECT id, nia, nombre, apellidos FROM alumno WHERE id IN ("
				+ huecos + ") ORDER BY id";
		System.out.println("SQL preparado: " + sql + " | parámetros: " + ids);

		try (Connection cn = Bd.conexion()) {
			cn.setReadOnly(true);
			try (PreparedStatement ps = cn.prepareStatement(sql)) {
				for (int i = 0; i < ids.size(); i++) {
					ps.setInt(i + 1, ids.get(i));
				}
				try (ResultSet rs = ps.executeQuery()) {
					imprimirResultados(rs);
				}
			}
		} catch (SQLException e) {
			System.out.println("Error SQL [" + e.getSQLState() + "]: " + e.getMessage());
		}
	}

	private static void imprimirResultados(ResultSet rs) throws SQLException {
		List<String> filas = new ArrayList<>();
		while (rs.next()) {
			filas.add(rs.getInt("id") + " | " + rs.getString("nia") + " | "
					+ rs.getString("nombre") + " " + rs.getString("apellidos"));
		}

		System.out.println("Filas encontradas: " + filas.size());
		int limite = Math.min(filas.size(), 5);
		for (int i = 0; i < limite; i++) {
			System.out.println("  " + filas.get(i));
		}
		if (filas.size() > limite) {
			System.out.println("  ... y " + (filas.size() - limite) + " alumnos más.");
		}
	}
}

