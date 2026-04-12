package ra.meetingroom.service.room;

import ra.meetingroom.dao.room.EquipmentDAO;
import ra.meetingroom.model.room.Equipment;

import java.util.List;

public class EquipmentService {
    private EquipmentDAO equipmentDAO = new EquipmentDAO();

    public List<Equipment> getAll() {
        return equipmentDAO.getAllEquipments();
    }

    public boolean addEquipment(Equipment e) {
        if (equipmentDAO.checkExist(e.getEquipmentName())) {
            System.out.println("Tên thiết bị đã tồn tại!");
            return false;
        }
        if (e.getTotalQty() <= 0) {
            System.out.println("Số lượng phải lớn hơn 0!");
            return false;
        }
        // Khi mới mua về, Số lượng Khả dụng = Tổng số lượng
        e.setAvailableQty(e.getTotalQty());
        e.setStatus("GOOD");
        return equipmentDAO.insertEquipment(e);
    }

    public boolean updateEquipment(Equipment e) {
        return equipmentDAO.updateEquipment(e);
    }

    public boolean deleteEquipment(int id) {
        return equipmentDAO.deleteEquipment(id);
    }
}