package ra.meetingroom.presentation;

import ra.meetingroom.model.booking.Booking;
import ra.meetingroom.model.people.User;
import ra.meetingroom.service.booking.BookingService;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Scanner;

public class SupportMenu {
    private static Scanner scanner = new Scanner(System.in);
    private static BookingService bookingService = new BookingService();
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    //Notification
    private static ra.meetingroom.service.notification.NotificationService notifService = new ra.meetingroom.service.notification.NotificationService();

    public static void showMenu(User user) {
        while (true) {
            System.out.println("\n============ TRANG NHÂN VIÊN HỖ TRỢ ============");
            System.out.println("Xin chào: " + user.getFullName());
            System.out.println("1. Xem công việc được phân công");
            System.out.println("2. Cập nhật tiến độ chuẩn bị phòng");
            System.out.println("0. Đăng xuất");
            System.out.print("Lựa chọn: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewAssignedTasks(user.getId());
                    break;
                case "2":
                    updateTaskStatus(user.getId());
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void viewAssignedTasks(int supportId) {
        System.out.println("\n--- DANH SÁCH PHÒNG CẦN CHUẨN BỊ ---");
        List<Booking> list = bookingService.getAssignedBookings(supportId);

        if (list.isEmpty()) {
            System.out.println("Hiện tại bạn không có lịch phân công nào.");
            return;
        }

        System.out.println("----------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-10s | %-20s | %-20s | %-10s |\n", "ID", "ID phòng", "Bắt đầu", "Kết thúc", "Trạng thái");
        System.out.println("----------------------------------------------------------------------------------");
        for (Booking b : list) {
            System.out.printf("| %-5d | %-10d | %-20s | %-20s | %-10s |\n",
                    b.getId(), b.getRoomId(), sdf.format(b.getStartTime()), sdf.format(b.getEndTime()), b.getStatus());
        }
        System.out.println("----------------------------------------------------------------------------------");
    }

    private static void updateTaskStatus(int supportId) {
        viewAssignedTasks(supportId);
        System.out.print("\nNhập ID Booking bạn muốn cập nhật: ");
        try {
            int bookingId = Integer.parseInt(scanner.nextLine());
            System.out.println("Chọn trạng thái mới:");
            System.out.println("1. PREPARING (Đang dọn dẹp/Chuẩn bị)");
            System.out.println("2. READY (Đã sẵn sàng)");
            System.out.println("3. LACK_EQUIPMENT (Đang thiếu thiết bị)");
            System.out.print("Lựa chọn: ");
            String sttChoice = scanner.nextLine();

            String newStatus = "";
            if (sttChoice.equals("1")) newStatus = "PREPARING";
            else if (sttChoice.equals("2")) newStatus = "READY";
            else if (sttChoice.equals("3")) newStatus = "LACK_EQUIPMENT";
            else {
                System.out.println("Lựa chọn không hợp lệ!");
                return;
            }

            if (bookingService.updateBookingStatus(bookingId, newStatus)) {
                System.out.println("Cập nhật trạng thái thành " + newStatus + " thành công!");
            } else {
                System.out.println("Cập nhật thất bại. Kiểm tra lại ID.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số!");
        }
    }
}