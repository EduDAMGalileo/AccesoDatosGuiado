package ejercicios.cuaderno2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import basesDatos.conexion.Configuracion;
import basesDatos.conexion.Configuracion.ConfiguracionInvalidaException;

public class RestaurarBd {

    // Copia 'db.restaurar.plantilla' como 'db.restaurar' (no subir 'db.restaurar' a Git)
    private static final String FICHERO_CONFIG = "db.restaurarRodadura";
    private static final String SCRIPT_POR_DEFECTO = Path.of("recursos", "rodadura.sql").toString();
    private static final String PERMISOS_POR_DEFECTO = Path.of("recursos", "permisosRodadura.sql").toString();

    public static void main(String[] args) {
        try {
            Configuracion cfg = new Configuracion(FICHERO_CONFIG);

            String url = cfg.obligatorio("bd.url");
            String usuario = cfg.obligatorio("bd.usuario");
            String clave = cfg.obligatorio("bd.clave");
            String rutaScript = (args.length > 0) ? args[0] : cfg.opcional("bd.script", SCRIPT_POR_DEFECTO);
            String rutaPermisos = cfg.opcional("bd.permisos", PERMISOS_POR_DEFECTO);

            Path ficheroScript = Path.of(rutaScript);
            if (!Files.exists(ficheroScript)) {
                System.err.println("No se encuentra el script en: " + ficheroScript.toAbsolutePath());
                return;
            }

            Path ficheroPermisos = Path.of(rutaPermisos);
            if (!Files.exists(ficheroPermisos)) {
                System.err.println("No se encuentra el script de permisos en: " + ficheroPermisos.toAbsolutePath());
                return;
            }

            String sqlDatos = Files.readString(ficheroScript);
            String sqlPermisos = Files.readString(ficheroPermisos);

            System.out.println("Restaurando '" + ficheroScript + "' y aplicando '" + ficheroPermisos + 
            		"' como '" + usuario + "'...");

            try (Connection cn = DriverManager.getConnection(url, usuario, clave)) {
                cn.setAutoCommit(false);

                try (Statement st = cn.createStatement()) {
                    st.execute(sqlDatos);
                    st.execute(sqlPermisos);
                    cn.commit();
                    System.out.println("¡Base de datos restaurada y permisos aplicados correctamente!");

                } catch (SQLException e) {
                    cn.rollback();
                    System.err.println("El script falló [" + e.getSQLState() + "]: " + e.getMessage());
                    System.err.println("Se ha hecho rollback: no se han quedado cambios a medias.");
                }
            }

        } catch (ConfiguracionInvalidaException e) {
            System.err.println("Error de configuración: " + e.getMessage());
            System.err.println("Recuerda copiar 'db.restaurar.plantilla' como '" + FICHERO_CONFIG + "' con tus datos.");
        } catch (IOException e) {
            System.err.println("No se pudo leer alguno de los ficheros SQL: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error conectando con PostgreSQL: " + e.getMessage());
        }
    }
}