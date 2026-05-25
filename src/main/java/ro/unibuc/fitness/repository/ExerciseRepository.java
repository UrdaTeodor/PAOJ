package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.Exercise;
import ro.unibuc.fitness.model.ExerciseType;
import ro.unibuc.fitness.model.MuscleGroup;

public class ExerciseRepository {

    public void create(Exercise exercise) {
        String sql = "INSERT INTO exercises(name, muscle_group, exercise_type) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, exercise.getName());
            stmt.setString(2, exercise.getMuscleGroup().name());
            stmt.setString(3, exercise.getExerciseType().name());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Exercise> findAll() {
        List<Exercise> exercises = new ArrayList<>();
        String sql = "SELECT * FROM exercises";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                exercises.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return exercises;
    }

    public Exercise findById(int id) {
        String sql = "SELECT * FROM exercises WHERE id = ?";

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

    public void update(Exercise exercise) {
        String sql = "UPDATE exercises SET name = ?, muscle_group = ?, exercise_type = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, exercise.getName());
            stmt.setString(2, exercise.getMuscleGroup().name());
            stmt.setString(3, exercise.getExerciseType().name());
            stmt.setInt(4, exercise.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM exercises WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Exercise map(ResultSet rs) throws SQLException {
        return new Exercise(
                rs.getInt("id"),
                rs.getString("name"),
                MuscleGroup.valueOf(rs.getString("muscle_group")),
                ExerciseType.valueOf(rs.getString("exercise_type"))
        );
    }
}
