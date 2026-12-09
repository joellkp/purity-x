package constants;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/** Optional UTF-8 overrides. Persisted guild settings are managed by the bot itself. */
public final class BotConfig {
    private static final Properties SETTINGS = load();

    private BotConfig() {}

    private static Properties load() {
        Properties settings = new Properties();
        String location = System.getProperty("purity.config");
        if (location != null) {
            try (Reader reader = Files.newBufferedReader(Path.of(location), StandardCharsets.UTF_8)) {
                settings.load(reader);
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read the requested bot configuration", e);
            }
        }
        return settings;
    }

    public static String text(String key, String fallback) {
        String value = SETTINGS.getProperty(key);
        if (value == null || value.isBlank()) return fallback;
        value = value.strip();
        if (key.startsWith("image.")) {
            var uri = java.net.URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) {
                throw new IllegalArgumentException("Expected an HTTPS image URL for " + key);
            }
        }
        if (key.startsWith("emoji.") && !key.equals("emoji.guilds") && !key.equals("emoji.tempGuild")) {
            validateEmoji(key, value);
        }
        if (key.startsWith("message.") || key.startsWith("welcome.")) {
            validateTemplate(key, value, fallback);
        }
        return value;
    }

    static void validateEmoji(String key, String value) {
        boolean custom = value.matches("<a?:[a-zA-Z0-9_]{2,32}:[1-9][0-9]{0,18}>");
        boolean unicode =
                value.codePoints().anyMatch(cp -> Character.getType(cp) == Character.OTHER_SYMBOL || cp == 0x20e3)
                        && value.codePoints().noneMatch(Character::isWhitespace);
        if (!custom && !unicode) throw new IllegalArgumentException("Expected a formatted emoji for " + key);
    }

    private static final java.util.regex.Pattern FORMAT =
            java.util.regex.Pattern.compile("%(?:[0-9]+\\$)?[-#+ 0,(<]*(?:[0-9]+)?(?:\\.[0-9]+)?(?:[tT])?[a-zA-Z%]");

    static void validateTemplate(String key, String value, String fallback) {
        // Keep the original argument order and types so command formatters remain compatible.
        var expected = FORMAT.matcher(fallback)
                .results()
                .map(java.util.regex.MatchResult::group)
                .toList();
        var actual = FORMAT.matcher(value)
                .results()
                .map(java.util.regex.MatchResult::group)
                .toList();
        if (!expected.equals(actual) || FORMAT.matcher(value).replaceAll("").contains("%")) {
            throw new IllegalArgumentException("Mismatched format placeholders for " + key);
        }
    }

    public static long optionalId(String key) {
        String value = text(key, null);
        return value == null ? 0L : positiveId(key, value);
    }

    public static List<Long> ids(String key) {
        String value = text(key, null);
        if (value == null) return List.of();
        return Arrays.stream(value.split(",", -1))
                .map(id -> positiveId(key, id.strip()))
                .distinct()
                .toList();
    }

    private static long positiveId(String key, String value) {
        try {
            long id = Long.parseLong(value);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Report the property name without including its value.
        }
        throw new IllegalArgumentException("Expected a positive Discord ID for " + key);
    }

    public static Path dataDir() {
        return Path.of(text("data.dir", "runtime/data")).toAbsolutePath().normalize();
    }

    public static Path backupDir() {
        Path backup =
                Path.of(text("backup.dir", "runtime/backups")).toAbsolutePath().normalize();
        if (backup.startsWith(dataDir())) {
            throw new IllegalArgumentException("backup.dir must be outside data.dir");
        }
        return backup;
    }
}
