import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String SERVIDOR = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DATOS = "recetario";
    private static final String URL = "jdbc:mysql://" + SERVIDOR + ":" + PUERTO + "/" + BASE_DATOS;

    private static final String USUARIO = "root";
    private static final String CONTRASENA = "root";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    public static void main(String[] args) {
        // Establecemos la conexion con la base de datos
        try (Connection conexion = conectar()) {
            System.out.println("Conexión establecida correctamente");
        } catch (SQLException e) {
            System.out.println("No ha sido posible establecer la conexion");
            System.out.println(e.getMessage());
        }
    }
}
