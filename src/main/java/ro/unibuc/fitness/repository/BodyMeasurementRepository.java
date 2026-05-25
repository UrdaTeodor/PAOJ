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
import ro.unibuc.fitness.model.BodyMeasurement;

public class BodyMeasurementRepository {

    public void create(BodyMeasurement measurement) {
        String sql = "INSERT INTO measurements(member_id, measurement_date, weight_kg, body_fat_pct) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, measurement.getMemberId());
            stmt.setString(2, measurement.getMeasurementDate().toString());
            stmt.setDouble(3, measurement.getWeightKg());

            if (measurement.getBodyFatPct() == null) {
                stmt.setNull(4, Types.REAL);
            } else {
                stmt.setDouble(4, measurement.getBodyFatPct());
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<BodyMeasurement> findAll() {
        List<BodyMeasurement> result = new ArrayList<>();
        String sql = "SELECT * FROM measurements";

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

    public List<BodyMeasurement> findByMemberId(int memberId) {
        List<BodyMeasurement> result = new ArrayList<>();
        String sql = "SELECT * FROM measurements WHERE member_id = ?";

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
        String sql = "DELETE FROM measurements WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private BodyMeasurement map(ResultSet rs) throws SQLException {
        Double bodyFat = (Double) rs.getObject("body_fat_pct");
        return new BodyMeasurement(
                rs.getInt("id"),
                rs.getInt("member_id"),
                LocalDate.parse(rs.getString("measurement_date")),
                rs.getDouble("weight_kg"),
                bodyFat
        );
    }
}
