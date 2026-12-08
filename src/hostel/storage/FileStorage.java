package hostel.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes simple comma-separated files inside a data folder. */
public class FileStorage {
    private final Path dir;

    public FileStorage(String folder) throws IOException {
        this.dir = Paths.get(folder);
        Files.createDirectories(dir);
    }

    public boolean exists(String file) {
        return Files.exists(dir.resolve(file));
    }

    public List<String[]> read(String file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        Path p = dir.resolve(file);
        if (!Files.exists(p)) return rows;
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) rows.add(line.split(",", -1));
        }
        return rows;
    }

    public void write(String file, List<String[]> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String[] r : rows) lines.add(String.join(",", r));
        Files.write(dir.resolve(file), lines, StandardCharsets.UTF_8);
    }
}
