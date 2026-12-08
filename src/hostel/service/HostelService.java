package hostel.service;

import hostel.exception.DuplicateEntryException;
import hostel.exception.HostelException;
import hostel.exception.InvalidInputException;
import hostel.model.Allocation;
import hostel.model.Room;
import hostel.model.Student;
import hostel.storage.FileStorage;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Core business logic: students, rooms and allocations. */
public class HostelService {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Room> rooms = new TreeMap<>();
    private final Map<String, Allocation> allocations = new HashMap<>();   // key = student id
    private final FileStorage storage;

    public HostelService(FileStorage storage) {
        this.storage = storage;
    }

    // ---------- persistence ----------
    public void load() throws HostelException {
        try {
            students.clear();
            rooms.clear();
            allocations.clear();
            for (String[] r : storage.read("students.csv")) {
                students.put(r[0], new Student(r[0], r[1], r[2], r[3], Integer.parseInt(r[4]), r[5]));
            }
            for (String[] r : storage.read("rooms.csv")) {
                rooms.put(r[0], Room.create(r[2], r[0], Integer.parseInt(r[1]), r[3]));
            }
            for (String[] r : storage.read("allocations.csv")) {
                Room room = rooms.get(r[1]);
                if (room != null && students.containsKey(r[0])) {
                    room.addOccupant(r[0]);
                    allocations.put(r[0], new Allocation(r[0], r[1], LocalDate.parse(r[2])));
                }
            }
        } catch (IOException | RuntimeException e) {
            throw new HostelException("Data files are unreadable or corrupted: " + e.getMessage());
        }
    }

    private void save() throws HostelException {
        try {
            List<String[]> s = new ArrayList<>();
            for (Student x : students.values()) {
                s.add(new String[]{x.getId(), x.getName(), x.getGender(), x.getCourse(),
                        String.valueOf(x.getYear()), x.getPhone()});
            }
            List<String[]> r = new ArrayList<>();
            for (Room x : rooms.values()) {
                r.add(new String[]{x.getRoomNo(), String.valueOf(x.getFloor()), x.getType(), x.getBlock()});
            }
            List<String[]> a = new ArrayList<>();
            for (Allocation x : allocations.values()) {
                a.add(new String[]{x.getStudentId(), x.getRoomNo(), x.getDate().toString()});
            }
            storage.write("students.csv", s);
            storage.write("rooms.csv", r);
            storage.write("allocations.csv", a);
        } catch (IOException e) {
            throw new HostelException("Could not save data: " + e.getMessage());
        }
    }

    public boolean hasRoomData() {
        return storage.exists("rooms.csv");
    }

    /** Demo data so the application is usable on first run. */
    public void seedSampleRooms() throws HostelException {
        String[] types = {"Single", "Double", "Triple"};
        int n = 0;
        for (String block : new String[]{"Boys", "Girls"}) {
            String prefix = block.equals("Boys") ? "B" : "G";
            for (int floor = 1; floor <= 2; floor++) {
                for (int i = 1; i <= 3; i++) {
                    String no = prefix + floor + "0" + i;
                    rooms.put(no, Room.create(types[(n++) % 3], no, floor, block));
                }
            }
        }
        save();
    }

    // ---------- students ----------
    public void addStudent(Student s) throws HostelException {
        if (students.containsKey(s.getId())) throw new DuplicateEntryException("Student", s.getId());
        students.put(s.getId(), s);
        save();
    }

    public void updateStudent(Student s) throws HostelException {
        Student old = getStudent(s.getId());
        if (allocations.containsKey(old.getId()) && !old.getGender().equals(s.getGender())) {
            throw new HostelException("Vacate the student's room before changing gender.");
        }
        students.put(s.getId(), s);
        save();
    }

    public void deleteStudent(String id) throws HostelException {
        getStudent(id);
        if (allocations.containsKey(id)) throw new HostelException("Student has a room. Vacate it first.");
        students.remove(id);
        save();
    }

    public Student getStudent(String id) throws HostelException {
        Student s = students.get(id);
        if (s == null) throw new HostelException("Student '" + id + "' not found.");
        return s;
    }

    public Collection<Student> getStudents() { return students.values(); }

    public List<Student> searchStudents(String keyword) {
        String k = keyword.trim().toLowerCase();
        List<Student> out = new ArrayList<>();
        for (Student s : students.values()) {
            if (s.getId().toLowerCase().contains(k) || s.getName().toLowerCase().contains(k)
                    || s.getCourse().toLowerCase().contains(k)) out.add(s);
        }
        return out;
    }

    // ---------- rooms ----------
    public void addRoom(Room r) throws HostelException {
        if (rooms.containsKey(r.getRoomNo())) throw new DuplicateEntryException("Room", r.getRoomNo());
        rooms.put(r.getRoomNo(), r);
        save();
    }

    public void deleteRoom(String roomNo) throws HostelException {
        Room r = getRoom(roomNo);
        if (r.getOccupied() > 0) throw new HostelException("Room " + roomNo + " has occupants.");
        rooms.remove(roomNo);
        save();
    }

    public Room getRoom(String roomNo) throws HostelException {
        Room r = rooms.get(roomNo);
        if (r == null) throw new HostelException("Room '" + roomNo + "' not found.");
        return r;
    }

    public Collection<Room> getRooms() { return rooms.values(); }

    // Overloaded search methods
    public List<Room> findAvailableRooms() {
        List<Room> out = new ArrayList<>();
        for (Room r : rooms.values()) if (!r.isFull()) out.add(r);
        return out;
    }

    public List<Room> findAvailableRooms(String type) {
        List<Room> out = new ArrayList<>();
        for (Room r : findAvailableRooms()) if (r.getType().equalsIgnoreCase(type)) out.add(r);
        return out;
    }

    public List<Room> findAvailableRooms(String type, String block) {
        List<Room> out = new ArrayList<>();
        for (Room r : findAvailableRooms(type)) if (r.getBlock().equalsIgnoreCase(block)) out.add(r);
        return out;
    }

    // ---------- allocation ----------
    public void allocate(String studentId, String roomNo) throws HostelException {
        Student s = getStudent(studentId);
        Room r = getRoom(roomNo);
        Allocation existing = allocations.get(studentId);
        if (existing != null) {
            throw new HostelException(s.getName() + " already has room " + existing.getRoomNo() + ".");
        }
        checkBlock(s, r);
        r.addOccupant(studentId);                            // throws RoomFullException
        allocations.put(studentId, new Allocation(studentId, roomNo, LocalDate.now()));
        save();
    }

    /** Allocates the first free room in the student's block. */
    public String autoAllocate(String studentId) throws HostelException {
        Student s = getStudent(studentId);
        for (Room r : findAvailableRooms()) {
            if (r.getBlock().equals(s.getHostelBlock())) {
                allocate(studentId, r.getRoomNo());
                return r.getRoomNo();
            }
        }
        throw new HostelException("No vacant room in the " + s.getHostelBlock() + " block.");
    }

    /** Overload: allocates the first free room of the preferred type. */
    public String autoAllocate(String studentId, String preferredType) throws HostelException {
        Student s = getStudent(studentId);
        List<Room> options = findAvailableRooms(preferredType, s.getHostelBlock());
        if (options.isEmpty()) {
            throw new HostelException("No vacant " + preferredType + " room in the " + s.getHostelBlock() + " block.");
        }
        allocate(studentId, options.get(0).getRoomNo());
        return options.get(0).getRoomNo();
    }

    public void vacate(String studentId) throws HostelException {
        Allocation a = allocations.get(studentId);
        if (a == null) throw new HostelException("Student '" + studentId + "' has no room to vacate.");
        getRoom(a.getRoomNo()).removeOccupant(studentId);
        allocations.remove(studentId);
        save();
    }

    public void transfer(String studentId, String newRoomNo) throws HostelException {
        Student s = getStudent(studentId);
        Allocation a = allocations.get(studentId);
        if (a == null) throw new HostelException(s.getName() + " has no room yet. Use Allocate instead.");
        if (a.getRoomNo().equals(newRoomNo)) throw new HostelException("Student is already in room " + newRoomNo + ".");
        Room target = getRoom(newRoomNo);
        checkBlock(s, target);
        target.addOccupant(studentId);
        getRoom(a.getRoomNo()).removeOccupant(studentId);
        a.moveTo(newRoomNo);
        save();
    }

    private void checkBlock(Student s, Room r) throws InvalidInputException {
        if (!r.getBlock().equals(s.getHostelBlock())) {
            throw new InvalidInputException("Room " + r.getRoomNo() + " is in the " + r.getBlock()
                    + " block; " + s.getName() + " belongs to the " + s.getHostelBlock() + " block.");
        }
    }

    public Allocation getAllocation(String studentId) { return allocations.get(studentId); }
    public Collection<Allocation> getAllocations() { return allocations.values(); }

    // ---------- statistics & report ----------
    public int totalCapacity() {
        int t = 0;
        for (Room r : rooms.values()) t += r.getCapacity();
        return t;
    }

    public int totalOccupied() { return allocations.size(); }

    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("HOSTEL OCCUPANCY REPORT  (").append(LocalDate.now()).append(")\n");
        sb.append("=".repeat(72)).append('\n');
        for (Room r : rooms.values()) {
            sb.append(r.toReportLine()).append('\n');
            for (String id : r.getOccupants()) {
                Student s = students.get(id);
                sb.append("        - ").append(s == null ? id : s.toReportLine()).append('\n');
            }
        }
        sb.append("=".repeat(72)).append('\n');
        sb.append(String.format("Rooms: %d | Beds: %d | Occupied: %d | Vacant: %d%n",
                rooms.size(), totalCapacity(), totalOccupied(), totalCapacity() - totalOccupied()));
        sb.append("\nStudents without a room:\n");
        int n = 0;
        for (Student s : students.values()) {
            if (!allocations.containsKey(s.getId())) { sb.append("  ").append(s.toReportLine()).append('\n'); n++; }
        }
        if (n == 0) sb.append("  (none)\n");
        return sb.toString();
    }
}
