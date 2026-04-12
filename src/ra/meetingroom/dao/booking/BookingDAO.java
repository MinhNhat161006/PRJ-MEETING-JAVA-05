package ra.meetingroom.dao.booking;

import ra.meetingroom.model.booking.Booking;
import ra.meetingroom.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // 1. Kiểm tra Xung đột thời gian
    public boolean checkTimeConflict(int roomId, Timestamp start, Timestamp end) {
        String sql = "SELECT id FROM bookings WHERE room_id = ? " +
                "AND status NOT IN ('REJECTED', 'CANCELLED') " +
                "AND (start_time < ? AND end_time > ?)";
        Connection conn = DBConnection.openConnection();
        if (conn == null) return true;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomId);
            pstmt.setTimestamp(2, end);
            pstmt.setTimestamp(3, start);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra trùng lịch: " + e.getMessage());
            return true;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // 2. Thêm mới Booking
//    public boolean insertBooking(Booking booking) {
//        String sql = "INSERT INTO bookings (employee_id, room_id, start_time, end_time, status) VALUES (?, ?, ?, ?, 'PENDING')";
//        Connection conn = DBConnection.openConnection();
//        if (conn == null) return false;
//
//        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
//            pstmt.setInt(1, booking.getEmployeeId());
//            pstmt.setInt(2, booking.getRoomId());
//            pstmt.setTimestamp(3, new java.sql.Timestamp(booking.getStartTime().getTime()));
//            pstmt.setTimestamp(4, new java.sql.Timestamp(booking.getEndTime().getTime()));
//
//            return pstmt.executeUpdate() > 0;
//        } catch (SQLException e) {
//            System.err.println("Lỗi đặt phòng: " + e.getMessage());
//            return false;
//        } finally {
//            DBConnection.closeConnection(conn);
//        }
//    }

    // 3. Lấy danh sách Booking theo User (Cho Employee xem lịch của mình)
    public List<Booking> getBookingsByEmployee(int employeeId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE employee_id = ? ORDER BY start_time DESC";
        Connection conn = DBConnection.openConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Booking b = new Booking();
                b.setId(rs.getInt("id"));
                b.setRoomId(rs.getInt("room_id"));
                b.setStartTime(rs.getTimestamp("start_time"));
                b.setEndTime(rs.getTimestamp("end_time"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }

    // 4. Lấy danh sách Booking cần Duyệt (Cho Admin)
    public List<Booking> getPendingBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = 'PENDING' ORDER BY start_time ASC";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Booking b = new Booking();
                b.setId(rs.getInt("id"));
                b.setEmployeeId(rs.getInt("employee_id"));
                b.setRoomId(rs.getInt("room_id"));
                b.setStartTime(rs.getTimestamp("start_time"));
                b.setEndTime(rs.getTimestamp("end_time"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        return list;
    }

    // 5. Cập nhật Trạng thái và Phân công
    public boolean updateStatusAndSupport(int bookingId, String status, Integer supportId) {
        String sql = "UPDATE bookings SET status = ?, support_staff_id = ? WHERE id = ?";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            if (supportId != null) {
                pstmt.setInt(2, supportId);
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }
            pstmt.setInt(3, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // Lấy danh sách booking được phân công cho 1 Support Staff cụ thể
    public List<Booking> getBookingsBySupport(int supportId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE support_staff_id = ? ORDER BY start_time ASC";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, supportId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Booking b = new Booking();
                b.setId(rs.getInt("id"));
                b.setRoomId(rs.getInt("room_id"));
                b.setStartTime(rs.getTimestamp("start_time"));
                b.setEndTime(rs.getTimestamp("end_time"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        finally { DBConnection.closeConnection(conn); }
        return list;
    }

    // Support tự cập nhật trạng thái phòng
    public boolean updateStatusOnly(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
        finally { DBConnection.closeConnection(conn); }
    }

    // -- lưu thiết bị, dịch vụ, hủy phòng --
    // 1. Tạo Booking và trả về ID vừa tạo
    public int insertBookingReturnId(Booking booking) {
        String sql = "INSERT INTO bookings (employee_id, room_id, start_time, end_time, status) VALUES (?, ?, ?, ?, 'PENDING')";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, booking.getEmployeeId());
            pstmt.setInt(2, booking.getRoomId());
            pstmt.setTimestamp(3, new java.sql.Timestamp(booking.getStartTime().getTime()));
            pstmt.setTimestamp(4, new java.sql.Timestamp(booking.getEndTime().getTime()));
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Lỗi đặt phòng: " + e.getMessage());
        } finally { DBConnection.closeConnection(conn); }
        return -1;
    }

    // 2. Lưu chi tiết mượn Thiết bị
    public void insertBookingEquipment(int bookingId, int equipmentId, int qty) {
        String sql = "INSERT INTO booking_equipments (booking_id, equipment_id, quantity) VALUES (?, ?, ?)";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.setInt(2, equipmentId);
            pstmt.setInt(3, qty);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        finally { DBConnection.closeConnection(conn); }
    }

    // 3. Lưu chi tiết đặt Dịch vụ
    public void insertBookingService(int bookingId, int serviceId, int qty, double unitPrice) {
        String sql = "INSERT INTO booking_services (booking_id, service_id, quantity, total_price) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.setInt(2, serviceId);
            pstmt.setInt(3, qty);
            pstmt.setDouble(4, qty * unitPrice);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        finally { DBConnection.closeConnection(conn); }
    }

    // 4. Hủy đặt phòng (Chỉ được hủy khi PENDING)
    public boolean cancelBooking(int bookingId, int employeeId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ? AND employee_id = ? AND status = 'PENDING'";
        Connection conn = DBConnection.openConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.setInt(2, employeeId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
        finally { DBConnection.closeConnection(conn); }
    }
}