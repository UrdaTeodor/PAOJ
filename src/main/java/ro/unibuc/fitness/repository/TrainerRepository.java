package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.Trainer;

public class TrainerRepository {

    public void create(Trainer trainer) {
        String sql = "INSERT INTO trainers(name, email, specialty) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, trainer.getName());
            stmt.setString(2, trainer.getEmail());
            stmt.setString(3, trainer.getSpecialty());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Trainer> findAll() {
        List<Trainer> trainers = new ArrayList<>();
        String sql = "SELECT * FROM trainers";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                trainers.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return trainers;
    }

    public Trainer findById(int id) {
        String sql = "SELECT * FROM trainers WHERE id = ?";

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

    public void update(Trainer trainer) {
        String sql = "UPDATE trainers SET name = ?, email = ?, specialty = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, trainer.getName());
            stmt.setString(2, trainer.getEmail());
            stmt.setString(3, trainer.getSpecialty());
            stmt.setInt(4, trainer.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM trainers WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Trainer map(ResultSet rs) throws SQLException {
        return new Trainer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("specialty")
        );
    }
}
