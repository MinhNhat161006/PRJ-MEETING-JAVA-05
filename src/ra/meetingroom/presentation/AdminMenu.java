package ra.meetingroom.presentation;

import ra.meetingroom.model.people.User;
import ra.meetingroom.model.room.Room;
import ra.meetingroom.service.room.RoomService;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class AdminMenu {
    private static Scanner scanner = new Scanner(System.in);
    private static RoomService roomService = new RoomService();

    public static void showMenu(User loggedInUser) {
        while (true) {
            System.out.println("\n============ TRANG QUẢN TRỊ (ADMIN) ============");
            System.out.println("Xin chào: " + loggedInUser.getFullName());
            System.out.println("1. Quản lý Phòng họp");
            System.out.println("2. Quản lý Thiết bị & Dịch vụ (Đang xây dựng...)");
            System.out.println("3. Duyệt lịch Đặt phòng (Đang xây dựng...)");
            System.out.println("0. Đăng xuất");
            System.out.print("Lựa chọn của bạn: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    manageRooms();
                    break;
                case "2":
                    System.out.println("Tính năng đang phát triển!");
                    break;
                case "3":
                    System.out.println("Tính năng đang phát triển!");
                    break;
                case "0":
                    System.out.println("Đang đăng xuất...");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    //Quản lý Rooms
    private static void manageRooms() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ PHÒNG HỌP ---");
            System.out.println("1. Xem danh sách phòng");
            System.out.println("2. Thêm phòng mới");
            System.out.println("3. Cập nhật thông tin phòng");
            System.out.println("4. Xóa phòng");
            System.out.println("0. Quay lại Menu chính");
            System.out.print("Lựa chọn: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    displayRooms();
                    break;
                case "2":
                    addNewRoom();
                    break;
                case "3":
                    updateRoom();
                    break;
                case "4":
                    deleteRoom();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ, bạn nhập lại nhé!");
            }
        }
    }

    //CRUD Room
    private static void displayRooms() {
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("⚠Hiện tại chưa có phòng họp nào.");
            return;
        }

        System.out.println("\nDANH SÁCH PHÒNG HỌP");
        System.out.println("--------------------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-15s | %-10s | %-20s | %-12s | %-10s |\n",
                "ID", "Tên Phòng", "Sức chứa", "Vị trí", "TB Cố định", "Trạng thái");
        System.out.println("--------------------------------------------------------------------------------------------");

        for (Room r : rooms) {
            String status = r.isActive() ? "Sẵn sàng" : "Bảo trì";
            System.out.printf("| %-5d | %-15s | %-10d | %-20s | %-12s | %-10s |\n",
                    r.getId(), r.getRoomName(), r.getCapacity(), r.getLocation(), r.getFixedEquipment(), status);
        }
        System.out.println("--------------------------------------------------------------------------------------------");
    }

    private static void addNewRoom() {
        System.out.println("\n-- THÊM PHÒNG MỚI --");
        Room room = new Room();

        System.out.print("Tên phòng (VD: Room A): ");
        room.setRoomName(scanner.nextLine());

        System.out.print("Sức chứa (số người): ");
        try {
            room.setCapacity(Integer.parseInt(scanner.nextLine()));
        } catch (NumberFormatException e) {
            System.out.println("Sức chứa phải là số nguyên!");
            return;
        }

        System.out.print("Vị trí (VD: Tầng 1): ");
        room.setLocation(scanner.nextLine());

        System.out.print("Thiết bị cố định (VD: Tivi, Bảng trắng): ");
        room.setFixedEquipment(scanner.nextLine());

        room.setActive(true);

        if (roomService.addRoom(room)) {
            System.out.println("Đã thêm phòng họp mới thành công!");
        }
    }

    private static void updateRoom() {
        System.out.println("\n-- CẬP NHẬT PHÒNG --");
        displayRooms();

        System.out.print("Nhập ID phòng cần sửa: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());

            Room room = new Room();
            room.setId(id);

            System.out.print("Tên phòng mới: ");
            room.setRoomName(scanner.nextLine());

            System.out.print("Sức chứa mới: ");
            room.setCapacity(Integer.parseInt(scanner.nextLine()));

            System.out.print("Vị trí mới: ");
            room.setLocation(scanner.nextLine());

            System.out.print("Thiết bị cố định mới: ");
            room.setFixedEquipment(scanner.nextLine());

            System.out.print("Hoạt động (true/false): ");
            room.setActive(Boolean.parseBoolean(scanner.nextLine()));

            if (roomService.updateRoom(room)) {
                System.out.println("Cập nhật thành công!");
            } else {
                System.out.println("Cập nhật thất bại. Vui lòng kiểm tra lại ID.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID và Sức chứa phải là số!");
        }
    }

    private static void deleteRoom() {
        System.out.println("\n-- XÓA PHÒNG --");
        System.out.print("Nhập ID phòng cần xóa: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Bạn có chắc chắn muốn xóa phòng ID=" + id + " không? (y/n): ");
            String confirm = scanner.nextLine();

            if (confirm.equalsIgnoreCase("y")) {
                if (roomService.deleteRoom(id)) {
                    System.out.println("Đã xóa phòng thành công!");
                }
            } else {
                System.out.println("Đã hủy thao tác xóa.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số!");
        }
    }
}