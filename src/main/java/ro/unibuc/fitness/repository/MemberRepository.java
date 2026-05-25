package ro.unibuc.fitness.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import ro.unibuc.fitness.config.DatabaseConnection;
import ro.unibuc.fitness.model.Member;

public class MemberRepository {

    public void create(Member member) {
        String sql = "INSERT INTO members(name, email, age, height_cm) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setInt(3, member.getAge());

            if (member.getHeightCm() == null) {
                stmt.setNull(4, Types.REAL);
            } else {
                stmt.setDouble(4, member.getHeightCm());
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                members.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return members;
    }

    public Member findById(int id) {
        String sql = "SELECT * FROM members WHERE id = ?";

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

    public void update(Member member) {
        String sql = "UPDATE members SET name = ?, email = ?, age = ?, height_cm = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setInt(3, member.getAge());

            if (member.getHeightCm() == null) {
                stmt.setNull(4, Types.REAL);
            } else {
                stmt.setDouble(4, member.getHeightCm());
            }

            stmt.setInt(5, member.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM members WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        Double height = (Double) rs.getObject("height_cm");
        return new Member(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getInt("age"),
                height
        );
    }
}
