package ra.meetingroom.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    // Hash mật khẩu khi Đăng ký
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.length() < 6) {
            System.out.println("Mật khẩu phải từ 6 ký tự trở lên!");
            return null;
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    // Kiểm tra mật khẩu khi Đăng nhập
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            System.out.println("Mật khẩu không được để trống!");
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            System.out.println("Mật khẩu không đúng định dạng!");
            return false;
        }
    }
}