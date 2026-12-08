package hostel.model;

import java.time.LocalDate;

public class Allocation {
    private final String studentId;
    private String roomNo;
    private final LocalDate date;

    public Allocation(String studentId, String roomNo, LocalDate date) {
        this.studentId = studentId;
        this.roomNo = roomNo;
        this.date = date;
    }

    public String getStudentId() { return studentId; }
    public String getRoomNo() { return roomNo; }
    public LocalDate getDate() { return date; }
    public void moveTo(String newRoomNo) { this.roomNo = newRoomNo; }
}
