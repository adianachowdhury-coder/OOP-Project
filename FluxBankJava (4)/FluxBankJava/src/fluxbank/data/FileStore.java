package fluxbank.data;

import fluxbank.model.Entity;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Keeps one kind of record in one file using object serialization. */
public class FileStore<T extends Entity> {
    private final Path file;

    public FileStore(Path file) { this.file = file; }

    public boolean exists() { return Files.exists(file); }

    @SuppressWarnings("unchecked")
    public List<T> load() {
        if (!exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            return (List<T>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Could not read " + file + ": " + e.getMessage(), e);
        }
    }

    /** Writes to a temporary file first, so a crash cannot leave a half-written record file. */
    public void save(List<T> records) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeObject(new ArrayList<>(records));
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + file + ": " + e.getMessage(), e);
        }
    }
}
