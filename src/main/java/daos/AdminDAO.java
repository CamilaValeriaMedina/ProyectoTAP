package daos;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.regex.Pattern;
import config.DatabaseConnection;
import model.Admin;
import java.sql.*;
import java.util.UUID;

/**
 * DAO de los administradores del sistema (tabla {@code administrators}).
 * <p>
 * Al crearse, garantiza que exista la administradora principal definida en
 * {@link #DEFAULT_ADMIN_EMAIL} con la contraseña {@link #DEFAULT_ADMIN_PASSWORD}.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class AdminDAO implements DAO<Admin> {

    // Administradora principal del sistema
    /** Nombre de la administradora principal. */
    public static final String DEFAULT_ADMIN_NAME = "Camila Medina";
    /** Correo de la administradora principal. */
    public static final String DEFAULT_ADMIN_EMAIL = "camilamedina@gmail.com";
    /** Contraseña de la administradora principal. */
    public static final String DEFAULT_ADMIN_PASSWORD = "admin666";

    private final Connection conn;
    private final ObservableList<Admin> administrators;

    /**
     * Crea el DAO, carga los administradores y asegura que exista
     * la administradora principal.
     */
    public AdminDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.administrators = FXCollections.observableArrayList();
        loadAll();
        ensureDefaultAdmin();
    }

    /**
     * Garantiza que la administradora principal exista en la base de datos
     * con el correo y la contraseña definidos arriba.
     * - Si no existe, la crea.
     * - Si ya existe pero con otra contraseña, la actualiza.
     */
    private void ensureDefaultAdmin() {
        Admin existing = null;
        for (Admin a : administrators) {
            if (a.getEmail() != null && a.getEmail().equalsIgnoreCase(DEFAULT_ADMIN_EMAIL)) {
                existing = a;
                break;
            }
        }

        if (existing == null) {
            Admin admin = new Admin(DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PASSWORD, DEFAULT_ADMIN_NAME);
            create(admin);
        } else if (!DEFAULT_ADMIN_PASSWORD.equals(existing.getPassword())) {
            existing.setPassword(DEFAULT_ADMIN_PASSWORD);
            update(existing);
        }
    }

    /** Carga todos los administradores desde la base de datos. */
    private void loadAll() {
        administrators.clear();
        String sql = "SELECT * FROM administrators";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Admin a = new Admin();
                a.setId(rs.getString("id"));
                a.setName(rs.getString("name"));
                a.setEmail(rs.getString("email"));
                a.setPassword(rs.getString("password"));
                administrators.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Admin> getAll() {
        return administrators;
    }

    @Override
    public Admin get(String id) {
        for (Admin a : administrators) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }

    @Override
    public void create(Admin a) {
        create(a, () -> {}, () -> {}, () -> {});
    }

    /**
     * Crea un administrador nuevo después de validar su email y contraseña.
     *
     * @param a         administrador a crear
     * @param success   acción que se ejecuta si se crea correctamente
     * @param fail      acción que se ejecuta si los datos no son válidos o hay un error de base de datos
     * @param emailUsed acción que se ejecuta si el email ya está registrado
     */
    public void create(Admin a, Runnable success, Runnable fail, Runnable emailUsed) {
        if (!(validateEmail(a.getEmail()) && validatePassword(a.getPassword()))) {
            System.out.println("Email o contraseña incorrectos. No se creó la cuenta: " + a.getEmail());
            fail.run();
            return;
        }

        if (emailRegistered(a)) {
            System.out.println("Administrador existente, no se pudo crear la cuenta.");
            emailUsed.run();
            return;
        }

        a.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO administrators (id, name, email, password) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, a.getId());
            pstmt.setString(2, a.getName());
            pstmt.setString(3, a.getEmail());
            pstmt.setString(4, a.getPassword());
            pstmt.executeUpdate();

            administrators.add(a);
            System.out.println("Cuenta de administrador creada: " + a.getEmail());
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(Admin a) {
        if (!administrators.contains(a)) return;
        String sql = "UPDATE administrators SET name = ?, email = ?, password = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, a.getName());
            pstmt.setString(2, a.getEmail());
            pstmt.setString(3, a.getPassword());
            pstmt.setString(4, a.getId());
            pstmt.executeUpdate();

            administrators.remove(a);
            administrators.add(a);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Admin a) {
        if (!administrators.contains(a)) return;
        String sql = "DELETE FROM administrators WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, a.getId());
            pstmt.executeUpdate();
            administrators.remove(a);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * @param a administrador a revisar
     * @return {@code true} si ya existe un administrador con el mismo email
     */
    private boolean emailRegistered(Admin a) {
        for (Admin i : administrators) {
            if (i.getEmail().equalsIgnoreCase(a.getEmail())) return true;
        }
        return false;
    }

    /**
     * @param email email a validar
     * @return {@code true} si tiene un formato de email válido
     */
    private boolean validateEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email != null && Pattern.compile(emailRegex).matcher(email).matches();
    }

    /**
     * La contraseña debe tener letras y números y entre 6 y 24 caracteres.
     *
     * @param password contraseña a validar
     * @return {@code true} si cumple los requisitos
     */
    private boolean validatePassword(String password) {
        return password != null &&
                Pattern.compile("[a-zA-Z]+").matcher(password).find() &&
                Pattern.compile("[0-9]+").matcher(password).find() &&
                password.length() >= 6 && password.length() <= 24;
    }
}