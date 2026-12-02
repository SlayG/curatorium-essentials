package dev.curatorium.essentials.data;

import com.google.gson.JsonParseException;
import dev.curatorium.essentials.CuratoriumEssentials;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.function.Supplier;
import net.neoforged.fml.loading.FMLPaths;

/**
 * One JSON file of the mod's, read with Gson. Most live in the world folder (jails.json,
 * warps.json…: positions that belong to that world); a few hold server-wide data that must
 * survive a world reset (kits, Discord links) and live in {@code config/curatorium_essentials/}.
 */
public final class JsonFile {
    /** Files kept outside the world folder, so a new world doesn't wipe them. */
    private static final Set<String> KEPT = Set.of("kits.json", "discord-links.json");

    public static Path path(String name) {
        if (KEPT.contains(name)) return FMLPaths.CONFIGDIR.get().resolve("curatorium_essentials").resolve(name);
        return UserStore.root().resolve(name);
    }

    /** Before 1.3.0 every file was in the world folder: move a kept file out of it the first time. */
    private static void migrate(String name, Path file) {
        if (!KEPT.contains(name) || Files.exists(file) || UserStore.root() == null) return;
        Path old = UserStore.root().resolve(name);
        if (Files.notExists(old)) return;
        try {
            Files.createDirectories(file.getParent());
            Files.copy(old, file);
            Files.move(old, old.resolveSibling(name + ".moved"), StandardCopyOption.REPLACE_EXISTING);
            CuratoriumEssentials.LOGGER.info("Moved {} to {} so it survives world resets", old, file);
        } catch (IOException e) {
            CuratoriumEssentials.LOGGER.error("Could not move {} to {}", old, file, e);
        }
    }

    /** Reads the file, or returns {@code empty} if it's missing or unreadable (an unreadable file is kept as .broken). */
    public static <T> T read(String name, Type type, Supplier<T> empty) {
        Path file = path(name);
        migrate(name, file);
        if (Files.notExists(file)) return empty.get();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            T value = UserStore.GSON.fromJson(r, type);
            return value == null ? empty.get() : value;
        } catch (IOException | JsonParseException e) {
            CuratoriumEssentials.LOGGER.error("Could not read {}; starting it empty", file, e);
            try {
                Files.move(file, file.resolveSibling(name + ".broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // left as it is
            }
            return empty.get();
        }
    }

    /** Writes the file now (these files are small and rarely change). */
    public static void write(String name, Object value) {
        UserStore.write(path(name), UserStore.GSON.toJson(value));
    }

    private JsonFile() {}
}
