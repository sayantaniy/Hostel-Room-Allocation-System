package hostel.model;

public class SingleRoom extends Room {
    public SingleRoom(String roomNo, int floor, String block) {
        super(roomNo, floor, block);
    }

    @Override public int getCapacity() { return 1; }
    @Override public String getType() { return "Single"; }
    @Override public double getRentPerBed() { return 6000; }
    @Override public String getAmenities() { return "Attached bathroom, AC"; }
}
