package ra.meetingroom.service.room;

import ra.meetingroom.dao.room.RoomDAO;
import ra.meetingroom.model.room.Room;

import java.util.List;

public class RoomService {
    private RoomDAO roomDAO;

    public RoomService() {
        this.roomDAO = new RoomDAO();
    }

    public List<Room> getAllRooms() {
        return roomDAO.getAllRooms();
    }

    public boolean addRoom(Room room) {
        if (roomDAO.checkRoomExist(room.getRoomName())) {
            System.out.println("Thất bại: Tên phòng này đã tồn tại!");
            return false;
        }
        if (room.getCapacity() <= 0) {
            System.out.println("Thất bại: Sức chứa phải lớn hơn 0!");
            return false;
        }
        return roomDAO.insertRoom(room);
    }

    public boolean updateRoom(Room room) {
        if (roomDAO.checkRoomExistForUpdate(room.getRoomName(), room.getId())) {
            System.out.println("Thất bại: Tên phòng '" + room.getRoomName() + "' đã được sử dụng bởi phòng khác!");
            return false;
        }
        if (room.getCapacity() <= 0) {
            System.out.println("Thất bại: Sức chứa phải lớn hơn 0!");
            return false;
        }
        return roomDAO.updateRoom(room);
    }

    public boolean deleteRoom(int id) {
        return roomDAO.deleteRoom(id);
    }

    public List<Room> searchRooms(String keyword) {
        return roomDAO.searchRoomsByName(keyword);
    }
}

//kiểm tra điều kiện trước khi cho phép DAO gọi Database.