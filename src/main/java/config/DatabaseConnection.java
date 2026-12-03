package config;

import javafx.collections.ObservableList;
import model.Metric;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión única a la base de datos MySQL (patrón Singleton).
 * <p>
 * Todas las clases DAO obtienen la conexión con
 * {@code DatabaseConnection.getInstance().getConnection()}.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    /** Lista compartida de mediciones usada por {@link model.RecentMetrics}. */
    public ObservableList<Metric> metrics;
    private Connection connection;

    private static final String URL = "jdbc:mysql://localhost:3306/consultas_medicas_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Spidey06";

    /** Abre la conexión con MySQL. Es privado para obligar a usar {@link #getInstance()}. */
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("No se pudo conectar a MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Devuelve la instancia única. Si no existe, o si la conexión está cerrada
     * o falló, crea una nueva.
     *
     * @return la instancia de la conexión
     */
    public static synchronized DatabaseConnection getInstance() {
        try {
            if (instance == null
                    || instance.getConnection() == null
                    || instance.getConnection().isClosed()) {
                instance = new DatabaseConnection();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return instance;
    }

    /**
     * @return la conexión JDBC, o {@code null} si no se pudo conectar
     */
    public Connection getConnection() {
        return connection;
    }
}

