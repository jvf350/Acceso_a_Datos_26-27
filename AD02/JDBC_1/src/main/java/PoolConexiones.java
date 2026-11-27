import java.sql.Connection;
import java.sql.SQLException;
import org.apache.commons.dbcp2.BasicDataSource;

/**
 * Pool de conexiones con Apache Commons DBCP2.
 *
 * Se crea un único pool (atributo static) para toda la aplicación.
 * Antes de pedir conexiones hay que configurarlo con crearPool(...).
 *
 * @author jm
 */
public class PoolConexiones {

    private static BasicDataSource pool;

    // Evitamos que se creen instancias
    private PoolConexiones() {
    }

    /**
     * Crea y configura el pool la primera vez que se llama.
     * Si ya existe, devuelve el mismo pool (no crea otro).
     */
    public static BasicDataSource crearPool(String url, String usuario, String password) {

        if (pool == null) {
            pool = new BasicDataSource();
            pool.setUrl(url);
            pool.setUsername(usuario);
            pool.setPassword(password);
            pool.setInitialSize(3);     // conexiones que se abren al arrancar
            pool.setMinIdle(3);         // mínimo de conexiones libres
            pool.setMaxIdle(8);         // máximo de conexiones libres
            pool.setMaxTotal(8);        // máximo de conexiones a la vez (en uso + libres)
            pool.setPoolPreparedStatements(true);       // necesario para que tenga efecto la línea siguiente
            pool.setMaxOpenPreparedStatements(100);
        }
        return pool;
    }

    /**
     * Devuelve el pool ya creado con crearPool(...).
     */
    public static BasicDataSource getDataSource() {

        if (pool == null) {
            throw new IllegalStateException("El pool no está creado: llama antes a PoolConexiones.crearPool(...)");
        }
        return pool;
    }

    /**
     * Pide una conexión al pool. Al cerrarla (close() o try-with-resources)
     * NO se cierra la conexión con MySQL: se devuelve al pool para reutilizarla.
     */
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /**
     * Cierra el pool y todas sus conexiones reales con la base de datos.
     * Se llama una sola vez, al terminar la aplicación.
     */
    public static void cerrarPool() {

        if (pool != null) {
            try {
                pool.close();
            } catch (SQLException e) {
                System.err.println("Error cerrando el pool: " + e.getMessage());
            }
            pool = null;
        }
    }
}