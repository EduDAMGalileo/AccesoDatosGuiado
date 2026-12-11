package ejercicios.cuaderno2;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Entrega conexiones a la base del cine. La configuración se lee
 *  una sola vez, del fichero cine.properties de la raíz del proyecto. */
public final class Bd {

	private static final Properties CFG = new Properties();

	static {
		try (Reader r = Files.newBufferedReader(Path.of("rodadura.properties"),
				StandardCharsets.UTF_8)) {
			CFG.load(r);
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo leer rodadura.properties", e);
		}
	}

	private Bd() { 
		
	}

	public static Connection conexion() throws SQLException {
		//System.out.println("conectando a: " + CFG.getProperty("bd.url") + CFG.getProperty("bd.usuario") + CFG.getProperty("bd.clave"));
		return DriverManager.getConnection(
				CFG.getProperty("bd.url"),
				CFG.getProperty("bd.usuario"),
				CFG.getProperty("bd.clave"));
	}
}
