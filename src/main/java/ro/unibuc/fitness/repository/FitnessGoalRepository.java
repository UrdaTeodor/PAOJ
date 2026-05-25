package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.FitnessGoal;
import ro.unibuc.fitness.model.GoalStatus;
import ro.unibuc.fitness.model.GoalType;

public class FitnessGoalRepository {

    public void create(FitnessGoal goal) {
        String sql = "INSERT INTO goals(member_id, goal_type, target_value, deadline, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, goal.getMemberId());
            stmt.setString(2, goal.getGoalType().name());
            stmt.setDouble(3, goal.getTargetValue());
            stmt.setString(4, goal.getDeadline().toString());
            stmt.setString(5, goal.getStatus().name());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<FitnessGoal> findAll() {
        List<FitnessGoal> goals = new ArrayList<>();
        String sql = "SELECT * FROM goals";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                goals.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return goals;
    }

    public List<FitnessGoal> findByMemberId(int memberId) {
        List<FitnessGoal> goals = new ArrayList<>();
        String sql = "SELECT * FROM goals WHERE member_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    goals.add(map(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return goals;
    }

    public FitnessGoal findById(int id) {
        String sql = "SELECT * FROM goals WHERE id = ?";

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

    public void updateStatus(int goalId, GoalStatus newStatus) {
        String sql = "UPDATE goals SET status = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setInt(2, goalId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM goals WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private FitnessGoal map(ResultSet rs) throws SQLException {
        return new FitnessGoal(
                rs.getInt("id"),
                rs.getInt("member_id"),
                GoalType.valueOf(rs.getString("goal_type")),
                rs.getDouble("target_value"),
                LocalDate.parse(rs.getString("deadline")),
                GoalStatus.valueOf(rs.getString("status"))
        );
    }
}
