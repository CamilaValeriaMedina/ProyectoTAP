package daos;

import model.Doctor;
import model.DoctorAccountRequest;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.util.regex.Pattern;
import java.sql.*;
import java.util.UUID;

/**
 * DAO de las solicitudes de cuenta de médico (tabla {@code doctor_account_requests}).
 * <p>
 * Cuando un médico se registra, se crea una solicitud que el administrador
 * debe aprobar o rechazar desde su panel.
 *
 * @author Camila Medina
 * @version 1.1
 */
public class DoctorAccountRequestDAO implements DAO<DoctorAccountRequest> {

    private final Connection conn;
    private final ObservableList<DoctorAccountRequest> requests;
    private final ObservableList<Doctor> doctors;

    /**
     * Crea el DAO y carga las solicitudes existentes.
     *
     * @param doctors lista de médicos registrados (para evitar emails repetidos)
     */
    public DoctorAccountRequestDAO(ObservableList<Doctor> doctors) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.doctors = doctors;
        this.requests = FXCollections.observableArrayList();
        loadAll();
    }

    /** Carga todas las solicitudes desde la base de datos. */
    private void loadAll() {
        requests.clear();
        String sql = "SELECT * FROM doctor_account_requests";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                DoctorAccountRequest req = new DoctorAccountRequest();
                req.setId(rs.getString("id"));
                req.setName(rs.getString("name"));
                req.setEmail(rs.getString("email"));
                req.setPassword(rs.getString("password"));
                req.setSpecialty(rs.getString("specialty"));
                req.setLicenseNumber(rs.getString("license_number"));
                requests.add(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Vuelve a leer la tabla doctor_account_requests y sincroniza la lista:
     * agrega las solicitudes nuevas y quita las que ya no existen.
     * Así la bandeja del administrador muestra también las solicitudes
     * hechas desde otra sesión o computadora.
     */
    public void refresh() {
        String sql = "SELECT * FROM doctor_account_requests";
        java.util.List<DoctorAccountRequest> fromDb = new java.util.ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                DoctorAccountRequest req = new DoctorAccountRequest();
                req.setId(rs.getString("id"));
                req.setName(rs.getString("name"));
                req.setEmail(rs.getString("email"));
                req.setPassword(rs.getString("password"));
                req.setSpecialty(rs.getString("specialty"));
                req.setLicenseNumber(rs.getString("license_number"));
                fromDb.add(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        // quitar las que ya no están en la base de datos
        requests.removeIf(r -> !fromDb.contains(r));
        // agregar las nuevas
        for (DoctorAccountRequest r : fromDb) {
            if (!requests.contains(r)) requests.add(r);
        }
    }

    @Override
    public ObservableList<DoctorAccountRequest> getAll() {
        return requests;
    }

    @Override
    public DoctorAccountRequest get(String id) {
        for (DoctorAccountRequest request : requests) {
            if (request.getId().equals(id)) return request;
        }
        return null;
    }

    @Override
    public void create(DoctorAccountRequest request) {
        create(request, () -> {}, () -> {}, () -> {});
    }

    /**
     * Crea una solicitud nueva después de validar su email y contraseña.
     *
     * @param request   solicitud a crear
     * @param success   acción que se ejecuta si se crea correctamente
     * @param fail      acción que se ejecuta si los datos no son válidos o hay un error de base de datos
     * @param emailUsed acción que se ejecuta si el email ya pertenece a un médico o a otra solicitud
     */
    public void create(DoctorAccountRequest request, Runnable success, Runnable fail, Runnable emailUsed) {
        if (!(validateEmail(request.getEmail()) && validatePassword(request.getPassword()))) {
            fail.run();
            return;
        }

        if (emailRegistered(request.getEmail())) {
            emailUsed.run();
            return;
        }

        request.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO doctor_account_requests (id, name, email, password, specialty, license_number) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, request.getId());
            pstmt.setString(2, request.getName());
            pstmt.setString(3, request.getEmail());
            pstmt.setString(4, request.getPassword());
            pstmt.setString(5, request.getSpecialty());
            pstmt.setString(6, request.getLicenseNumber());
            pstmt.executeUpdate();

            requests.add(request);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(DoctorAccountRequest request) {
        if (!requests.contains(request)) return;
        String sql = "UPDATE doctor_account_requests SET name = ?, email = ?, password = ?, specialty = ?, license_number = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, request.getName());
            pstmt.setString(2, request.getEmail());
            pstmt.setString(3, request.getPassword());
            pstmt.setString(4, request.getSpecialty());
            pstmt.setString(5, request.getLicenseNumber());
            pstmt.setString(6, request.getId());
            pstmt.executeUpdate();

            requests.remove(request);
            requests.add(request);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(DoctorAccountRequest request) {
        if (!requests.contains(request)) return;
        String sql = "DELETE FROM doctor_account_requests WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, request.getId());
            pstmt.executeUpdate();
            requests.remove(request);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * @param email email a revisar
     * @return {@code true} si ya lo usa un médico o una solicitud pendiente
     */
    private boolean emailRegistered(String email) {
        for (Doctor i : doctors) {
            if (i.getEmail() != null && i.getEmail().equalsIgnoreCase(email)) return true;
        }
        for (DoctorAccountRequest i : requests) {
            if (i.getEmail() != null && i.getEmail().equalsIgnoreCase(email)) return true;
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
