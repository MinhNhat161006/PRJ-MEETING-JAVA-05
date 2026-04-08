package ra.meetingroom.model.booking;

import java.util.Date;

public class Booking {
    private int id;
    private int employeeId;
    private int roomId;
    private int supportStaffId;
    private Date startTime;
    private Date endTime;
    private String status;
    private Date createdAt;

    public Booking() {
    }

    public Booking(int id, int employeeId, int roomId, int supportStaffId, Date startTime, Date endTime, String status, Date createdAt) {
        this.id = id;
        this.employeeId = employeeId;
        this.roomId = roomId;
        this.supportStaffId = supportStaffId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public int getSupportStaffId() { return supportStaffId; }
    public void setSupportStaffId(int supportStaffId) { this.supportStaffId = supportStaffId; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}