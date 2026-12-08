package hostel.util;

import hostel.exception.InvalidInputException;
import java.util.regex.Pattern;

/** All input validation lives here so the UI and service stay clean. */
public final class Validator {
    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9]{3,15}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,49}$");
    private static final Pattern PHONE = Pattern.compile("^[6-9][0-9]{9}$");
    private static final Pattern COURSE = Pattern.compile("^[A-Za-z0-9 .&()-]{2,30}$");
    private static final Pattern ROOM = Pattern.compile("^[A-Za-z0-9-]{1,8}$");

    private Validator() { }

    private static String check(String value, Pattern p, String message) throws InvalidInputException {
        String v = value == null ? "" : value.trim();
        if (!p.matcher(v).matches()) throw new InvalidInputException(message);
        return v;
    }

    public static String requireId(String s) throws InvalidInputException {
        return check(s, ID, "Roll number must be 3-15 letters/digits (no spaces).");
    }

    public static String requireName(String s) throws InvalidInputException {
        return check(s, NAME, "Name must be 2-50 characters and contain letters only.");
    }

    public static String requirePhone(String s) throws InvalidInputException {
        return check(s, PHONE, "Phone must be a 10-digit mobile number starting with 6-9.");
    }

    public static String requireCourse(String s) throws InvalidInputException {
        return check(s, COURSE, "Course must be 2-30 characters (letters, digits, . & ( ) -).");
    }

    public static String requireRoomNo(String s) throws InvalidInputException {
        return check(s, ROOM, "Room number must be 1-8 letters/digits/hyphens.");
    }
}
