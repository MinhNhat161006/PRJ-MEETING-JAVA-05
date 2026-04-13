package ra.meetingroom.service.feedback;
import ra.meetingroom.dao.feedback.FeedbackDAO;
import ra.meetingroom.model.feedback.Feedback;
import java.util.List;

public class FeedbackService {
    private FeedbackDAO feedbackDAO = new FeedbackDAO();

    public boolean leaveFeedback(int bookingId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            System.out.println("Điểm đánh giá chỉ từ 1 đến 5 sao!"); return false;
        }
        Feedback fb = new Feedback();
        fb.setBookingId(bookingId); fb.setRating(rating); fb.setComment(comment);
        return feedbackDAO.insertFeedback(fb);
    }

    public void viewAllFeedbacks() {
        List<Feedback> list = feedbackDAO.getAllFeedbacks();
        if (list.isEmpty()) { System.out.println("Chưa có đánh giá nào."); return; }
        System.out.println("\n-- TỔNG HỢP ĐÁNH GIÁ TỪ NHÂN VIÊN --");
        System.out.println("------------------------------------------------------------------");
        System.out.printf("| %-10s | %-10s | %-35s |\n", "Booking ID", "Đánh giá", "Nhận xét");
        double total = 0;
        for (Feedback fb : list) {
            total += fb.getRating();
            System.out.printf("| %-10d | %-10s | %-35s |\n", fb.getBookingId(), "--".repeat(fb.getRating()), fb.getComment());
        }
        System.out.printf("=> ĐIỂM TRUNG BÌNH: %.1f / 5.0 --\n", (total / list.size()));
    }
}