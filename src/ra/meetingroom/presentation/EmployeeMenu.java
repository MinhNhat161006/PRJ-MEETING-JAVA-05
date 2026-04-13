package ra.meetingroom.presentation;

import ra.meetingroom.dao.people.UserDAO;
import ra.meetingroom.model.booking.Booking;
import ra.meetingroom.model.people.User;
import ra.meetingroom.model.room.Room;
import ra.meetingroom.service.booking.BookingService;
import ra.meetingroom.service.room.EquipmentService;
import ra.meetingroom.service.room.RoomService;
import ra.meetingroom.service.service.ServiceService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class EmployeeMenu {
    private static Scanner scanner = new Scanner(System.in);
    private static BookingService bookingService = new BookingService();
    private static RoomService roomService = new RoomService();
    private static EquipmentService equipmentService = new EquipmentService();
    private static ServiceService addOnService = new ServiceService();
    private static UserDAO userDAO = new UserDAO();
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    //Notification va Feedback
    private static ra.meetingroom.service.notification.NotificationService notifService = new ra.meetingroom.service.notification.NotificationService();
    private static ra.meetingroom.service.feedback.FeedbackService feedbackService = new ra.meetingroom.service.feedback.FeedbackService();

    public static void showMenu(User user) {
        while (true) {
            System.out.println("\n============ TRANG NHÂN VIÊN ============");
            System.out.println("Xin chào: " + user.getFullName() + " (Phòng ban: " + user.getDepartment() + ")");
            notifService.checkAndShowNotifications(user.getId());
            System.out.println("1. Xem danh sách phòng họp");
            System.out.println("2. Đặt phòng mới (Kèm thiết bị & dịch vụ)");
            System.out.println("3. Xem lịch sử đặt phòng");
            System.out.println("4. Hủy yêu cầu đặt phòng");
            System.out.println("5. Cập nhật hồ sơ cá nhân");
            System.out.println("6. Đánh giá phòng họp (Feedback)");
            System.out.println("0. Đăng xuất");
            System.out.print("Lựa chọn: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1": displayRooms(); break;
                case "2": bookRoom(user); break;
                case "3": viewMyBookings(user); break;
                case "4": cancelBooking(user); break;
                case "5": updateProfile(user); break;
                case "6": leaveFeedback(user);break;
                case "0": return;
                default: System.out.println("Không hợp lệ!");
            }
        }
    }

    private static void displayRooms() {
        List<Room> rooms = roomService.getAllRooms();
        System.out.println("\n--- DANH SÁCH PHÒNG SẴN SÀNG ---");
        for (Room r : rooms) {
            if(r.isActive()) {
                System.out.println("ID: " + r.getId() + " | Tên: " + r.getRoomName() + " | Sức chứa tối đa: " + r.getCapacity() + " người");
            }
        }
    }

    private static void bookRoom(User user) {
        System.out.println("\n--- TẠO YÊU CẦU ĐẶT PHÒNG ---");
        displayRooms();

        try {
            System.out.print("Nhập ID phòng bạn muốn đặt: ");
            int roomId = Integer.parseInt(scanner.nextLine());

            // 1. Validation: Sức chứa
            Room selectedRoom = null;
            for (Room r : roomService.getAllRooms()) {
                if (r.getId() == roomId) {
                    selectedRoom = r;
                    break;
                }
            }
            if (selectedRoom == null) {
                System.out.println("Phòng không tồn tại!");
                return;
            }

            System.out.print("Nhập số người tham gia dự kiến: ");
            int attendees = Integer.parseInt(scanner.nextLine());
            if (attendees > selectedRoom.getCapacity()) {
                System.out.println("Sức chứa của phòng không đủ! Phòng này chỉ chứa tối đa " + selectedRoom.getCapacity() + " người.");
                return;
            }

            // 2. Validation: Thời gian
            sdf.setLenient(false);
            System.out.print("BẮT ĐẦU (dd/MM/yyyy HH:mm): ");
            Date start = sdf.parse(scanner.nextLine());
            System.out.print("KẾT THÚC (dd/MM/yyyy HH:mm): ");
            Date end = sdf.parse(scanner.nextLine());

            // Tạo Booking
            int newBookingId = bookingService.createBookingReturnId(user.getId(), roomId, start, end);

            if (newBookingId != -1) {
                System.out.println("Đã giữ chỗ thành công! (Booking ID: " + newBookingId + ")");

                // 3. Mượn thêm thiết bị di động
                System.out.print("Bạn có muốn mượn thêm Thiết bị di động không? (y/n): ");
                if (scanner.nextLine().equalsIgnoreCase("y")) {
                    List<ra.meetingroom.model.room.Equipment> eqList = equipmentService.getAll();

                    if (eqList.isEmpty()) {
                        System.out.println("Hiện tại kho không có thiết bị nào để mượn.");
                    } else {
                        for (ra.meetingroom.model.room.Equipment e : eqList) {
                            System.out.println("ID: " + e.getId() + " | " + e.getEquipmentName() + " (Khả dụng: " + e.getAvailableQty() + ")");
                        }
                        while (true) {
                            System.out.print("Nhập ID thiết bị muốn mượn (Nhập 0 để dừng): ");
                            int eId = Integer.parseInt(scanner.nextLine());
                            if (eId == 0) break;
                            System.out.print("Số lượng: ");
                            int qty = Integer.parseInt(scanner.nextLine());
                            bookingService.addEquipmentToBooking(newBookingId, eId, qty);
                            System.out.println("Đã thêm thiết bị vào phiếu đặt!");
                        }
                    }
                }

                // 4. Đặt thêm Dịch vụ (Trà, bánh...)
                System.out.print("Bạn có muốn đặt thêm Nước uống / Tea break không? (y/n): ");
                if (scanner.nextLine().equalsIgnoreCase("y")) {
                    List<ra.meetingroom.model.service.Service> svList = addOnService.getAll();
                    if (svList.isEmpty()) {
                        System.out.println("Hiện tại kho không có thiết bị nào để mượn.");
                    } else {
                        for (ra.meetingroom.model.service.Service s : svList) {
                            System.out.println("ID: " + s.getId() + " | " + s.getServiceName() + " | Giá: " + s.getUnitPrice() + "đ");
                        }
                        while (true) {
                            System.out.print("Nhập ID dịch vụ muốn đặt (Nhập 0 để dừng): ");
                            int sId = Integer.parseInt(scanner.nextLine());
                            if (sId == 0) break;

                            // Tìm giá của dịch vụ đó
                            double price = 0;
                            for (ra.meetingroom.model.service.Service s : svList) {
                                if (s.getId() == sId) price = s.getUnitPrice();
                            }

                            System.out.print("Số lượng: ");
                            int qty = Integer.parseInt(scanner.nextLine());
                            bookingService.addServiceToBooking(newBookingId, sId, qty, price);
                            System.out.println("Đã thêm dịch vụ vào phiếu đặt!");
                        }
                    }
                }

                    System.out.println("HOÀN TẤT ĐẶT PHÒNG! Trạng thái: PENDING (Chờ Admin duyệt).");
                }

            } catch(NumberFormatException e){
                System.out.println("Dữ liệu nhập phải là số!");
            } catch(ParseException e){
                System.out.println("Sai định dạng thời gian!");
            }
        }

    private static void viewMyBookings(User user) {
        List<Booking> list = bookingService.getMyBookings(user.getId());
        if (list.isEmpty()) { System.out.println("Bạn chưa có lịch sử đặt phòng nào."); return; }

        System.out.println("\n----------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-10s | %-20s | %-20s | %-10s |\n", "ID", "Phòng ID", "Bắt đầu", "Kết thúc", "Trạng thái");
        System.out.println("----------------------------------------------------------------------------------");
        for (Booking b : list) {
            System.out.printf("| %-5d | %-10d | %-20s | %-20s | %-10s |\n",
                    b.getId(), b.getRoomId(), sdf.format(b.getStartTime()), sdf.format(b.getEndTime()), b.getStatus());
        }
        System.out.println("----------------------------------------------------------------------------------");
    }

    private static void cancelBooking(User user) {
        viewMyBookings(user);
        System.out.print("\nNhập ID phòng bạn muốn HỦY: ");
        try {
            int bId = Integer.parseInt(scanner.nextLine());
            if (bookingService.cancelMyBooking(bId, user.getId())) {
                System.out.println("Đã hủy lịch đặt phòng thành công!");
            } else {
                System.out.println("Hủy thất bại! (Chỉ được hủy khi trạng thái là PENDING hoặc ID không đúng).");
            }
        } catch (Exception e) { System.out.println("ID phải là số!"); }
    }

    private static void updateProfile(User user) {
        System.out.println("\n--- CẬP NHẬT HỒ SƠ ---");
        System.out.print("Nhập Họ và Tên mới (" + user.getFullName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) user.setFullName(name);

        System.out.print("Nhập Số điện thoại mới: ");
        String phone = scanner.nextLine();
        if (!phone.isEmpty()) user.setPhone(phone);

        System.out.print("Nhập Phòng ban mới: ");
        String dept = scanner.nextLine();
        if (!dept.isEmpty()) user.setDepartment(dept);

        if (userDAO.updateProfile(user)) {
            System.out.println("Cập nhật hồ sơ thành công!");
        } else {
            System.out.println("Cập nhật thất bại.");
        }
    }

    //feedback
    private static void leaveFeedback(User user) {
        viewMyBookings(user);
        System.out.print("\nNhập ID cuộc họp bạn muốn đánh giá: ");
        try {
            int bId = Integer.parseInt(scanner.nextLine());

            System.out.println("Đánh giá độ hài lòng của bạn:");
            System.out.println("1* | 2* | 3* | 4* | 5*");
            System.out.print("Số sao (1-5): ");
            int rating = Integer.parseInt(scanner.nextLine());

            System.out.print("Nhận xét thêm (VD: Phòng sạch, thiết bị tốt...): ");
            String comment = scanner.nextLine();

            if (feedbackService.leaveFeedback(bId, rating, comment)) {
                System.out.println("Cảm ơn " + user.getFullName() + " đã gửi đánh giá!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: ID và số sao phải là con số!");
        }
    }
}