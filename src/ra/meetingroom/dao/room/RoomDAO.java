package ra.meetingroom.dao.room;

import ra.meetingroom.model.room.Room;
import ra.meetingroom.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    // 1. Lấy danh sách toàn bộ phòng họp
    public List<Room> getAllRooms() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return list;

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setRoomName(rs.getString("room_name"));
                room.setCapacity(rs.getInt("capacity"));
                room.setLocation(rs.getString("location"));
                room.setFixedEquipment(rs.getString("fixed_equipment"));
                room.setActive(rs.getBoolean("is_active"));
                list.add(room);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách phòng: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }

    // 2. Thêm phòng mới
    public boolean insertRoom(Room room) {
        String sql = "INSERT INTO rooms (room_name, capacity, location, fixed_equipment, is_active) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, room.getRoomName());
            pstmt.setInt(2, room.getCapacity());
            pstmt.setString(3, room.getLocation());
            pstmt.setString(4, room.getFixedEquipment());
            pstmt.setBoolean(5, room.isActive());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi thêm phòng: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // 3. Cập nhật phòng
    public boolean updateRoom(Room room) {
        String sql = "UPDATE rooms SET room_name=?, capacity=?, location=?, fixed_equipment=?, is_active=? WHERE id=?";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, room.getRoomName());
            pstmt.setInt(2, room.getCapacity());
            pstmt.setString(3, room.getLocation());
            pstmt.setString(4, room.getFixedEquipment());
            pstmt.setBoolean(5, room.isActive());
            pstmt.setInt(6, room.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật phòng: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // 4. Xóa phòng (Xóa cứng) - Bắt lỗi Ràng buộc khóa ngoại
    public boolean deleteRoom(int id) {
        String sql = "DELETE FROM rooms WHERE id=?";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            // Lỗi 1451: Không thể xóa vì phòng đã từng được đặt (Dính khóa ngoại ở bảng bookings)
            if (e.getErrorCode() == 1451) {
                System.err.println("Không thể xóa! Phòng này đã có lịch sử đặt phòng. Vui lòng chuyển trạng thái thành 'Ngưng hoạt động' thay vì xóa.");
            } else {
                System.err.println("Lỗi xóa phòng: " + e.getMessage());
            }
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // 5. Kiểm tra phòng tồn tại khi thêm
    public boolean checkRoomExist(String roomName) {
        String sql = "SELECT id FROM rooms WHERE room_name = ?";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomName);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // 6. Kiểm tra phòng tồn tại khi edit
    public boolean checkRoomExistForUpdate(String roomName, int currentId) {
        String sql = "SELECT id FROM rooms WHERE room_name = ? AND id != ?";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomName);
            pstmt.setInt(2, currentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // 7. Tìm kiếm phòng họp theo tên (Tương đối)
    public List<Room> searchRoomsByName(String keyword) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE room_name LIKE ?";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return list;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Thêm % ở 2 đầu để tìm kiếm tương đối (chứa từ khóa)
            pstmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Room room = new Room();
                    room.setId(rs.getInt("id"));
                    room.setRoomName(rs.getString("room_name"));
                    room.setCapacity(rs.getInt("capacity"));
                    room.setLocation(rs.getString("location"));
                    room.setFixedEquipment(rs.getString("fixed_equipment"));
                    room.setActive(rs.getBoolean("is_active"));
                    list.add(room);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tìm kiếm phòng: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }
}