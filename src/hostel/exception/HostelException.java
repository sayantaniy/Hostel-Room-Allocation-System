package hostel.exception;

/** Base checked exception for every business-rule violation in the system. */
public class HostelException extends Exception {
    public HostelException(String message) {
        super(message);
    }
}
