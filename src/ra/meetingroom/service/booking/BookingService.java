package ra.meetingroom.service.booking;

import ra.meetingroom.dao.booking.BookingDAO;
import ra.meetingroom.model.booking.Booking;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public class BookingService {
    private BookingDAO bookingDAO = new BookingDAO();

//    public boolean createBooking(int empId, int roomId, Date start, Date end) {
//        //  Kiểm tra logic thời gian (Kết thúc phải sau Bắt đầu)
//        if (end.before(start) || end.equals(start)) {
//            System.out.println("Lỗi: Thời gian kết thúc phải diễn ra SAU thời gian bắt đầu!");
//            return false;
//        }
//        //  Kiểm tra thời gian không được ở quá khứ
//        if (start.before(new Date())) {
//            System.out.println("Lỗi: Không thể đặt phòng cho một thời điểm trong quá khứ!");
//            return false;
//        }
//
//        //  Gọi DAO kiểm tra trùng lịch
//        Timestamp tsStart = new Timestamp(start.getTime());
//        Timestamp tsEnd = new Timestamp(end.getTime());
//
//        if (bookingDAO.checkTimeConflict(roomId, tsStart, tsEnd)) {
//            System.out.println("Lỗi: Phòng này đã có người đặt trong khoảng thời gian trên! Vui lòng chọn giờ khác.");
//            return false;
//        }
//
//        //  Nếu vượt qua mọi bài test -> Tạo booking
//        Booking b = new Booking();
//        b.setEmployeeId(empId);
//        b.setRoomId(roomId);
//        b.setStartTime(start);
//        b.setEndTime(end);
//        return bookingDAO.insertBooking(b);
//    }

    public List<Booking> getMyBookings(int empId) {
        return bookingDAO.getBookingsByEmployee(empId);
    }

    public List<Booking> getPendingBookings() {
        return bookingDAO.getPendingBookings();
    }

    public boolean processBooking(int bookingId, boolean isApproved, Integer supportId) {
        String status = isApproved ? "APPROVED" : "REJECTED";
        return bookingDAO.updateStatusAndSupport(bookingId, status, supportId);
    }


    //support
    public List<Booking> getAssignedBookings(int supportId) {
        return bookingDAO.getBookingsBySupport(supportId);
    }

    public boolean updateBookingStatus(int bookingId, String status) {
        return bookingDAO.updateStatusOnly(bookingId, status);
    }


    //tạo booking có id để xử lí phần dịch vụ, thiết bị, hủy phòng
    public int createBookingReturnId(int empId, int roomId, Date start, Date end) {
        if (end.before(start) || end.equals(start)) {
            System.out.println("Lỗi: Thời gian kết thúc phải diễn ra SAU thời gian bắt đầu!");
            return -1;
        }
        if (start.before(new Date())) {
            System.out.println("Lỗi: Không thể đặt phòng cho một thời điểm trong quá khứ!");
            return -1;
        }

        Timestamp tsStart = new Timestamp(start.getTime());
        Timestamp tsEnd = new Timestamp(end.getTime());
        if (bookingDAO.checkTimeConflict(roomId, tsStart, tsEnd)) {
            System.out.println("Lỗi: Phòng này đã có người đặt trong khoảng thời gian trên! Vui lòng chọn giờ khác.");
            return -1;
        }

        Booking b = new Booking();
        b.setEmployeeId(empId);
        b.setRoomId(roomId);
        b.setStartTime(start);
        b.setEndTime(end);
        return bookingDAO.insertBookingReturnId(b);
    }

    public void addEquipmentToBooking(int bId, int eId, int qty) {
        bookingDAO.insertBookingEquipment(bId, eId, qty);
    }

    public void addServiceToBooking(int bId, int sId, int qty, double price) {
        bookingDAO.insertBookingService(bId, sId, qty, price);
    }

    public boolean cancelMyBooking(int bId, int empId) {
        return bookingDAO.cancelBooking(bId, empId);
    }
}