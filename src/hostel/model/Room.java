package hostel.model;

import hostel.exception.InvalidInputException;
import hostel.exception.RoomFullException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Abstract room. Concrete types decide capacity, rent and amenities. */
public abstract class Room implements Reportable {
    private final String roomNo;
    private final int floor;
    private final String block;                       // "Boys" or "Girls"
    private final List<String> occupants = new ArrayList<>();

    protected Room(String roomNo, int floor, String block) {
        this.roomNo = roomNo;
        this.floor = floor;
        this.block = block;
    }

    public abstract int getCapacity();
    public abstract String getType();
    public abstract double getRentPerBed();
    public abstract String getAmenities();

    public String getRoomNo() { return roomNo; }
    public int getFloor() { return floor; }
    public String getBlock() { return block; }
    public List<String> getOccupants() { return Collections.unmodifiableList(occupants); }
    public int getOccupied() { return occupants.size(); }
    public int getVacancy() { return getCapacity() - occupants.size(); }
    public boolean isFull() { return getVacancy() <= 0; }

    public void addOccupant(String studentId) throws RoomFullException {
        if (isFull()) throw new RoomFullException(roomNo);
        occupants.add(studentId);
    }

    public boolean removeOccupant(String studentId) {
        return occupants.remove(studentId);
    }

    /** Factory used by the UI and the file loader. */
    public static Room create(String type, String roomNo, int floor, String block) throws InvalidInputException {
        switch (type) {
            case "Single": return new SingleRoom(roomNo, floor, block);
            case "Double": return new DoubleRoom(roomNo, floor, block);
            case "Triple": return new TripleRoom(roomNo, floor, block);
            default: throw new InvalidInputException("Unknown room type: " + type);
        }
    }

    @Override
    public String toReportLine() {
        return String.format("%-6s Floor %d  %-6s %-6s %d/%d occupied  Rs.%.0f/bed",
                roomNo, floor, getType(), block, getOccupied(), getCapacity(), getRentPerBed());
    }

    @Override
    public String toString() {
        return roomNo + " (" + getType() + ", " + block + ", " + getVacancy() + " free)";
    }
}
