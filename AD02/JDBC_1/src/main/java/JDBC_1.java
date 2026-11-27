import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import org.apache.commons.dbcp2.BasicDataSource;

public class JDBC_1 {

    public static void conectaBd() throws SQLException {

        ResultSet rs = null;
        //String prueba;

        // Declaración/Inicialización flujo entrada:
        InputStream entrada = null;
        // Definición del objeto Properties:
        Properties config = null;
        // Creación del objeto mediante constructor:
        config = new Properties();

        // Carga de las propiedades que componen la url de la BD
        // Controlar potenciales excepciones/errores.
        /*try {
            entrada = new FileInputStream("urlBD.properties");
            config.load(entrada);
        } catch (FileNotFoundException fnfex) {
            System.err.println("Fichero de configuración perdido.");
            System.err.println(fnfex.getMessage());
        } catch (IOException ioex) {
            System.err.println("Error accediendo al fichero de configuración.");
            System.err.println(ioex.getMessage());
        }

        try (
                //Connection con = DriverManager.getConnection(config.getProperty("connector"), config);
                //prueba = config.getProperty("connector/dbengine").toString;
                Connection con = DriverManager.getConnection(config.getProperty("db.connector/dbengine"), config);
                //Connection con = DriverManager.getConnection(config.getProperty ("db.connector/dbengine").toString(), config);
                PreparedStatement Consulta = con.prepareStatement("SELECT * FROM departamentos");
        ) {
            rs = Consulta.executeQuery();
            while (rs.next()) {
                System.out.printf("%2d %-15s %s\n", rs.getInt(1),
                        rs.getString("dnombre"), rs.getString(3));
            }
            System.out.println("\nTabla 'departamentos' consultada correctamente");
        } catch (SQLException e) {
            muestraErrorSQL(e);
        }*/


        // Otra alternativa: usando un POOL de conexiones (PoolConexiones.java)

        Properties p = new Properties();

        try (InputStream in = new FileInputStream("urlBD.properties")) {
            p.load(in);
        } catch (FileNotFoundException fEx) {
            System.err.println("Fichero de configuración perdido.");
            fEx.printStackTrace();
        } catch (IOException ioEx) {
            System.err.println("Error accediendo al fichero de configuración.");
            ioEx.printStackTrace();
        }

        String url = String.format("%s%s:%s/%s",
                p.getProperty("db.driverPrefix"),   // jdbc:mysql://
                p.getProperty("db.host"),           // localhost
                p.getProperty("db.port"),           // 3306
                p.getProperty("db.name"));          // consultorait

        // 1. Se crea y configura el pool UNA sola vez (en lugar de DriverManager)
        PoolConexiones.crearPool(url, p.getProperty("db.user"), p.getProperty("db.password"));

        // 2. Se pide una conexión al pool. Al cerrarse (try-with-resources)
        //    no se cierra con MySQL: vuelve al pool para reutilizarla
        try (Connection con = PoolConexiones.getConnection();
             PreparedStatement st = con.prepareStatement("SELECT * FROM departamentos");
             ResultSet rs1 = st.executeQuery()) {

            while (rs1.next()) {
                System.out.printf("%2d %-15s %s%n",
                        rs1.getInt(1), rs1.getString("dnombre"), rs1.getString(3));
            }
            System.out.println("\nTabla 'departamentos' consultada correctamente");
            muestraEstadoPool("Con la conexión en uso");
        } catch (SQLException e) {
            muestraErrorSQL(e);
        }

        muestraEstadoPool("Después de cerrar la conexión (ha vuelto al pool)");
    }


    /**
     * Muestra cuántas conexiones del pool están en uso y cuántas libres.
     */
    public static void muestraEstadoPool(String momento) {

        BasicDataSource pool = PoolConexiones.getDataSource();
        System.out.printf("%n[Pool] %s -> activas: %d, libres: %d%n",
                momento, pool.getNumActive(), pool.getNumIdle());
    }


    /**
     *
     * @param args
     * @throws SQLException
     */
    public static void main(String[] args) throws SQLException {

        conectaBd();

        // 3. Al terminar la aplicación se cierra el pool (y sus conexiones reales)
        PoolConexiones.cerrarPool();
    }


    public static void muestraErrorSQL(SQLException e) {

        System.err.println("SQL ERROR mensaje: " + e.getMessage());
        System.err.println("SQL Estado: " + e.getSQLState());
        System.err.println("SQL código específico: " + e.getErrorCode());
    }

}

