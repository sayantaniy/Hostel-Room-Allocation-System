package hostel.model;

public class DoubleRoom extends Room {
    public DoubleRoom(String roomNo, int floor, String block) {
        super(roomNo, floor, block);
    }

    @Override public int getCapacity() { return 2; }
    @Override public String getType() { return "Double"; }
    @Override public double getRentPerBed() { return 4500; }
    @Override public String getAmenities() { return "Shared bathroom, Fan"; }
}
