package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.Achievement;

public class AchievementRepository {

    public void create(Achievement achievement) {
        String sql = "INSERT INTO achievements(member_id, title, awarded_date) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, achievement.getMemberId());
            stmt.setString(2, achievement.getTitle());
            stmt.setString(3, achievement.getAwardedDate().toString());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Achievement> findAll() {
        List<Achievement> result = new ArrayList<>();
        String sql = "SELECT * FROM achievements";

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

    public List<Achievement> findByMemberId(int memberId) {
        List<Achievement> result = new ArrayList<>();
        String sql = "SELECT * FROM achievements WHERE member_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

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
        String sql = "DELETE FROM achievements WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Achievement map(ResultSet rs) throws SQLException {
        return new Achievement(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getString("title"),
                LocalDate.parse(rs.getString("awarded_date"))
        );
    }
}
