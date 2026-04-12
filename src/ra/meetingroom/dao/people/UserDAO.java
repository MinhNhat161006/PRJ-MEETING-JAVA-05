package ra.meetingroom.dao.people;

import ra.meetingroom.model.people.User;
import ra.meetingroom.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // 1. Tìm User theo Username
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) { //gui cau lenh sql toi db
            pstmt.setString(1, username); //set gia tri cho cau lenh sql
            try (ResultSet rs = pstmt.executeQuery()) { //gui cau lenh va yeu cau db tra ve du lieu, rs là kq tra ve (select chi doc)
                if (rs.next()) { //di chuyen con tro den dong du lieu dau tien
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setFullName(rs.getString("full_name"));
                    user.setRole(rs.getString("role"));
                    user.setPhone(rs.getString("phone"));
                    user.setDepartment(rs.getString("department"));
                    user.setStatus(rs.getBoolean("status"));
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm User: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return null;
    }

    // 2. Thêm mới User
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role, phone, department, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getPhone());
            pstmt.setString(6, user.getDepartment());
            pstmt.setBoolean(7, user.isStatus());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi thêm mới User: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // Lấy ds User
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name, role, status FROM users";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setFullName(rs.getString("full_name"));
                u.setRole(rs.getString("role"));
                u.setStatus(rs.getBoolean("status"));
                list.add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Cập nhật Hồ sơ cá nhân
    public boolean updateProfile(User u) {
        String sql = "UPDATE users SET full_name=?, phone=?, department=? WHERE id=?";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, u.getFullName());
            pstmt.setString(2, u.getPhone());
            pstmt.setString(3, u.getDepartment());
            pstmt.setInt(4, u.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
        finally { DBConnection.closeConnection(conn); }
    }
}