package hostel.exception;

public class RoomFullException extends HostelException {
    public RoomFullException(String roomNo) {
        super("Room " + roomNo + " is already full.");
    }
}
