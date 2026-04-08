package ra.meetingroom.presentation;

import ra.meetingroom.model.people.User;

public class SupportMenu {
    public static void showMenu(User loggedInUser) {
        System.out.println("\n=== CHÀO MỪNG NGƯỜI HỖ TRỢ: " + loggedInUser.getFullName() + " ===");
    }
}