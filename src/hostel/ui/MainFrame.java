package hostel.ui;

import hostel.exception.HostelException;
import hostel.model.Allocation;
import hostel.model.Room;
import hostel.model.Student;
import hostel.service.HostelService;
import hostel.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collection;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Main window: Students, Rooms, Allocation and Reports tabs. */
public class MainFrame extends JFrame {
    /** Action that may fail with a business-rule error. */
    private interface Action {
        void run() throws HostelException;
    }

    private final HostelService svc;
    private final JLabel status = new JLabel(" ");

    // students tab
    private final JTextField sId = new JTextField(9), sName = new JTextField(12),
            sCourse = new JTextField(9), sPhone = new JTextField(9), sSearch = new JTextField(12);
    private final JComboBox<String> sGender = new JComboBox<>(new String[]{"Male", "Female"});
    private final JComboBox<Integer> sYear = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private final DefaultTableModel studentModel = model("Roll No", "Name", "Gender", "Course", "Year", "Phone", "Room");
    private final JTable studentTable = new JTable(studentModel);

    // rooms tab
    private final JTextField rNo = new JTextField(6);
    private final JSpinner rFloor = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1));
    private final JComboBox<String> rType = new JComboBox<>(new String[]{"Single", "Double", "Triple"});
    private final JComboBox<String> rBlock = new JComboBox<>(new String[]{"Boys", "Girls"});
    private final JCheckBox onlyFree = new JCheckBox("Show only rooms with vacancy");
    private final DefaultTableModel roomModel = model("Room", "Floor", "Type", "Block", "Capacity",
            "Occupied", "Vacant", "Rent/bed (Rs)", "Amenities");
    private final JTable roomTable = new JTable(roomModel);

    // allocation tab
    private final JComboBox<String> studentBox = new JComboBox<>();
    private final JComboBox<String> roomBox = new JComboBox<>();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Any", "Single", "Double", "Triple"});
    private final DefaultTableModel allocModel = model("Roll No", "Name", "Room", "Type", "Allocated On");
    private final JTable allocTable = new JTable(allocModel);

    // report tab
    private final JTextArea report = new JTextArea();

    public MainFrame(HostelService svc) {
        super("Hostel Room Allocation System");
        this.svc = svc;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", studentsTab());
        tabs.addTab("Rooms", roomsTab());
        tabs.addTab("Allocation", allocationTab());
        tabs.addTab("Reports", reportTab());
        tabs.addChangeListener(e -> refreshAll());

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        refreshAll();
    }

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private void run(Action a, String okMessage) {
        try {
            a.run();
            status.setText(okMessage);
        } catch (HostelException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot complete action", JOptionPane.WARNING_MESSAGE);
            status.setText("Error: " + e.getMessage());
        }
        refreshAll();
    }

    private static JPanel row(java.awt.Component... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (java.awt.Component c : items) p.add(c);
        return p;
    }

    // ================= Students =================
    private JPanel studentsTab() {
        JButton add = new JButton("Add"), upd = new JButton("Update"), del = new JButton("Delete"),
                clr = new JButton("Clear"), find = new JButton("Search"), all = new JButton("Show All");

        add.addActionListener(e -> run(() -> svc.addStudent(readStudent()), "Student added."));
        upd.addActionListener(e -> run(() -> svc.updateStudent(readStudent()), "Student updated."));
        del.addActionListener(e -> {
            String id = sId.getText().trim();
            if (JOptionPane.showConfirmDialog(this, "Delete student " + id + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                run(() -> { svc.deleteStudent(id); clearStudentForm(); }, "Student deleted.");
            }
        });
        clr.addActionListener(e -> clearStudentForm());
        find.addActionListener(e -> fillStudents(svc.searchStudents(sSearch.getText())));
        all.addActionListener(e -> { sSearch.setText(""); refreshStudents(); });

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            int r = studentTable.getSelectedRow();
            if (r < 0 || e.getValueIsAdjusting()) return;
            sId.setText(val(studentModel, r, 0));
            sName.setText(val(studentModel, r, 1));
            sGender.setSelectedItem(val(studentModel, r, 2));
            sCourse.setText(val(studentModel, r, 3));
            sYear.setSelectedItem(Integer.parseInt(val(studentModel, r, 4)));
            sPhone.setText(val(studentModel, r, 5));
        });

        JPanel form = new JPanel(new BorderLayout());
        JPanel fields = new JPanel(new BorderLayout());
        fields.add(row(new JLabel("Roll No"), sId, new JLabel("Name"), sName, new JLabel("Gender"), sGender,
                new JLabel("Course"), sCourse, new JLabel("Year"), sYear, new JLabel("Phone"), sPhone), BorderLayout.NORTH);
        fields.add(row(add, upd, del, clr, new JLabel("   Search:"), sSearch, find, all), BorderLayout.SOUTH);
        form.add(fields, BorderLayout.NORTH);

        JPanel p = new JPanel(new BorderLayout());
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return p;
    }

    private Student readStudent() throws HostelException {
        return new Student(Validator.requireId(sId.getText()), Validator.requireName(sName.getText()),
                (String) sGender.getSelectedItem(), Validator.requireCourse(sCourse.getText()),
                (Integer) sYear.getSelectedItem(), Validator.requirePhone(sPhone.getText()));
    }

    private void clearStudentForm() {
        sId.setText(""); sName.setText(""); sCourse.setText(""); sPhone.setText("");
        sGender.setSelectedIndex(0); sYear.setSelectedIndex(0);
        studentTable.clearSelection();
    }

    private void refreshStudents() { fillStudents(svc.getStudents()); }

    private void fillStudents(Collection<Student> list) {
        studentModel.setRowCount(0);
        for (Student s : list) {
            Allocation a = svc.getAllocation(s.getId());
            studentModel.addRow(new Object[]{s.getId(), s.getName(), s.getGender(), s.getCourse(),
                    s.getYear(), s.getPhone(), a == null ? "-" : a.getRoomNo()});
        }
    }

    // ================= Rooms =================
    private JPanel roomsTab() {
        JButton add = new JButton("Add Room"), del = new JButton("Delete Selected Room");
        add.addActionListener(e -> run(() -> {
            svc.addRoom(Room.create((String) rType.getSelectedItem(), Validator.requireRoomNo(rNo.getText()),
                    (Integer) rFloor.getValue(), (String) rBlock.getSelectedItem()));
            rNo.setText("");
        }, "Room added."));
        del.addActionListener(e -> {
            int r = roomTable.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(this, "Select a room first."); return; }
            String no = val(roomModel, r, 0);
            run(() -> svc.deleteRoom(no), "Room deleted.");
        });
        onlyFree.addActionListener(e -> refreshRooms());

        JPanel p = new JPanel(new BorderLayout());
        p.add(row(new JLabel("Room No"), rNo, new JLabel("Floor"), rFloor, new JLabel("Type"), rType,
                new JLabel("Block"), rBlock, add, del, onlyFree), BorderLayout.NORTH);
        p.add(new JScrollPane(roomTable), BorderLayout.CENTER);
        return p;
    }

    private void refreshRooms() {
        roomModel.setRowCount(0);
        Collection<Room> list = onlyFree.isSelected() ? svc.findAvailableRooms() : svc.getRooms();
        for (Room r : list) {
            roomModel.addRow(new Object[]{r.getRoomNo(), r.getFloor(), r.getType(), r.getBlock(), r.getCapacity(),
                    r.getOccupied(), r.getVacancy(), (int) r.getRentPerBed(), r.getAmenities()});
        }
    }

    // ================= Allocation =================
    private JPanel allocationTab() {
        JButton alloc = new JButton("Allocate"), auto = new JButton("Auto-Allocate"),
                vac = new JButton("Vacate"), tr = new JButton("Transfer");

        alloc.addActionListener(e -> {
            String sid = selectedStudentId(), rno = selectedRoomNo();
            if (sid == null || rno == null) { JOptionPane.showMessageDialog(this, "Select a student and a room."); return; }
            run(() -> svc.allocate(sid, rno), "Room " + rno + " allocated to " + sid + ".");
        });
        auto.addActionListener(e -> {
            String sid = selectedStudentId();
            if (sid == null) { JOptionPane.showMessageDialog(this, "Select a student."); return; }
            String type = (String) typeBox.getSelectedItem();
            run(() -> {
                String no = "Any".equals(type) ? svc.autoAllocate(sid) : svc.autoAllocate(sid, type);
                status.setText("Auto-allocated room " + no + " to " + sid + ".");
            }, "Auto-allocation done.");
        });
        vac.addActionListener(e -> {
            String sid = selectedStudentId();
            if (sid == null) { JOptionPane.showMessageDialog(this, "Select a student."); return; }
            run(() -> svc.vacate(sid), "Room vacated by " + sid + ".");
        });
        tr.addActionListener(e -> {
            String sid = selectedStudentId(), rno = selectedRoomNo();
            if (sid == null || rno == null) { JOptionPane.showMessageDialog(this, "Select a student and the new room."); return; }
            run(() -> svc.transfer(sid, rno), sid + " moved to room " + rno + ".");
        });

        allocTable.getSelectionModel().addListSelectionListener(e -> {
            int r = allocTable.getSelectedRow();
            if (r < 0 || e.getValueIsAdjusting()) return;
            String id = val(allocModel, r, 0);
            for (int i = 0; i < studentBox.getItemCount(); i++) {
                if (studentBox.getItemAt(i).startsWith(id + " - ")) studentBox.setSelectedIndex(i);
            }
        });

        studentBox.setPreferredSize(new Dimension(220, 26));
        roomBox.setPreferredSize(new Dimension(240, 26));
        JPanel top = new JPanel(new BorderLayout());
        top.add(row(new JLabel("Student"), studentBox, new JLabel("Room (vacant)"), roomBox, alloc, tr, vac),
                BorderLayout.NORTH);
        top.add(row(new JLabel("Auto-allocate preferred type"), typeBox, auto), BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout());
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(allocTable), BorderLayout.CENTER);
        return p;
    }

    private String selectedStudentId() {
        String s = (String) studentBox.getSelectedItem();
        return s == null ? null : s.split(" - ")[0];
    }

    private String selectedRoomNo() {
        String s = (String) roomBox.getSelectedItem();
        return s == null ? null : s.split(" ")[0];
    }

    private void refreshAllocation() {
        studentBox.removeAllItems();
        for (Student s : svc.getStudents()) studentBox.addItem(s.getId() + " - " + s.getName());
        roomBox.removeAllItems();
        for (Room r : svc.findAvailableRooms()) roomBox.addItem(r.toString());
        allocModel.setRowCount(0);
        for (Allocation a : svc.getAllocations()) {
            try {
                Student s = svc.getStudent(a.getStudentId());
                Room r = svc.getRoom(a.getRoomNo());
                allocModel.addRow(new Object[]{s.getId(), s.getName(), r.getRoomNo(), r.getType(), a.getDate()});
            } catch (HostelException ignored) {
                // inconsistent record: skip it
            }
        }
    }

    // ================= Reports =================
    private JPanel reportTab() {
        JButton gen = new JButton("Generate Report"), export = new JButton("Export to .txt");
        gen.addActionListener(e -> report.setText(svc.generateReport()));
        export.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new java.io.File("occupancy_report.txt"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try {
                Files.writeString(fc.getSelectedFile().toPath(), svc.generateReport());
                status.setText("Report saved to " + fc.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save file: " + ex.getMessage(),
                        "Export failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        report.setEditable(false);
        report.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel p = new JPanel(new BorderLayout());
        p.add(row(gen, export), BorderLayout.NORTH);
        p.add(new JScrollPane(report), BorderLayout.CENTER);
        return p;
    }

    // ================= shared =================
    private static String val(DefaultTableModel m, int r, int c) {
        return String.valueOf(m.getValueAt(r, c));
    }

    private void refreshAll() {
        refreshStudents();
        refreshRooms();
        refreshAllocation();
        int cap = svc.totalCapacity(), occ = svc.totalOccupied();
        setTitle("Hostel Room Allocation System  |  Beds: " + cap + "  Occupied: " + occ + "  Vacant: " + (cap - occ));
    }
}
