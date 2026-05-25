package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.WorkoutExercise;

public class WorkoutExerciseRepository {

    public void create(WorkoutExercise we) {
        String sql = "INSERT INTO workout_exercises(workout_id, exercise_id, sets, reps, weight_kg) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, we.getWorkoutId());
            stmt.setInt(2, we.getExerciseId());
            stmt.setInt(3, we.getSets());
            stmt.setInt(4, we.getReps());

            if (we.getWeightKg() == null) {
                stmt.setNull(5, Types.REAL);
            } else {
                stmt.setDouble(5, we.getWeightKg());
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<WorkoutExercise> findAll() {
        List<WorkoutExercise> result = new ArrayList<>();
        String sql = "SELECT * FROM workout_exercises";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public List<WorkoutExercise> findByWorkoutId(int workoutId) {
        List<WorkoutExercise> result = new ArrayList<>();
        String sql = "SELECT * FROM workout_exercises WHERE workout_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, workoutId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public void delete(int id) {
        String sql = "DELETE FROM workout_exercises WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private WorkoutExercise map(ResultSet rs) throws SQLException {
        Double weight = (Double) rs.getObject("weight_kg");
        return new WorkoutExercise(
                rs.getInt("id"),
                rs.getInt("workout_id"),
                rs.getInt("exercise_id"),
                rs.getInt("sets"),
                rs.getInt("reps"),
                weight
        );
    }
}
