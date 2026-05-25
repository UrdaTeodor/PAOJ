package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.Workout;

public class WorkoutRepository {

    public void create(Workout workout) {
        String sql = "INSERT INTO workouts(member_id, workout_date, duration_min, notes) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, workout.getMemberId());
            stmt.setString(2, workout.getWorkoutDate().toString());
            stmt.setInt(3, workout.getDurationMin());
            stmt.setString(4, workout.getNotes());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Workout> findAll() {
        List<Workout> workouts = new ArrayList<>();
        String sql = "SELECT * FROM workouts";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                workouts.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return workouts;
    }

    public List<Workout> findByMemberId(int memberId) {
        List<Workout> workouts = new ArrayList<>();
        String sql = "SELECT * FROM workouts WHERE member_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    workouts.add(map(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return workouts;
    }

    public Workout findById(int id) {
        String sql = "SELECT * FROM workouts WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public void update(Workout workout) {
        String sql = "UPDATE workouts SET workout_date = ?, duration_min = ?, notes = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, workout.getWorkoutDate().toString());
            stmt.setInt(2, workout.getDurationMin());
            stmt.setString(3, workout.getNotes());
            stmt.setInt(4, workout.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM workouts WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Workout map(ResultSet rs) throws SQLException {
        return new Workout(
                rs.getInt("id"),
                rs.getInt("member_id"),
                LocalDate.parse(rs.getString("workout_date")),
                rs.getInt("duration_min"),
                rs.getString("notes")
        );
    }
}
