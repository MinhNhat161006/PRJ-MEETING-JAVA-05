package ra.meetingroom.service.notification;
import ra.meetingroom.dao.notification.NotificationDAO;
import ra.meetingroom.model.notification.Notification;
import java.util.List;

public class NotificationService {
    private NotificationDAO notifDAO = new NotificationDAO();

    public void sendNotification(int userId, String msg) {
        notifDAO.insertNotification(userId, msg);
    }

    public void checkAndShowNotifications(int userId) {
        List<Notification> list = notifDAO.getUnreadNotifications(userId);
        if (!list.isEmpty()) {
            System.out.println("\n BẠN CÓ " + list.size() + " THÔNG BÁO MỚI:");
            for (Notification n : list) { System.out.println("  - " + n.getMessage()); }
            notifDAO.markAsRead(userId);
        }
    }
}