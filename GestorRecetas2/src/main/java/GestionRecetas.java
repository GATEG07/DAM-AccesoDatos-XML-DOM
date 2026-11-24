import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class GestionRecetas {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;

        do {
            System.out.println("***** GESTOR DE RECETAS *****");
            System.out.println("1. Mostrar recetas");
            System.out.println("2. Buscar receta por ID");
            System.out.println("3. Añadir receta");
            System.out.println("4. Modificar receta");
            System.out.println("5. Eliminar receta");
            System.out.println("6. Buscar receta por nombre");
            System.out.println("0. Salir");
            System.out.print("Seleccionar opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    mostrarRecetas();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    anadirReceta();
                    break;
                case 4:
                    modificarReceta();
                    break;
                case 5:
                    eliminarReceta();
                    break;
                case 6:
                    buscarPorNombre();
                    break;
                case 0:
                    System.out.println("Saliendo");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }

            System.out.println();

        } while (opcion != 0);

        sc.close();
    }

    public static void mostrarReceta(ResultSet rs) throws SQLException {
        Receta receta = new Receta(rs.getInt("id"), rs.getString("nombre"),
                rs.getString("categoria"), rs.getInt("tiempo_preparacion"),
                rs.getString("dificultad"), rs.getInt("raciones"));

        System.out.println("ID: " + receta.getId());
        System.out.println("Nombre: " + receta.getNombre());
        System.out.println("Categoría: " + receta.getCategoria());
        System.out.println("Tiempo: " + receta.getTiempoPreparacion() + " minutos");
        System.out.println("Dificultad: " + receta.getDificultad());
        System.out.println("Raciones: " + receta.getRaciones());
        System.out.println();
    }

    public static void mostrarRecetas() {
        String sql = "SELECT * FROM recetas";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement pstmt = con.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                mostrarReceta(rs);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void buscarPorId() {
        System.out.print("ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "SELECT * FROM recetas WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    mostrarReceta(rs);
                } else {
                    System.out.println("Receta no encontrada.");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void anadirReceta() {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Categoría: ");
        String categoria = sc.nextLine();

        System.out.print("Tiempo de preparación: ");
        int tiempo = sc.nextInt();
        sc.nextLine();

        System.out.print("Dificultad: ");
        String dificultad = sc.nextLine();

        System.out.print("Raciones: ");
        int raciones = sc.nextInt();
        sc.nextLine();

        String sql = "INSERT INTO recetas (nombre, categoria, tiempo_preparacion, dificultad, raciones) VALUES (?, ?, ?, ?, ?)";
        String sqlEstadisticas = "UPDATE estadisticas SET total_recetas = total_recetas + 1 WHERE id = 1";

        try (Connection con = ConexionBD.conectar()) {

            // Desactivamos autocommit para realizar las dos operaciones juntas
            con.setAutoCommit(false);

            try (PreparedStatement pstmt = con.prepareStatement(sql);
                 PreparedStatement estadisticas = con.prepareStatement(sqlEstadisticas)) {

                pstmt.setString(1, nombre);
                pstmt.setString(2, categoria);
                pstmt.setInt(3, tiempo);
                pstmt.setString(4, dificultad);
                pstmt.setInt(5, raciones);

                int filas = pstmt.executeUpdate();
                int total = estadisticas.executeUpdate();

                if (filas == 1 && total == 1) {
                    con.commit();
                    System.out.println("Receta añadida. Transacción confirmada.");
                } else {
                    con.rollback();
                    System.out.println("Transacción cancelada.");
                }

            } catch (SQLException e) {
                System.out.println(e.getMessage());

                // Si ocurre un error, deshacemos los cambios antes de cerrar la conexión
                con.rollback();
                System.out.println("Transacción cancelada.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void modificarReceta() {
        System.out.print("ID: ");
        int id = sc.nextInt();

        System.out.print("Nuevo tiempo: ");
        int tiempo = sc.nextInt();

        System.out.print("Nuevas raciones: ");
        int raciones = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE recetas SET tiempo_preparacion = ?, raciones = ? WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, tiempo);
            pstmt.setInt(2, raciones);
            pstmt.setInt(3, id);

            int filas = pstmt.executeUpdate();

            if (filas > 0) {
                System.out.println("Receta modificada.");
            } else {
                System.out.println("No se ha modificado ninguna receta.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void eliminarReceta() {
        System.out.print("ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM recetas WHERE id = ?";
        String sqlEstadisticas = "UPDATE estadisticas SET total_recetas = total_recetas - 1 WHERE id = 1";

        try (Connection con = ConexionBD.conectar()) {

            con.setAutoCommit(false);

            try (PreparedStatement pstmt = con.prepareStatement(sql);
                 PreparedStatement estadisticas = con.prepareStatement(sqlEstadisticas)) {

                pstmt.setInt(1, id);

                int filas = pstmt.executeUpdate();

                if (filas == 0) {
                    con.rollback();
                    System.out.println("Receta no encontrada.");

                } else if (estadisticas.executeUpdate() == 1) {
                    con.commit();
                    System.out.println("Receta eliminada.");

                } else {
                    con.rollback();
                    System.out.println("Transacción cancelada.");
                }

            } catch (SQLException e) {
                System.out.println(e.getMessage());
                con.rollback();
                System.out.println("Transacción cancelada.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void buscarPorNombre() {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        String sql = "{CALL buscarReceta(?)}";

        // Ejecutamos el procedimiento almacenado de la profesora
        try (Connection con = ConexionBD.conectar();
             CallableStatement cstmt = con.prepareCall(sql)) {

            cstmt.setString(1, nombre);

            try (ResultSet rs = cstmt.executeQuery()) {

                boolean encontrada = false;

                while (rs.next()) {
                    mostrarReceta(rs);
                    encontrada = true;
                }

                if (!encontrada) {
                    System.out.println("Receta no encontrada.");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
