package hostel.exception;

public class DuplicateEntryException extends HostelException {
    public DuplicateEntryException(String what, String id) {
        super(what + " '" + id + "' already exists.");
    }
}
