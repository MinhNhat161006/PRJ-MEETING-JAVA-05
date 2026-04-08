package ra.meetingroom.presentation;

import ra.meetingroom.model.people.User;
import ra.meetingroom.service.auth.AuthService;
import java.util.Scanner;

public class AuthMenu {
    private static AuthService authService = new AuthService();
    private static Scanner scanner = new Scanner(System.in);

    public static void start() {
        while (true) {
            System.out.println("\n============ HỆ THỐNG ĐẶT PHÒNG HỌP ============");
            System.out.println("1. Đăng nhập");
            System.out.println("2. Đăng ký nhân viên mới");
            System.out.println("0. Thoát chương trình");
            System.out.print("Lựa chọn của bạn: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleRegister();
                    break;
                case "0":
                    System.out.println("Tạm biệt!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void handleLogin() {
        System.out.println("\n--- ĐĂNG NHẬP ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);
        if (user != null) {
            System.out.println("Đăng nhập thành công!");
            switch (user.getRole()) {
                case "ADMIN":
                    AdminMenu.showMenu(user);
                    break;
                case "EMPLOYEE":
                    EmployeeMenu.showMenu(user);
                    break;
                case "SUPPORT":
                    SupportMenu.showMenu(user);
                    break;
            }
        }
    }

    private static void handleRegister() {
        System.out.println("\n--- ĐĂNG KÝ TÀI KHOẢN NHÂN VIÊN ---");
        User newUser = new User();

        System.out.print("Nhập Full Name: ");
        newUser.setFullName(scanner.nextLine());

        System.out.print("Nhập Username: ");
        newUser.setUsername(scanner.nextLine());

        System.out.print("Nhập Password (tối thiểu 6 ký tự): ");
        newUser.setPassword(scanner.nextLine());

        System.out.print("Nhập Số điện thoại: ");
        newUser.setPhone(scanner.nextLine());

        System.out.print("Nhập Phòng ban (VD: IT, HR...): ");
        newUser.setDepartment(scanner.nextLine());

        if (authService.register(newUser)) {
            System.out.println("Đăng ký thành công! Bạn có thể đăng nhập ngay bây giờ.");
        } else {
            System.out.println("Đăng ký thất bại. Vui lòng kiểm tra lại thông tin.");
        }
    }
}