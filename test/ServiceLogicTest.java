import hostel.model.*; import hostel.service.*; import hostel.storage.*; import hostel.exception.*; import hostel.util.Validator;
public class ServiceLogicTest {
  static int pass=0, fail=0;
  static void ok(String n, boolean c){ if(c){pass++;} else {fail++; System.out.println("FAIL "+n);} System.out.println((c?"PASS ":"FAIL ")+n); }
  static void expect(String n, Class<?> ex, Runnable0 r){ try{ r.run(); ok(n,false);}catch(Exception e){ ok(n+" -> "+e.getMessage(), ex.isInstance(e)); } }
  interface Runnable0 { void run() throws Exception; }
  public static void main(String[] a) throws Exception {
    java.nio.file.Path d = java.nio.file.Files.createTempDirectory("hras");
    HostelService s = new HostelService(new FileStorage(d.toString()));
    s.load(); s.seedSampleRooms();
    s.addStudent(new Student("S101","Amit Das","Male","BTech CSE",2,"9876543210"));
    s.addStudent(new Student("S102","Riya Sen","Female","BTech IT",1,"9123456780"));
    s.addStudent(new Student("S103","Joy Roy","Male","BCA",1,"9000000001"));
    expect("duplicate student", DuplicateEntryException.class, () -> s.addStudent(new Student("S101","X Y","Male","BCA",1,"9000000002")));
    expect("invalid phone", InvalidInputException.class, () -> Validator.requirePhone("12345"));
    expect("invalid name", InvalidInputException.class, () -> Validator.requireName("R2D2"));
    s.allocate("S101","B101");
    ok("allocated", s.getAllocation("S101").getRoomNo().equals("B101"));
    expect("double allocation", HostelException.class, () -> s.allocate("S101","B102"));
    expect("wrong block", InvalidInputException.class, () -> s.allocate("S102","B102"));
    expect("room full (single)", RoomFullException.class, () -> s.allocate("S103","B101"));
    String r = s.autoAllocate("S102"); ok("auto girls block "+r, r.startsWith("G"));
    String r2 = s.autoAllocate("S103","Double"); ok("auto preferred type "+r2, s.getRoom(r2).getType().equals("Double"));
    s.transfer("S103","B103"); ok("transfer", s.getAllocation("S103").getRoomNo().equals("B103"));
    expect("delete allocated student", HostelException.class, () -> s.deleteStudent("S101"));
    expect("delete occupied room", HostelException.class, () -> s.deleteRoom("B101"));
    s.vacate("S101"); ok("vacate", s.getRoom("B101").getVacancy()==1);
    HostelService s2 = new HostelService(new FileStorage(d.toString())); s2.load();
    ok("persistence reload", s2.totalOccupied()==2 && s2.getStudents().size()==3);
    ok("search", s2.searchStudents("riya").size()==1);
    System.out.println(s2.generateReport());
    System.out.println(pass+" passed, "+fail+" failed");
  }
}
