package ra.meetingroom.model.room;

public class Equipment {
    private int id;
    private String equipmentName;
    private int totalQty;
    private int availableQty;
    private String status;

    public Equipment() {
    }

    public Equipment(int id, String equipmentName, int totalQty, int availableQty, String status) {
        this.id = id;
        this.equipmentName = equipmentName;
        this.totalQty = totalQty;
        this.availableQty = availableQty;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String equipmentName) { this.equipmentName = equipmentName; }

    public int getTotalQty() { return totalQty; }
    public void setTotalQty(int totalQty) { this.totalQty = totalQty; }

    public int getAvailableQty() { return availableQty; }
    public void setAvailableQty(int availableQty) { this.availableQty = availableQty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}