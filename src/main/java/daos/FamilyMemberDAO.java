package daos;

import model.FamilyMember;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.util.regex.Pattern;
import java.sql.*;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FamilyMemberDAO implements DAO<FamilyMember> {

    private final Connection conn;
    private final ObservableList<FamilyMember> familyMembers;

    public FamilyMemberDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.familyMembers = FXCollections.observableArrayList();
        loadAll();
    }

    private void loadAll() {
        familyMembers.clear();
        String sql = "SELECT * FROM family_members";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                FamilyMember f = new FamilyMember();
                f.setId(rs.getString("id"));
                f.setName(rs.getString("name"));
                f.setEmail(rs.getString("email"));
                f.setPassword(rs.getString("password"));

                String rawIds = rs.getString("patients_id");
                if (rawIds != null && !rawIds.isBlank()) {
                    f.setPatientsId(new ArrayList<>(Arrays.asList(rawIds.split(","))));
                }
                familyMembers.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String serializePatientsId(List<String> ids) {
        return (ids == null || ids.isEmpty()) ? "" : String.join(",", ids);
    }

    @Override
    public ObservableList<FamilyMember> getAll() {
        return familyMembers;
    }

    @Override
    public FamilyMember get(String id) {
        for (FamilyMember f : familyMembers) {
            if (f.getId().equals(id)) return f;
        }
        return null;
    }

    @Override
    public void create(FamilyMember f) {
        create(f, () -> {}, () -> {}, () -> {});
    }

    public void create(FamilyMember f, Runnable success, Runnable fail, Runnable emailUsed) {
        if (!(validateEmail(f.getEmail()) && validatePassword(f.getPassword()))) {
            fail.run();
            return;
        }

        if (emailRegistered(f)) {
            emailUsed.run();
            return;
        }

        f.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO family_members (id, name, email, password, patients_id) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, f.getId());
            pstmt.setString(2, f.getName());
            pstmt.setString(3, f.getEmail());
            pstmt.setString(4, f.getPassword());
            pstmt.setString(5, serializePatientsId(f.getPatientsId()));
            pstmt.executeUpdate();

            familyMembers.add(f);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(FamilyMember f) {
        update(f, () -> {}, () -> {});
    }

    public void update(FamilyMember f, Runnable success, Runnable fail) {
        if (!familyMembers.contains(f)) {
            fail.run();
            return;
        }

        String sql = "UPDATE family_members SET name = ?, email = ?, password = ?, patients_id = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, f.getName());
            pstmt.setString(2, f.getEmail());
            pstmt.setString(3, f.getPassword());
            pstmt.setString(4, serializePatientsId(f.getPatientsId()));
            pstmt.setString(5, f.getId());
            pstmt.executeUpdate();

            familyMembers.remove(f);
            familyMembers.add(f);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void delete(FamilyMember f) {
        if (!familyMembers.contains(f)) return;
        String sql = "DELETE FROM family_members WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, f.getId());
            pstmt.executeUpdate();
            familyMembers.remove(f);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean emailRegistered(FamilyMember f) {
        for (FamilyMember i : familyMembers) {
            if (i.getEmail().equalsIgnoreCase(f.getEmail())) return true;
        }
        return false;
    }

    private boolean validateEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email != null && Pattern.compile(emailRegex).matcher(email).matches();
    }

    private boolean validatePassword(String password) {
        return password != null &&
                Pattern.compile("[a-zA-Z]+").matcher(password).find() &&
                Pattern.compile("[0-9]+").matcher(password).find() &&
                password.length() >= 6 && password.length() <= 24;
    }
}