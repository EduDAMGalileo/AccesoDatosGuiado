package basesDatos.consultasPreparadas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import basesDatos.conexion.Bd;


public class PreparadaVsNoPreparada {

	public static void main(String[] args) {
		try (Scanner sc = new Scanner(System.in)) {

			while (true) {
				String apellido = elegirDato(sc);
				if (apellido == null) {
					System.out.println("Programa finalizado.");
					break;
				}

				int opcionConsulta = elegirConsulta(sc, apellido);
				if (opcionConsulta == 0) {
					continue;
				}

				if (opcionConsulta == 1 || opcionConsulta == 3) {
					ejecutarYMostrar("VULNERABLE (Statement)", apellido, true);
				}
				if (opcionConsulta == 2 || opcionConsulta == 3) {
					ejecutarYMostrar("CORRECTA (PreparedStatement)", apellido, false);
				}
			}
		}
	}

	private static String elegirDato(Scanner sc) {
		while (true) {
			System.out.println("\n=========================================");
			System.out.println(" PASO 1: Elige el apellido a buscar");
			System.out.println("=========================================");
			System.out.println(" 1. Cuesta Rojo   (dato normal)");
			System.out.println(" 2. ' OR '1'='1   (ataque SQL Injection)");
			System.out.println(" 3. O'Donnell     (apellido real con comilla)");
			System.out.println(" 4. Escribir otro apellido por teclado");
			System.out.println(" 0. Salir");
			System.out.print("Opción: ");

			String opcion = sc.nextLine().trim();
			switch (opcion) {
			case "1": return "Cuesta Rojo";
			case "2": return "' OR '1'='1";
			case "3": return "O'Donnell";
			case "4":
				System.out.print("Introduce el apellido: ");
				return sc.nextLine();
			case "0": return null;
			default:
				System.out.println("Opción no válida. Elige entre 0 y 4.");
			}
		}
	}

	private static int elegirConsulta(Scanner sc, String apellido) {
		while (true) {
			System.out.println("\n-----------------------------------------");
			System.out.println(" PASO 2: ¿Qué consulta usas con [" + apellido + "]?");
			System.out.println("-----------------------------------------");
			System.out.println(" 1. Versión VULNERABLE (Statement concatenado)");
			System.out.println(" 2. Versión CORRECTA   (PreparedStatement)");
			System.out.println(" 3. Probar LAS DOS para comparar");
			System.out.println(" 0. Volver a elegir dato");
			System.out.print("Opción: ");

			String opcion = sc.nextLine().trim();
			switch (opcion) {
			case "1": return 1;
			case "2": return 2;
			case "3": return 3;
			case "0": return 0;
			default:
				System.out.println("Opción no válida. Elige entre 0 y 3.");
			}
		}
	}

	private static void ejecutarYMostrar(String titulo, String apellido, boolean vulnerable) {
		System.out.println("\n>>> Ejecutando " + titulo + " <<<");

		if (vulnerable) {
			System.out.println("SQL literal : SELECT id, nia, nombre, apellidos FROM alumno WHERE apellidos = '"
					+ apellido + "'");
		} else {
			System.out.println("SQL preparado: SELECT id, nia, nombre, apellidos FROM alumno WHERE apellidos = ?  [parámetro: "
					+ apellido + "]");
		}

		try {
			List<String> resultados = vulnerable
					? buscarVulnerable(apellido)
							: buscarSegura(apellido);

			System.out.println("Filas encontradas: " + resultados.size());

			int limite = Math.min(resultados.size(), 10);
			for (int i = 0; i < limite; i++) {
				System.out.println("  - " + resultados.get(i));
			}
			if (resultados.size() > limite) {
				System.out.println("  ... y " + (resultados.size() - limite) + " alumnos más.");
			}

		} catch (SQLException e) {
			// Usamos System.out para que no se desordenen los mensajes con el menú en Eclipse
			System.out.println("ERROR CAPTURADO [" + e.getSQLState() + "]: " + e.getMessage());
		}
	}

	private static List<String> buscarVulnerable(String apellido) throws SQLException {
		String sql = "SELECT id, nia, nombre, apellidos FROM alumno WHERE apellidos = '" + apellido + "'";
		List<String> filas = new ArrayList<>();

		try (Connection cn = Bd.conexion()) {
			cn.setReadOnly(true);
			try (Statement st = cn.createStatement();
					ResultSet rs = st.executeQuery(sql)) {

				while (rs.next()) {
					filas.add(formatearFila(rs));
				}
			}
		}
		return filas;
	}

	private static List<String> buscarSegura(String apellido) throws SQLException {
		String sql = "SELECT id, nia, nombre, apellidos FROM alumno WHERE apellidos = ?";
		List<String> filas = new ArrayList<>();

		try (Connection cn = Bd.conexion()) {
			cn.setReadOnly(true);
			try (PreparedStatement ps = cn.prepareStatement(sql)) {
				ps.setString(1, apellido);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						filas.add(formatearFila(rs));
					}
				}
			}
		}
		return filas;
	}

	private static String formatearFila(ResultSet rs) throws SQLException {
		return rs.getInt("id") + " | " + rs.getString("nia") + " | "
				+ rs.getString("nombre") + " " + rs.getString("apellidos");
	}
}