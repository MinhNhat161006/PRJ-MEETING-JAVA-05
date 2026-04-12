package ra.meetingroom.service.auth;

import ra.meetingroom.dao.people.UserDAO;
import ra.meetingroom.model.people.User;
import ra.meetingroom.util.PasswordUtil;

public class AuthService {
    private UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Xử lý Đăng nhập
    public User login(String username, String plainPassword) {
        User user = userDAO.findByUsername(username);
        if (user == null) {
            System.out.println("Tài khoản không tồn tại!");
            return null;
        }
        if (!user.isStatus()) {
            System.out.println("Tài khoản của bạn đã bị khóa!");
            return null;
        }

        // Kiểm tra mật khẩu mã hóa
        if (PasswordUtil.checkPassword(plainPassword, user.getPassword())) {
            return user;
        } else {
            System.out.println("Sai mật khẩu!");
            return null;
        }
    }

    // Xử lý Đăng ký
    public boolean register(User newUser) {
        // Kiểm tra trùng username
        if (userDAO.findByUsername(newUser.getUsername()) != null) {
            System.out.println("Username đã có người sử dụng!");
            return false;
        }

        // Mã hóa mật khẩu trước khi lưu
        String hashedPassword = PasswordUtil.hashPassword(newUser.getPassword());
        if (hashedPassword == null) {
            return false;
        }
        newUser.setPassword(hashedPassword);
        newUser.setRole("EMPLOYEE");
        newUser.setStatus(true);

        return userDAO.insertUser(newUser);
    }

    // KHỞI TẠO ADMIN
    public void createDefaultAdmin() {
        if (userDAO.findByUsername("admin") == null) {
            User defaultAdmin = new User();
            defaultAdmin.setFullName("System Administrator");
            defaultAdmin.setUsername("admin");

            String hashedPass = PasswordUtil.hashPassword("admin123");
            defaultAdmin.setPassword(hashedPass);

            defaultAdmin.setRole("ADMIN");
            defaultAdmin.setStatus(true);

            if (userDAO.insertUser(defaultAdmin)) {
                System.out.println("HỆ THỐNG: Đã tự động tạo tài khoản Admin mặc định!");
                System.out.println("   Username: admin");
                System.out.println("   Password: admin123\n");
            }
        }
    }
}