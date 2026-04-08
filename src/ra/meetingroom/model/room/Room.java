package ra.meetingroom.model.room;

public class Room {
    private int id;
    private String roomName;
    private int capacity;
    private String location;
    private String fixedEquipment;
    private boolean isActive;

    public Room() {
    }

    public Room(int id, String roomName, int capacity, String location, String fixedEquipment, boolean isActive) {
        this.id = id;
        this.roomName = roomName;
        this.capacity = capacity;
        this.location = location;
        this.fixedEquipment = fixedEquipment;
        this.isActive = isActive;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getFixedEquipment() { return fixedEquipment; }
    public void setFixedEquipment(String fixedEquipment) { this.fixedEquipment = fixedEquipment; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}