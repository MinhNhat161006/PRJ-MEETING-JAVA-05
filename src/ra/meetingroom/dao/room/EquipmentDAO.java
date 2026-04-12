package ra.meetingroom.dao.room;

import ra.meetingroom.model.room.Equipment;
import ra.meetingroom.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    public List<Equipment> getAllEquipments() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipments";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Equipment e = new Equipment();
                e.setId(rs.getInt("id"));
                e.setEquipmentName(rs.getString("equipment_name"));
                e.setTotalQty(rs.getInt("total_qty"));
                e.setAvailableQty(rs.getInt("available_qty"));
                e.setStatus(rs.getString("status"));
                list.add(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean checkExist(String name) {
        String sql = "SELECT id FROM equipments WHERE equipment_name = ?";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) { return false; }
    }

    public boolean insertEquipment(Equipment e) {
        String sql = "INSERT INTO equipments (equipment_name, total_qty, available_qty, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, e.getEquipmentName());
            pstmt.setInt(2, e.getTotalQty());
            pstmt.setInt(3, e.getAvailableQty());
            pstmt.setString(4, e.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) { return false; }
    }

    public boolean updateEquipment(Equipment e) {
        String sql = "UPDATE equipments SET equipment_name=?, total_qty=?, available_qty=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, e.getEquipmentName());
            pstmt.setInt(2, e.getTotalQty());
            pstmt.setInt(3, e.getAvailableQty());
            pstmt.setString(4, e.getStatus());
            pstmt.setInt(5, e.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) { return false; }
    }

    public boolean deleteEquipment(int id) {
        String sql = "DELETE FROM equipments WHERE id=?";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                System.out.println("Không thể xóa vì thiết bị này đang nằm trong lịch sử Đặt phòng!");
            }
            return false;
        }
    }
}