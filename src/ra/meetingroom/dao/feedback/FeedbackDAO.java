package ra.meetingroom.dao.feedback;
import ra.meetingroom.model.feedback.Feedback;
import ra.meetingroom.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {
    public boolean insertFeedback(Feedback fb) {
        String sql = "INSERT INTO feedbacks (booking_id, rating, comment) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, fb.getBookingId());
            pstmt.setInt(2, fb.getRating());
            pstmt.setString(3, fb.getComment());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) System.out.println("Lỗi: Mỗi cuộc họp chỉ được đánh giá 1 lần!");
            return false;
        }
    }

    public List<Feedback> getAllFeedbacks() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedbacks ORDER BY created_at DESC";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Feedback fb = new Feedback();
                fb.setId(rs.getInt("id"));
                fb.setBookingId(rs.getInt("booking_id"));
                fb.setRating(rs.getInt("rating"));
                fb.setComment(rs.getString("comment"));
                list.add(fb);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}