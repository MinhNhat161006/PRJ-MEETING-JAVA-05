package ra.meetingroom.presentation;

import ra.meetingroom.model.booking.Booking;
import ra.meetingroom.model.people.User;
import ra.meetingroom.model.room.Room;
import ra.meetingroom.service.booking.BookingService;
import ra.meetingroom.service.room.RoomService;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private static Scanner scanner = new Scanner(System.in);
    private static RoomService roomService = new RoomService();

    private static BookingService bookingService = new BookingService();
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    // khai báo EquipmentService
    private static ra.meetingroom.service.room.EquipmentService equipmentService = new ra.meetingroom.service.room.EquipmentService();

    // khai báo serviceManager và userManagerDAO
    private static ra.meetingroom.service.service.ServiceService serviceManager = new ra.meetingroom.service.service.ServiceService();
    private static ra.meetingroom.dao.people.UserDAO userManagerDAO = new ra.meetingroom.dao.people.UserDAO();

    //report service
    private static ra.meetingroom.service.report.ReportService reportService = new ra.meetingroom.service.report.ReportService();

    //notification
    private static ra.meetingroom.service.notification.NotificationService notifService = new ra.meetingroom.service.notification.NotificationService();

    //feedback
    private static ra.meetingroom.service.feedback.FeedbackService feedbackService = new ra.meetingroom.service.feedback.FeedbackService();

    public static void showMenu(User loggedInUser) {
        while (true) {
            System.out.println("\n============ TRANG QUẢN TRỊ (ADMIN) ============");
            System.out.println("Xin chào: " + loggedInUser.getFullName());
            System.out.println("1. Quản lý Phòng họp");
            System.out.println("2. Quản lý Thiết bị (Máy chiếu, Loa...)");
            System.out.println("3. Quản lý Dịch vụ (Trà, bánh, nước...)");
            System.out.println("4. Quản lý Người dùng");
            System.out.println("5. Duyệt lịch đặt phòng");
            System.out.println("6. Báo cáo Chi phí phòng ban");
            System.out.println("7. Xem feedback");
            System.out.println("0. Đăng xuất");
            System.out.print("Lựa chọn của bạn: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    manageRooms();
                    break;
                case "2":
                    manageEquipments();
                    break;
                case "3":
                    manageServices();
                    break;
                case "4":
                    manageUsers();
                    break;
                case "5":
                    approveBookings();
                    break;
                case "6":
                    reportService.displayDepartmentCostReport();
                    break;
                case "7":
                    feedbackService.viewAllFeedbacks();
                    break;
                case "0":
                    System.out.println("Đang đăng xuất...");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }


    // 1 - QUẢN LÝ PHÒNG HỌP
    private static void manageRooms() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ PHÒNG HỌP ---");
            System.out.println("1. Xem danh sách phòng");
            System.out.println("2. Thêm phòng mới");
            System.out.println("3. Cập nhật thông tin phòng");
            System.out.println("4. Xóa phòng");
            System.out.println("5. Tìm kiếm phòng theo tên");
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
                case "5":
                    searchRoom();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ, bạn nhập lại nhé!");
            }
        }
    }

    // CRUD Room
    private static void displayRooms() {
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("Hiện tại chưa có phòng họp nào.");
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

        System.out.print("Tên phòng: ");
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

    private static void searchRoom() {
        System.out.println("\n-- TÌM KIẾM PHÒNG HỌP --");
        System.out.print("Nhập tên phòng (hoặc 1 phần tên) muốn tìm: ");
        String keyword = scanner.nextLine();

        List<Room> result = roomService.searchRooms(keyword);

        if (result.isEmpty()) {
            System.out.println("Không tìm thấy phòng nào phù hợp với từ khóa: '" + keyword + "'");
        } else {
            System.out.println("\nKẾT QUẢ TÌM KIẾM: " + result.size() + " phòng");
            System.out.println("--------------------------------------------------------------------------------------------");
            System.out.printf("| %-5s | %-15s | %-10s | %-20s | %-12s | %-10s |\n",
                    "ID", "Tên Phòng", "Sức chứa", "Vị trí", "TB Cố định", "Trạng thái");
            System.out.println("--------------------------------------------------------------------------------------------");
            for (Room r : result) {
                String status = r.isActive() ? "Sẵn sàng" : "Bảo trì";
                System.out.printf("| %-5d | %-15s | %-10d | %-20s | %-12s | %-10s |\n",
                        r.getId(), r.getRoomName(), r.getCapacity(), r.getLocation(), r.getFixedEquipment(), status);
            }
            System.out.println("--------------------------------------------------------------------------------------------");
        }
    }


    // 2 - QUẢN LÝ THIẾT BỊ (EQUIPMENT)
    private static void manageEquipments() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ THIẾT BỊ DI ĐỘNG ---");
            List<ra.meetingroom.model.room.Equipment> list = equipmentService.getAll();

            if (list.isEmpty()) {
                System.out.println("Chưa có thiết bị nào trong kho.");
            } else {
                System.out.println("------------------------------------------------------------------");
                System.out.printf("| %-5s | %-20s | %-10s | %-10s | %-10s |\n",
                        "ID", "Tên Thiết Bị", "Tổng SL", "Khả dụng", "Trạng thái");
                System.out.println("------------------------------------------------------------------");
                for (ra.meetingroom.model.room.Equipment e : list) {
                    System.out.printf("| %-5d | %-20s | %-10d | %-10d | %-10s |\n",
                            e.getId(), e.getEquipmentName(), e.getTotalQty(), e.getAvailableQty(), e.getStatus());
                }
                System.out.println("------------------------------------------------------------------");
            }

            System.out.println("1. Thêm thiết bị mới");
            System.out.println("2. Sửa thông tin thiết bị");
            System.out.println("3. Xóa thiết bị");
            System.out.println("0. Quay lại Menu chính");
            System.out.print("Lựa chọn: ");
            String opt = scanner.nextLine();

            switch (opt) {
                case "1":
                    addNewEquipment();
                    break;
                case "2":
                    updateEquipment();
                    break;
                case "3":
                    deleteEquipment();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void addNewEquipment() {
        System.out.println("\n-- THÊM THIẾT BỊ --");
        ra.meetingroom.model.room.Equipment e = new ra.meetingroom.model.room.Equipment();

        System.out.print("Tên thiết bị (VD: Máy chiếu, Loa): ");
        e.setEquipmentName(scanner.nextLine());

        try {
            System.out.print("Tổng số lượng nhập kho: ");
            e.setTotalQty(Integer.parseInt(scanner.nextLine()));

            if (equipmentService.addEquipment(e)) {
                System.out.println("Thêm thiết bị thành công!");
            }
        } catch (NumberFormatException ex) {
            System.out.println("Lỗi: Số lượng phải là số nguyên!");
        }
    }

    private static void updateEquipment() {
        System.out.println("\n-- SỬA THIẾT BỊ --");
        try {
            System.out.print("Nhập ID thiết bị cần sửa: ");
            int id = Integer.parseInt(scanner.nextLine());

            ra.meetingroom.model.room.Equipment e = new ra.meetingroom.model.room.Equipment();
            e.setId(id);

            System.out.print("Tên thiết bị mới: ");
            e.setEquipmentName(scanner.nextLine());

            System.out.print("Tổng số lượng mới: ");
            e.setTotalQty(Integer.parseInt(scanner.nextLine()));

            System.out.print("Số lượng khả dụng: ");
            e.setAvailableQty(Integer.parseInt(scanner.nextLine()));

            System.out.print("Trạng thái (GOOD / MAINTENANCE / BROKEN): ");
            e.setStatus(scanner.nextLine().toUpperCase());

            if (equipmentService.updateEquipment(e)) {
                System.out.println("Cập nhật thiết bị thành công!");
            } else {
                System.out.println("Cập nhật thất bại.");
            }
        } catch (NumberFormatException ex) {
            System.out.println("Lỗi: ID và Số lượng phải là số!");
        }
    }

    private static void deleteEquipment() {
        System.out.println("\n-- XÓA THIẾT BỊ --");
        try {
            System.out.print("Nhập ID thiết bị cần xóa: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Bạn có chắc chắn muốn xóa thiết bị này? (y/n): ");

            if (scanner.nextLine().equalsIgnoreCase("y")) {
                if (equipmentService.deleteEquipment(id)) {
                    System.out.println("Đã xóa thiết bị thành công!");
                }
            }
        } catch (NumberFormatException ex) {
            System.out.println("Lỗi: ID phải là số!");
        }
    }


    // 3 - QUẢN LÝ DỊCH VỤ
    private static void manageServices() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ DỊCH VỤ ĐI KÈM ---");
            List<ra.meetingroom.model.service.Service> list = serviceManager.getAll();

            if (list.isEmpty()) {
                System.out.println("Chưa có dịch vụ nào trong hệ thống.");
            } else {
                System.out.println("--------------------------------------------------");
                System.out.printf("| %-5s | %-25s | %-12s |\n", "ID", "Tên dịch vụ", "Đơn giá");
                System.out.println("--------------------------------------------------");
                for (ra.meetingroom.model.service.Service s : list) {
                    System.out.printf("| %-5d | %-25s | %-12.0f |\n", s.getId(), s.getServiceName(), s.getUnitPrice());
                }
                System.out.println("--------------------------------------------------");
            }

            System.out.println("1. Thêm dịch vụ mới");
            System.out.println("2. Sửa thông tin dịch vụ");
            System.out.println("3. Xóa dịch vụ");
            System.out.println("0. Quay lại Menu chính");
            System.out.print("Lựa chọn: ");
            String opt = scanner.nextLine();

            switch (opt) {
                case "1":
                    addNewService();
                    break;
                case "2":
                    updateService();
                    break;
                case "3":
                    deleteService();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void addNewService() {
        System.out.println("\n-- THÊM DỊCH VỤ --");
        ra.meetingroom.model.service.Service s = new ra.meetingroom.model.service.Service();
        System.out.print("Tên dịch vụ (VD: Nước suối, Teabreak): ");
        s.setServiceName(scanner.nextLine());

        try {
            System.out.print("Đơn giá (VNĐ): ");
            s.setUnitPrice(Double.parseDouble(scanner.nextLine()));

            if (serviceManager.add(s)) {
                System.out.println("Thêm dịch vụ thành công!");
            } else {
                System.out.println("Thêm thất bại (Có thể do trùng tên dịch vụ).");
            }
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: Giá tiền phải là số!");
        }
    }

    private static void updateService() {
        System.out.println("\n-- CẬP NHẬT DỊCH VỤ --");
        try {
            System.out.print("Nhập ID dịch vụ cần sửa: ");
            int id = Integer.parseInt(scanner.nextLine());

            ra.meetingroom.model.service.Service s = new ra.meetingroom.model.service.Service();
            s.setId(id);

            System.out.print("Tên dịch vụ mới: ");
            s.setServiceName(scanner.nextLine());

            System.out.print("Đơn giá mới: ");
            s.setUnitPrice(Double.parseDouble(scanner.nextLine()));

            if (serviceManager.update(s)) {
                System.out.println("Sửa dịch vụ thành công!");
            } else {
                System.out.println("Sửa thất bại (ID không tồn tại).");
            }
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: ID và Giá tiền phải là số!");
        }
    }

    private static void deleteService() {
        System.out.println("\n-- XÓA DỊCH VỤ --");
        try {
            System.out.print("Nhập ID dịch vụ cần xóa: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Bạn có chắc chắn muốn xóa dịch vụ này? (y/n): ");

            if (scanner.nextLine().equalsIgnoreCase("y")) {
                if (serviceManager.delete(id)) {
                    System.out.println("Đã xóa dịch vụ thành công!");
                } else {
                    System.out.println("Xóa thất bại. Vui lòng kiểm tra lại ID.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Lỗi: ID phải là số!");
        }
    }


    // 4 - DANH SÁCH USER
    private static void manageUsers() {
        while (true) {
            System.out.println("\n--- DANH SÁCH NGƯỜI DÙNG TẠI HỆ THỐNG ---");
            List<User> users = userManagerDAO.getAllUsers();

            System.out.println("--------------------------------------------------------------------------");
            System.out.printf("| %-5s | %-15s | %-25s | %-12s |\n", "ID", "Username", "Họ Tên", "Vai Trò");
            System.out.println("--------------------------------------------------------------------------");
            for (User u : users) {
                System.out.printf("| %-5d | %-15s | %-25s | %-12s |\n",
                        u.getId(), u.getUsername(), u.getFullName(), u.getRole());
            }
            System.out.println("--------------------------------------------------------------------------");

            System.out.println("1. Tạo tài khoản Đặc quyền (Support / Admin)");
            System.out.println("0. Quay lại Menu chính");
            System.out.print("Lựa chọn: ");
            String opt = scanner.nextLine();

            if (opt.equals("1")) {
                createNewStaffAccount();
            } else if (opt.equals("0")) {
                return;
            } else {
                System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void createNewStaffAccount() {
        System.out.println("\n-- TẠO TÀI KHOẢN ĐẶC QUYỀN MỚI --");
        User newUser = new User();

        System.out.print("Nhập Họ Tên: ");
        newUser.setFullName(scanner.nextLine());

        System.out.print("Nhập Username đăng nhập: ");
        newUser.setUsername(scanner.nextLine());

        // Kiểm tra xem username đã tồn tại chưa
        if (userManagerDAO.findByUsername(newUser.getUsername()) != null) {
            System.out.println("Username này đã có người sử dụng!");
            return;
        }

        System.out.print("Nhập Password (tối thiểu 6 ký tự): ");
        String rawPass = scanner.nextLine();

        // Gọi thư viện Bcrypt để băm mật khẩu
        String hashedPass = ra.meetingroom.util.PasswordUtil.hashPassword(rawPass);
        if (hashedPass == null) return;

        newUser.setPassword(hashedPass);

        System.out.println("\nChọn vai trò (Role) cho tài khoản này:");
        System.out.println("1. SUPPORT (Nhân viên hỗ trợ chuẩn bị phòng)");
        System.out.println("2. ADMIN (Quản trị viên toàn hệ thống)");
        System.out.print("Lựa chọn: ");
        String roleOpt = scanner.nextLine();

        if (roleOpt.equals("1")) {
            newUser.setRole("SUPPORT");
        } else if (roleOpt.equals("2")) {
            newUser.setRole("ADMIN");
        } else {
            System.out.println("Vai trò không hợp lệ! Hủy tạo tài khoản.");
            return;
        }

        // Set các thông tin mặc định khác
        newUser.setPhone("");
        newUser.setDepartment("System / Ops");
        newUser.setStatus(true);

        // Lưu vào Database
        if (userManagerDAO.insertUser(newUser)) {
            System.out.println("Tạo tài khoản [" + newUser.getRole() + "] thành công!");
        } else {
            System.out.println("Có lỗi xảy ra trong quá trình lưu dữ liệu.");
        }
    }


    // 5 - DUYỆT ĐẶT PHÒNG
    private static void approveBookings() {
        System.out.println("\n--- DUYỆT YÊU CẦU ĐẶT PHÒNG & PHÂN CÔNG ---");
        List<Booking> pendingList = bookingService.getPendingBookings();

        if (pendingList.isEmpty()) {
            System.out.println("Không có yêu cầu nào đang chờ duyệt.");
            return;
        }

        // Lấy danh sách Support Staff để Admin chọn
        List<User> allUsers = userManagerDAO.getAllUsers();
        System.out.println("\n[DANH SÁCH NHÂN VIÊN HỖ TRỢ (SUPPORT)]");
        boolean hasSupport = false;
        for (User u : allUsers) {
            if ("SUPPORT".equals(u.getRole())) {
                System.out.println("- ID: " + u.getId() + " | Tên: " + u.getFullName());
                hasSupport = true;
            }
        }
        if (!hasSupport) {
            System.out.println("Hệ thống chưa có nhân viên SUPPORT nào! Vui lòng tạo tài khoản SUPPORT trước khi duyệt.");
            return;
        }

        for (Booking b : pendingList) {
            System.out.println("\n-----------------------------------------");
            System.out.println("Booking ID: " + b.getId() + " | ID Người đặt: " + b.getEmployeeId() + " | ID Phòng: " + b.getRoomId());
            System.out.println("Thời gian: " + sdf.format(b.getStartTime()) + " đến " + sdf.format(b.getEndTime()));
            System.out.print("Bạn muốn Duyệt (Y) hay Từ chối (N)? (Nhập Y/N hoặc phím bất kỳ để Bỏ qua): ");
            String choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("Y")) {
                try {
                    System.out.print("Nhập ID của nhân viên SUPPORT để phân công: ");
                    int supportId = Integer.parseInt(scanner.nextLine());

                    if (bookingService.processBooking(b.getId(), true, supportId)) {
                        System.out.println("Đã duyệt và phân công Booking #" + b.getId() + " cho Support ID: " + supportId);
                        notifService.sendNotification(b.getEmployeeId(), "Lịch đặt phòng ID #" + b.getId() + " của bạn đã được Admin phê duyệt!");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("ID Nhân viên phải là số! Đã hủy thao tác duyệt.");
                }
            } else if (choice.equalsIgnoreCase("N")) {
                if (bookingService.processBooking(b.getId(), false, null)) {
                    System.out.println("Đã TỪ CHỐI Booking #" + b.getId());
                }
            }
        }
    }
}