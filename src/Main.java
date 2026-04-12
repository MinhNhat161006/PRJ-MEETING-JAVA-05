package ra.meetingroom;

import ra.meetingroom.presentation.AuthMenu;
import ra.meetingroom.service.auth.AuthService;

public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        authService.createDefaultAdmin();

        AuthMenu.start();
    }
}