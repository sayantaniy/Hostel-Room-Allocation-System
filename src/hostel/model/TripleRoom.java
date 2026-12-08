package hostel.model;

public class TripleRoom extends Room {
    public TripleRoom(String roomNo, int floor, String block) {
        super(roomNo, floor, block);
    }

    @Override public int getCapacity() { return 3; }
    @Override public String getType() { return "Triple"; }
    @Override public double getRentPerBed() { return 3500; }
    @Override public String getAmenities() { return "Common bathroom, Fan"; }
}
