package ra.meetingroom.dao.report;

import ra.meetingroom.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportDAO {

    // Thống kê chi phí dịch vụ theo từng Phòng ban
    public void getDepartmentCostReport() {
        // Dùng SQL JOIN 3 bảng (users, bookings, booking_services)
        // COALESCE để nếu phòng ban đó không xài dịch vụ nào thì hiện 0đ thay vì null
        String sql = "SELECT u.department, COUNT(DISTINCT b.id) AS total_meetings, " +
                "COALESCE(SUM(bs.total_price), 0) AS total_service_cost " +
                "FROM users u " +
                "JOIN bookings b ON u.id = b.employee_id " +
                "LEFT JOIN booking_services bs ON b.id = bs.booking_id " +
                "WHERE b.status NOT IN ('PENDING', 'REJECTED', 'CANCELLED') " +
                "GROUP BY u.department";

        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n BÁO CÁO TỔNG CHI PHÍ DỊCH VỤ THEO PHÒNG BAN");
            System.out.println("------------------------------------------------------------------");
            System.out.printf("| %-20s | %-15s | %-20s |\n", "Tên Phòng Ban", "Số cuộc họp", "Tổng chi phí (VNĐ)");
            System.out.println("------------------------------------------------------------------");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                String dept = rs.getString("department");
                int meetings = rs.getInt("total_meetings");
                double cost = rs.getDouble("total_service_cost");

                System.out.printf("| %-20s | %-15d | %-20.0f |\n",
                        (dept == null || dept.isEmpty() ? "Chưa xác định" : dept), meetings, cost);
            }

            if (!hasData) {
                System.out.printf("| %-59s |\n", "Chưa có dữ liệu cuộc họp nào được hoàn tất.");
            }
            System.out.println("------------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println(" Lỗi xuất báo cáo: " + e.getMessage());
        }
    }
}