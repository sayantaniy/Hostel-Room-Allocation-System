package hostel.service;

import hostel.storage.FileStorage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/** Warden login. Passwords are stored as SHA-256 hashes, never in plain text. */
public class AuthService {
    private static final String FILE = "users.csv";
    private final FileStorage storage;

    public AuthService(FileStorage storage) throws IOException {
        this.storage = storage;
        if (!storage.exists(FILE)) {                       // first run: create default warden
            List<String[]> rows = new ArrayList<>();
            rows.add(new String[]{"warden", hash("warden123")});
            storage.write(FILE, rows);
        }
    }

    public boolean authenticate(String user, String password) {
        try {
            String h = hash(password);
            for (String[] r : storage.read(FILE)) {
                if (r.length == 2 && r[0].equals(user) && r[1].equals(h)) return true;
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    private static String hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
