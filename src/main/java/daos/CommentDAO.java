package daos;

import model.Comment;
import model.Doctor;
import model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import config.DatabaseConnection;
import java.sql.*;
import java.util.UUID;

public class CommentDAO implements DAO<Comment> {

    private final Connection conn;
    private final ObservableList<Comment> comments;
    private final Doctor doctor;
    private final Patient patient;

    public CommentDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.comments = FXCollections.observableArrayList();
        this.doctor = null;
        this.patient = null;
        loadAll();
    }

    public CommentDAO(Doctor doctor) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.comments = FXCollections.observableArrayList();
        this.doctor = doctor;
        this.patient = null;
        loadAll();
    }

    public CommentDAO(Patient patient) {
        this.conn = DatabaseConnection.getInstance().getConnection();
        this.comments = FXCollections.observableArrayList();
        this.patient = patient;
        this.doctor = null;
        loadAll();
    }

    private void loadAll() {
        comments.clear();
        String sql;
        if (doctor != null) sql = "SELECT * FROM comments WHERE doctor_id = ?";
        else if (patient != null) sql = "SELECT * FROM comments WHERE patient_id = ?";
        else sql = "SELECT * FROM comments";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (doctor != null) pstmt.setString(1, doctor.getId());
            else if (patient != null) pstmt.setString(1, patient.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Comment c = new Comment();
                    c.setId(rs.getString("id"));
                    c.setPatientId(rs.getString("patient_id"));
                    c.setDoctorId(rs.getString("doctor_id"));
                    c.setTitle(rs.getString("title"));
                    c.setContent(rs.getString("content"));
                    c.setFromAlert(rs.getBoolean("from_alert"));
                    c.setDate(rs.getString("date"));
                    c.setTime(rs.getString("time"));
                    comments.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ObservableList<Comment> getAll() {
        return comments;
    }

    @Override
    public Comment get(String id) {
        for (Comment c : comments) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    @Override
    public void create(Comment c) {
        create(c, () -> {}, () -> {});
    }

    public void create(Comment c, Runnable success, Runnable fail) {
        c.setId(UUID.randomUUID().toString());
        String sql = "INSERT INTO comments (id, patient_id, doctor_id, title, content, from_alert, date, time) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getId());
            pstmt.setString(2, c.getPatientId());
            pstmt.setString(3, c.getDoctorId());
            pstmt.setString(4, c.getTitle());
            pstmt.setString(5, c.getContent());
            pstmt.setBoolean(6, c.isFromAlert());
            pstmt.setString(7, c.getDate());
            pstmt.setString(8, c.getTime());
            pstmt.executeUpdate();

            comments.add(c);
            success.run();
        } catch (SQLException e) {
            e.printStackTrace();
            fail.run();
        }
    }

    @Override
    public void update(Comment c) {
        String sql = "UPDATE comments SET title = ?, content = ?, from_alert = ?, date = ?, time = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getTitle());
            pstmt.setString(2, c.getContent());
            pstmt.setBoolean(3, c.isFromAlert());
            pstmt.setString(4, c.getDate());
            pstmt.setString(5, c.getTime());
            pstmt.setString(6, c.getId());
            pstmt.executeUpdate();

            comments.remove(c);
            comments.add(c);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Comment c) {
        String sql = "DELETE FROM comments WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getId());
            pstmt.executeUpdate();
            comments.remove(c);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}