package ra.meetingroom.presentation;

import ra.meetingroom.model.people.User;

public class EmployeeMenu {
    public static void showMenu(User loggedInUser) {
        System.out.println("\n=== CHÀO MỪNG NHÂN VIÊN: " + loggedInUser.getFullName() + " ===");

    }
}