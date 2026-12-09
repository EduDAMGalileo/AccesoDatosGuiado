package ejercicios.cuaderno0_2;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Ej07 {
    public static void main(String[] args) throws IOException, SQLException {
        Properties cfg = new Properties();
        // Con un Reader en UTF-8, no con un flujo de bytes (capítulo 5)
        try (Reader r = Files.newBufferedReader(Path.of("cine.properties"), StandardCharsets.UTF_8)) {
            cfg.load(r);
        }
        String url = cfg.getProperty("bd.url");
        String usuario = cfg.getProperty("bd.usuario");
        String clave = cfg.getProperty("bd.clave");

        System.out.println("URL: " + url);
        System.out.println("Usuario: " + usuario);
        // nunca se imprime y tampoco es buena práctica esta, es simplemente por ver si lo lee
        System.out.println("Clave: " + "*".repeat(clave.length()));

        try (Connection cn = DriverManager.getConnection(url, usuario, clave)) {
            System.out.println("Conectado");
        }
    }
}
