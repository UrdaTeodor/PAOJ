package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.NutritionLog;

public class NutritionLogRepository {

    public void create(NutritionLog log) {
        String sql = "INSERT INTO nutrition_logs(member_id, log_date, calories, protein_g, carbs_g, fats_g) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, log.getMemberId());
            stmt.setString(2, log.getLogDate().toString());
            stmt.setInt(3, log.getCalories());

            setNullableDouble(stmt, 4, log.getProteinG());
            setNullableDouble(stmt, 5, log.getCarbsG());
            setNullableDouble(stmt, 6, log.getFatsG());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<NutritionLog> findAll() {
        List<NutritionLog> result = new ArrayList<>();
        String sql = "SELECT * FROM nutrition_logs";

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

    public List<NutritionLog> findByMemberId(int memberId) {
        List<NutritionLog> result = new ArrayList<>();
        String sql = "SELECT * FROM nutrition_logs WHERE member_id = ?";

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
        String sql = "DELETE FROM nutrition_logs WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void setNullableDouble(PreparedStatement stmt, int index, Double value) throws SQLException {
        if (value == null) {
            stmt.setNull(index, Types.REAL);
        } else {
            stmt.setDouble(index, value);
        }
    }

    private NutritionLog map(ResultSet rs) throws SQLException {
        return new NutritionLog(
                rs.getInt("id"),
                rs.getInt("member_id"),
                LocalDate.parse(rs.getString("log_date")),
                rs.getInt("calories"),
                (Double) rs.getObject("protein_g"),
                (Double) rs.getObject("carbs_g"),
                (Double) rs.getObject("fats_g")
        );
    }
}
